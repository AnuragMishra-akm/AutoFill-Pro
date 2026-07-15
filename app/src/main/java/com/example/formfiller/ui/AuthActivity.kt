package com.example.formfiller.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.lifecycleScope
import com.example.formfiller.domain.model.Profile
import com.example.formfiller.domain.repository.ProfileRepository
import com.example.formfiller.ui.theme.FormFillerTheme
import com.example.formfiller.util.SecurityManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class AuthActivity : AppCompatActivity() {

    @Inject
    lateinit var repository: ProfileRepository

    companion object {
        const val AUTH_SUCCESS = 1
        const val AUTH_FAILED = 0
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val securityManager = SecurityManager(this)
        
        if (securityManager.canAuthenticate()) {
            securityManager.authenticate(
                activity = this,
                onSuccess = {
                    checkProfilesAndFinish()
                },
                onError = {
                    sendResult(AUTH_FAILED)
                    finish()
                }
            )
        } else {
            checkProfilesAndFinish()
        }
    }

    private fun checkProfilesAndFinish() {
        lifecycleScope.launch {
            val profiles = repository.getProfiles().first()
            if (profiles.size <= 1) {
                sendResult(AUTH_SUCCESS, profiles.firstOrNull()?.id)
                finish()
            } else {
                showProfileSelection(profiles)
            }
        }
    }

    private fun showProfileSelection(profiles: List<Profile>) {
        setContent {
            FormFillerTheme {
                Dialog(onDismissRequest = { 
                    sendResult(AUTH_FAILED)
                    finish() 
                }) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                "Select Profile",
                                style = MaterialTheme.typography.titleLarge,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )
                            
                            LazyColumn(
                                modifier = Modifier.fillMaxHeight(0.6f).fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(profiles) { profile ->
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                sendResult(AUTH_SUCCESS, profile.id)
                                                finish()
                                            },
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                                        )
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text(profile.profileName, style = MaterialTheme.typography.titleMedium)
                                            Text(profile.fullName, style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            TextButton(onClick = { 
                                sendResult(AUTH_FAILED)
                                finish() 
                            }) {
                                Text("Cancel")
                            }
                        }
                    }
                }
            }
        }
    }

    private fun sendResult(resultCode: Int, profileId: String? = null) {
        val intent = Intent("com.example.formfiller.AUTH_RESULT")
        intent.putExtra("result_code", resultCode)
        profileId?.let { intent.putExtra("profile_id", it) }
        sendBroadcast(intent)
    }
}
