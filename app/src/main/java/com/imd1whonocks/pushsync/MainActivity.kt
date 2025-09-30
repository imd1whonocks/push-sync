package com.imd1whonocks.pushsync

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.background
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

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
        // TODO: Implement logic to check/request Notification Access permission,
        // and then navigate to the Sender Setup Screen.

        println("Sender Flow Initiated!")
    }

    private fun handleReceiverFlow() {
        // TODO: Implement logic to initialize FCM, get the token,
        // and then navigate to the Receiver Pairing Screen (to input the key/ID).

        println("Receiver Flow Initiated!")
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