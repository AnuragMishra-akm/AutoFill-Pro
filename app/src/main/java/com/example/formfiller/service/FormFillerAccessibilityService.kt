package com.example.formfiller.service

import android.accessibilityservice.AccessibilityService
import android.graphics.Rect
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.util.Log
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import androidx.core.content.ContextCompat
import com.example.formfiller.domain.repository.ProfileRepository
import com.example.formfiller.util.FieldMatcher
import com.example.formfiller.util.SecurityManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import javax.inject.Inject

@AndroidEntryPoint
class FormFillerAccessibilityService : AccessibilityService() {

    @Inject
    lateinit var repository: ProfileRepository

    private lateinit var overlayManager: OverlayManager
    private lateinit var securityManager: SecurityManager
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private val authReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val result = intent?.getIntExtra("result_code", 0)
            val profileId = intent?.getStringExtra("profile_id")
            Log.d("FormFiller", "Auth result received: $result, profileId: $profileId")
            if (result == 1 && profileId != null) { // Auth Success
                fillAllFields(profileId)
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        overlayManager = OverlayManager(this)
        securityManager = SecurityManager(this)
        
        val filter = IntentFilter("com.example.formfiller.AUTH_RESULT")
        ContextCompat.registerReceiver(this, authReceiver, filter, ContextCompat.RECEIVER_EXPORTED)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        val node = event.source
        
        when (event.eventType) {
            AccessibilityEvent.TYPE_VIEW_FOCUSED -> {
                if (node != null) handleNodeFocused(node)
            }
            AccessibilityEvent.TYPE_VIEW_CLICKED -> {
                // If the user clicks an editable field that didn't get focus event
                if (node != null && (node.isEditable || node.className?.contains("EditText") == true)) {
                    handleNodeFocused(node)
                }
            }
        }
    }

    private fun handleNodeFocused(node: AccessibilityNodeInfo) {
        if (node.className?.contains("EditText") == true || node.isEditable) {
            val fieldType = FieldMatcher.match(node)
            if (fieldType != FieldMatcher.FieldType.UNKNOWN) {
                val rect = Rect()
                node.getBoundsInScreen(rect)
                
                // Position it to the right of the field, slightly inside
                overlayManager.showFillButton(rect.right - 100, rect.top + (rect.height() / 4)) {
                    Log.d("FormFiller", "Fill button clicked")
                    val intent = Intent(this, com.example.formfiller.ui.AuthActivity::class.java).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    startActivity(intent)
                }
            } else {
                overlayManager.hide()
            }
        } else {
            overlayManager.hide()
        }
    }

    private fun fillAllFields(profileId: String) {
        serviceScope.launch {
            try {
                val profiles = repository.getProfiles().first()
                val profile = profiles.find { it.id == profileId } ?: return@launch

                val rootNode = rootInActiveWindow ?: return@launch
                val editableNodes = mutableListOf<AccessibilityNodeInfo>()
                findEditableNodes(rootNode, editableNodes)

                Log.d("FormFiller", "Found ${editableNodes.size} editable nodes to fill with profile: ${profile.profileName}")

                editableNodes.forEach { node ->
                    val type = FieldMatcher.match(node)
                    if (type != FieldMatcher.FieldType.UNKNOWN) {
                        val value = FieldMatcher.getValueForType(profile, type)
                        if (value != null) {
                            val arguments = android.os.Bundle()
                            arguments.putCharSequence(
                                AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,
                                value
                            )
                            node.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, arguments)
                        }
                    }
                }
                overlayManager.hide()
            } catch (e: Exception) {
                Log.e("FormFiller", "Error during fillAllFields", e)
            }
        }
    }

    private fun findEditableNodes(root: AccessibilityNodeInfo?, list: MutableList<AccessibilityNodeInfo>) {
        if (root == null) return
        
        if (root.isEditable || root.className?.contains("EditText") == true) {
            list.add(AccessibilityNodeInfo.obtain(root))
        }
        
        for (i in 0 until root.childCount) {
            val child = root.getChild(i)
            if (child != null) {
                findEditableNodes(child, list)
                child.recycle()
            }
        }
    }

    override fun onInterrupt() {
        overlayManager.hide()
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(authReceiver)
        overlayManager.destroy()
        serviceScope.cancel()
    }
}
