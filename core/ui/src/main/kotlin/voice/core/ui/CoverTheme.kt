package voice.core.ui

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// ux: e-ink: the cover does not tint the screen
@Composable
fun CoverTheme(
  cover: String?,
  content: @Composable () -> Unit,
) {
  content()
}

fun coverColorScheme(
  seed: Color,
  dark: Boolean,
): ColorScheme = EInkColorScheme
