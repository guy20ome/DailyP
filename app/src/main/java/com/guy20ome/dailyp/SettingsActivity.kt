package com.guy20ome.dailyp

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.TimePicker
import android.widget.Toast

class SettingsActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val picker = findViewById<TimePicker>(R.id.timePicker)
        picker.setIs24HourView(true)
        picker.hour = Prefs.refreshHour(this)
        picker.minute = Prefs.refreshMinute(this)

        findViewById<Button>(R.id.saveButton).setOnClickListener {
            Prefs.saveRefreshTime(this, picker.hour, picker.minute)
            DailyWallpaperScheduler.schedule(applicationContext)
            Toast.makeText(this, R.string.saved, Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}
