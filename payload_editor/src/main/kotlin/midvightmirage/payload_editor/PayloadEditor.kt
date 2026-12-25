package midvightmirage.payload_editor

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

import androidx.compose.ui.awt.ComposeWindow
import androidx.compose.ui.awt.LocalAwtWindow
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import midvightmirage.payload_editor.system.WindowsDwm
import midvightmirage.payload_editor.system.WindowsTheme

import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.window.rememberWindowState

import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.lazy.*
import androidx.compose.ui.window.WindowPosition
import kotlinx.coroutines.launch

import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import dev.vicart.compose.material.symbols.MaterialSymbol
import midvightmirage.payload.client.handler.PackInfo
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.client.resources.language.I18n
import java.io.File
import java.nio.file.Path
import kotlin.io.path.absolutePathString
import kotlin.io.path.exists
import kotlin.io.path.isDirectory
import kotlin.io.path.listDirectoryEntries
import kotlin.properties.Delegates

import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

/*
* Views:
* - View List
* - Grid View
* - View Agenda
*/

object MissingNo {
    private val Black = SolidColor(Color(0xFF000000))
    private val Magenta = SolidColor(Color(0xFFF800F8))

    val Texture: ImageVector by lazy {
        ImageVector.Builder(
            name = "MissingNo",
            defaultWidth = 64.dp,
            defaultHeight = 64.dp,
            viewportWidth = 16f,
            viewportHeight = 16f,
        ).apply {
            // Black base covering everything (avoids hairline seams between quadrants)
            path(fill = Black) {
                moveTo(0f, 0f)
                horizontalLineTo(16f)
                verticalLineTo(16f)
                horizontalLineTo(0f)
                close()
            }
            // Magenta: top-right and bottom-left quadrants
            path(fill = Magenta) {
                moveTo(8f, 0f)
                horizontalLineTo(16f)
                verticalLineTo(8f)
                horizontalLineTo(8f)
                close()

                moveTo(0f, 8f)
                horizontalLineTo(8f)
                verticalLineTo(16f)
                horizontalLineTo(0f)
                close()
            }
        }.build()
    }
}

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
        text = PayloadEditor.translate(translation.invoke()),
        icon = icon,
        square = square,
        menu = menu,
        onClick = onClick
    )
}

object PayloadEditor {
    @JvmField
    var translations = mapOf(
        "search" to "Search",

        "view.list" to "List",
        "view.grid" to "Grid",
        "view.agenda" to "Agenda",

        "footer.create" to "Create",
        "footer.refresh" to "Refresh",
        "footer.exit" to "Exit",

        "create" to "Create Pack",
        "create.pack_id" to "Pack ID",
        "create.pack_id.tooltip" to "e.g. \"example_pack\"",
        "create.pack_id.error" to "Pack ID contains invalid characters or is empty.",
        "create.pack_id.default" to "example_pack",
        "create.pack_name" to "Pack Name",
        "create.pack_name.tooltip" to "e.g. \"Example Pack\"",
        "create.pack_name.error" to "Pack Name can't be empty.",
        "create.pack_name.default" to "Example Pack"
    )

    private fun convertIcon(icon: ImageVector): @Composable (() -> Unit) {
        return {
            Icon(icon, contentDescription = null)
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

    fun translate(id: String, vararg args: Any): String {
        val fakeTranslated = translations.getOrDefault(
            id,
            "payload_editor.$id"
        ).format(args)
        try {
            val translated = I18n.get("payload_editor.$id", args)
            if (translated == "payload_editor.$id") {
                return fakeTranslated
            }
            return translated
        } catch (_: Exception) {
            return fakeTranslated
        }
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
    private fun CreatePackDialog(
        onDismiss: () -> Unit,
        onCreate: (name: String, description: String, id: String, version: String) -> Unit
    ) {
        var name by remember { mutableStateOf(
            translate("create.pack_name.default")
        ) }
        var description by remember { mutableStateOf(
            "Example description.\nReplace this and type stuff about your pack"
        ) }
        var id by remember { mutableStateOf(
            translate("create.pack_id.default")
        ) }
        var version by remember { mutableStateOf(
            "1.0.0"
        ) }
        var showNameError by remember { mutableStateOf(false) }
        var showDescriptionError by remember { mutableStateOf(false) }
        var showIdError by remember { mutableStateOf(false) }

        val idSupport = Regex("^[a-z0-9_.\\-/]+$")

        fun submit() {
            showNameError = name.isBlank()
            showDescriptionError = description.isBlank()
            showIdError = !idSupport.matches(id)

            if (!showNameError && !showDescriptionError && !showIdError) {
                onCreate(name.trim(), description.trim(), id.trim(), version.trim())
                onDismiss()
            }
        }

        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(translate("create")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = id,
                        onValueChange = {
                            id = it
                            if (idSupport.matches(id)) showIdError = false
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
                        label = { Text("Pack Description") },
                        placeholder = { Text("Type in the description of your mod") },
                        isError = showDescriptionError,
                        supportingText = {
                            if (showDescriptionError) Text("Pack description can't be empty")
                        },
                        minLines = 4,
                        maxLines = 8,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = version,
                        onValueChange = { version = it },
                        label = { Text("Pack Version") },
                        placeholder = { Text("e.g. \"1.0.0\"") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { submit() }) {
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        )
    }

    @Composable
    private fun DrawerItem(
        label: String,
        icon: ImageVector,
        selected: Boolean = false,
        enabled: Boolean = true,
        onClick: () -> Unit
    ) {
        if (enabled) {
            NavigationDrawerItem(
                label = { Text(label) },
                icon = { Icon(icon, contentDescription = null) },
                selected = selected,
                onClick = onClick,
                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
            )
        } else {
            // Same look as NavigationDrawerItem, but with no click handling, hover or ripple
            Row(
                modifier = Modifier
                    .padding(NavigationDrawerItemDefaults.ItemPadding)
                    .fillMaxWidth()
                    .height(56.dp)
                    .alpha(0.38f)
                    .semantics { disabled() }
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(icon, contentDescription = null)
                Spacer(Modifier.width(12.dp))
                Text(label, style = MaterialTheme.typography.labelLarge)
            }
        }
    }

    private fun getPacksDir(): Path {
        lateinit var gameDir: Path
        try {
            gameDir = FabricLoader.getInstance().gameDir
        } catch (_: Exception) {
            gameDir = Path.of("run/")
        }
        return gameDir.resolve("payload/packs/")
    }

    val gson: Gson = GsonBuilder().setPrettyPrinting().create()

    @Volatile
    private var running = false

    var composeWindow: ComposeWindow? = null

    var packMap: MutableMap<String, PackInfo> = mutableMapOf()

    fun reload() {
        val packs = getPacksDir()
            .listDirectoryEntries()
            .filter { it.isDirectory() }

        packMap.clear()

        for (packPath in packs) {
            val packInfoPath = packPath.resolve("pack.json")
            if (!packInfoPath.exists()) continue

            val packInfoFile = packInfoPath.toFile()

            val packFolderName = packPath.fileName.toString()
            val packInfo = gson.fromJson(packInfoFile.bufferedReader(), PackInfo::class.java)

            packMap[packFolderName] = packInfo
        }

    }

    @JvmStatic
    fun launch() {
        synchronized(this) {
            if (running) {
                // Already open, just bring it to the front
                composeWindow?.let { w -> java.awt.EventQueue.invokeLater { w.toFront() } }
                return
            }
            running = true
        }

        Thread({
            try {
                runApplication()
            } catch (t: Throwable) {
                t.printStackTrace()
            } finally {
                composeWindow = null
                running = false
            }
        }, "PayloadEditor").apply { isDaemon = true }.start()
    }

    @OptIn(ExperimentalComposeUiApi::class)
    fun runApplication() = application(exitProcessOnExit = false) {
        reload()

        val isDarkMode = remember { WindowsTheme.isDarkMode() }

        val windowState = rememberWindowState(
            width = 1280.dp,
            height = 720.dp,
            position = WindowPosition.Aligned(Alignment.Center)
        )

        Window(
            onCloseRequest = ::exitApplication,
            title = "Payload Editor",
            state = windowState
        ) {
            val packScale by remember { derivedStateOf { (windowState.size.height / 720.dp) * 1.15f } }

            composeWindow = LocalAwtWindow.current as ComposeWindow

            LaunchedEffect(isDarkMode) {
                WindowsDwm.setDarkMode(composeWindow!!, isDarkMode)
            }

            MaterialTheme(
                colorScheme = if (isDarkMode) {
                    darkColorScheme()
                } else {
                    lightColorScheme()
                }
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                    contentColor = MaterialTheme.colorScheme.onBackground
                ) {
                    val scope = rememberCoroutineScope()
                    val focusManager = LocalFocusManager.current

                    val searchBarState = rememberSearchBarState()
                    val textFieldState = remember { TextFieldState() }

                    var viewMode by remember { mutableStateOf("list") }

                    var showCreateDialog by remember { mutableStateOf(false) }

                    val drawerState = rememberDrawerState(DrawerValue.Closed)

                    ModalNavigationDrawer(
                        drawerState = drawerState,
                        drawerContent = {
                            ModalDrawerSheet {
                                Text(
                                    "Payload Editor",
                                    modifier = Modifier.padding(16.dp),
                                    style = MaterialTheme.typography.titleMedium
                                )
                                HorizontalDivider()

                                Spacer(Modifier.height(16.dp))

                                Column (
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    DrawerItem(
                                        label = "Editor",
                                        icon = Icons.Default.Edit,
                                        enabled = false,
                                        onClick = {}
                                    )
                                    DrawerItem(
                                        label = "Packs",
                                        icon = Icons.Default.Folder,
                                        selected = true,
                                        onClick = { scope.launch { drawerState.close() } }
                                    )
                                    DrawerItem(
                                        label = "Settings",
                                        icon = Icons.Default.Settings,
                                        selected = false,
                                        onClick = { scope.launch { drawerState.close() } }
                                    )
                                }
                            }
                        }
                    ) {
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
                }
            }
        }
    }
}