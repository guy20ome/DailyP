package com.guy20ome.dailyp

import android.app.WallpaperManager
import android.content.Context
import android.graphics.BitmapFactory
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.net.URL

class WallpaperWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    companion object {
        const val CURRENT_IMAGE_FILE = "current_wallpaper.jpg"
    }

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            applyWallpaper()
            DailyWallpaperScheduler.scheduleNext(applicationContext)
            Result.success()
        } catch (e: IOException) {
            Result.retry()
        } catch (e: Exception) {
            DailyWallpaperScheduler.scheduleNext(applicationContext)
            Result.failure()
        }
    }

    private fun applyWallpaper() {
        val metrics = applicationContext.resources.displayMetrics
        val width = metrics.widthPixels.coerceAtLeast(720)
        val height = metrics.heightPixels.coerceAtLeast(1280)
        val url = "https://picsum.photos/$width/$height?r=${System.currentTimeMillis()}"

        val connection = URL(url).openConnection().apply {
            connectTimeout = 15000
            readTimeout = 30000
        }
        val bytes = connection.getInputStream().use { it.readBytes() }

        val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            ?: throw IllegalStateException("Downloaded data is not a valid image")

        File(applicationContext.filesDir, CURRENT_IMAGE_FILE).writeBytes(bytes)

        val manager = WallpaperManager.getInstance(applicationContext)
        manager.setBitmap(
            bitmap,
            null,
            true,
            WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK
        )
        bitmap.recycle()
        Prefs.saveLastSource(applicationContext, url)
    }
}
