package com.example.formfiller.ui.screens.settings

import android.content.Intent
import android.provider.Settings
import android.view.autofill.AutofillManager
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val autofillManager = context.getSystemService(AutofillManager::class.java)
    val isEnabled = autofillManager?.isEnabled ?: false
    val isSupported = autofillManager?.isAutofillSupported ?: false

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Autofill Configuration", style = MaterialTheme.typography.titleLarge)
            
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (isEnabled) MaterialTheme.colorScheme.primaryContainer 
                                     else MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (isEnabled) "AutoFill Pro is ACTIVE" else "AutoFill Pro is INACTIVE",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = if (isEnabled) "The service is ready to fill your forms." 
                               else "You need to enable AutoFill Pro in system settings to use this app's core features.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            if (!isSupported) {
                Text(
                    "Autofill is not supported on this device or Android version.",
                    color = MaterialTheme.colorScheme.error
                )
            }

            Button(
                onClick = {
                    val intent = Intent(Settings.ACTION_REQUEST_SET_AUTOFILL_SERVICE).apply {
                        data = android.net.Uri.parse("package:com.example.formfiller")
                    }
                    try {
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        // Fallback to general autofill settings
                        context.startActivity(Intent("android.settings.AUTOFILL_SETTINGS"))
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Enable Autofill Service")
            }

            Divider()

            Text("How to use:", style = MaterialTheme.typography.titleSmall)
            Text("1. Click the button above to open System Settings.")
            Text("2. Select 'AutoFill Pro' as your preferred Autofill Service.")
            Text("3. Create a profile in this app with your details.")
            Text("4. Open any app or website and tap on a form field.")
            Text("5. Choose your profile from the dropdown to fill the data instantly!")
        }
    }
}
