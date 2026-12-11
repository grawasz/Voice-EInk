package voice.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

// ux: e-ink: a flat surface, as moving gradients and stars leave ghosts
@Composable
fun AuroraBackground(
  clock: () -> Float,
  showStars: Boolean,
  modifier: Modifier = Modifier,
  starInsets: WindowInsets = WindowInsets.statusBars,
) {
  Spacer(modifier.background(MaterialTheme.colorScheme.surface))
}
