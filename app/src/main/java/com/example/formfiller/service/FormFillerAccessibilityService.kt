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
    
    private var lastFocusedNodeId: String? = null
    private var scanJob: Job? = null

    private val authReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val result = intent?.getIntExtra("result_code", 0)
            val profileId = intent?.getStringExtra("profile_id")
            if (result == 1 && profileId != null) {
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
        when (event.eventType) {
            AccessibilityEvent.TYPE_VIEW_FOCUSED, AccessibilityEvent.TYPE_VIEW_CLICKED -> {
                event.source?.let {
                    handleNodeFocused(it)
                    it.recycle()
                }
            }
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED, AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED -> {
                // Debounce content changes to avoid blinking and overhead
                scanJob?.cancel()
                scanJob = serviceScope.launch {
                    delay(300)
                    val root = rootInActiveWindow ?: return@launch
                    val focusedNode = root.findFocus(AccessibilityNodeInfo.FOCUS_INPUT)
                    if (focusedNode != null) {
                        handleNodeFocused(focusedNode)
                        focusedNode.recycle()
                    }
                    root.recycle()
                }
            }
        }
    }

    private fun handleNodeFocused(node: AccessibilityNodeInfo) {
        // Broaden input detection for WebViews (Google Forms)
        val isInput = node.isEditable || 
                     node.className?.contains("EditText") == true || 
                     (node.isFocusable && (node.className?.contains("android.view.View") == true || node.className?.contains("android.webkit.WebView") == true))

        if (isInput) {
            val fieldType = FieldMatcher.match(node)
            if (fieldType != FieldMatcher.FieldType.UNKNOWN) {
                val rect = Rect()
                node.getBoundsInScreen(rect)
                
                if (rect.width() > 0 && rect.height() > 0) {
                    val nodeId = "${node.packageName}_${rect.left}_${rect.top}"
                    if (nodeId == lastFocusedNodeId) return

                    overlayManager.showFillButton(rect.right - 80, rect.top + (rect.height() / 4)) {
                        val intent = Intent(this, com.example.formfiller.ui.AuthActivity::class.java).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        startActivity(intent)
                    }
                    lastFocusedNodeId = nodeId
                    return
                }
            }
        }
    }

    private fun fillAllFields(profileId: String) {
        serviceScope.launch {
            try {
                val profiles = repository.getProfiles().first()
                val profile = profiles.find { it.id == profileId } ?: return@launch

                val editableNodes = mutableListOf<AccessibilityNodeInfo>()
                rootInActiveWindow?.let {
                    findEditableNodes(it, editableNodes)
                    it.recycle()
                }

                Log.d("FormFiller", "Found ${editableNodes.size} editable nodes to fill")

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
                            val success = node.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, arguments)
                            if (!success) {
                                node.performAction(AccessibilityNodeInfo.ACTION_PASTE, arguments)
                            }
                        }
                    }
                    node.recycle()
                }
                overlayManager.hide()
                lastFocusedNodeId = null
            } catch (e: Exception) {
                Log.e("FormFiller", "Error during fillAllFields", e)
            }
        }
    }

    private fun findEditableNodes(root: AccessibilityNodeInfo?, list: MutableList<AccessibilityNodeInfo>) {
        if (root == null) return
        
        val isInput = root.isEditable || 
                     root.className?.contains("EditText") == true || 
                     (root.isFocusable && root.className?.contains("android.view.View") == true)
        
        if (isInput) {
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
        lastFocusedNodeId = null
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(authReceiver)
        overlayManager.destroy()
        serviceScope.cancel()
    }
}
