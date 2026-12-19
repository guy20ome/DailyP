package com.guy20ome.dailyp

import android.app.Activity
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Color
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
    }

    private fun applyBackground() {
        val root = findViewById<View>(R.id.rootLayout)
        val titleText = findViewById<TextView>(R.id.titleText)
        val subtitleText = findViewById<TextView>(R.id.subtitleText)
        val sourceText = findViewById<TextView>(R.id.sourceText)
        val authorText = findViewById<TextView>(R.id.authorText)
        val descriptionText = findViewById<TextView>(R.id.descriptionText)
        val refreshButton = findViewById<Button>(R.id.refreshButton)
        val settingsButton = findViewById<Button>(R.id.settingsButton)
        
        val file = File(filesDir, WallpaperWorker.CURRENT_IMAGE_FILE)
        val bitmap = if (file.exists()) BitmapFactory.decodeFile(file.absolutePath) else null
        if (bitmap != null) {
            root.background = BitmapDrawable(resources, bitmap)
            // Calculate average brightness of the bitmap
            val isDarkBackground = isDarkImage(bitmap)
            // Set text colors based on background brightness
            val textColor = if (isDarkBackground) Color.WHITE else Color.BLACK
            
            titleText.setTextColor(textColor)
            subtitleText.setTextColor(textColor)
            sourceText.setTextColor(textColor)
            authorText.setTextColor(textColor)
            descriptionText.setTextColor(textColor)
            
            // Update button colors based on background
            if (isDarkBackground) {
                // Dark background: use light buttons
                refreshButton.setBackgroundColor(Color.parseColor("#BB86FC"))
                refreshButton.setTextColor(Color.WHITE)
                settingsButton.setBackgroundColor(Color.TRANSPARENT)
                settingsButton.setTextColor(Color.WHITE)
            } else {
                // Light background: use dark buttons
                refreshButton.setBackgroundColor(Color.parseColor("#6200EE"))
                refreshButton.setTextColor(Color.WHITE)
                settingsButton.setBackgroundColor(Color.TRANSPARENT)
                settingsButton.setTextColor(Color.parseColor("#6200EE"))
            }
        } else {
            root.background = null
            // Reset to default colors when no background
            titleText.setTextColor(Color.BLACK)
            subtitleText.setTextColor(Color.BLACK)
            sourceText.setTextColor(Color.BLACK)
            authorText.setTextColor(Color.BLACK)
            descriptionText.setTextColor(Color.BLACK)
            
            // Reset buttons to default Material Design colors
            refreshButton.setBackgroundColor(Color.parseColor("#6200EE"))
            refreshButton.setTextColor(Color.WHITE)
            settingsButton.setBackgroundColor(Color.TRANSPARENT)
            settingsButton.setTextColor(Color.parseColor("#6200EE"))
        }
    }

    private fun isDarkImage(bitmap: android.graphics.Bitmap): Boolean {
        // Calculate average luminance of the bitmap
        // Using the relative luminance formula from WCAG: 0.2126*R + 0.7152*G + 0.0722*B
        val width = bitmap.width
        val height = bitmap.height
        var totalLuminance = 0.0
        var pixelCount = 0
        
        // Sample pixels to improve performance (check every 8th pixel)
        val step = 8
        for (y in 0 until height step step) {
            for (x in 0 until width step step) {
                val pixel = bitmap.getPixel(x, y)
                val red = Color.red(pixel)
                val green = Color.green(pixel)
                val blue = Color.blue(pixel)
                
                // Calculate relative luminance
                val luminance = (0.2126 * red) + (0.7152 * green) + (0.0722 * blue)
                totalLuminance += luminance
                pixelCount++
            }
        }
        
        if (pixelCount == 0) return false
        
        val averageLuminance = totalLuminance / pixelCount
        // Consider it a dark image if average luminance is below 128 (midpoint of 0-255)
        return averageLuminance < 128
    }
}
