package voice.features.settings.views

import voice.core.ui.NoDialogDim
import voice.core.ui.overlayOutline
import androidx.compose.ui.Modifier
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import voice.core.strings.R as StringsR

@Composable
fun TimePickerDialog(
  initialHour: Int,
  initialMinute: Int,
  onConfirm: (TimePickerState) -> Unit,
  onDismiss: () -> Unit,
) {
  val timePickerState =
    rememberTimePickerState(
      initialHour = initialHour,
      initialMinute = initialMinute,
    )

  AlertDialog(
    modifier = Modifier.overlayOutline(AlertDialogDefaults.shape),
    onDismissRequest = onDismiss,
    dismissButton = {
      TextButton(onClick = { onDismiss() }) {
        Text(stringResource(id = StringsR.string.common_dialog_cancel))
      }
    },
    confirmButton = {
      TextButton(
        onClick = {
          onConfirm(timePickerState)
        },
      ) {
        Text(stringResource(id = StringsR.string.common_dialog_confirm))
      }
    },
    text = {
      NoDialogDim()
      TimePicker(
        state = timePickerState,
      )
    },
  )
}
