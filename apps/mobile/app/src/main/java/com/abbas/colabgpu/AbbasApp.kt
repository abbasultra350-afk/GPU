package com.abbas.colabgpu

import android.app.Application
import android.content.Context
import android.content.SharedPreferences

class AbbasApp : Application() {

    override fun onCreate() {
        super.onCreate()
        instance = this
        sharedPreferences = getSharedPreferences("abbas_colab_gpu_prefs", Context.MODE_PRIVATE)
    }

    companion object {
        lateinit var instance: AbbasApp
            private set
        lateinit var sharedPreferences: SharedPreferences
            private set

        fun getSavedServerUrl(): String {
            return sharedPreferences.getString("server_url", "http://10.0.2.2:3000") ?: "http://10.0.2.2:3000"
        }

        fun saveServerUrl(url: String) {
            val formatted = url.trim().removeSuffix("/")
            sharedPreferences.edit().putString("server_url", formatted).apply()
        }
    }
}
