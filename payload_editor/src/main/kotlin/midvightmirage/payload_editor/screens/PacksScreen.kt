package midvightmirage.payload_editor.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.WindowState
import dev.vicart.compose.material.symbols.MaterialSymbol
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import midvightmirage.payload.client.handler.PackInfo
import midvightmirage.payload_editor.MissingNo
import midvightmirage.payload_editor.PayloadEditor.getPacksDir
import midvightmirage.payload_editor.PayloadEditor.gson
import midvightmirage.payload_editor.PayloadEditor.packMap
import midvightmirage.payload_editor.PayloadEditor.reload
import midvightmirage.payload_editor.PayloadEditor.translate
import midvightmirage.payload_editor.dialogs.CreatePackDialog
import java.io.File
import kotlin.io.path.absolutePathString
import kotlin.io.path.exists
import kotlin.properties.Delegates

class ButtonInfo(
    val text: String,
    val icon: String,
    val square: Boolean = false,
    val menu: (@Composable ColumnScope.(close: () -> Unit) -> Unit)? = null,
    val onClick: () -> Unit = {}
) {
    constructor(
        translation: () -> String,
        icon: String,
        square: Boolean = false,
        menu: (@Composable ColumnScope.(close: () -> Unit) -> Unit)? = null,
        onClick: () -> Unit = {}
    ) : this(
        text = translate(translation.invoke()),
        icon = icon,
        square = square,
        menu = menu,
        onClick = onClick
    )
}

@Composable
private fun PackCard(mode: String, index: Int, scale: Float = 1.0f) {
    val pack = packMap.toList()[index].second.pack

    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()

    Box(
        modifier = Modifier.hoverable(interactionSource) // this was missing
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (mode != "agenda") {
                Image(
                    imageVector = MissingNo.Texture,
                    contentDescription = null,
                    modifier = Modifier.size((scale * 75).dp)
                )
            }

            if (mode != "grid") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height((scale * 75).dp)
                ) {
                    if (mode == "agenda") {
                        Image(
                            imageVector = MissingNo.Texture,
                            contentDescription = null,
                            contentScale = ContentScale.FillBounds,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Column(
                            modifier = Modifier.padding((12 * scale).dp, (8 * scale).dp)
                        ) {
                            Text(
                                pack.name ?: "Unnamed",
                                fontSize = (16 * scale).sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                pack.description ?: "",
                                fontSize = (12 * scale).sp,
                                color = Color.Gray,
                                lineHeight = 14.sp
                            )
                        }
                    }
                }
            }
        }

        // Operation icons, drawn over the content
        // Operation icons, drawn over the content
        AnimatedVisibility(
            visible = isHovered,
            modifier = Modifier.align(Alignment.BottomEnd), // align goes here now, not on the Row
            enter = fadeIn(tween(durationMillis = 150)),
            exit = fadeOut(tween(durationMillis = 150))
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy((-16).dp),
            ) {
                IconButton(onClick = {}) {
                    Icon(Icons.Default.Edit, contentDescription = null)
                }
                IconButton(onClick = {}) {
                    Icon(Icons.Default.Delete, contentDescription = null)
                }
            }
        }
    }
}

@Composable
private fun BottomButton(data: ButtonInfo) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        Button(
            modifier = Modifier
                .width(if (data.square) 80.dp else 185.dp)
                .height(80.dp),
            onClick = {
                data.onClick()
                if (data.menu != null) expanded = true
            },
            contentPadding = PaddingValues(horizontal = 12.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                MaterialSymbol.Outlined(
                    icon = data.icon,
                    size = 40.dp,
                    modifier = Modifier
                        .align(if (data.square) Alignment.Center else Alignment.CenterStart)
                        .offset(x = (if (data.square) 0 else 5).dp)
                )

                if (!data.square)
                    Text(
                        modifier = Modifier.offset(x = 20.dp),
                        text = data.text,
                        fontSize = 24.sp,
                        textAlign = TextAlign.Center
                    )
            }
        }

        // The menu lives in the Box (anchored to the button), not inside the Button's content
        data.menu?.let { menu ->
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                menu { expanded = false }
            }
        }
    }
}

private fun convertIcon(icon: ImageVector): @Composable (() -> Unit) {
    return {
        Icon(icon, contentDescription = null)
    }
}

@Composable
fun PacksScreen(
    windowState: WindowState,
    scope: CoroutineScope,
    focusManager: FocusManager,
    drawerState: DrawerState,
    exitApplication: () -> Unit,
) {
    val packScale by remember { derivedStateOf { (windowState.size.height / 720.dp) * 1.15f } }

    val searchBarState = rememberSearchBarState()
    val textFieldState = remember { TextFieldState() }

    var viewMode by remember { mutableStateOf("list") }
    var showCreateDialog by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .semantics { isTraversalGroup = true }
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) {
                    scope.launch {
                        searchBarState.animateToCollapsed()
                    }
                    focusManager.clearFocus()
                }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { scope.launch { drawerState.open() } }) {
                    Icon(Icons.Default.Menu, contentDescription = "Menu")
                }

                Text(
                    text = "Payload Editor",
                    modifier = Modifier.padding(start = 8.dp),
                    style = MaterialTheme.typography.titleMedium
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    SearchBar(
                        modifier = Modifier.semantics { traversalIndex = 0f },
                        state = searchBarState,
                        inputField = {
                            SearchBarDefaults.InputField(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp), // search bar height
                                searchBarState = searchBarState,
                                textFieldState = textFieldState,
                                onSearch = {
                                    // Handle search
                                },
                                placeholder = { Text(translate("search")) },
                                leadingIcon = convertIcon(Icons.Default.Search),
                                trailingIcon = {
                                    if (textFieldState.text.isNotEmpty()) {
                                        IconButton(
                                            onClick = { textFieldState.edit { replace(0, length, "") } }
                                        ) {
                                            Icon(Icons.Default.Close, contentDescription = "Clear search")
                                        }
                                    }
                                }
                            )
                        }
                    )
                }

                IconButton(onClick = { showCreateDialog = true }) {
                    MaterialSymbol.Outlined(
                        icon = "new_window",
                        size = 24.dp
                    )
                }

                IconButton(onClick = { reload() }) {
                    MaterialSymbol.Outlined(
                        icon = "refresh",
                        size = 24.dp
                    )
                }

                IconButton(onClick = { }) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit")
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
            }

            var packColumns by Delegates.notNull<Int>()

            packColumns = when (viewMode) {
                "grid" -> 11
                "agenda" -> 7
                else -> 3
            }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.TopCenter
            ) {
                val contentWidth = minOf(maxWidth, (1000 * packScale).dp)

                val columns = if (viewMode == "agenda") 7 else 3
                // 24.dp is the side padding; the extra 1.dp stops rounding from wrapping a column early
                val itemWidth = (contentWidth - 24.dp - 12.dp * (columns - 1) - 1.dp) / columns

                FlowRow(
                    modifier = Modifier
                        .width(contentWidth)
                        .fillMaxHeight()
                        .clipToBounds()
                        .verticalScroll(rememberScrollState())
                        .padding(start = 12.dp, top = 12.dp, end = 12.dp, bottom = 100.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    repeat(packMap.size) { index ->
                        // grid items keep their natural size, the others get a column width
                        Box(if (viewMode == "grid") Modifier else Modifier.width(itemWidth)) {
                            PackCard(viewMode, index, packScale)
                        }
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(10.dp),
            contentAlignment = Alignment.BottomCenter,
        ) {
            LazyRow(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(0.dp)
                    .clipToBounds(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val list: Array<ButtonInfo> = arrayOf(
                    ButtonInfo(
                        text = "View",
                        icon = when (viewMode) {
                            "list" -> "view_list"
                            "grid" -> "grid_view"
                            "agenda" -> "view_agenda"
                            else -> "view_list"
                        },
                        square = true,
                        menu = { close ->
                            DropdownMenuItem(
                                text = { Text(translate("view.list")) },
                                leadingIcon = { MaterialSymbol.Outlined(icon = "view_list", size = 24.dp) },
                                onClick = { viewMode = "list"; close() }
                            )
                            DropdownMenuItem(
                                text = { Text(translate("view.grid")) },
                                leadingIcon = { MaterialSymbol.Outlined(icon = "grid_view", size = 24.dp) },
                                onClick = { viewMode = "grid"; close() }
                            )
                            DropdownMenuItem(
                                text = { Text(translate("view.agenda")) },
                                leadingIcon = { MaterialSymbol.Outlined(icon = "view_agenda", size = 24.dp) },
                                onClick = { viewMode = "agenda"; close() }
                            )
                        }
                    ),
                    ButtonInfo(
                        translation = { "footer.create" },
                        icon = "new_window",
                        onClick = { showCreateDialog = true }
                    ),
                    ButtonInfo(
                        translation = { "footer.refresh" },
                        icon = "refresh"
                    ) { reload() },
                    ButtonInfo(
                        translation = { "footer.exit" },
                        icon = "exit_to_app"
                    ) {
                        exitApplication()
                    }
                )

                items(list.size) { i ->
                    val data = list[i]
                    BottomButton(data)
                }
            }
        }

        if (showCreateDialog) {
            CreatePackDialog(
                onDismiss = { showCreateDialog = false },
                onCreate = { name, desc, id, ver ->
                    val packsDir = getPacksDir()
                    val packFolderName = name.replace(" ", "")
                    if (packsDir.resolve(packFolderName).exists()) {
                        return@CreatePackDialog
                    }
                    val packInfo = PackInfo()
                    packInfo.pack = PackInfo.Pack()
                    packInfo.pack.id = id
                    packInfo.pack.name = name
                    packInfo.pack.description = desc
                    packInfo.pack.version = ver
                    val packJsonFile = File(
                        packsDir.resolve(packFolderName).resolve("pack.json")
                            .absolutePathString()
                    )
                    packJsonFile.parentFile?.mkdirs()
                    packJsonFile.writeText(gson.toJson(packInfo))
                    // create the pack here
                }
            )
        }
    }
}