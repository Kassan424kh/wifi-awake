package dev.kh1.wifiawake

import android.content.Context

/** Remembers whether the user wants Wi-Fi kept awake. It is on until the user turns it off. */
class KeepAwakeSetting(context: Context) {

    // Normal app storage stays closed until the first unlock after a restart.
    // This storage can be read before that, which is when the app has to start.
    private val storage = context.createDeviceProtectedStorageContext()
        .getSharedPreferences("settings", Context.MODE_PRIVATE)

    var isOn: Boolean
        get() = storage.getBoolean(KEY_IS_ON, true)
        set(value) = storage.edit().putBoolean(KEY_IS_ON, value).apply()

    private companion object {
        const val KEY_IS_ON = "keep_awake"
    }
}
