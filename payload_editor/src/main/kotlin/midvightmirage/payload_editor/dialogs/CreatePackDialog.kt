
package midvightmirage.payload_editor.dialogs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import midvightmirage.payload_editor.PayloadEditor.translate

@Composable
fun CreatePackDialog(
    onDismiss: () -> Unit,
    onCreate: (name: String, description: String, id: String, version: String) -> Unit
) {
    var name by remember {
        mutableStateOf(translate("create.pack_name.default"))
    }

    var description by remember {
        mutableStateOf("Example description.\nReplace this and type stuff about your pack")
    }

    var id by remember {
        mutableStateOf(translate("create.pack_id.default"))
    }

    var version by remember {
        mutableStateOf("1.0.0")
    }

    var showNameError by remember { mutableStateOf(false) }
    var showDescriptionError by remember { mutableStateOf(false) }
    var showIdError by remember { mutableStateOf(false) }

    val idSupport = Regex("^[a-z0-9_.\\-/]+$")

    fun submit() {
        showNameError = name.isBlank()
        showDescriptionError = description.isBlank()
        showIdError = !idSupport.matches(id.trim())

        if (!showNameError && !showDescriptionError && !showIdError) {
            onCreate(
                name.trim(),
                description.trim(),
                id.trim(),
                version.trim()
            )
            onDismiss()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(translate("create"))
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = id,
                    onValueChange = {
                        id = it
                        if (idSupport.matches(it.trim())) showIdError = false
                    },
                    label = { Text(translate("create.pack_id")) },
                    placeholder = { Text(translate("create.pack_id.tooltip")) },
                    isError = showIdError,
                    supportingText = {
                        if (showIdError) Text(translate("create.pack_id.error"))
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        if (it.isNotBlank()) showNameError = false
                    },
                    label = { Text(translate("create.pack_name")) },
                    placeholder = { Text(translate("create.pack_name.tooltip")) },
                    singleLine = true,
                    isError = showNameError,
                    supportingText = {
                        if (showNameError) Text(translate("create.pack_name.error"))
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = {
                        description = it
                        if (it.isNotBlank()) showDescriptionError = false
                    },
                    label = { Text(translate("create.pack_description")) },
                    placeholder = { Text(translate("create.pack_description.tooltip")) },
                    isError = showDescriptionError,
                    supportingText = {
                        if (showDescriptionError) Text(translate("create.pack_description.error"))
                    },
                    minLines = 4,
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = version,
                    onValueChange = { version = it },
                    label = { Text(translate("create.pack_version")) },
                    placeholder = { Text(translate("create.pack_version.tooltip")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = ::submit) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
