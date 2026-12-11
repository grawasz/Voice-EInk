package voice.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val PlayingHeights = listOf(0.6F, 1F, 0.75F)

// ux: e-ink: the bars stand still, tall while it plays and short while it is paused
@Composable
fun NowPlayingBars(
  playing: Boolean,
  color: Color,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier.size(20.dp)) {
    val barWidth = size.width / 5
    PlayingHeights.forEachIndexed { index, playingHeight ->
      val height = size.height * if (playing) playingHeight else 0.3F
      drawRoundRect(
        color = color,
        topLeft = Offset(index * 2 * barWidth, (size.height - height) / 2),
        size = Size(barWidth, height),
        cornerRadius = CornerRadius(barWidth / 2),
      )
    }
  }
}
