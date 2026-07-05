package com.imd1whonocks.pushsync

import android.os.Bundle
import androidx.activity.compose.setContent
import android.provider.Settings
import android.content.Intent
import android.content.Context
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.activity.ComponentActivity
import com.imd1whonocks.pushsync.ui.theme.MyAppTheme
import dagger.hilt.android.AndroidEntryPoint
import androidx.activity.viewModels
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val TAG = "MainActivity"
    @Inject lateinit var dataStore: AppDataStore
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val viewModel: AppViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsState()

            MyAppTheme {
                MainScreen(
                    uiState = uiState,
                    viewModel = viewModel,
                    onStartSenderService = {startSenderService()},
                    onStopSenderService = {stopSenderService()},
                    onRequestNotificationAccess = {requestNotificationAccess(this)},
                    onReceiverInit = {generateAndSaveFCMToken()}
                )
            }
        }
    }

    private fun startSenderService() {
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

    private fun stopSenderService() {
        val serviceIntent = Intent(this, NotificationListener::class.java)
        stopService(serviceIntent)
    }

    private fun requestNotificationAccess(context: Context) {
        val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
        context.startActivity(intent)
    }

    private fun isNotificationListenerEnabled(): Boolean {
        // This function checks if our app is an enabled notification listener
        val packageName = packageName
        val flat = Settings.Secure.getString(contentResolver, "enabled_notification_listeners")
        return flat?.contains(packageName) == true
    }

    private fun generateAndSaveFCMToken() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (!task.isSuccessful) {
                Log.w("generateFCMToken", "Fetching FCM registration token failed", task.exception)
                return@addOnCompleteListener
            }
            serviceScope.launch {
                val token = task.result
                dataStore.saveFCMToken(token)
                Log.i("generateFCMToken", "FCM Token acquired: $token")
            }
        }
    }
}
