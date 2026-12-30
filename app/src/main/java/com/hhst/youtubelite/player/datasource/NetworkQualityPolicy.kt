package com.hhst.youtubelite.player.datasource

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.hhst.youtubelite.extension.PreferenceKeys

/**
 * Resolves per-network preferred max video quality (Wi-Fi vs. mobile data).
 * Zero-overhead: reads from SharedPreferences only when resolving a video stream.
 */
object NetworkQualityPolicy {
    private const val PREFS_NAME = "network_quality_prefs"
    private const val KEY_VOLUME_SENSITIVITY = "volume_swipe_sensitivity"
    val QUALITY_OPTIONS = listOf("auto", "2160p", "1440p", "1080p60", "1080p", "720p60", "720p", "480p", "360p")
    val VOLUME_SENSITIVITY_OPTIONS = listOf(0.2f, 0.35f, 0.45f, 0.6f, 0.8f, 1.0f)

    fun getVolumeSensitivity(context: Context): Float =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getFloat(KEY_VOLUME_SENSITIVITY, com.hhst.youtubelite.player.surface.GestureMath.DEFAULT_VOLUME_FACTOR)
            .coerceIn(0.15f, 1.0f)

    fun setVolumeSensitivity(context: Context, value: Float) {
        val clamped = value.coerceIn(0.15f, 1.0f)
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putFloat(KEY_VOLUME_SENSITIVITY, clamped)
            .apply()
        com.hhst.youtubelite.player.surface.GestureMath.volumeSensitivity = clamped
    }

    fun applyVolumeSensitivity(context: Context) {
        com.hhst.youtubelite.player.surface.GestureMath.volumeSensitivity = getVolumeSensitivity(context)
    }

    fun isAudioOfflineCacheEnabled(context: Context): Boolean =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(PreferenceKeys.AUDIO_OFFLINE_CACHE, false)

    fun setAudioOfflineCacheEnabled(context: Context, enabled: Boolean) {
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(PreferenceKeys.AUDIO_OFFLINE_CACHE, enabled)
            .apply()
    }

    fun getMaxQualityWifi(context: Context): String =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(PreferenceKeys.MAX_QUALITY_WIFI, "auto") ?: "auto"

    fun setMaxQualityWifi(context: Context, quality: String) {
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(PreferenceKeys.MAX_QUALITY_WIFI, quality)
            .apply()
    }

    fun getMaxQualityMobile(context: Context): String =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(PreferenceKeys.MAX_QUALITY_MOBILE, "720p") ?: "720p"

    fun setMaxQualityMobile(context: Context, quality: String) {
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(PreferenceKeys.MAX_QUALITY_MOBILE, quality)
            .apply()
    }

    fun isUnmetered(context: Context): Boolean = runCatching {
        val cm = context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return@runCatching false
        val active = cm.activeNetwork ?: return@runCatching false
        cm.getNetworkCapabilities(active)
            ?.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED) == true
    }.getOrDefault(false)

    /** Returns null when unrestricted ("auto"). */
    fun effectiveQualityLimit(context: Context): String? {
        val raw = if (isUnmetered(context)) getMaxQualityWifi(context) else getMaxQualityMobile(context)
        return raw.takeIf { it.isNotBlank() && !it.equals("auto", ignoreCase = true) }
    }
}
