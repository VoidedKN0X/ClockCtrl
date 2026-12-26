package com.vknxworks.clockctrl.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vknxworks.clockctrl.R
import com.vknxworks.clockctrl.data.ClockStore

/** Says that the file with the alarms was damaged, or that the last change isn't saved. */
@Composable
fun ClockTroubleNotice() {
    val trouble by ClockStore.trouble.collectAsStateWithLifecycle()
    val (title, body) = when (trouble ?: return) {
        ClockStore.Trouble.RESCUED -> R.string.alarms_rescued to R.string.alarms_rescued_body
        ClockStore.Trouble.UNREADABLE -> R.string.alarms_unreadable to R.string.alarms_unreadable_body
        ClockStore.Trouble.NOT_SAVED -> R.string.alarms_not_saved to R.string.alarms_not_saved_body
    }
    CtrlAlertDialog(
        // Only its button closes it: whoever taps past it sleeps through the alarm.
        onDismissRequest = {},
        title = { Text(stringResource(title), style = MaterialTheme.typography.titleLarge) },
        text = { Text(stringResource(body), style = MaterialTheme.typography.bodyMedium) },
        confirmButton = { TextButton(onClick = ClockStore::dismissTrouble) { Text(stringResource(R.string.alarms_trouble_ok)) } },
    )
}
