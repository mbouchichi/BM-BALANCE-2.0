package com.bm.balance

import android.app.Application
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.bm.balance.work.ReminderWorker
import java.util.concurrent.TimeUnit

class BmBalanceApp : Application() {
    override fun onCreate() {
        super.onCreate()
        val request = PeriodicWorkRequestBuilder<ReminderWorker>(2, TimeUnit.DAYS).build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "bm_balance_j2_reminder",
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }
}
