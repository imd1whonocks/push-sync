package com.imd1whonocks.pushsync

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import android.util.Log

class MyFirebaseMessagingService: FirebaseMessagingService() {
    private val TAG = "FCMService";

    override fun onNewToken(token: String) {
        Log.d(TAG, "Refreshed token: $token")
        sendRegistrationToServer(token)
    }

    // Called when a message is received while the app is in the foreground,
    // or for data payloads (which your notifications will be)
    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)

        if (message.data.isNotEmpty()) {
            Log.d(TAG, "Message data payload: ${message.data}")

            val notificationTitle = message.data["title"] ?: ""
            val notificationText = message.data["content"] ?: ""
            val packageName = message.data["appPackage"] ?: ""

            showReceivedNotification(notificationTitle, notificationText, packageName)
        }
    }

    private fun sendRegistrationToServer(token: String) {
        Log.d(TAG, "Token needs to be sent to your server for storage: $token")
    }

    private fun showReceivedNotification(title: String, text: String, packageName: String) {
        Log.i(TAG, "DISPLAYING RECEIVED NOTIFICATION: Title='$title', Text='$text'")
    }
}