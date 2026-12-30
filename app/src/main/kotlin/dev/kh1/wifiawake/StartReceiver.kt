package dev.kh1.wifiawake

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Starts the service after the phone restarts and after the app is updated. */
class StartReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (KeepAwakeSetting(context).isOn) KeepAwakeService.start(context)
    }
}
