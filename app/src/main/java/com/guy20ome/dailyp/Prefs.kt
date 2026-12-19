package com.guy20ome.dailyp

import android.content.Context

object Prefs {

    private const val FILE = "dailyp_prefs"
    private const val KEY_HOUR = "refresh_hour"
    private const val KEY_MINUTE = "refresh_minute"
    private const val KEY_SOURCE = "last_source"
    private const val KEY_AUTHOR = "last_author"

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
}
