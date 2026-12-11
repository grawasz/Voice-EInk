package voice.core.ui

import android.content.Context
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

val VoiceBlue = Color(0xFF003b7f)

private val Paper = Color.White
private val Ink = Color.Black
private val LightGray = Color(0xFFDDDDDD)

/**
 * ux: e-ink: black on white only. Light gray is left for the empty part of a progress bar and for a
 * selected item, as a bar in the primary color must stay visible on both.
 */
val EInkColorScheme: ColorScheme =
  lightColorScheme(
    primary = Ink,
    onPrimary = Paper,
    primaryContainer = Paper,
    onPrimaryContainer = Ink,
    inversePrimary = Paper,
    secondary = Ink,
    onSecondary = Paper,
    secondaryContainer = LightGray,
    onSecondaryContainer = Ink,
    tertiary = Ink,
    onTertiary = Paper,
    tertiaryContainer = Paper,
    onTertiaryContainer = Ink,
    background = Paper,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    surfaceVariant = LightGray,
    onSurfaceVariant = Ink,
    surfaceTint = Paper,
    inverseSurface = Ink,
    inverseOnSurface = Paper,
    error = Ink,
    onError = Paper,
    errorContainer = Paper,
    onErrorContainer = Ink,
    outline = Ink,
    outlineVariant = Ink,
    scrim = Ink,
    surfaceBright = Paper,
    surfaceDim = LightGray,
    surfaceContainerLowest = Paper,
    surfaceContainerLow = Paper,
    surfaceContainer = Paper,
    surfaceContainerHigh = Paper,
    surfaceContainerHighest = LightGray,
    primaryFixed = Paper,
    primaryFixedDim = Paper,
    onPrimaryFixed = Ink,
    onPrimaryFixedVariant = Ink,
    secondaryFixed = Paper,
    secondaryFixedDim = Paper,
    onSecondaryFixed = Ink,
    onSecondaryFixedVariant = Ink,
    tertiaryFixed = Paper,
    tertiaryFixedDim = Paper,
    onTertiaryFixed = Ink,
    onTertiaryFixedVariant = Ink,
  )

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
fun VoiceTheme(
  themeMode: ThemeMode = ThemeMode.FollowSystem,
  themeColorScheme: ThemeColorScheme = ThemeColorScheme.VoiceBlue,
  pureBlack: Boolean = false,
  content: @Composable () -> Unit,
) {
  MaterialExpressiveTheme(
    colorScheme = EInkColorScheme,
    typography = VoiceTypography,
  ) {
    // ux: e-ink: a ripple is an animation and leaves a ghost
    CompositionLocalProvider(LocalRippleConfiguration provides null, content = content)
  }
}

@Composable
fun NightTheme(
  themeColorScheme: ThemeColorScheme,
  night: Boolean,
  content: @Composable () -> Unit,
) {
  content()
}

@Composable
fun rememberThemeColorScheme(
  themeColorScheme: ThemeColorScheme,
  dark: Boolean,
  pureBlack: Boolean = false,
): ColorScheme = EInkColorScheme

fun themeColorScheme(
  context: Context,
  themeColorScheme: ThemeColorScheme,
  dark: Boolean,
  pureBlack: Boolean = false,
): ColorScheme = EInkColorScheme

internal fun prepareSeedColorSchemes(context: Context) {}
