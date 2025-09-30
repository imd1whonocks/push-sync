package com.imd1whonocks.pushsync

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationCompat
import android.util.Log

class NotificationListener: NotificationListenerService() {
    private val TAG = "NotifListener"
    private val NOTIFICATION_ID = 101
    private val CHANNEL_ID = "notification_relay_channel"
    private val CHANNEL_NAME = "Notification Relay Service"

    // List of apps we want to track (e.g., WhatsApp, Telegram, etc.)
    private val TARGET_PACKAGES = setOf(
        "com.whatsapp",
        "com.google.android.apps.dynamite",
        // Add more package names here
    )

    // This is the first method called when the service starts
    override fun onCreate() {
        super.onCreate()

        // 1. Create the Notification and its Channel
        val notification = createForegroundNotification()

        // 2. IMPORTANT: Call startForeground to elevate the service's status
        startForeground(NOTIFICATION_ID, notification)

        Log.i(TAG, "Notification Listener Foreground Service created and running.")
    }

    private fun createForegroundNotification(): Notification {
        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_LOW // Use IMPORTANCE_LOW to minimize distraction
        )
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(channel)

        // Build the actual notification
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Notification Relay Active")
            .setContentText("Listening for messages to send to your paired device.")
            .setSmallIcon(R.drawable.ic_launcher_foreground) // CHANGE THIS to a valid icon in your project
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true) // Makes the notification non-dismissible
            .build()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)

        val packageName = sbn?.packageName
        val notificationTitle = sbn?.notification?.extras?.getString("android.title")
        val notificationText = sbn?.notification?.extras?.getString("android.text")

//        Log.i(TAG, "Notification Captured:")
//        Log.i(TAG, "  App: $packageName")
//        Log.i(TAG, "  Title: $notificationTitle")
//        Log.i(TAG, "  Text: $notificationText")

        // 1. Filter for the apps you care about
        if (packageName in TARGET_PACKAGES) {

            // 2. THIS IS WHERE YOU SEND THE REQUEST TO YOUR NODE SERVER / EDGE WORKER
            if (notificationText !== null && notificationTitle !== null) {
                sendNotificationToServer(packageName, notificationTitle, notificationText)
            }
        }
    }

    // Note: You can also override onNotificationRemoved() if needed

    override fun onListenerConnected() {
        Log.i(TAG, "Notification Listener Service connected.")
    }

    private fun sendNotificationToServer(
        packageName: String?,
        title: String?,
        text: String?
    ) {
        // TODO: Use a networking library (like Ktor or Retrofit) to send an HTTP request.
        // Request structure:
        // URL: Your Firebase Function / Edge Worker URL
        // Method: POST
        // Body (JSON):
        // {
        //     "sender_id": "Device1_Unique_ID",
        //     "receiver_id": "Device2_Pairing_ID",
        //     "app_package": packageName,
        //     "title": title,
        //     "content": text
        // }
        Log.d(TAG, "Attempting to send notification data to server...")
        Log.i(TAG, "  App: $packageName")
        Log.i(TAG, "  Title: $title")
        Log.i(TAG, "  Text: $text")

        // Since we don't have the server URL yet, this is a placeholder.
    }

    override fun onDestroy() {
        stopForeground(STOP_FOREGROUND_REMOVE) // Remove the notification
        super.onDestroy()
        Log.i(TAG, "Notification Listener Service destroyed.")
    }
}