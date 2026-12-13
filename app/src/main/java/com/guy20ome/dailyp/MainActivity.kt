package com.guy20ome.dailyp

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        DailyWallpaperScheduler.schedule(applicationContext)

        findViewById<Button>(R.id.refreshButton).setOnClickListener {
            WorkManager.getInstance(this)
                .enqueue(OneTimeWorkRequestBuilder<WallpaperWorker>().build())
            Toast.makeText(this, R.string.refresh_toast, Toast.LENGTH_SHORT).show()
        }
    }
}
