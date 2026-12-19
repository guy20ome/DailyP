package com.guy20ome.dailyp

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.util.Calendar
import java.util.concurrent.TimeUnit

object DailyWallpaperScheduler {

    private const val WORK_NAME = "daily_wallpaper"

    fun schedule(context: Context) {
        enqueue(context, ExistingWorkPolicy.REPLACE)
    }

    fun scheduleNext(context: Context) {
        enqueue(context, ExistingWorkPolicy.KEEP)
    }

    private fun enqueue(context: Context, policy: ExistingWorkPolicy) {
        val hour = Prefs.refreshHour(context)
        val minute = Prefs.refreshMinute(context)
        val now = Calendar.getInstance()
        val next = (now.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= now.timeInMillis) add(Calendar.DAY_OF_YEAR, 1)
        }

        val request = OneTimeWorkRequestBuilder<WallpaperWorker>()
            .setInitialDelay(next.timeInMillis - now.timeInMillis, TimeUnit.MILLISECONDS)
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build(),
            )
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(WORK_NAME, policy, request)
    }
}
