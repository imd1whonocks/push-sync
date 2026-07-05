package com.imd1whonocks.pushsync

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationCompat
import android.util.Log
import androidx.core.app.ServiceCompat
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject
import android.content.pm.ServiceInfo

@AndroidEntryPoint
class NotificationListener: NotificationListenerService() {
    private val TAG = "NotifListener"
    private val NOTIFICATION_ID = 101
    private val CHANNEL_ID = "notification_relay_channel"
    private val CHANNEL_NAME = "Notification Relay Service"

    @Inject lateinit var handler: NotificationHandler

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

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
        // val notification = createForegroundNotification()

        // 2. IMPORTANT: Call startForeground to elevate the service's status
        startForegroundService()
        // startForeground(NOTIFICATION_ID, notification)

        Log.i(TAG, "Notification Listener Foreground Service created and running.")
    }

    private fun startForegroundService() {
        val notification = createForegroundNotification()

        // Android 16/14+ requires passing the foregroundServiceType here
        try {
            ServiceCompat.startForeground(
                this,
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start foreground service: ${e.message}")
        }
    }


    private fun createForegroundNotification(): Notification {
        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_LOW // Use IMPORTANCE_LOW to minimize distraction
        )
        val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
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
        title: String,
        text: String
    ) {
        serviceScope.launch {
            handler.handleNotification(packageName, title, text)
        }
    }

    override fun onDestroy() {
        stopForeground(STOP_FOREGROUND_REMOVE) // Remove the notification
        super.onDestroy()
        Log.i(TAG, "Notification Listener Service destroyed.")
    }
}

class NotificationHandler @Inject constructor(
    private val apiService: RelayApiService,
    private val dataStore: AppDataStore
) {
    suspend fun handleNotification(
        packageName: String?,
        title: String,
        text: String
    ) {
        // All your logic from onNotificationPosted goes here, using the safe dependencies
        val pairingId = dataStore.getPairingId()
        val senderDeviceId = dataStore.getDeviceId()

        if (pairingId == null || senderDeviceId == null) return
        val notificationData = mapOf(
            "title" to title,
            "content" to text,
            "appPackage" to packageName
        )

        val request = RelayNotificationRequest(
            senderDeviceId = senderDeviceId,
            pairingId = pairingId,
            notificationData = notificationData
        )

        try {
            apiService.relayNotification(request)
        } catch (e: Exception) {
            // Log and handle network failure
        }
    }
}