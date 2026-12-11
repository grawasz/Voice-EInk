package voice.features.playbackScreen.view

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// ux: e-ink: a long text takes two lines instead of a marquee, as scrolling text leaves ghosts
@Composable
internal fun MarqueeText(
  text: String,
  style: TextStyle,
  modifier: Modifier = Modifier,
  color: Color = Color.Unspecified,
  bleed: Dp = 0.dp,
) {
  Text(
    text = text,
    style = style,
    color = color,
    maxLines = 2,
    overflow = TextOverflow.Ellipsis,
    modifier = modifier,
  )
}
