@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package voice.features.playbackScreen.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import kotlin.time.Duration
import voice.core.strings.R
import voice.core.ui.R as UiR

// ux: e-ink: a large target, as touch is less exact. The amount is always shown,
// instead of in a burst animation.
@Composable
internal fun SkipButton(
  forward: Boolean,
  amount: Duration,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val haptics = LocalHapticFeedback.current
  Box(modifier = modifier, contentAlignment = Alignment.Center) {
    Surface(
      onClick = {
        haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
        onClick()
      },
      modifier = Modifier.fillMaxHeight().aspectRatio(1F, matchHeightConstraintsFirst = true),
      shape = CircleShape,
      color = MaterialTheme.colorScheme.surface,
      contentColor = MaterialTheme.colorScheme.onSurface,
      border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
    ) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
      ) {
        Icon(
          modifier =
            Modifier.fillMaxHeight(0.4F)
              .aspectRatio(1F, matchHeightConstraintsFirst = true)
              // ux: the same circular arrows media3 uses in the notification, forward is the
              // mirrored replay symbol
              .graphicsLayer { scaleX = if (forward) -1F else 1F },
          painter = painterResource(UiR.drawable.ic_replay),
          contentDescription =
            stringResource(
              id =
                if (forward) R.string.playback_action_fast_forward
                else R.string.playback_action_rewind,
            ),
        )
        Text(
          modifier = Modifier.clearAndSetSemantics {},
          text = if (forward) "+${amount.inWholeSeconds}" else "−${amount.inWholeSeconds}",
          style = MaterialTheme.typography.labelLargeEmphasized,
        )
      }
    }
  }
}
