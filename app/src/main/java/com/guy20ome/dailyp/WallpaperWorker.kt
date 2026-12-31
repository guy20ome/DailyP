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
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlin.random.Random

class WallpaperWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    companion object {
        const val CURRENT_IMAGE_FILE = "current_wallpaper.jpg"
    }

    private data class Photo(
        val imageUrl: String,
        val author: String,
        val description: String?,
        val location: String?
    )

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

        val photo = if (Prefs.imageSource(applicationContext) == Prefs.SOURCE_UNSPLASH) {
            fetchUnsplashPhoto(width, height)
        } else {
            fetchPicsumPhoto(width, height)
        }

        val connection = URL(photo.imageUrl).openConnection().apply {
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
        Prefs.saveLastSource(applicationContext, photo.imageUrl)
        Prefs.saveLastAuthor(applicationContext, photo.author)
        Prefs.saveLastDescription(applicationContext, photo.description)
        Prefs.saveLastLocation(applicationContext, photo.location)
    }

    private fun fetchPicsumPhoto(width: Int, height: Int): Photo {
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

        val id = obj.textOrNull("id") ?: throw IOException("Picsum entry is missing an id")
        return Photo(
            imageUrl = "https://picsum.photos/id/$id/$width/$height",
            author = obj.textOrNull("author") ?: "Unknown",
            description = null,
            location = null
        )
    }

    private fun fetchUnsplashPhoto(width: Int, height: Int): Photo {
        val key = Prefs.unsplashKey(applicationContext)
        if (key.isNullOrBlank()) {
            throw IllegalStateException("Unsplash Access Key is not set in Settings")
        }
        val encodedKey = URLEncoder.encode(key, "UTF-8")
        val apiUrl =
            "https://api.unsplash.com/photos/random?client_id=$encodedKey&orientation=portrait"

        val conn = URL(apiUrl).openConnection() as HttpURLConnection
        conn.connectTimeout = 15000
        conn.readTimeout = 30000
        val code = conn.responseCode
        if (code == 401 || code == 403) {
            throw IllegalStateException("Unsplash Access Key was rejected (HTTP $code)")
        }
        if (code >= 400) {
            throw IOException("Unsplash API error (HTTP $code)")
        }
        val text = conn.inputStream.use { String(it.readBytes(), Charsets.UTF_8) }

        val obj = try {
            JSONObject(text)
        } catch (e: JSONException) {
            throw IOException("Malformed Unsplash response", e)
        }

        val author = obj.optJSONObject("user")?.textOrNull("name") ?: "Unknown"
        val description = obj.textOrNull("alt_description") ?: obj.textOrNull("description")
        val location = obj.optJSONObject("location")?.let { locationObj ->
            locationObj.textOrNull("name") ?: listOfNotNull(
                locationObj.textOrNull("city"),
                locationObj.textOrNull("country")
            ).joinToString(", ").takeIf { it.isNotBlank() }
        }
        val raw = obj.optJSONObject("urls")?.textOrNull("raw")
            ?: throw IOException("Unsplash response is missing an image URL")
        val sep = if (raw.contains("?")) "&" else "?"
        val imageUrl = "$raw${sep}w=$width&h=$height&fit=crop"

        return Photo(
            imageUrl = imageUrl,
            author = author,
            description = description,
            location = location
        )
    }

    private fun JSONObject.textOrNull(key: String): String? =
        if (isNull(key)) null else optString(key).takeIf { it.isNotBlank() }
}
