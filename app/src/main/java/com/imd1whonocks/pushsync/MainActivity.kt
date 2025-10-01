package com.imd1whonocks.pushsync

import android.os.Bundle
import androidx.activity.compose.setContent
import android.provider.Settings
import android.content.Intent
import android.content.Context
import android.util.Log
import androidx.core.content.ContextCompat
import com.google.firebase.messaging.FirebaseMessaging
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.imd1whonocks.pushsync.ui.theme.MyAppTheme // Import your theme

class MainActivity : ComponentActivity() {
    private val TAG = "MainActivity"
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyAppTheme {
               Surface(
                    color = MaterialTheme.colorScheme.background
                ) {
                   MainSelectionScreen(
                       onSenderClicked = {
                           // 2. Define what happens when the Sender button is clicked
                           handleSenderFlow()
                       },
                       onReceiverClicked = {
                           // 3. Define what happens when the Receiver button is clicked
                           handleReceiverFlow()
                       }
                   )
               }
            }
        }
    }

    private fun handleSenderFlow() {
        println("Sender Flow Initiated!")
        if (isNotificationListenerEnabled()) {
            // Permission granted! Start the notification listening service
            println("Sender Flow: Permission already granted. Starting service...")
            startNotificationService()

            // TODO: Navigate to the main Sender screen here (e.g., a screen to select which apps to track)
        } else {
            // Permission NOT granted. Show the UI to ask the user.
            println("Sender Flow: Permission NOT granted. Showing guidance screen.")

            // For a simple MVP, we will directly launch the settings from the button click logic.
            // In a real app, you would navigate to the NotificationAccessScreen composable first.
            openNotificationSettings(this)
        }
    }

    private fun handleReceiverFlow() {
        // TODO: Implement logic to initialize FCM, get the token,
        // and then navigate to the Receiver Pairing Screen (to input the key/ID).

        println("Receiver Flow Initiated!")


        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (!task.isSuccessful) {
                Log.w(TAG, "Fetching FCM registration token failed", task.exception)
                return@addOnCompleteListener
            }

            // Get new FCM registration token
            val token = task.result
            Log.i(TAG, "FCM Token acquired: $token")

            // TODO: Navigate to the Receiver Pairing Screen, passing this token
            // so the user can pair it with a code and send it to your server.
            // For now, we'll just log it.
            // navigateToReceiverPairingScreen(token)
        }
    }

    private fun isNotificationListenerEnabled(): Boolean {
        // This function checks if our app is an enabled notification listener
        val packageName = packageName
        val flat = Settings.Secure.getString(contentResolver, "enabled_notification_listeners")
        return flat?.contains(packageName) == true
    }

    private fun openNotificationSettings(context: Context) {
        val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
        context.startActivity(intent)
    }

    private fun startNotificationService() {
        // This will start the service that listens for notifications
        val serviceIntent = Intent(this, NotificationListener::class.java)
        try {
            // This gives the service a brief time (5 seconds) to call startForeground()
            ContextCompat.startForegroundService(this, serviceIntent)

            Log.d(TAG, "Notification Listener Foreground Service start initiated.")
        } catch (e: Exception) {
            Log.e(TAG, "Error starting Foreground Service: ${e.message}")
            // Handle scenario where app is restricted from starting foreground service
        }
    }
}

@Composable
fun MainSelectionScreen(
    onSenderClicked: () -> Unit,
    onReceiverClicked: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Choose Your Role",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(bottom = 32.dp)
            )

            // Sender Button
            Button(
                onClick = onSenderClicked,
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                Text("Initiate Sender Flow")
            }

            // Receiver Button
            Button(
                onClick = onReceiverClicked
            ) {
                Text("Initiate Receiver Flow")
            }
        }
    }
}