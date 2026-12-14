package com.guy20ome.dailyp

import android.app.WallpaperManager
import android.content.Context
import android.graphics.BitmapFactory
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.URL

class WallpaperWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    companion object {
        const val CURRENT_IMAGE_FILE = "current_wallpaper.jpg"
    }

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val metrics = applicationContext.resources.displayMetrics
            val width = metrics.widthPixels.coerceAtLeast(720)
            val height = metrics.heightPixels.coerceAtLeast(1280)
            val url = "https://picsum.photos/$width/$height?r=${System.currentTimeMillis()}"

            val connection = URL(url).openConnection().apply {
                connectTimeout = 15000
                readTimeout = 30000
            }
            val bytes = connection.getInputStream().use { it.readBytes() }
            File(applicationContext.filesDir, WallpaperWorker.CURRENT_IMAGE_FILE).writeBytes(bytes)
            val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                ?: return@withContext Result.failure()

            val manager = WallpaperManager.getInstance(applicationContext)
            manager.setBitmap(bitmap, null, true, WallpaperManager.FLAG_SYSTEM)
            manager.setBitmap(bitmap, null, true, WallpaperManager.FLAG_LOCK)
            bitmap.recycle()
            Prefs.saveLastSource(applicationContext, url)

            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
