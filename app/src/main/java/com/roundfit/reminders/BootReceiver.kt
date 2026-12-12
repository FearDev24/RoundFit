package com.roundfit.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.roundfit.data.ProfileStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        val pendingResult = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val settings = ProfileStore(appContext).reminderSettings()
                ReminderScheduler.schedule(
                    context = appContext,
                    workoutEnabled = settings.workoutEnabled,
                    weightEnabled = settings.weightEnabled,
                    preferredHour = settings.preferredHour,
                )
            } catch (_: Exception) {
                // Boot must remain safe if local storage or AlarmManager is unavailable.
            } finally {
                pendingResult.finish()
            }
        }
    }
}
