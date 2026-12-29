package dev.bridge.android

import android.content.Intent
import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import bridge.session.LinkQuality
import bridge.session.PeerStatus
import bridge.session.linkQuality

/** Spec §7 tablet home: connection card, big buttons, media, recent transfers. Feature switches live in Settings. */
@Composable
fun HomeScreen(
    app: BridgeApplication,
    system: SystemState,
    onScan: (host: String) -> Unit,
    onAllowBackground: () -> Unit,
    onTrackpad: () -> Unit,
    onSend: () -> Unit,
) {
    val bridge = app.bridge
    val state by bridge.state.collectAsState()
    val mediaOn by app.features.media.on.collectAsState()
    // The switch flipped while on screen; onResume/onPause cover the rest.
    LaunchedEffect(mediaOn) { bridge.watchMedia(mediaOn) }
    val context = LocalContext.current

    val online = state.paired.firstOrNull { it.online }
    val transfers by app.files.state.collectAsState()

    ScreenTitle("Bridge")
    TwoPane(
        start = {
            if (!system.batteryExempt) {
                Notice("Bridge needs to run in the background to stay connected with the screen off.", "Allow background use", onAllowBackground)
            }

            state.paired.forEach { peer -> ConnectionCard(app, peer) }

            val pairing = state.pairing
            when {
                pairing != null -> TitledPanel("Pairing with ${pairing.peerName}") {
                    Column(Modifier.padding(start = 24.dp, end = 24.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text("Check that ${pairing.peerName} shows the same code")
                        Text(pairing.code, style = MaterialTheme.typography.displayLarge, fontFamily = FontFamily.Monospace)
                        if (pairing.awaitingLocalConfirm) {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Button(onClick = bridge::confirmPairing) { Text("Confirm") }
                                OutlinedButton(onClick = bridge::rejectPairing) { Text("Cancel") }
                            }
                        } else {
                            Waiting("Waiting for ${pairing.peerName}…")
                        }
                    }
                }

                state.paired.isEmpty() -> TitledPanel("Pair with your Mac") {
                    Column(Modifier.padding(start = 24.dp, end = 24.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text("On the Mac: menu-bar icon → Pair a device…, then scan its QR code.", style = MaterialTheme.typography.bodyLarge)
                        var host by remember { mutableStateOf("") }
                        Button(onClick = { onScan(host) }) {
                            Icon(painterResource(R.drawable.ic_qr), null, Modifier.size(18.dp))
                            Text("  Scan QR code")
                        }
                        OutlinedTextField(
                            host,
                            { host = it },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            label = { Text("Mac address (optional)") },
                            supportingText = { Text("Only if the QR's address doesn't work here, e.g. Wi-Fi that isolates devices") },
                        )
                    }
                }
            }

            state.message?.let { Notice(it) }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ActionTile("Send clipboard", R.drawable.ic_paste, Modifier.weight(1f), enabled = online != null) {
                    // ClipboardActivity reads the clipboard and sends it, as the tile and notification do.
                    context.startActivity(Intent(context, ClipboardActivity::class.java))
                }
                ActionTile("Send files", R.drawable.ic_send, Modifier.weight(1f), onClick = onSend)
                ActionTile("Trackpad", R.drawable.ic_mouse, Modifier.weight(1f), enabled = online != null, onClick = onTrackpad)
            }

            if (mediaOn && online != null) MediaCard(bridge, online)
        },
        end = {
            TitledPanel(
                "Recent transfers",
                action = {
                    // Running transfers stay; only finished, failed and cancelled ones go.
                    if (transfers.transfers.any { it.status !in ACTIVE_TRANSFERS }) TextButton(onClick = app.files::clearFinished) { Text("Clear") }
                },
            ) { TransferList(app, limit = 5) }
        },
    )
}

/** Something is under way on the other side; nothing to do here but wait. */
@Composable
private fun Waiting(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
        Text(text, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ConnectionCard(app: BridgeApplication, peer: PeerStatus) {
    val bridge = app.bridge
    Panel {
        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                if (peer.online) {
                    Badge(R.drawable.ic_laptop, size = 56.dp)
                } else {
                    Badge(R.drawable.ic_laptop, size = 56.dp, container = MaterialTheme.colorScheme.surfaceContainerHighest, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(peer.name, style = MaterialTheme.typography.titleLarge)
                    if (peer.online) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(painterResource(R.drawable.ic_check_circle), null, Modifier.size(18.dp), tint = LocalLive.current.first)
                            Text("Connected", color = LocalLive.current.first)
                        }
                    } else {
                        Waiting("Offline, reconnecting…")
                    }
                }
                peer.rttMs?.takeIf { peer.online }?.let {
                    Text(qualityLabel(it), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            val host = peer.host
            // For networks that block mDNS: the Mac got a new address and can't announce it.
            if (!peer.online && host != null) {
                var typed by remember(host) { mutableStateOf(host) }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(typed, { typed = it }, Modifier.weight(1f), label = { Text("Mac address") }, singleLine = true)
                    FilledTonalButton(onClick = { bridge.setAddress(peer.fingerprint, typed) }, enabled = typed.isNotBlank()) { Text("Connect") }
                }
            }
        }
    }
}

/** e.g. "Excellent · 12 ms". */
fun qualityLabel(rttMs: Long) = when (linkQuality(rttMs)) {
    LinkQuality.EXCELLENT -> "Excellent"
    LinkQuality.GOOD -> "Good"
    LinkQuality.FAIR -> "Fair"
    LinkQuality.POOR -> "Poor"
} + " · $rttMs ms"

@Composable
private fun ActionTile(label: String, @DrawableRes icon: Int, modifier: Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 112.dp),
        shape = TileShape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
        ),
    ) {
        Column(Modifier.fillMaxWidth().heightIn(min = 112.dp).padding(16.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Icon(painterResource(icon), null, Modifier.size(28.dp))
            Text(label, Modifier.padding(top = 12.dp), style = MaterialTheme.typography.titleMedium)
        }
    }
}

/** Something that needs attention. With a fix button it is a request (a plain card); without one it is a failure (red). */
@Composable
fun Notice(text: String, action: String? = null, onAction: () -> Unit = {}) {
    val scheme = MaterialTheme.colorScheme
    Card(
        shape = TileShape,
        colors = if (action != null) {
            CardDefaults.cardColors(containerColor = scheme.surfaceContainer, contentColor = scheme.onSurface)
        } else {
            CardDefaults.cardColors(containerColor = scheme.errorContainer, contentColor = scheme.onErrorContainer)
        },
    ) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (action != null) Badge(R.drawable.ic_info) else Icon(painterResource(R.drawable.ic_error), null)
            Text(text, Modifier.weight(1f))
            action?.let { Button(onClick = onAction) { Text(it) } }
        }
    }
}
