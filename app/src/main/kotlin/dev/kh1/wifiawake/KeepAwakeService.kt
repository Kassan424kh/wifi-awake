package dev.kh1.wifiawake

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.LinkProperties
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import java.net.Inet4Address

/** Runs in the background and pings the router for as long as the phone is on Wi-Fi. */
class KeepAwakeService : Service() {

    private lateinit var pinger: RouterPinger

    private val wifiWatcher = object : ConnectivityManager.NetworkCallback() {
        private var currentWifi: Network? = null

        override fun onLinkPropertiesChanged(network: Network, properties: LinkProperties) {
            val router = findRouter(network, properties) ?: return
            currentWifi = network
            pinger.start(router)
        }

        override fun onLost(network: Network) {
            // When the phone changes networks, the old one can be lost after the new one is in use.
            if (network != currentWifi) return
            currentWifi = null
            pinger.stop()
        }
    }

    override fun onCreate() {
        super.onCreate()
        startForeground(NOTIFICATION_ID, createNotification())
        pinger = RouterPinger(createWakeLock())

        val wifi = NetworkRequest.Builder()
            .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
            .build()
        connectivityManager()
            .registerNetworkCallback(wifi, wifiWatcher, Handler(Looper.getMainLooper()))
    }

    // Sticky: Android starts the service again if it had to close it.
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int) = START_STICKY

    override fun onDestroy() {
        connectivityManager().unregisterNetworkCallback(wifiWatcher)
        pinger.stop()
        super.onDestroy()
    }

    override fun onBind(intent: Intent): IBinder? = null

    private fun connectivityManager() = getSystemService(ConnectivityManager::class.java)

    private fun createWakeLock() = getSystemService(PowerManager::class.java)
        .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "WifiAwake:pinger")

    private fun findRouter(wifi: Network, properties: LinkProperties): Router? {
        val address = properties.routes
            .filter { it.isDefaultRoute }
            .firstNotNullOfOrNull { it.gateway as? Inet4Address } ?: return null
        return Router(address, wifi)
    }

    private fun createNotification(): Notification {
        val channel = NotificationChannel(
            CHANNEL_ID, getString(R.string.app_name), NotificationManager.IMPORTANCE_LOW,
        )
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)

        val openApp = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE,
        )
        return Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_wifi)
            .setContentTitle(getString(R.string.notification_title))
            .setContentIntent(openApp)
            .build()
    }

    companion object {
        private const val CHANNEL_ID = "keep_awake"
        private const val NOTIFICATION_ID = 1

        fun start(context: Context) {
            context.startForegroundService(Intent(context, KeepAwakeService::class.java))
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, KeepAwakeService::class.java))
        }
    }
}
