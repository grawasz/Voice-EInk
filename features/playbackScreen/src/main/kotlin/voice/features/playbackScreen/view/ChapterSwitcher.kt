@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package voice.features.playbackScreen.view

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import voice.core.strings.R
import voice.core.ui.R as UiR
import voice.core.ui.bookText

@Composable
internal fun ChapterSwitcher(
  chapterName: String?,
  chapterNumber: Int,
  chapterCount: Int,
  onSkipToPrevious: () -> Unit,
  onSkipToNext: () -> Unit,
  onChapterClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    IconButton(
      onClick = onSkipToPrevious,
      modifier =
        Modifier.size(ChapterButtonSize).testTag("previous_chapter"),
    ) {
      Icon(
        modifier = Modifier.size(40.dp),
        painter = painterResource(UiR.drawable.ic_skip_previous),
        contentDescription = stringResource(R.string.playback_chapter_previous),
      )
    }
    Surface(
      onClick = onChapterClick,
      modifier = Modifier.weight(1F).heightIn(min = ChapterButtonSize),
      shape = CircleShape,
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
      Row(
        modifier = Modifier.padding(start = 24.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        AnimatedContent(
          modifier = Modifier.weight(1F),
          targetState = ChapterLabel(chapterNumber, chapterName),
          transitionSpec = {
            val forward = targetState.number >= initialState.number
            val enter =
              slideInHorizontally { width -> if (forward) width / 2 else -width / 2 } + fadeIn()
            val exit =
              slideOutHorizontally { width -> if (forward) -width / 2 else width / 2 } + fadeOut()
            (enter togetherWith exit).using(SizeTransform(clip = false))
          },
          contentAlignment = Alignment.CenterStart,
          label = "chapterLabel",
        ) { label ->
          Column {
            Text(
              modifier = Modifier.testTag("chapter_counter"),
              text = stringResource(R.string.playback_chapter_counter, label.number, chapterCount),
              style = MaterialTheme.typography.labelMedium,
            )
            if (label.name != null) {
              MarqueeText(
                text = label.name,
                style = MaterialTheme.typography.titleMediumEmphasized.bookText(),
              )
            }
          }
        }
        Spacer(Modifier.width(8.dp))
        Icon(
          painter = painterResource(UiR.drawable.ic_expand_more),
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
    IconButton(
      onClick = onSkipToNext,
      modifier = Modifier.size(ChapterButtonSize),
    ) {
      Icon(
        modifier = Modifier.size(40.dp),
        painter = painterResource(UiR.drawable.ic_skip_next),
        contentDescription = stringResource(R.string.playback_chapter_next),
      )
    }
  }
}

// ux: e-ink: touch is less exact, so the targets are large
private val ChapterButtonSize = 64.dp

private data class ChapterLabel(
  val number: Int,
  val name: String?,
)
