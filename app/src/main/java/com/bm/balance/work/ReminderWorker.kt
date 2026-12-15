package com.bm.balance.work

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.bm.balance.MainActivity
import com.bm.balance.R
import com.bm.balance.data.AppDatabase

class ReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val db = AppDatabase.getInstance(applicationContext)
        val openAdvs = db.advanceDao().getAll().filter { it.status == "open" }
        val openIds = openAdvs.map { it.id }.toSet()
        val missingTickets = db.expenseDao().getAll().count {
            it.deletedAt == null && !it.hasTicket && it.advanceId in openIds
        }
        if (openAdvs.isNotEmpty() && missingTickets > 0) {
            showNotification(
                "Justificatifs manquants",
                "$missingTickets dépense(s) sans ticket sur ${openAdvs.size} avance(s) en cours."
            )
        }
        return Result.success()
    }

    private fun showNotification(title: String, body: String) {
        val nm = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "bm_balance_reminders"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            nm.createNotificationChannel(
                NotificationChannel(channelId, "Rappels BM-BALANCE", NotificationManager.IMPORTANCE_DEFAULT)
            )
        }
        val tapIntent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi = PendingIntent.getActivity(
            applicationContext,
            0,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notif = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(R.mipmap.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build()
        nm.notify(1001, notif)
    }
}
