package com.vikashsinghapp.scrollingkabrahmastra

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Intent
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat

class WatcherService : Service() {

    companion object {
        private val targets = setOf("com.google.android.youtube", "com.instagram.android")
        private val allowedUntil = mutableMapOf<String, Long>()

        fun allowForFiveMinutes(pkg: String) {
            allowedUntil[pkg] = System.currentTimeMillis() + 5 * 60_000
        }
    }

    private val handler = Handler(Looper.getMainLooper())
    private var lastSeen = System.currentTimeMillis()

    private val check = object : Runnable {
        override fun run() {
            checkOpenedApp()
            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate() {
        super.onCreate()
        getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel("watch", "Watcher", NotificationManager.IMPORTANCE_LOW)
        )
        val notification = NotificationCompat.Builder(this, "watch")
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .setContentTitle("Brahmastra is watching")
            .build()
        startForeground(1, notification)
        handler.post(check)
    }

    private fun checkOpenedApp() {
        val usage = getSystemService(UsageStatsManager::class.java)
        val now = System.currentTimeMillis()
        val events = usage.queryEvents(maxOf(lastSeen + 1, now - 5000), now)
        val event = UsageEvents.Event()
        var latest: String? = null

        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            if (event.eventType == UsageEvents.Event.ACTIVITY_RESUMED) {
                latest = event.packageName
                lastSeen = event.timeStamp
            }
        }

        val pkg = latest ?: return
        if (pkg in targets && now > (allowedUntil[pkg] ?: 0L)) {
            startActivity(
                Intent(this, OverlayActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    .putExtra("pkg", pkg)
            )
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int) = START_STICKY

    override fun onDestroy() {
        handler.removeCallbacks(check)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
