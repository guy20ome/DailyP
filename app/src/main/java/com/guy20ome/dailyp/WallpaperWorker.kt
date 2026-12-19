package com.guy20ome.dailyp

import android.app.WallpaperManager
import android.content.Context
import android.graphics.BitmapFactory
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONException
import java.io.File
import java.io.IOException
import java.net.URL
import kotlin.random.Random

class WallpaperWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    companion object {
        const val CURRENT_IMAGE_FILE = "current_wallpaper.jpg"
    }

    private data class PhotoInfo(val id: String, val author: String)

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
        val info = fetchRandomPhotoInfo()
        val metrics = applicationContext.resources.displayMetrics
        val width = metrics.widthPixels.coerceAtLeast(720)
        val height = metrics.heightPixels.coerceAtLeast(1280)
        val url = "https://picsum.photos/id/${info.id}/$width/$height"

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
        Prefs.saveLastAuthor(applicationContext, info.author)
    }

    private fun fetchRandomPhotoInfo(): PhotoInfo {
        val page = Random.nextInt(1, 11)
        val listUrl = "https://picsum.photos/v2/list?page=$page&limit=100"
        val text = URL(listUrl).openConnection().apply {
            connectTimeout = 15000
            readTimeout = 30000
        }.getInputStream().use { String(it.readBytes(), Charsets.UTF_8) }

        val obj = try {
            val array = JSONArray(text)
            if (array.length() == 0) throw IOException("Picsum returned an empty image list")
            array.getJSONObject(Random.nextInt(array.length()))
        } catch (e: JSONException) {
            throw IOException("Malformed Picsum list response", e)
        }

        val id = obj.optString("id")
        if (id.isEmpty()) throw IOException("Picsum entry is missing an id")
        return PhotoInfo(id = id, author = obj.optString("author", "Unknown"))
    }
}
