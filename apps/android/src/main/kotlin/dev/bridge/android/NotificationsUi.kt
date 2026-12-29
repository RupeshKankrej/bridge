package dev.bridge.android

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Settings → Notifications → Choose apps: the per-app allow/block list (spec §5.4). */
@Composable
fun NotificationAppsScreen(port: AndroidNotifications, onBack: () -> Unit) {
    val context = LocalContext.current
    val blocked by port.blocked.collectAsState()
    var apps by remember { mutableStateOf<List<App>?>(null) }
    LaunchedEffect(Unit) { apps = withContext(Dispatchers.IO) { listedApps(context, port) } }
    val list = apps

    ScreenTitle("Choose apps", onBack, action = {
        TextButton(onClick = { port.setBlocked(emptySet()) }) { Text("Turn all on") }
        TextButton(onClick = { port.setBlocked(blocked + list.orEmpty().map { it.pkg } + AndroidNotifications.SYSTEM) }, enabled = list != null) {
            Text("Turn all off")
        }
    })
    Section {
        SettingRow(
            "System notifications",
            "From Android itself and anything else without an app icon",
            checked = AndroidNotifications.SYSTEM !in blocked,
            onCheckedChange = { allow -> port.setBlocked(AndroidNotifications.SYSTEM, !allow) },
        )
    }
    Section("Apps") {
        if (list == null) SettingRow("Loading apps…")
        list?.forEach { app -> SettingRow(app.label, checked = app.pkg !in blocked, onCheckedChange = { allow -> port.setBlocked(app.pkg, !allow) }) }
    }
}

private class App(val pkg: String, val label: String)

private fun listedApps(context: Context, port: AndroidNotifications): List<App> {
    val pm = context.packageManager
    return port.launchablePackages()
        .filter { it != context.packageName }
        .map { App(it, pm.getApplicationLabel(pm.getApplicationInfo(it, 0)).toString()) }
        .sortedBy { it.label.lowercase() }
}

/** Android 11+ opens Bridge's own switch; Android 10 only has the list of all listeners. */
fun openAccessSettings(context: Context) {
    val intent = if (android.os.Build.VERSION.SDK_INT >= 30) {
        Intent(Settings.ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS)
            .putExtra(Settings.EXTRA_NOTIFICATION_LISTENER_COMPONENT_NAME, ComponentName(context, MirrorService::class.java).flattenToString())
    } else {
        Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
    }
    context.startActivity(intent)
}
