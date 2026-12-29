import AppKit
import SwiftUI
import BridgeCore

/// Files part of the popover: an incoming offer, a device picker for pending sends, and the transfer list.
struct FilesSection: View {
    @ObservedObject var model: BridgeModel

    var body: some View {
        if let files = model.files {
            if let offer = files.offer { Card { OfferView(offer: offer, model: model) } }
            if !model.pendingSend.isEmpty { pickDevice(files) }

            HStack(spacing: 8) {
                // Before pairing, "Pair a device…" is the one prominent button.
                if model.state?.paired.isEmpty ?? true {
                    sendButton.buttonStyle(.bordered)
                } else {
                    sendButton.buttonStyle(.borderedProminent).tint(Palette.action)
                }
                Button { NSWorkspace.shared.open(receiveFolder()) } label: { Image(systemName: "folder") }
                    .help("Open \(MacFileStore.folder.path)").accessibilityLabel("Open receive folder")
            }
            .controlSize(.large)

            HStack {
                Text("Recent transfers").font(.headline).accessibilityAddTraits(.isHeader)
                Spacer()
                // Running transfers stay; only finished, failed and cancelled ones go.
                if files.transfers.contains(where: { ![TransferStatus.waiting, .running, .paused].contains($0.status) }) {
                    Button("Clear") { model.clearTransfers() }.buttonStyle(.borderless).help("Clear finished transfers")
                }
            }
            .padding(.top, 4)
            // Newest first.
            let shown = Array(files.transfers.suffix(5).reversed())
            Card {
                if shown.isEmpty { Text("Files you send or receive show up here.").foregroundStyle(Palette.quiet) }
                ForEach(shown, id: \.id) { transfer in
                    if transfer.id != shown.first?.id { Divider() }
                    TransferRow(transfer: transfer, model: model)
                }
            }
        }
    }

    private var sendButton: some View {
        Button { chooseFiles() } label: { Label("Send files…", systemImage: "paperplane.fill").frame(maxWidth: .infinity) }
    }

    private func pickDevice(_ files: FilesState) -> some View {
        Card {
            HStack {
                Text("Send \(model.pendingSend.count) file\(model.pendingSend.count == 1 ? "" : "s") to…").font(.headline)
                Spacer()
                Button { model.refreshNearby() } label: { Image(systemName: "arrow.clockwise") }
                    .buttonStyle(.borderless).help("Refresh").accessibilityLabel("Refresh")
            }
            if files.nearby.isEmpty { Text("No LocalSend or Bridge devices found").foregroundStyle(Palette.quiet) }
            ForEach(files.nearby, id: \.fingerprint) { peer in
                Button {
                    model.send(to: peer)
                } label: {
                    Label(peer.alias + (model.isPaired(peer) ? " (paired)" : ""),
                          systemImage: peer.deviceType == "mobile" ? "ipad.landscape" : "laptopcomputer")
                        .frame(maxWidth: .infinity, alignment: .leading)
                }
                .controlSize(.large)
            }
            Button("Cancel") { model.cancelPendingSend() }.buttonStyle(.borderless)
        }
    }

    private func chooseFiles() {
        let panel = NSOpenPanel()
        panel.canChooseFiles = true
        panel.canChooseDirectories = true
        panel.allowsMultipleSelection = true
        panel.prompt = "Send"
        NSApp.activate(ignoringOtherApps: true)
        if panel.runModal() == .OK { model.send(panel.urls) }
    }

    private func receiveFolder() -> URL {
        try? FileManager.default.createDirectory(at: MacFileStore.folder, withIntermediateDirectories: true)
        return MacFileStore.folder
    }
}

/// Shown in the popover and in the floating offer card.
struct OfferView: View {
    let offer: Offer
    @ObservedObject var model: BridgeModel

    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text("\(offer.senderName) wants to send \(offer.files.count) file\(offer.files.count == 1 ? "" : "s") (\(bytes(offer.files.reduce(0) { $0 + $1.size })))")
                .font(.headline).fixedSize(horizontal: false, vertical: true)
            ForEach(Array(offer.files.prefix(8).enumerated()), id: \.offset) { _, file in
                HStack {
                    Text(file.name).lineLimit(1).truncationMode(.middle)
                    Spacer()
                    Text(bytes(file.size)).foregroundStyle(Palette.quiet)
                }.font(.caption)
            }
            if offer.files.count > 8 { Text("and \(offer.files.count - 8) more").font(.caption).foregroundStyle(Palette.quiet) }
            HStack {
                Button { model.respond(offerId: offer.id, accept: false) } label: { Text("Decline").frame(maxWidth: .infinity) }
                    .tint(Palette.decline)
                Button { model.respond(offerId: offer.id, accept: true) } label: { Text("Accept").frame(maxWidth: .infinity) }
                    .tint(Palette.accept)
                    .keyboardShortcut(.defaultAction)
            }
            .buttonStyle(.borderedProminent)
            .controlSize(.large)
        }
    }
}

private struct TransferRow: View {
    let transfer: Transfer
    @ObservedObject var model: BridgeModel

    private var active: Bool { [TransferStatus.waiting, .running, .paused].contains(transfer.status) }
    private var total: Int64 { transfer.files.reduce(0) { $0 + $1.size } }
    private var done: Int64 { transfer.files.reduce(0) { $0 + $1.done } }

    private var failed: Bool { transfer.status == .failed }
    private var peer: String { (transfer.incoming ? "From " : "To ") + transfer.peerName }

    var body: some View {
        VStack(alignment: .leading, spacing: 6) {
            HStack(spacing: 10) {
                if failed {
                    Badge(symbol: symbol, fill: Palette.failureTint, tint: Palette.onFailureTint)
                } else {
                    Badge(symbol: symbol)
                }
                VStack(alignment: .leading, spacing: 1) {
                    Text(transfer.files.count == 1 ? transfer.files[0].name : "\(transfer.files.count) files")
                        .fontWeight(.medium).lineLimit(1).truncationMode(.middle)
                    Text(summary).font(.callout).foregroundStyle(Palette.quiet).monospacedDigit().fixedSize(horizontal: false, vertical: true)
                }
                Spacer(minLength: 0)
                if active {
                    Button { model.cancel(transfer) } label: { Image(systemName: "xmark.circle.fill").font(.title3) }
                        .buttonStyle(.borderless).help("Cancel").accessibilityLabel("Cancel")
                } else if transfer.status == .done {
                    Image(systemName: "checkmark.circle.fill").foregroundStyle(Palette.live).accessibilityHidden(true)
                } else if failed {
                    Image(systemName: "exclamationmark.circle.fill").foregroundStyle(Palette.failure).accessibilityHidden(true)
                }
            }
            if active { ProgressView(value: Double(done), total: Double(max(total, 1))).tint(Palette.accent) }
            if let error = transfer.error, !active {
                Text(error).font(.callout).foregroundStyle(Palette.failure).fixedSize(horizontal: false, vertical: true).textSelection(.enabled)
                    .padding(.leading, Self.textInset)
            }
            if transfer.files.count != 1 {
                DisclosureGroup("Show files") {
                    ForEach(Array(transfer.files.enumerated()), id: \.offset) { _, file in fileRow(file) }
                }.font(.callout).padding(.leading, Self.textInset)
            }
        }
    }

    /// Where the file name starts: past the badge and its gap.
    private static let textInset: CGFloat = 42

    private var symbol: String { transfer.incoming ? "arrow.down" : "arrow.up" }

    private var summary: String {
        switch transfer.status {
        case .running: return "\(peer)\n\(bytes(done)) of \(bytes(total)) · \(bytes(transfer.bytesPerSecond))/s"
        case .paused: return "\(peer) · Reconnecting…"
        case .waiting: return transfer.incoming ? "\(peer) · Waiting" : "Waiting for \(transfer.peerName)"
        case .done: return "\(peer) · Done · \(bytes(total))"
        case .declined: return "\(peer) · Declined"
        case .cancelled: return "\(peer) · Cancelled"
        default: return "\(peer) · Failed"
        }
    }

    private func fileRow(_ file: TransferFile) -> some View {
        HStack {
            Text(file.name).lineLimit(1).truncationMode(.middle)
            Spacer()
            if file.status == .running || file.status == .paused {
                ProgressView(value: Double(file.done), total: Double(max(file.size, 1))).frame(width: 80).tint(Palette.accent)
            } else {
                Text(file.status == .done ? bytes(file.size) : file.status.name.lowercased()).foregroundStyle(Palette.quiet)
            }
        }.font(.caption)
    }
}

private func bytes(_ count: Int64) -> String { ByteCountFormatter.string(fromByteCount: count, countStyle: .file) }
