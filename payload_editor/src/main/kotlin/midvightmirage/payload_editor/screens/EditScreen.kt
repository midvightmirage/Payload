package midvightmirage.payload_editor.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.WindowState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import midvightmirage.payload.client.handler.PackInfo
import midvightmirage.payload_editor.PayloadEditor.currentlyEditing
import midvightmirage.payload_editor.PayloadEditor.packMap
import midvightmirage.payload_editor.util.AppFunction

private fun getPackAndFolder(): Pair<String, PackInfo.Pack> {
    val packFolder = currentlyEditing.value!!
    val pack = packMap[packFolder]!!.pack
    return packFolder to pack
}

@Composable
fun EditScreen(
    windowState: WindowState,
    scope: CoroutineScope,
    focusManager: FocusManager,
    exitApplication: () -> Unit,

    leftHeaderSide: @Composable () -> Unit,
    rightHeaderSide: @Composable () -> Unit,

    action: MutableState<AppFunction?>
): String {
    val [folder, pack] = getPackAndFolder()

    Box(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .semantics { isTraversalGroup = true }
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() },
                ) {
                    scope.launch {

                    }
                    focusManager.clearFocus()
                }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                leftHeaderSide()

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {

                }

                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(IconButtonDefaults.smallContainerSize())
                        .alpha(0.38f)
                        .semantics { disabled() },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Default.Save, contentDescription = "Save")
                }

                rightHeaderSide()
            }
        }
    }

    return "Editing \"$folder\""
}