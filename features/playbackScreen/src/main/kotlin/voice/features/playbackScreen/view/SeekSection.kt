@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package voice.features.playbackScreen.view

import android.text.BidiFormatter
import android.text.TextDirectionHeuristics
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import java.text.DecimalFormat
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.delay
import voice.core.strings.R as StringsR
import voice.core.ui.R as UiR
import voice.core.ui.formatTime
import voice.features.playbackScreen.BookPlayViewState

// ux: half of the thumb, so the bar lines up with the controls around it
private val HorizontalInset = 4.dp
private val AccessibilitySeekStep = 30.seconds

@Composable
internal fun SeekSection(
  playedTime: Duration,
  duration: Duration,
  playing: Boolean,
  onSeek: (Duration) -> Unit,
  jumpBack: BookPlayViewState.JumpBackViewState?,
  onJumpBack: (id: Long) -> Unit,
  onJumpBackExpire: (id: Long) -> Unit,
  modifier: Modifier = Modifier,
  unavailable: Boolean = false,
  bookPercent: String? = null,
  speed: Float = 1F,
  showLength: Boolean = false,
  onShowLengthChange: (Boolean) -> Unit = {},
) {
  var dragFraction by remember { mutableStateOf<Float?>(null) }
  var pendingFraction by remember { mutableStateOf<Float?>(null) }
  val progress = (playedTime / duration).toFloat().coerceIn(0F, 1F)
  LaunchedEffect(pendingFraction) {
    if (pendingFraction != null) {
      delay(1500.milliseconds)
      pendingFraction = null
    }
  }
  LaunchedEffect(progress) {
    val pending = pendingFraction
    if (pending != null && abs(pending - progress) < 0.01F) {
      pendingFraction = null
    }
  }
  val shownFraction = dragFraction ?: pendingFraction ?: progress
  val shownTime = duration * shownFraction.toDouble()
  val dragging = dragFraction != null
  val speedFormat = remember { DecimalFormat("0.0#") }
  val shownTimeText = formatTime(shownTime.inWholeMilliseconds, duration.inWholeMilliseconds)
  val durationText = formatTime(duration.inWholeMilliseconds, duration.inWholeMilliseconds)
  var seekedTime by remember(duration, playing) { mutableStateOf<Duration?>(null) }
  // a11y: TalkBack reads out each change of the bar, so while it plays it changes once a minute.
  // After a seek it says the exact time, else a swipe in the same minute gets no answer.
  val spokenTime =
    when {
      !playing || dragging -> shownTime
      seekedTime?.inWholeMinutes == shownTime.inWholeMinutes -> seekedTime
      else -> null
    }
  val spokenMinutes = shownTime.inWholeMinutes

  Column(modifier = modifier) {
    SeekBar(
      fraction = shownFraction,
      dragging = dragging,
      bubbleText = shownTimeText,
      accessibilityFraction =
        if (spokenTime != null) {
          (spokenTime / duration).toFloat()
        } else {
          // a11y: above 0, as TalkBack only offers a swipe down above the start
          (spokenMinutes.minutes / duration).toFloat().coerceAtLeast(Float.MIN_VALUE)
        },
      stateDescription =
        if (spokenTime != null) {
          stringResource(
            StringsR.string.playback_seek_bar_position,
            formatTime(spokenTime.inWholeMilliseconds, duration.inWholeMilliseconds),
            durationText,
          )
        } else {
          pluralStringResource(
            StringsR.plurals.playback_seek_bar_position_minutes,
            spokenMinutes.toInt(),
            spokenMinutes.toInt(),
            durationText,
          )
        },
      accessibilitySteps = ((duration / AccessibilitySeekStep).roundToInt() - 1).coerceAtLeast(0),
      onDrag = { dragFraction = it },
      onSeek = { fraction ->
        dragFraction = null
        pendingFraction = fraction
        val target = duration * fraction.toDouble()
        seekedTime = target
        onSeek(target)
      },
      modifier = Modifier.fillMaxWidth(),
    )
    val elapsedColor by
      animateColorAsState(
        targetValue =
          if (dragging) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "elapsedColor",
      )
    // ux: a jump that expired while the player was closed shows no pill, so it doesn't hide this
    // one
    val jumpBackVisibleFor = rememberJumpBackVisibleFor()
    val jumpBackShown = jumpBack != null && jumpBack.elapsed < jumpBackVisibleFor
    Layout(
      contents =
        listOf(
          {
            Text(
              modifier = Modifier.testTag("elapsed"),
              text = shownTimeText,
              style =
                MaterialTheme.typography.titleMediumEmphasized.copy(fontFeatureSettings = "tnum"),
              color = elapsedColor,
            )
          },
          {
            if (unavailable && !jumpBackShown) {
              OfflinePill(Modifier.padding(horizontal = 4.dp))
            } else {
              JumpBackPill(
                jumpBack = jumpBack,
                onClick = onJumpBack,
                onExpire = onJumpBackExpire,
                modifier = Modifier.padding(horizontal = 4.dp),
              )
            }
          },
          {
            Text(
              modifier =
                Modifier.clip(MaterialTheme.shapes.small)
                  .clickable { onShowLengthChange(!showLength) }
                  .padding(horizontal = 4.dp, vertical = 2.dp),
              text =
                if (!showLength) {
                  val remaining =
                    "−" +
                      formatTime(
                        ((duration - shownTime) / speed.toDouble()).inWholeMilliseconds,
                        duration.inWholeMilliseconds,
                      )
                  if (speed in 0.99F..1.01F) {
                    remaining
                  } else {
                    val bidi = BidiFormatter.getInstance()
                    stringResource(
                      StringsR.string.playback_seek_bar_remaining_at_speed,
                      bidi.unicodeWrap(remaining, TextDirectionHeuristics.LTR),
                      bidi.unicodeWrap(
                        speedFormat.format(speed) + "×",
                        TextDirectionHeuristics.LTR,
                      ),
                    )
                  }
                } else {
                  durationText
                },
              style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Right,
            )
          },
          {
            if (bookPercent != null) {
              val percentAlpha by
                animateFloatAsState(
                  targetValue = if (jumpBackShown || unavailable) 0F else 1F,
                  label = "bookPercentAlpha",
                )
              Text(
                text = bookPercent,
                style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.graphicsLayer { alpha = percentAlpha },
              )
            }
          },
        ),
      modifier = Modifier.fillMaxWidth(),
    ) { (elapsedSlot, pillSlot, remainingSlot, percentSlot), constraints ->
      val width = constraints.maxWidth
      val loose = constraints.copy(minWidth = 0, minHeight = 0)
      val elapsed = elapsedSlot.single().measure(loose)
      val gap = 8.dp.roundToPx()
      val remaining =
        remainingSlot
          .single()
          .measure(loose.copy(maxWidth = (width - elapsed.width - gap).coerceAtLeast(0)))
      val pill =
        pillSlot
          .firstOrNull()
          ?.measure(
            Constraints(maxWidth = (width - elapsed.width - remaining.width).coerceAtLeast(0)),
          )
      val percent = percentSlot.firstOrNull()?.measure(loose)
      val height = maxOf(elapsed.height, remaining.height)
      layout(width, height) {
        fun Placeable.placeAt(x: Int) = place(x, (height - this.height) / 2)
        elapsed.placeAt(0)
        remaining.placeAt(width - remaining.width)
        // ux: the pill is a bit taller than the labels, it may overlap the space around the row
        pill?.placeAt(elapsed.width)
        if (percent != null) {
          val x = (width - percent.width) / 2
          if (x >= elapsed.width + gap && x + percent.width + gap <= width - remaining.width)
            percent.placeAt(x)
        }
      }
    }
  }
}

// ux: e-ink: a flat, thick bar that only changes when the position does
@Composable
private fun SeekBar(
  fraction: Float,
  dragging: Boolean,
  bubbleText: String,
  accessibilityFraction: Float,
  stateDescription: String,
  accessibilitySteps: Int,
  onDrag: (Float) -> Unit,
  onSeek: (Float) -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = MaterialTheme.colorScheme
  val haptics = LocalHapticFeedback.current
  val currentFraction by rememberUpdatedState(fraction)
  val currentOnDrag by rememberUpdatedState(onDrag)
  val currentOnSeek by rememberUpdatedState(onSeek)
  var lastDragFraction by remember { mutableFloatStateOf(0F) }
  val name = stringResource(StringsR.string.playback_seek_bar)

  Layout(
    modifier = modifier,
    content = {
      Spacer(
        modifier =
          Modifier.fillMaxWidth()
            .height(56.dp)
            .semantics {
              contentDescription = name
              this.stateDescription = stateDescription
              progressBarRangeInfo =
                ProgressBarRangeInfo(
                  current = accessibilityFraction,
                  range = 0F..1F,
                  steps = accessibilitySteps,
                )
              // a11y: a step moves from the real position, not from the whole minute
              setProgress { target ->
                currentOnSeek((currentFraction + target - accessibilityFraction).coerceIn(0F, 1F))
                true
              }
            }
            .pointerInput(Unit) {
              detectTapGestures { offset ->
                val inset = HorizontalInset.toPx()
                currentOnSeek(((offset.x - inset) / (size.width - 2 * inset)).coerceIn(0F, 1F))
              }
            }
            .pointerInput(Unit) {
              val inset = HorizontalInset.toPx()
              fun fractionAt(x: Float) = ((x - inset) / (size.width - 2 * inset)).coerceIn(0F, 1F)
              detectHorizontalDragGestures(
                onDragStart = { offset ->
                  lastDragFraction = fractionAt(offset.x)
                  currentOnDrag(lastDragFraction)
                  haptics.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
                },
                onDragEnd = {
                  currentOnSeek(lastDragFraction)
                  haptics.performHapticFeedback(HapticFeedbackType.GestureEnd)
                },
                onDragCancel = { currentOnSeek(lastDragFraction) },
                onHorizontalDrag = { change, _ ->
                  change.consume()
                  lastDragFraction = fractionAt(change.position.x)
                  currentOnDrag(lastDragFraction)
                },
              )
            }
            .drawBehind {
              drawTrack(
                fraction = currentFraction,
                color = colors.primary,
                background = colors.surface,
              )
            },
      )
      Box(
        modifier =
          Modifier.graphicsLayer { alpha = if (dragging) 1F else 0F }
            .background(colors.primary, CircleShape)
            .padding(horizontal = 16.dp, vertical = 8.dp),
      ) {
        Text(
          text = bubbleText,
          style = MaterialTheme.typography.titleMediumEmphasized.copy(fontFeatureSettings = "tnum"),
          color = colors.onPrimary,
        )
      }
    },
  ) { measurables, constraints ->
    val bar = measurables[0].measure(constraints)
    val bubble = measurables[1].measure(Constraints())
    layout(bar.width, bar.height) {
      bar.place(0, 0)
      val inset = HorizontalInset.toPx()
      val thumbX = inset + (bar.width - 2 * inset) * currentFraction
      val x =
        (thumbX - bubble.width / 2F)
          .roundToInt()
          .coerceIn(0, (bar.width - bubble.width).coerceAtLeast(0))
      bubble.place(x, -bubble.height + 2.dp.roundToPx())
    }
  }
}

private fun DrawScope.drawTrack(
  fraction: Float,
  color: Color,
  background: Color,
) {
  val inset = HorizontalInset.toPx()
  val trackHeight = 14.dp.toPx()
  val border = 1.dp.toPx()
  val width = size.width - 2 * inset
  val top = (size.height - trackHeight) / 2
  val radius = CornerRadius(trackHeight / 2)
  val thumbX = inset + width * fraction
  drawRoundRect(
    color = background,
    topLeft = Offset(inset, top),
    size = Size(width, trackHeight),
    cornerRadius = radius,
  )
  drawRoundRect(
    color = color,
    topLeft = Offset(inset, top),
    size = Size(width, trackHeight),
    cornerRadius = radius,
    style = Stroke(width = border),
  )
  drawRoundRect(
    color = color,
    topLeft = Offset(inset, top),
    size = Size((thumbX - inset).coerceAtLeast(trackHeight), trackHeight),
    cornerRadius = radius,
  )
  val thumbWidth = 8.dp.toPx()
  val thumbHeight = 40.dp.toPx()
  drawRoundRect(
    color = color,
    topLeft = Offset(thumbX - thumbWidth / 2, (size.height - thumbHeight) / 2),
    size = Size(thumbWidth, thumbHeight),
    cornerRadius = CornerRadius(thumbWidth / 2),
  )
}

@Composable
private fun OfflinePill(modifier: Modifier = Modifier) {
  Row(
    modifier =
      modifier
        .clip(CircleShape)
        .background(MaterialTheme.colorScheme.surfaceContainerHighest)
        .padding(horizontal = 12.dp, vertical = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      painter = painterResource(UiR.drawable.ic_cloud_off),
      contentDescription = null,
      tint = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.size(16.dp),
    )
    Spacer(Modifier.width(6.dp))
    Text(
      text = stringResource(StringsR.string.library_book_offline),
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      maxLines = 1,
    )
  }
}
