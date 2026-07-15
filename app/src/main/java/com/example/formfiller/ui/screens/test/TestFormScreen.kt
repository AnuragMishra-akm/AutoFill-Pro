package com.example.formfiller.ui.screens.test

import android.view.View
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import android.widget.EditText
import android.widget.LinearLayout
import androidx.compose.ui.autofill.AutofillNode
import androidx.compose.ui.autofill.AutofillType
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalAutofill
import androidx.compose.ui.platform.LocalAutofillTree

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TestFormScreen(onBack: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Test Autofill") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    "Use this screen to test if the Autofill Service is working. " +
                    "Make sure to enable 'AutoFill Pro' in your device settings first.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            item {
                Text("Compose TextFields (Manual Autofill Setup):", style = MaterialTheme.typography.titleMedium)
            }

            // Compose TextField for Name
            item {
                val autofillTree = LocalAutofillTree.current
                val nameNode = remember {
                    AutofillNode(
                        autofillTypes = listOf(AutofillType.PersonFullName),
                        onFill = { name = it }
                    )
                }
                
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name (Compose)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .onGloballyPositioned { nameNode.boundingBox = it.boundsInWindow() }
                        .onFocusChanged { focusState ->
                            if (focusState.isFocused) {
                                autofillTree.children[nameNode.id] = nameNode
                            } else {
                                autofillTree.children.remove(nameNode.id)
                            }
                        }
                )
            }

            // Compose TextField for Email
            item {
                val autofillTree = LocalAutofillTree.current
                val emailNode = remember {
                    AutofillNode(
                        autofillTypes = listOf(AutofillType.EmailAddress),
                        onFill = { email = it }
                    )
                }

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email (Compose)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .onGloballyPositioned { emailNode.boundingBox = it.boundsInWindow() }
                        .onFocusChanged { focusState ->
                            if (focusState.isFocused) {
                                autofillTree.children[emailNode.id] = emailNode
                            } else {
                                autofillTree.children.remove(emailNode.id)
                            }
                        }
                )
            }

            item { Divider() }
            item { Text("Native Android Views (Auto-detected):", style = MaterialTheme.typography.titleMedium) }

            // Using AndroidView to embed native EditTexts
            item {
                AndroidView(
                    factory = { context ->
                        LinearLayout(context).apply {
                            orientation = LinearLayout.VERTICAL
                            layoutParams = LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                            )

                            addView(EditText(context).apply {
                                hint = "Full Name"
                                setAutofillHints(View.AUTOFILL_HINT_NAME)
                                importantForAutofill = View.IMPORTANT_FOR_AUTOFILL_YES
                            })

                            addView(EditText(context).apply {
                                hint = "Email Address"
                                setAutofillHints(View.AUTOFILL_HINT_EMAIL_ADDRESS)
                                importantForAutofill = View.IMPORTANT_FOR_AUTOFILL_YES
                            })

                            addView(EditText(context).apply {
                                hint = "Phone Number"
                                setAutofillHints(View.AUTOFILL_HINT_PHONE)
                                importantForAutofill = View.IMPORTANT_FOR_AUTOFILL_YES
                            })
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            
            item {
                Button(onClick = { /* Submit logic */ }, modifier = Modifier.fillMaxWidth()) {
                    Text("Submit Test Form")
                }
            }
        }
    }
}
