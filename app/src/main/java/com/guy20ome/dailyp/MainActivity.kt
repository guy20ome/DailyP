package com.guy20ome.dailyp

import android.app.Activity
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.io.File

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
        applyBackground()
        val source = Prefs.lastSource(this)
        findViewById<TextView>(R.id.sourceText).text =
            if (source.isNullOrEmpty()) {
                getString(R.string.no_wallpaper_yet)
            } else {
                getString(R.string.current_source, source)
            }
        val author = Prefs.lastAuthor(this)
        val authorView = findViewById<TextView>(R.id.authorText)
        if (author.isNullOrEmpty()) {
            authorView.visibility = View.GONE
        } else {
            authorView.visibility = View.VISIBLE
            authorView.text = getString(R.string.photo_by, author)
        }
        val location = Prefs.lastLocation(this)
        val locationView = findViewById<TextView>(R.id.locationText)
        if (location.isNullOrBlank()) {
            locationView.visibility = View.GONE
        } else {
            locationView.visibility = View.VISIBLE
            locationView.text = getString(R.string.photo_location, location)
        }
    }

    private fun applyBackground() {
        val file = File(filesDir, WallpaperWorker.CURRENT_IMAGE_FILE)
        val bitmap = if (file.exists()) BitmapFactory.decodeFile(file.absolutePath) else null
        findViewById<ImageView>(R.id.backgroundImage).setImageBitmap(bitmap)
        updateColors(bitmap)
    }

    private fun updateColors(bitmap: Bitmap?) {
        val darkBackground = bitmap?.isDark() == true
        val textColor = if (darkBackground) Color.WHITE else Color.BLACK
        val scrimColor = when {
            bitmap == null -> Color.TRANSPARENT
            darkBackground -> Color.argb(128, 0, 0, 0)
            else -> Color.argb(128, 255, 255, 255)
        }
        findViewById<View>(R.id.contentLayout).setBackgroundColor(scrimColor)

        val textViewIds = intArrayOf(
            R.id.titleText,
            R.id.subtitleText,
            R.id.sourceText,
            R.id.authorText,
            R.id.locationText
        )
        for (id in textViewIds) {
            findViewById<TextView>(id).setTextColor(textColor)
        }

        val buttonBackground = ColorStateList.valueOf(
            if (darkBackground) Color.DKGRAY else Color.LTGRAY
        )
        for (id in intArrayOf(R.id.refreshButton, R.id.settingsButton)) {
            val button = findViewById<Button>(id)
            button.setTextColor(textColor)
            button.backgroundTintList = buttonBackground
        }
    }

    private fun Bitmap.isDark(): Boolean {
        val stepX = (width / 32).coerceAtLeast(1)
        val stepY = (height / 32).coerceAtLeast(1)
        var luminanceTotal = 0.0
        var sampleCount = 0
        for (y in 0 until height step stepY) {
            for (x in 0 until width step stepX) {
                val pixel = getPixel(x, y)
                luminanceTotal += 0.2126 * Color.red(pixel) +
                    0.7152 * Color.green(pixel) +
                    0.0722 * Color.blue(pixel)
                sampleCount++
            }
        }
        return luminanceTotal / sampleCount < 128.0
    }
}
