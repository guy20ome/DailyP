package com.guy20ome.dailyp

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.RadioGroup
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

        val sourceGroup = findViewById<RadioGroup>(R.id.sourceGroup)
        val keyContainer = findViewById<View>(R.id.unsplashKeyContainer)
        val keyInput = findViewById<EditText>(R.id.unsplashKeyInput)

        val unsplashSelected = Prefs.imageSource(this) == Prefs.SOURCE_UNSPLASH
        sourceGroup.check(if (unsplashSelected) R.id.radioUnsplash else R.id.radioPicsum)
        keyContainer.visibility = if (unsplashSelected) View.VISIBLE else View.GONE
        keyInput.setText(Prefs.unsplashKey(this) ?: "")

        sourceGroup.setOnCheckedChangeListener { _, checkedId ->
            keyContainer.visibility =
                if (checkedId == R.id.radioUnsplash) View.VISIBLE else View.GONE
        }

        findViewById<Button>(R.id.saveButton).setOnClickListener {
            Prefs.saveRefreshTime(this, picker.hour, picker.minute)
            val source = if (sourceGroup.checkedRadioButtonId == R.id.radioUnsplash) {
                Prefs.SOURCE_UNSPLASH
            } else {
                Prefs.SOURCE_PICSUM
            }
            Prefs.saveImageSource(this, source)
            Prefs.saveUnsplashKey(this, keyInput.text.toString().trim())
            DailyWallpaperScheduler.schedule(applicationContext)
            Toast.makeText(this, R.string.saved, Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}
