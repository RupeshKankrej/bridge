import AppKit
import SwiftUI

/// Bridge's own colours, the same ones as the tablet's Theme.kt (ADR 0013, DESIGN.md). Each resolves itself for light or dark.
enum Palette {
    /// Behind white text: prominent buttons. macOS always draws those labels white, so dark mode needs a deeper blue than `accent`.
    static let action = dynamic(light: 0x0B57D0, dark: 0x2B6BDB)
    /// Icons, progress and links on a card.
    static let accent = dynamic(light: 0x0B57D0, dark: 0xA8C7FA)
    /// Secondary text. The system's own secondary grey is too faint on these cards in light mode.
    static let quiet = dynamic(light: 0x4A4E58, dark: 0xBDC1CB)
    static let tonal = dynamic(light: 0xD6E3FF, dark: 0x1B3F78)
    static let onTonal = dynamic(light: 0x0A2F70, dark: 0xD6E3FF)
    static let live = dynamic(light: 0x146C2E, dark: 0x7FDA93)
    static let failure = dynamic(light: 0xB3261E, dark: 0xF2B8B5)
    static let failureTint = dynamic(light: 0xF9DEDC, dark: 0x5C1A16)
    static let onFailureTint = dynamic(light: 0x5C1511, dark: 0xF9DEDC)
    /// Accept and Decline, behind white text.
    static let accept = Color(nsColor: rgb(0x1B7A37))
    static let decline = Color(nsColor: rgb(0xB3261E))
    /// Cards on the popover's own material, so it still shows through a little.
    static let card = Color(nsColor: NSColor(name: nil) { $0.isDark ? .white.withAlphaComponent(0.08) : .white.withAlphaComponent(0.75) })

    private static func dynamic(light: Int, dark: Int) -> Color { Color(nsColor: NSColor(name: nil) { rgb($0.isDark ? dark : light) }) }

    private static func rgb(_ hex: Int) -> NSColor {
        NSColor(srgbRed: CGFloat(hex >> 16 & 0xFF) / 255, green: CGFloat(hex >> 8 & 0xFF) / 255, blue: CGFloat(hex & 0xFF) / 255, alpha: 1)
    }
}

private extension NSAppearance {
    var isDark: Bool { bestMatch(from: [.aqua, .darkAqua]) == .darkAqua }
}

/// The theme picked in Settings; `system` follows macOS.
enum Appearance: String, CaseIterable {
    case system, light, dark

    static var saved: Appearance {
        get { UserDefaults.standard.string(forKey: "appearance").flatMap(Appearance.init) ?? .system }
        set { UserDefaults.standard.set(newValue.rawValue, forKey: "appearance") }
    }

    /// Sets it for the whole app: popover, settings window and offer card.
    @MainActor func apply() {
        switch self {
        case .system: NSApp.appearance = nil
        case .light: NSApp.appearance = NSAppearance(named: .aqua)
        case .dark: NSApp.appearance = NSAppearance(named: .darkAqua)
        }
    }
}

/// A rounded group on the popover, like the cards on the tablet.
struct Card<Content: View>: View {
    var padding: CGFloat = 12
    @ViewBuilder var content: Content

    var body: some View {
        VStack(alignment: .leading, spacing: 8) { content }
            .padding(padding)
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(RoundedRectangle(cornerRadius: 14, style: .continuous).fill(Palette.card))
    }
}

/// An icon on a tinted disc: the leading mark of devices and transfers.
struct Badge: View {
    let symbol: String
    var size: CGFloat = 32
    var fill = Palette.tonal
    var tint = Palette.onTonal

    var body: some View {
        Image(systemName: symbol)
            .font(.system(size: size * 0.45, weight: .medium))
            .foregroundStyle(tint)
            .frame(width: size, height: size)
            .background(Circle().fill(fill))
    }
}

struct Banner: View {
    let text: String

    var body: some View {
        Label(text, systemImage: "exclamationmark.triangle.fill")
            .font(.callout).foregroundStyle(Palette.onFailureTint)
            .fixedSize(horizontal: false, vertical: true)
            .padding(12)
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(RoundedRectangle(cornerRadius: 14, style: .continuous).fill(Palette.failureTint))
    }
}
