package com.nura.calendar.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.nura.calendar.widget.NuraCalendarWidget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class PersistentNotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action != ACTION_PERSISTENT_DISMISSED && action != ACTION_MIDNIGHT_ROLLOVER) {
            return
        }

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Re-posts immediately if setting is ON; leaves dismissed if setting was turned OFF
                PersistentDateNotificationManager.syncWithSettings(context)
                if (action == ACTION_MIDNIGHT_ROLLOVER) {
                    NuraCalendarWidget.refreshAll(context)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_PERSISTENT_DISMISSED = "com.nura.calendar.action.PERSISTENT_DISMISSED"
        const val ACTION_MIDNIGHT_ROLLOVER = "com.nura.calendar.action.MIDNIGHT_ROLLOVER"
    }
}
