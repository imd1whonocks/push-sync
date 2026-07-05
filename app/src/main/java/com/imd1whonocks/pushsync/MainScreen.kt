package com.imd1whonocks.pushsync

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons

import androidx.compose.ui.text.input.KeyboardType
import com.google.firebase.messaging.FirebaseMessaging

@Composable
fun MainScreen(
    uiState: AppUiState,
    viewModel: AppViewModel,
    onStartSenderService: () -> Unit,
    onStopSenderService: () -> Unit,
    onRequestNotificationAccess: () -> Unit,
    onReceiverInit: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        when (uiState) {
            AppUiState.Loading -> LoadingScreen()
            AppUiState.Working -> WorkingScreen()
            is AppUiState.Unregistered -> UnregisteredScreen(
                error = uiState.error,
                onRegisterSender = viewModel::registerSender,
                onLinkReceiver = viewModel::linkReceiver,
                onCreateFCMToken = onReceiverInit
            )
            is AppUiState.SenderActive -> SenderActiveScreen(
                state = uiState,
                onExit = viewModel::exitPairing,
                onStartService = onStartSenderService,
                onStopService = onStopSenderService,
                onRequestNotificationAccess = onRequestNotificationAccess
            )
            is AppUiState.ReceiverActive -> ReceiverActiveScreen(
                state = uiState,
                onExit = viewModel::exitPairing
            )
        }
    }
}

@Composable
fun LoadingScreen() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator()
        Spacer(modifier = Modifier.height(16.dp))
        Text("Loading...")
    }
}

@Composable
fun WorkingScreen() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator()
        Spacer(modifier = Modifier.height(16.dp))
        Text("Processing...")
    }
}

@Composable
fun UnregisteredScreen(
    error: String?,
    onRegisterSender: () -> Unit,
    onLinkReceiver: (String) -> Unit,
    onCreateFCMToken: () -> Unit
) {
    var isLinkingReceiver by rememberSaveable { mutableStateOf(false) }

    if (isLinkingReceiver) {
        ReceiverEntryScreen(
            error = error,
            onLinkReceiver = onLinkReceiver,
            onBack = { isLinkingReceiver = false }, // Allow user to go back
            onCreateFCMToken = onCreateFCMToken
        )
    } else {
        UnregisteredChoiceScreen(
            error = error,
            onRegisterSender = onRegisterSender,
            onNavigateToReceiverEntry = { isLinkingReceiver = true }
        )
    }
}

@Composable
fun UnregisteredChoiceScreen(
    error: String?,
    onRegisterSender: () -> Unit,
    onNavigateToReceiverEntry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(32.dp))
        Text("PushSync", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(32.dp))

        // Display error message if present
        error?.let {
            Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(bottom = 16.dp))
        }

        // Action 1: Become a SENDER
        Button(onClick = onRegisterSender, modifier = Modifier.fillMaxWidth()) {
            Text("Register as Sender")
        }

        Spacer(Modifier.height(48.dp))

        // Action 2: Become a RECEIVER
        Button(
            onClick = onNavigateToReceiverEntry,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Register as Receiver")
        }
    }
}

@Composable
fun ReceiverEntryScreen(
    error: String?,
    onLinkReceiver: (String) -> Unit,
    onBack: () -> Unit,
    onCreateFCMToken: () -> Unit
) {
    var pairingCodeInput by rememberSaveable { mutableStateOf("") }
    onCreateFCMToken()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Back button
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text(
                "Link as Receiver",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        Spacer(Modifier.height(32.dp))

        error?.let {
            Text(
                it,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }

        OutlinedTextField(
            value = pairingCodeInput,
            onValueChange = { pairingCodeInput = it },
            label = { Text("6-digit Pairing Code") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                onLinkReceiver(pairingCodeInput)
            },
            enabled = pairingCodeInput.length == 6,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Link Device")
        }
    }
}

@Composable
fun SenderActiveScreen(
    state: AppUiState.SenderActive,
    onExit: () -> Unit,
    onStartService: () -> Unit,
    onStopService: () -> Unit,
    onRequestNotificationAccess: () -> Unit
) {
    Column(modifier = Modifier.padding(24.dp)) {
        Text("Connected as sender", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(16.dp))
        Text("Pairing Code: ${state.pairingCode}", style = MaterialTheme.typography.titleLarge)

        Spacer(Modifier.height(32.dp))

        // Control for the NotificationRelayService
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(onClick = onStartService) { Text("Start relaying notification") }
            Button(onClick = onStopService, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.errorContainer)) { Text("Stop Relay notification") }
        }

        Spacer(Modifier.height(16.dp))
        OutlinedButton(onClick = onRequestNotificationAccess) {
            Text("Check Notification Access Settings")
        }

        Spacer(Modifier.weight(1f)) // Push Exit button to the bottom

        Button(
            onClick = onExit,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
        ) {
            Text("Exit Pairing Session")
        }
    }
}

@Composable
fun ReceiverActiveScreen(
    state: AppUiState.ReceiverActive,
    onExit: () -> Unit
) {
    Column(modifier = Modifier.padding(24.dp)) {
        Text("Connected as Receiver", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(16.dp))

        Text("Your device is ready to receive notifications relayed from the Sender device.")
        Text("Ensure you have granted all necessary permissions for background operation.")

        Spacer(Modifier.weight(1f)) // Push Exit button to the bottom

        Button(
            onClick = onExit,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
        ) {
            Text("Exit Pairing Session")
        }
    }
}

fun generateFCMToken() {
    FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
        if (!task.isSuccessful) {
            Log.w("generateFCMToken", "Fetching FCM registration token failed", task.exception)
            return@addOnCompleteListener
        }

        // Get new FCM registration token
        val token = task.result
        Log.i("generateFCMToken", "FCM Token acquired: $token")
    }
}