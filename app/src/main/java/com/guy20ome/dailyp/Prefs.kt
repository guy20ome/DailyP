package com.guy20ome.dailyp

import android.content.Context

object Prefs {

    const val SOURCE_PICSUM = "picsum"
    const val SOURCE_UNSPLASH = "unsplash"

    private const val FILE = "dailyp_prefs"
    private const val KEY_HOUR = "refresh_hour"
    private const val KEY_MINUTE = "refresh_minute"
    private const val KEY_SOURCE = "last_source"
    private const val KEY_AUTHOR = "last_author"
    private const val KEY_DESCRIPTION = "last_description"
    private const val KEY_LOCATION = "last_location"
    private const val KEY_IMAGE_SOURCE = "image_source"
    private const val KEY_UNSPLASH_KEY = "unsplash_key"

    private fun prefs(context: Context) =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun refreshHour(context: Context): Int = prefs(context).getInt(KEY_HOUR, 7)

    fun refreshMinute(context: Context): Int = prefs(context).getInt(KEY_MINUTE, 0)

    fun saveRefreshTime(context: Context, hour: Int, minute: Int) {
        prefs(context).edit()
            .putInt(KEY_HOUR, hour)
            .putInt(KEY_MINUTE, minute)
            .apply()
    }

    fun imageSource(context: Context): String =
        prefs(context).getString(KEY_IMAGE_SOURCE, SOURCE_PICSUM) ?: SOURCE_PICSUM

    fun saveImageSource(context: Context, source: String) {
        prefs(context).edit()
            .putString(KEY_IMAGE_SOURCE, source)
            .apply()
    }

    fun unsplashKey(context: Context): String? =
        prefs(context).getString(KEY_UNSPLASH_KEY, null)

    fun saveUnsplashKey(context: Context, key: String) {
        prefs(context).edit()
            .putString(KEY_UNSPLASH_KEY, key)
            .apply()
    }

    fun saveLastSource(context: Context, source: String) {
        prefs(context).edit()
            .putString(KEY_SOURCE, source)
            .apply()
    }

    fun lastSource(context: Context): String? = prefs(context).getString(KEY_SOURCE, null)

    fun saveLastAuthor(context: Context, author: String) {
        prefs(context).edit()
            .putString(KEY_AUTHOR, author)
            .apply()
    }

    fun lastAuthor(context: Context): String? = prefs(context).getString(KEY_AUTHOR, null)

    fun saveLastDescription(context: Context, description: String?) {
        val editor = prefs(context).edit()
        if (description.isNullOrBlank()) {
            editor.remove(KEY_DESCRIPTION)
        } else {
            editor.putString(KEY_DESCRIPTION, description)
        }
        editor.apply()
    }

    fun lastDescription(context: Context): String? =
        prefs(context).getString(KEY_DESCRIPTION, null)

    fun saveLastLocation(context: Context, location: String?) {
        val editor = prefs(context).edit()
        if (location.isNullOrBlank()) {
            editor.remove(KEY_LOCATION)
        } else {
            editor.putString(KEY_LOCATION, location)
        }
        editor.apply()
    }

    fun lastLocation(context: Context): String? =
        prefs(context).getString(KEY_LOCATION, null)
}
