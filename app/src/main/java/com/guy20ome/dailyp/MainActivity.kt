package com.guy20ome.dailyp

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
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

        findViewById<Button>(R.id.settingsButton).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        val source = Prefs.lastSource(this)
        findViewById<TextView>(R.id.sourceText).text =
            if (source.isNullOrEmpty()) {
                getString(R.string.no_wallpaper_yet)
            } else {
                getString(R.string.current_source, source)
            }
    }
}
