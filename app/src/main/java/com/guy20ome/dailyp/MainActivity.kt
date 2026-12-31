package com.guy20ome.dailyp

import android.app.Activity
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.drawable.BitmapDrawable
import android.os.Bundle
import android.view.View
import android.widget.Button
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
        val description = Prefs.lastDescription(this)
        val descriptionView = findViewById<TextView>(R.id.descriptionText)
        if (description.isNullOrBlank()) {
            descriptionView.visibility = View.GONE
        } else {
            descriptionView.visibility = View.VISIBLE
            descriptionView.text = description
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
        val root = findViewById<View>(R.id.rootLayout)
        val file = File(filesDir, WallpaperWorker.CURRENT_IMAGE_FILE)
        val bitmap = if (file.exists()) BitmapFactory.decodeFile(file.absolutePath) else null
        if (bitmap != null) {
            root.background = BitmapDrawable(resources, bitmap)
        } else {
            root.background = null
        }
    }
}
