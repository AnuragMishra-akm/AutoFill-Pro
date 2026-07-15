package com.example.formfiller.service

import android.service.autofill.AutofillService
import android.service.autofill.Dataset
import android.service.autofill.FillCallback
import android.service.autofill.FillContext
import android.service.autofill.FillRequest
import android.service.autofill.FillResponse
import android.service.autofill.SaveCallback
import android.service.autofill.SaveInfo
import android.service.autofill.SaveRequest
import android.util.Log
import android.view.View
import android.view.autofill.AutofillId
import android.view.autofill.AutofillValue
import android.widget.RemoteViews
import com.example.formfiller.R
import com.example.formfiller.domain.model.Profile
import com.example.formfiller.domain.repository.ProfileRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class AutoFillProService : AutofillService() {

    @Inject
    lateinit var repository: ProfileRepository

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    override fun onFillRequest(
        request: FillRequest,
        cancellationSignal: android.os.CancellationSignal,
        callback: FillCallback
    ) {
        val context = request.fillContexts.last()
        val structure = context.structure
        
        Log.d("AutoFillPro", "onFillRequest triggered")

        serviceScope.launch {
            try {
                val profiles = repository.getProfiles().first()
                Log.d("AutoFillPro", "Profiles in DB: ${profiles.size}")
                
                // Pre-traverse structure to get all relevant nodes once
                val nodes = mutableListOf<android.app.assist.AssistStructure.ViewNode>()
                val windowNodes = (0 until structure.windowNodeCount).map { structure.getWindowNodeAt(it) }
                windowNodes.forEach { windowNode ->
                    traverseNode(windowNode.rootViewNode, nodes)
                }
                Log.d("AutoFillPro", "Traversed nodes count: ${nodes.size}")

                val responseBuilder = FillResponse.Builder()
                var hasDatasets = false

                if (profiles.isNotEmpty()) {
                    profiles.forEach { profile ->
                        val dataset = createDatasetFromNodes(profile, nodes)
                        if (dataset != null) {
                            Log.d("AutoFillPro", "Matching dataset found for profile: ${profile.profileName}")
                            responseBuilder.addDataset(dataset)
                            hasDatasets = true
                        }
                    }
                } else {
                    Log.d("AutoFillPro", "No profiles available to fill")
                }

                // Collect AutofillIds for fields that seem like input fields to enable Save functionality
                val saveableIds = nodes.filter { 
                    it.autofillHints != null || it.hint != null || it.idEntry != null
                }.mapNotNull { it.autofillId }
                Log.d("AutoFillPro", "Saveable IDs count: ${saveableIds.size}")
                
                if (saveableIds.isNotEmpty()) {
                    val saveInfo = SaveInfo.Builder(
                        SaveInfo.SAVE_DATA_TYPE_GENERIC,
                        saveableIds.toTypedArray()
                    ).build()
                    responseBuilder.setSaveInfo(saveInfo)
                }

                if (hasDatasets || saveableIds.isNotEmpty()) {
                    Log.d("AutoFillPro", "Sending FillResponse to system")
                    callback.onSuccess(responseBuilder.build())
                } else {
                    Log.d("AutoFillPro", "Nothing to fill or save, returning null")
                    callback.onSuccess(null)
                }
            } catch (e: Exception) {
                Log.e("AutoFillPro", "Error in onFillRequest: ${e.message}", e)
                callback.onFailure(e.message)
            }
        }
    }

    override fun onSaveRequest(request: SaveRequest, callback: SaveCallback) {
        Log.d("AutoFillPro", "onSaveRequest triggered")
        // Basic implementation for now - success allows system to finish save workflow
        callback.onSuccess()
    }

    private fun createDatasetFromNodes(
        profile: Profile, 
        nodes: List<android.app.assist.AssistStructure.ViewNode>
    ): Dataset? {
        val datasetBuilder = Dataset.Builder()
        var hasMatchedFields = false

        nodes.forEach { node ->
            val autofillId = node.autofillId ?: return@forEach
            val hints = node.autofillHints
            val hintText = node.hint?.lowercase() ?: ""
            val viewId = node.idEntry?.lowercase() ?: ""
            val text = node.text?.toString()?.lowercase() ?: ""
            val contentDesc = node.contentDescription?.toString()?.lowercase() ?: ""

            val value = when {
                hints?.contains(View.AUTOFILL_HINT_NAME) == true || 
                        hintText.contains("name") || viewId.contains("name") || 
                        text.contains("name") || contentDesc.contains("name") -> profile.fullName
                hints?.contains(View.AUTOFILL_HINT_EMAIL_ADDRESS) == true || 
                        hintText.contains("email") || viewId.contains("email") || 
                        text.contains("email") || contentDesc.contains("email") -> profile.email
                hints?.contains(View.AUTOFILL_HINT_PHONE) == true || 
                        hintText.contains("phone") || hintText.contains("mobile") ||
                        text.contains("phone") || contentDesc.contains("phone") -> profile.phone
                hints?.contains(View.AUTOFILL_HINT_POSTAL_ADDRESS) == true || 
                        hintText.contains("address") || text.contains("address") -> 
                    listOfNotNull(profile.houseNo, profile.street, profile.city).joinToString(", ")
                hints?.contains(View.AUTOFILL_HINT_POSTAL_CODE) == true || 
                        hintText.contains("pincode") || hintText.contains("zip") ||
                        text.contains("pincode") || viewId.contains("pincode") -> profile.pincode
                else -> null
            }

            if (!value.isNullOrBlank()) {
                val presentation = RemoteViews(packageName, android.R.layout.simple_list_item_1).apply {
                    setTextViewText(android.R.id.text1, "${profile.profileName}: $value")
                }
                datasetBuilder.setValue(autofillId, AutofillValue.forText(value), presentation)
                hasMatchedFields = true
            }
        }

        return if (hasMatchedFields) datasetBuilder.build() else null
    }

    private fun traverseNode(node: android.app.assist.AssistStructure.ViewNode, nodes: MutableList<android.app.assist.AssistStructure.ViewNode>) {
        nodes.add(node)
        for (i in 0 until node.childCount) {
            traverseNode(node.getChildAt(i), nodes)
        }
    }
}
