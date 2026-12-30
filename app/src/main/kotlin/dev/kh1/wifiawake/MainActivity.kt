package dev.kh1.wifiawake

import android.Manifest
import android.app.Activity
import android.os.Bundle
import android.widget.Switch

/** The only screen: one switch that turns the app's work on or off. */
class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.main)

        val setting = KeepAwakeSetting(this)
        val keepAwakeSwitch = findViewById<Switch>(R.id.keep_awake_switch)
        keepAwakeSwitch.isChecked = setting.isOn
        keepAwakeSwitch.setOnCheckedChangeListener { _, isOn ->
            setting.isOn = isOn
            startOrStopService(isOn)
        }

        startOrStopService(setting.isOn)
        // Without this permission the app still works, only its notification is hidden.
        requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 0)
    }

    private fun startOrStopService(isOn: Boolean) {
        if (isOn) KeepAwakeService.start(this) else KeepAwakeService.stop(this)
    }
}
