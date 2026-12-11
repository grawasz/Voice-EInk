package voice.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet as MaterialModalBottomSheet
import androidx.compose.material3.ModalBottomSheetDefaults
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogWindowProvider

/**
 * ux: e-ink: a sheet with an outline and no scrim. A scrim turns the whole screen gray, which shows
 * as noise.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModalBottomSheet(
  onDismissRequest: () -> Unit,
  sheetState: SheetState,
  modifier: Modifier = Modifier,
  sheetGesturesEnabled: Boolean = true,
  properties: ModalBottomSheetProperties = ModalBottomSheetDefaults.properties,
  content: @Composable ColumnScope.() -> Unit,
) {
  // platform: the modifier of the sheet covers the whole window, so the outline is drawn by a
  // surface inside a transparent sheet
  MaterialModalBottomSheet(
    onDismissRequest = onDismissRequest,
    modifier = modifier,
    sheetState = sheetState,
    sheetGesturesEnabled = sheetGesturesEnabled,
    shape = RectangleShape,
    containerColor = Color.Transparent,
    scrimColor = Color.Transparent,
    dragHandle = null,
    contentWindowInsets = { WindowInsets(0) },
    properties = properties,
  ) {
    Surface(
      modifier = Modifier.fillMaxWidth(),
      shape = BottomSheetDefaults.ExpandedShape,
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
    ) {
      Column(Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
        Box(Modifier.align(Alignment.CenterHorizontally)) { BottomSheetDefaults.DragHandle() }
        content()
      }
    }
  }
}

@Composable
fun Modifier.overlayOutline(shape: Shape): Modifier =
  border(2.dp, MaterialTheme.colorScheme.outline, shape)

// platform: a dialog window dims what is behind it. Call this from the content of the dialog.
@Composable
fun NoDialogDim() {
  val window = (LocalView.current.parent as? DialogWindowProvider)?.window
  SideEffect { window?.setDimAmount(0F) }
}
