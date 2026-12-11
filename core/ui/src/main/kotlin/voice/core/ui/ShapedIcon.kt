@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package voice.core.ui

import androidx.compose.ui.graphics.luminance
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.RoundedPolygon

@Composable
fun ShapedIcon(
  @DrawableRes icon: Int,
  shape: RoundedPolygon,
  containerColor: Color,
  contentColor: Color,
  modifier: Modifier = Modifier,
  size: Dp = 48.dp,
  shapeRotation: Float = 0F,
) {
  Box(
    modifier = modifier.size(size),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      Modifier.size(size)
        .graphicsLayer { rotationZ = shapeRotation }
        // ux: e-ink: one plain shape, with an outline so it also shows on a white container
        .background(containerColor, CircleShape)
        .border(2.dp, contentColorOutline(containerColor), CircleShape),
    )
    Icon(
      modifier = Modifier.size(size * 0.5F),
      painter = painterResource(icon),
      contentDescription = null,
      tint = contentColor,
    )
  }
}

private fun contentColorOutline(containerColor: Color): Color =
  if (containerColor.luminance() > 0.5F) Color.Black else containerColor
