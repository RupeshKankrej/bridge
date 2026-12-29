package dev.bridge.android

import android.app.Activity
import android.os.Build
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

// Bridge's own colours, shared with the Mac app's Palette (ADR 0013, DESIGN.md). Every role a component here uses is set:
// Material fills the ones left out with its default purple.
private val LightColors = lightColorScheme(
    primary = Color(0xFF0B57D0),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6E3FF),
    onPrimaryContainer = Color(0xFF0A2F70),
    secondary = Color(0xFF455A82),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD6E3FF),
    onSecondaryContainer = Color(0xFF0A2F70),
    tertiary = Color(0xFF146C2E),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFC9F0D0),
    onTertiaryContainer = Color(0xFF07381A),
    background = Color(0xFFF4F6FA),
    onBackground = Color(0xFF1A1C20),
    surface = Color(0xFFF4F6FA),
    onSurface = Color(0xFF1A1C20),
    surfaceVariant = Color(0xFFE3E7EF),
    onSurfaceVariant = Color(0xFF4A4E58),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color.White,
    surfaceContainerHighest = Color(0xFFE3E7EF),
    outline = Color(0xFF747985),
    outlineVariant = Color(0xFFD5D9E2),
    error = Color(0xFFB3261E),
    onError = Color.White,
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF5C1511),
)
private val DarkColors = darkColorScheme(
    primary = Color(0xFFA8C7FA),
    onPrimary = Color(0xFF062E6F),
    primaryContainer = Color(0xFF1B3F78),
    onPrimaryContainer = Color(0xFFD6E3FF),
    secondary = Color(0xFFBAC7E4),
    onSecondary = Color(0xFF233150),
    secondaryContainer = Color(0xFF1B3F78),
    onSecondaryContainer = Color(0xFFD6E3FF),
    tertiary = Color(0xFF7FDA93),
    onTertiary = Color(0xFF07381A),
    tertiaryContainer = Color(0xFF14522A),
    onTertiaryContainer = Color(0xFFC9F0D0),
    background = Color(0xFF101216),
    onBackground = Color(0xFFE4E6EB),
    surface = Color(0xFF101216),
    onSurface = Color(0xFFE4E6EB),
    surfaceVariant = Color(0xFF2B2F37),
    onSurfaceVariant = Color(0xFFBDC1CB),
    surfaceContainerLowest = Color(0xFF0B0D10),
    surfaceContainerLow = Color(0xFF1B1E24),
    surfaceContainer = Color(0xFF1B1E24),
    surfaceContainerHigh = Color(0xFF23272E),
    surfaceContainerHighest = Color(0xFF2B2F37),
    outline = Color(0xFF8B909B),
    outlineVariant = Color(0xFF3A3F49),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF5C1A16),
    onErrorContainer = Color(0xFFF9DEDC),
)

/** Green for a live connection, a finished transfer and Accept. Fixed, because wallpaper colours have no green role. */
val LocalLive = staticCompositionLocalOf { LightColors.tertiary to LightColors.onTertiary }

/** The corner radius of every card; tiles and controls inside a screen use [TileShape]. */
val CardShape = RoundedCornerShape(24.dp)
val TileShape = RoundedCornerShape(20.dp)

/** Bridge's colours, or the wallpaper's if turned on (Android 12+), in the theme picked in Settings (default: the system's). */
@Composable
fun BridgeTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val features = (context.applicationContext as BridgeApplication).features
    val appearance by features.appearance.collectAsState()
    val wallpaper by features.wallpaper.on.collectAsState()
    val dark = when (appearance) {
        Features.Appearance.SYSTEM -> isSystemInDarkTheme()
        Features.Appearance.LIGHT -> false
        Features.Appearance.DARK -> true
    }
    val colors = when {
        wallpaper && Build.VERSION.SDK_INT >= 31 -> if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        dark -> DarkColors
        else -> LightColors
    }
    val view = LocalView.current
    // The system picks status-bar icon colours from its own theme, which may not be the one chosen here.
    SideEffect {
        val bars = WindowCompat.getInsetsController((view.context as Activity).window, view)
        bars.isAppearanceLightStatusBars = !dark
        bars.isAppearanceLightNavigationBars = !dark
    }
    val fixed = if (dark) DarkColors else LightColors
    CompositionLocalProvider(LocalLive provides (fixed.tertiary to fixed.onTertiary)) {
        MaterialTheme(colorScheme = colors, content = content)
    }
}

/** Side by side when there is room for two readable columns (landscape), stacked otherwise (portrait, split screen). */
@Composable
fun TwoPane(start: @Composable ColumnScope.() -> Unit, end: @Composable ColumnScope.() -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        if (maxWidth >= 840.dp) {
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(20.dp), content = start)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(20.dp), content = end)
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                start()
                end()
            }
        }
    }
}

/** The plain card everything sits on. */
@Composable
fun Panel(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier.fillMaxWidth(),
        shape = CardShape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        content = content,
    )
}

/** A heading over a card or list, with an optional action at its end. */
@Composable
fun Heading(title: String, modifier: Modifier = Modifier, action: (@Composable () -> Unit)? = null) {
    Row(modifier.fillMaxWidth().heightIn(min = 48.dp).padding(start = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, Modifier.weight(1f).semantics { heading() }, style = MaterialTheme.typography.titleMedium)
        action?.invoke()
    }
}

/** A card with its heading inside, so cards side by side start level. */
@Composable
fun TitledPanel(title: String, action: (@Composable () -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    Panel {
        Heading(title, Modifier.padding(start = 16.dp, top = 8.dp, end = 8.dp), action)
        content()
    }
}

/** A headed card of rows, like the system Settings app's sections. */
@Composable
fun Section(title: String? = null, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        title?.let { Heading(it) }
        Panel { Column(Modifier.padding(vertical = 4.dp), content = content) }
    }
}

/** An icon on a tinted disc: the leading mark of devices and transfers. */
@Composable
fun Badge(
    @DrawableRes icon: Int,
    description: String? = null,
    size: Dp = 40.dp,
    container: Color = MaterialTheme.colorScheme.primaryContainer,
    tint: Color = MaterialTheme.colorScheme.onPrimaryContainer,
) {
    Box(Modifier.size(size).background(container, CircleShape), contentAlignment = Alignment.Center) {
        Icon(painterResource(icon), description, Modifier.size(size / 2), tint = tint)
    }
}

/** One settings row: icon, title, optional summary, and a trailing switch or chevron. */
@Composable
fun SettingRow(
    title: String,
    summary: String? = null,
    @DrawableRes icon: Int? = null,
    checked: Boolean? = null,
    onCheckedChange: ((Boolean) -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val click = onClick ?: onCheckedChange?.let { { it(!(checked ?: false)) } }
    ListItem(
        headlineContent = { Text(title) },
        supportingContent = summary?.let { { Text(it) } },
        leadingContent = icon?.let { { Icon(painterResource(it), null, tint = MaterialTheme.colorScheme.onSurfaceVariant) } },
        trailingContent = when {
            trailing != null -> trailing

            checked != null -> {
                { Switch(checked = checked, onCheckedChange = onCheckedChange) }
            }

            onClick != null -> {
                { Icon(painterResource(R.drawable.ic_chevron_right), null) }
            }

            else -> null
        },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        modifier = if (click != null) Modifier.clickable(onClick = click) else Modifier,
    )
}

/** Screen title row with an optional back arrow. */
@Composable
fun ScreenTitle(title: String, onBack: (() -> Unit)? = null, action: (@Composable () -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        if (onBack != null) {
            IconButton(onClick = onBack) { Icon(painterResource(R.drawable.ic_back), "Back") }
            Spacer(Modifier.size(8.dp))
        }
        Text(title, Modifier.weight(1f).semantics { heading() }, style = MaterialTheme.typography.headlineMedium)
        action?.invoke()
    }
}
