package dev.bridge.android

import android.text.format.Formatter
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import bridge.files.Offer
import bridge.files.Transfer
import bridge.files.TransferFile
import bridge.files.TransferStatus

val ACTIVE_TRANSFERS = setOf(TransferStatus.WAITING, TransferStatus.RUNNING, TransferStatus.PAUSED)

/** Share sheet: offer prompt, device picker for the shared files, and the transfer list. */
@Composable
fun FilesPanel(app: BridgeApplication) {
    OfferPrompt(app)
    val pending by app.pendingSend.collectAsState()
    if (pending.isNotEmpty()) {
        Section("Send ${pending.size} file${if (pending.size == 1) "" else "s"} to") {
            DeviceList(app)
            TextButton(onClick = app::cancelPending, Modifier.padding(horizontal = 8.dp)) { Text("Cancel") }
        }
    }
    TitledPanel("Recent transfers") { TransferList(app) }
}

/** Accept / Decline for an incoming offer; shown over whichever screen is open. */
@Composable
fun OfferPrompt(app: BridgeApplication) {
    val state by app.files.state.collectAsState()
    state.offer?.let { OfferDialog(it) { accept -> app.files.respond(it.id, accept) } }
}

/** Nearby LocalSend and Bridge devices; a tap sends the selection there (LocalSend's Send tab). */
@Composable
fun DeviceList(app: BridgeApplication, enabled: Boolean = true) {
    val state by app.files.state.collectAsState()
    if (state.nearby.isEmpty()) {
        SettingRow("No devices found", "Bridge on your Mac, or LocalSend on any device on this Wi-Fi", R.drawable.ic_refresh, onClick = app.files::refresh)
    }
    state.nearby.forEach { peer ->
        val paired = app.isPaired(peer)
        val icon = when (peer.deviceType) {
            "desktop", "laptop", "web", "headless", "server" -> R.drawable.ic_laptop
            else -> R.drawable.ic_tablet
        }
        SettingRow(
            peer.alias,
            if (paired) "Paired · ${peer.host}" else "LocalSend · ${peer.host}",
            icon,
            onClick = if (enabled) ({ app.sendPending(peer) }) else null,
            trailing = {
                Icon(painterResource(R.drawable.ic_send), "Send", tint = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant)
            },
        )
    }
}

/** Newest first; the list only grows within a run. */
@Composable
fun TransferList(app: BridgeApplication, limit: Int = 10) {
    val state by app.files.state.collectAsState()
    val shown = state.transfers.takeLast(limit).reversed()
    if (shown.isEmpty()) {
        Text("Files you send or receive show up here.", Modifier.padding(start = 24.dp, end = 24.dp, bottom = 24.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    shown.forEachIndexed { i, transfer ->
        if (i > 0) HorizontalDivider(Modifier.padding(horizontal = 24.dp), color = MaterialTheme.colorScheme.outlineVariant)
        key(transfer.id) { TransferRow(transfer) { app.files.cancel(transfer.id) } }
    }
}

@Composable
private fun OfferDialog(offer: Offer, onAnswer: (Boolean) -> Unit) {
    val context = LocalContext.current
    val total = Formatter.formatShortFileSize(context, offer.files.sumOf { it.size })
    AlertDialog(
        onDismissRequest = {}, // answer explicitly; the offer times out on its own
        title = { Text("${offer.senderName} wants to send ${offer.files.size} file${if (offer.files.size == 1) "" else "s"} ($total)") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                offer.files.take(8).forEach { FileLine(it.name, Formatter.formatShortFileSize(context, it.size)) }
                if (offer.files.size > 8) Text("and ${offer.files.size - 8} more", style = MaterialTheme.typography.bodyMedium)
            }
        },
        dismissButton = {
            Button(
                onClick = { onAnswer(false) },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error, contentColor = MaterialTheme.colorScheme.onError),
            ) { Text("Decline") }
        },
        confirmButton = {
            val (green, onGreen) = LocalLive.current
            Button(onClick = { onAnswer(true) }, colors = ButtonDefaults.buttonColors(containerColor = green, contentColor = onGreen)) { Text("Accept") }
        },
    )
}

@Composable
private fun TransferRow(transfer: Transfer, onCancel: () -> Unit) {
    val context = LocalContext.current
    val scheme = MaterialTheme.colorScheme
    fun bytes(n: Long) = Formatter.formatShortFileSize(context, n)
    val total = transfer.files.sumOf { it.size }
    val done = transfer.files.sumOf { it.done }
    val active = transfer.status in ACTIVE_TRANSFERS
    val single = transfer.files.singleOrNull()
    var expanded by rememberSaveable { mutableStateOf(false) }
    val peer = if (transfer.incoming) "From ${transfer.peerName}" else "To ${transfer.peerName}"
    val summary = when (transfer.status) {
        TransferStatus.RUNNING -> "$peer · ${bytes(done)} of ${bytes(total)} · ${bytes(transfer.bytesPerSecond)}/s"
        TransferStatus.PAUSED -> "$peer · Reconnecting…"
        TransferStatus.WAITING -> if (transfer.incoming) "$peer · Waiting" else "Waiting for ${transfer.peerName}"
        TransferStatus.DONE -> "$peer · Done · ${bytes(total)}"
        TransferStatus.DECLINED -> "$peer · Declined"
        TransferStatus.CANCELLED -> "$peer · Cancelled"
        else -> "$peer · Failed"
    }
    val failed = transfer.status == TransferStatus.FAILED
    Column(
        Modifier.then(if (single == null) Modifier.clickable(onClickLabel = if (expanded) "Hide files" else "Show files") { expanded = !expanded } else Modifier)
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Badge(
                if (transfer.incoming) R.drawable.ic_download else R.drawable.ic_upload,
                if (transfer.incoming) "Received from" else "Sent to",
                container = if (failed) scheme.errorContainer else scheme.primaryContainer,
                tint = if (failed) scheme.onErrorContainer else scheme.onPrimaryContainer,
            )
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        single?.name ?: "${transfer.files.size} files",
                        Modifier.weight(1f, fill = false),
                        maxLines = 1,
                        overflow = TextOverflow.MiddleEllipsis,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    if (single == null) Icon(painterResource(R.drawable.ic_chevron_right), null, Modifier.rotate(if (expanded) 270f else 90f), tint = scheme.onSurfaceVariant)
                }
                Text(summary, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant)
                transfer.error?.takeIf { !active }?.let { Text(it, color = scheme.error, style = MaterialTheme.typography.bodyMedium) }
            }
            when {
                active -> TextButton(onClick = onCancel) { Text("Cancel") }
                transfer.status == TransferStatus.DONE -> Icon(painterResource(R.drawable.ic_check_circle), null, tint = LocalLive.current.first)
                failed -> Icon(painterResource(R.drawable.ic_error), null, tint = scheme.error)
            }
        }
        if (active) LinearProgressIndicator(progress = { if (total == 0L) 0f else done.toFloat() / total }, Modifier.fillMaxWidth())
        if (single == null && expanded) transfer.files.forEach { FileRow(it, ::bytes) }
    }
}

@Composable
private fun FileRow(file: TransferFile, bytes: (Long) -> String) {
    val status = when (file.status) {
        TransferStatus.DONE -> bytes(file.size)
        TransferStatus.RUNNING, TransferStatus.PAUSED -> "${bytes(file.done)} / ${bytes(file.size)}"
        else -> file.status.name.lowercase()
    }
    FileLine(file.name, status)
}

@Composable
private fun FileLine(name: String, detail: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(name, Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.MiddleEllipsis, style = MaterialTheme.typography.bodyMedium)
        Text(detail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
