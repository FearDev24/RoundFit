package com.roundfit.reminders

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.util.Calendar

object ReminderScheduler {
    const val ACTION_WORKOUT = "com.roundfit.reminders.WORKOUT"
    const val ACTION_WEIGHT = "com.roundfit.reminders.WEIGHT"
    private const val WORKOUT_REQUEST = 4101
    private const val WEIGHT_REQUEST = 4102

    fun schedule(context: Context, workoutEnabled: Boolean, weightEnabled: Boolean, preferredHour: Int) {
        cancel(context)
        val alarms = context.getSystemService(AlarmManager::class.java) ?: return
        if (workoutEnabled) alarms.setInexactRepeating(AlarmManager.RTC_WAKEUP, nextAt(preferredHour), AlarmManager.INTERVAL_DAY, pending(context, ACTION_WORKOUT, WORKOUT_REQUEST))
        if (weightEnabled) alarms.setInexactRepeating(AlarmManager.RTC_WAKEUP, nextAt(preferredHour, 7), AlarmManager.INTERVAL_DAY * 7, pending(context, ACTION_WEIGHT, WEIGHT_REQUEST))
    }

    fun cancel(context: Context) {
        val alarms = context.getSystemService(AlarmManager::class.java) ?: return
        alarms.cancel(pending(context, ACTION_WORKOUT, WORKOUT_REQUEST))
        alarms.cancel(pending(context, ACTION_WEIGHT, WEIGHT_REQUEST))
    }

    private fun pending(context: Context, action: String, requestCode: Int): PendingIntent =
        PendingIntent.getBroadcast(context, requestCode, Intent(context, ReminderReceiver::class.java).setAction(action), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

    private fun nextAt(hour: Int, daysAhead: Int = 0): Long {
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.DAY_OF_YEAR, daysAhead)
            if (timeInMillis <= now.timeInMillis) add(Calendar.DAY_OF_YEAR, 1)
        }
        return target.timeInMillis
    }
}
