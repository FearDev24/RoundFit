package com.roundfit.reminders

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.roundfit.R

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        val channelId = "roundfit-reminders"
        manager.createNotificationChannel(NotificationChannel(channelId, "Lembretes do Round Fit", NotificationManager.IMPORTANCE_DEFAULT))
        val isWeight = intent.action == ReminderScheduler.ACTION_WEIGHT
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(if (isWeight) "Round Fit · registro" else "Round Fit · treino planejado")
            .setContentText(if (isWeight) "Se quiser, registre seu peso e observe sua tendência." else "Seu treino previsto está esperando por você. Respeite seu ritmo.")
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        manager.notify(if (isWeight) 4102 else 4101, notification)
    }
}
