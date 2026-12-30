package dev.kh1.wifiawake

import android.annotation.SuppressLint
import android.net.Network
import android.os.PowerManager
import android.system.ErrnoException
import android.system.Os
import android.system.OsConstants
import java.io.IOException
import java.net.InetAddress
import kotlin.concurrent.thread

data class Router(val address: InetAddress, val wifi: Network)

/**
 * Pings the router without a break, so there is always Wi-Fi traffic.
 *
 * Why: on this Pixel the Wi-Fi chip naps after about 0.4 seconds without traffic. Sometimes it
 * does not wake up again, and then Wi-Fi stays dead until the phone restarts. The pause between
 * two pings must therefore stay well below 0.4 seconds.
 *
 * [wakeLock] keeps the phone itself awake during that time. Without it the phone sleeps deeply
 * soon after the screen goes off, the pings stop, and the chip naps again.
 */
class RouterPinger(private val wakeLock: PowerManager.WakeLock) {

    private var router: Router? = null
    private var worker: Thread? = null

    // No time limit on the wake lock: it is needed for as long as the phone is on Wi-Fi.
    @SuppressLint("WakelockTimeout")
    fun start(newRouter: Router) {
        if (newRouter == router) return
        stop()
        router = newRouter
        wakeLock.acquire()
        worker = thread(name = "router-pinger") { pingUntilInterrupted(newRouter) }
    }

    fun stop() {
        worker?.interrupt()
        worker = null
        router = null
        if (wakeLock.isHeld) wakeLock.release()
    }

    private fun pingUntilInterrupted(router: Router) {
        try {
            while (true) {
                pingUntilItFails(router)
                Thread.sleep(PAUSE_AFTER_FAILURE_MS)
            }
        } catch (_: InterruptedException) {
            // stop() was called.
        }
    }

    // Sends the pings itself: Android 17 does not let an app tell the "ping" program to use Wi-Fi.
    // The answers are not read. Only the traffic matters, and Android drops unread answers.
    private fun pingUntilItFails(router: Router) {
        try {
            val socket =
                Os.socket(OsConstants.AF_INET, OsConstants.SOCK_DGRAM, OsConstants.IPPROTO_ICMP)
            try {
                router.wifi.bindSocket(socket)
                while (true) {
                    Os.sendto(socket, PING_MESSAGE, 0, PING_MESSAGE.size, 0, router.address, 0)
                    Thread.sleep(PAUSE_BETWEEN_PINGS_MS)
                }
            } finally {
                Os.close(socket)
            }
        } catch (_: ErrnoException) {
            // Wi-Fi is not usable right now. The caller waits and tries again.
        } catch (_: IOException) {
            // Same as above, but reported by bindSocket or sendto.
        }
    }

    private companion object {
        const val PAUSE_BETWEEN_PINGS_MS = 200L
        const val PAUSE_AFTER_FAILURE_MS = 5_000L

        // The first byte, 8, means "please answer" (ICMP echo request). Android fills in the rest
        // of the 8-byte header. The other 56 bytes are empty, the same size "ping" uses.
        val PING_MESSAGE = ByteArray(64).also { it[0] = 8 }
    }
}
