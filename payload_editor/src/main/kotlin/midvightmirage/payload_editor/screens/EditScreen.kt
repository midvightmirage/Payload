package midvightmirage.payload_editor.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import midvightmirage.payload_editor.PayloadEditor.getPacksDir
import java.io.File

private fun getPackAndFolder(): Pair<String, PackInfo.Pack> {
    val packFolder = currentlyEditing.value!!
    val pack = packMap[packFolder]!!.pack
    return packFolder to pack
}

private data class FileRow(val file: File, val depth: Int, val isDir: Boolean)

private fun visibleRows(dir: File, expanded: Set<File>, depth: Int = 0): List<FileRow> =
    dir.listFiles().orEmpty()
        .sortedWith(compareBy<File> { !it.isDirectory }.thenBy { it.name.lowercase() })
        .flatMap { file ->
            val row = FileRow(file, depth, file.isDirectory)
            if (row.isDir && file in expanded) {
                listOf(row) + visibleRows(file, expanded, depth + 1)
            } else {
                listOf(row)
            }
        }

@Composable
fun FileSystem(
    root: File,
    selected: File?,
    onSelect: (File) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember(root) { mutableStateOf(emptySet<File>()) }
    val rows = remember(root, expanded) { visibleRows(root, expanded) }

    Card(modifier) {
        LazyColumn(Modifier.fillMaxSize().padding(8.dp)) {
            items(rows, key = { it.file.path }) { (file, depth, isDir) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(28.dp)
                        .background(
                            if (file == selected) MaterialTheme.colorScheme.secondaryContainer
                            else Color.Transparent
                        )
                        .clickable {
                            if (!isDir) onSelect(file)
                            else expanded = if (file in expanded) expanded - file else expanded + file
                        }
                        .padding(start = (depth * 12).dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (isDir) {
                        Icon(
                            if (file in expanded) Icons.Default.KeyboardArrowDown
                            else Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    } else {
                        Spacer(Modifier.width(16.dp))
                    }
                    Icon(
                        if (isDir) Icons.Default.Folder else Icons.Default.Description,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        file.name,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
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
    val [folder, _] = getPackAndFolder()
    var selectedFile by remember(folder) { mutableStateOf<File?>(null) }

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
                },
            verticalArrangement = Arrangement.spacedBy(0.dp)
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

            Column(
                modifier = Modifier
                    .fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                FileSystem(
                    root = getPacksDir().resolve(folder).toFile(),
                    selected = selectedFile,
                    onSelect = { selectedFile = it },
                    modifier = Modifier.padding(16.dp, 0.dp, 16.dp, 16.dp).width(200.dp).fillMaxHeight()
                )
            }
        }
    }

    return "Editing \"$folder\""
}