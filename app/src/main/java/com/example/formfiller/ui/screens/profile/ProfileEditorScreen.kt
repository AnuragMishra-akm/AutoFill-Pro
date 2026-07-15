package com.example.formfiller.ui.screens.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.formfiller.domain.model.Profile

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileEditorScreen(
    viewModel: ProfileViewModel,
    profileId: String?,
    onBack: () -> Unit
) {
    LaunchedEffect(profileId) {
        viewModel.selectProfile(profileId)
    }

    val profileState by viewModel.currentProfile.collectAsState()
    val profile = profileState ?: return

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (profileId == null) "New Profile" else "Edit Profile") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        viewModel.saveProfile()
                        onBack()
                    }) {
                        Icon(Icons.Default.Check, contentDescription = "Save")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { SectionHeader("Basic Information") }
            item {
                OutlinedTextField(
                    value = profile.profileName,
                    onValueChange = { viewModel.updateProfile(profile.copy(profileName = it)) },
                    label = { Text("Profile Name (e.g. Job App)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                OutlinedTextField(
                    value = profile.fullName,
                    onValueChange = { viewModel.updateProfile(profile.copy(fullName = it)) },
                    label = { Text("Full Name") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                OutlinedTextField(
                    value = profile.email,
                    onValueChange = { viewModel.updateProfile(profile.copy(email = it)) },
                    label = { Text("Email") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                OutlinedTextField(
                    value = profile.phone,
                    onValueChange = { viewModel.updateProfile(profile.copy(phone = it)) },
                    label = { Text("Phone") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                OutlinedTextField(
                    value = profile.dob,
                    onValueChange = { viewModel.updateProfile(profile.copy(dob = it)) },
                    label = { Text("Date of Birth (DD-MM-YYYY)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item { SectionHeader("Address") }
            item {
                OutlinedTextField(
                    value = profile.houseNo,
                    onValueChange = { viewModel.updateProfile(profile.copy(houseNo = it)) },
                    label = { Text("House/Flat No") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                OutlinedTextField(
                    value = profile.street,
                    onValueChange = { viewModel.updateProfile(profile.copy(street = it)) },
                    label = { Text("Street/Locality") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                OutlinedTextField(
                    value = profile.city,
                    onValueChange = { viewModel.updateProfile(profile.copy(city = it)) },
                    label = { Text("City") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                OutlinedTextField(
                    value = profile.pincode,
                    onValueChange = { viewModel.updateProfile(profile.copy(pincode = it)) },
                    label = { Text("Pincode") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item { SectionHeader("Sensitive Data") }
            item {
                OutlinedTextField(
                    value = profile.aadhaar,
                    onValueChange = { viewModel.updateProfile(profile.copy(aadhaar = it)) },
                    label = { Text("Aadhaar Number") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                OutlinedTextField(
                    value = profile.pan,
                    onValueChange = { viewModel.updateProfile(profile.copy(pan = it)) },
                    label = { Text("PAN Card") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item { SectionHeader("Custom Fields") }
            items(profile.customFields.size) { index ->
                val field = profile.customFields[index]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = field.label,
                        onValueChange = { viewModel.updateCustomField(index, it, field.value) },
                        label = { Text("Label (e.g. CGPA)") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = field.value,
                        onValueChange = { viewModel.updateCustomField(index, field.label, it) },
                        label = { Text("Value") },
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { viewModel.removeCustomField(index) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Remove")
                    }
                }
            }
            item {
                TextButton(onClick = { viewModel.addCustomField() }) {
                    Text("+ Add Custom Field")
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
            item {
                Button(
                    onClick = {
                        viewModel.saveProfile()
                        onBack()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save Profile")
                }
            }
        }
    }
}

@Composable
fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(vertical = 8.dp)
    )
}
