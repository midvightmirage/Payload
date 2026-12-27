package midvightmirage.payload_editor.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.WindowState
import kotlinx.coroutines.CoroutineScope
import midvightmirage.payload.client.handler.PackInfo
import midvightmirage.payload_editor.PayloadEditor.currentlyEditing
import midvightmirage.payload_editor.PayloadEditor.packMap
import midvightmirage.payload_editor.PayloadEditor.translate
import midvightmirage.payload_editor.util.AppFunction
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.automirrored.outlined.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.style.TextOverflow
import midvightmirage.payload_editor.PayloadEditor.getPacksDir
import midvightmirage.payload_editor.util.CodeField
import midvightmirage.payload_editor.util.Language
import java.io.File
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.sp
import midvightmirage.payload_editor.util.ActionCard
import androidx.compose.ui.input.key.key as pressedKey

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
    var selectedDir by remember(root) { mutableStateOf<File?>(null) }
    var refresh by remember(root) { mutableStateOf(0) }
    var creatingFolder by remember(root) { mutableStateOf<Boolean?>(null) } // null = no dialog
    val rows = remember(root, expanded, refresh) { visibleRows(root, expanded) }
    val targetDir = selectedDir ?: selected?.parentFile ?: root

    Card(modifier) {
        Column(Modifier.fillMaxSize().padding(8.dp)) {
            Row(
                Modifier.fillMaxWidth().height(30.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    root.name,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).clickable { selectedDir = root },
                )
                IconButton(onClick = { creatingFolder = false }, modifier = Modifier.size(30.dp)) {
                    Icon(
                        Icons.AutoMirrored.Outlined.NoteAdd,
                        contentDescription = "New File",
                        modifier = Modifier.size(22.dp),
                    )
                }
                IconButton(onClick = { creatingFolder = true }, modifier = Modifier.size(30.dp)) {
                    Icon(
                        Icons.Outlined.CreateNewFolder,
                        contentDescription = "New Folder",
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
            LazyColumn(Modifier.fillMaxSize()) {
                items(rows, key = { it.file.path }) { (file, depth, isDir) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(28.dp)
                            .background(
                                if (file == (selectedDir ?: selected)) MaterialTheme.colorScheme.secondaryContainer
                                else Color.Transparent
                            )
                            .clickable {
                                if (isDir) {
                                    selectedDir = file
                                    expanded = if (file in expanded) expanded - file else expanded + file
                                } else {
                                    selectedDir = null
                                    onSelect(file)
                                }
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

    creatingFolder?.let { isFolder ->
        NewEntryDialog(
            parent = targetDir,
            isFolder = isFolder,
            onDismiss = { creatingFolder = null },
            onCreated = { created ->
                creatingFolder = null
                // Open every folder leading to the new entry
                expanded = expanded + generateSequence(created.parentFile) { it.parentFile }
                    .takeWhile { it != root }
                refresh++
                if (isFolder) {
                    selectedDir = created
                } else {
                    selectedDir = null
                    onSelect(created)
                }
            },
        )
    }
}

@Composable
private fun NewEntryDialog(
    parent: File,
    isFolder: Boolean,
    onDismiss: () -> Unit,
    onCreated: (File) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val focusRequester = remember { FocusRequester() }

    fun create() {
        val trimmed = name.trim()
        val file = File(parent, trimmed)
        error = when {
            trimmed.isEmpty() || trimmed == "." || trimmed == ".." -> "Enter a name"
            '/' in trimmed || '\\' in trimmed -> "Names can't contain slashes"
            file.exists() -> "That name already exists"
            else -> {
                val ok = runCatching {
                    if (isFolder) file.mkdir() else file.createNewFile()
                }.getOrDefault(false)
                if (ok) {
                    onCreated(file)
                    null
                } else "Couldn't create it"
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isFolder) "New folder" else "New file") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it; error = null },
                label = { Text("Name in ${parent.name}") },
                singleLine = true,
                isError = error != null,
                supportingText = error?.let { message -> { Text(message) } },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { create() }),
                modifier = Modifier.focusRequester(focusRequester),
            )
            LaunchedEffect(Unit) { focusRequester.requestFocus() }
        },
        confirmButton = { TextButton(onClick = { create() }) { Text("Create") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

private class EditorTab(val file: File, text: String, private val lineEnding: String) {
    val state = TextFieldState(text, TextRange.Zero)
    val language = when (file.extension.lowercase()) {
        "json", "mcmeta" -> Language.JSON
        "kt" -> Language.KOTLIN
        "mcfunction" -> Language.MCFUNCTION
        else -> Language.PLAIN
    }

    private var savedText by mutableStateOf(text)
    val isModified by derivedStateOf { !state.text.contentEquals(savedText) }

    fun save() {
        val text = state.text.toString()
        runCatching { file.writeText(text.replace("\n", lineEnding)) }
            .onSuccess { savedText = text }
            .onFailure { it.printStackTrace() } // the star stays if saving fails
    }
}

// Returns null for unreadable or binary files (images, sounds, etc.)
private fun loadTab(file: File): EditorTab? {
    val bytes = runCatching { file.readBytes() }.getOrNull() ?: return null
    if (bytes.any { it == 0.toByte() }) return null
    val raw = bytes.decodeToString()
    val lineEnding = if ("\r\n" in raw) "\r\n" else "\n"
    return EditorTab(file, raw.replace("\r\n", "\n"), lineEnding)
}

@Composable
private fun TabBar(
    tabs: List<EditorTab>,
    active: File?,
    onSelect: (File) -> Unit,
    onClose: (File) -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(40.dp)
            .background(CardDefaults.cardColors().disabledContainerColor)
            .horizontalScroll(rememberScrollState())
    ) {
        tabs.forEach { tab ->
            Row(
                modifier = Modifier
                    .fillMaxHeight()
                    .background(
                        if (tab.file == active) MaterialTheme.colorScheme.secondaryContainer
                        else Color.Transparent
                    )
                    .clickable { onSelect(tab.file) }
                    .padding(start = 12.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    if (tab.isModified) "${tab.file.name} *" else tab.file.name,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                )
                Spacer(Modifier.width(8.dp))
                Icon(
                    Icons.Default.Close,
                    contentDescription = "Close ${tab.file.name}",
                    modifier = Modifier.size(16.dp).clickable { onClose(tab.file) },
                )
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
    val tabs = remember(folder) { mutableStateListOf<EditorTab>() }
    var activeFile by remember(folder) { mutableStateOf<File?>(null) }

    fun openFile(file: File) {
        if (tabs.none { it.file == file }) {
            tabs.add(loadTab(file) ?: return)
        }
        activeFile = file
    }

    fun closeFile(file: File) {
        val index = tabs.indexOfFirst { it.file == file }
        if (index < 0) return
        tabs.removeAt(index)
        if (activeFile == file) {
            activeFile = (tabs.getOrNull(index) ?: tabs.lastOrNull())?.file
        }
    }

    val activeTab = tabs.find { it.file == activeFile }

    Box(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .semantics { isTraversalGroup = true }
                .pointerInput(focusManager) {
                    detectTapGestures { focusManager.clearFocus() }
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

                IconButton(
                    onClick = { activeTab?.save() },
                    enabled = activeTab?.isModified == true,
                ) {
                    Icon(Icons.Default.Save, contentDescription = "Save")
                }

                rightHeaderSide()
            }

            Row(
                modifier = Modifier
                    .fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                FileSystem(
                    root = getPacksDir().resolve(folder).toFile(),
                    selected = activeFile,
                    onSelect = { openFile(it) },
                    modifier = Modifier.padding(16.dp, 0.dp, 8.dp, 16.dp).width(200.dp).fillMaxHeight()
                )
                Card(Modifier.padding(8.dp, 0.dp, 16.dp, 16.dp).fillMaxSize()) {
                    Column(Modifier.fillMaxSize().onPreviewKeyEvent { event ->
                        val isSave = event.type == KeyEventType.KeyDown &&
                                (event.isCtrlPressed || event.isMetaPressed) &&
                                event.pressedKey == Key.S
                        if (isSave) tabs.find { it.file == activeFile }?.save()
                        isSave
                    }) {
                        TabBar(tabs, activeFile, onSelect = { activeFile = it }, onClose = { closeFile(it) })

                        tabs.find { it.file == activeFile }?.let { tab ->
                            key(tab.file) {
                                Row(Modifier.fillMaxSize()) {
                                    val packDir = getPacksDir().resolve(folder).toFile()
                                    val parentPath = tab.file.parentFile.relativeTo(packDir).invariantSeparatorsPath

                                    if (listOf("data/blocks", "data/items", "data/tabs").any { parentPath.startsWith(it) } &&
                                        tab.language == Language.JSON
                                    ) {
                                        ActionCard(tab.state, parentPath, Modifier.weight(1f).fillMaxHeight())
                                    }
                                    CodeField(tab.state, tab.language, Modifier.weight(1f).fillMaxHeight())
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    return translate("editing", folder)
}