package ar.com.maharba.vozaltv

import android.content.Context

class AppConfig(context: Context) {
    private val prefs = context.getSharedPreferences("voz_al_tv", Context.MODE_PRIVATE)
    var apiKey: String
        get() = prefs.getString("youtube_api_key", "") ?: ""
        set(value) = prefs.edit().putString("youtube_api_key", value.trim()).apply()
    var tvAddress: String
        get() = prefs.getString("tv_address", "") ?: ""
        set(value) = prefs.edit().putString("tv_address", value.trim()).apply()
    var pairingCode: String
        get() = prefs.getString("pairing_code", "") ?: ""
        set(value) = prefs.edit().putString("pairing_code", value.trim()).apply()
    fun ready() = apiKey.isNotBlank() && tvAddress.isNotBlank() && pairingCode.length == 6
}

