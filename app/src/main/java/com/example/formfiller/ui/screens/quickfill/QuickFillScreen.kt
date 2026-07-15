package com.example.formfiller.ui.screens.quickfill

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.formfiller.domain.model.Profile
import com.example.formfiller.ui.screens.profile.ProfileViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickFillScreen(
    viewModel: ProfileViewModel,
    onBack: () -> Unit
) {
    val profiles by viewModel.profiles.collectAsState()
    var selectedProfile by remember { mutableStateOf<Profile?>(null) }
    val context = LocalContext.current

    LaunchedEffect(profiles) {
        if (selectedProfile == null && profiles.isNotEmpty()) {
            selectedProfile = profiles.first()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Quick Fill (Copy-Paste)") },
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
                .padding(16.dp)
        ) {
            if (profiles.isEmpty()) {
                Text("No profiles available. Create one first.")
            } else {
                // Profile Switcher
                ScrollableTabRow(
                    selectedTabIndex = profiles.indexOf(selectedProfile).coerceAtLeast(0),
                    edgePadding = 0.dp,
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    profiles.forEach { profile ->
                        Tab(
                            selected = selectedProfile?.id == profile.id,
                            onClick = { selectedProfile = profile },
                            text = { Text(profile.profileName) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                selectedProfile?.let { profile ->
                    val displayFields = listOf(
                        "Full Name" to profile.fullName,
                        "Email" to profile.email,
                        "Phone" to profile.phone,
                        "Address" to "${profile.houseNo}, ${profile.street}, ${profile.city}, ${profile.pincode}",
                        "Aadhaar" to profile.aadhaar,
                        "PAN" to profile.pan,
                        "Bank A/C" to profile.bankAccount,
                        "IFSC" to profile.ifsc
                    ).filter { it.second.isNotBlank() }

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(displayFields) { (label, value) ->
                            QuickFillItem(label = label, value = value) {
                                copyToClipboard(context, label, value)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuickFillItem(label: String, value: String, onCopy: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onCopy
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = label, style = MaterialTheme.typography.labelMedium)
                Text(text = value, style = MaterialTheme.typography.bodyLarge)
            }
            Icon(Icons.Default.ContentCopy, contentDescription = "Copy")
        }
    }
}

private fun copyToClipboard(context: Context, label: String, value: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText(label, value)
    clipboard.setPrimaryClip(clip)
    Toast.makeText(context, "$label copied to clipboard", Toast.LENGTH_SHORT).show()
}
