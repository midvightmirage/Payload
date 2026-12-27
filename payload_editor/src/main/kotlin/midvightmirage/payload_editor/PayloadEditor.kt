package midvightmirage.payload_editor

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

import androidx.compose.ui.awt.*
import androidx.compose.ui.semantics.semantics
import midvightmirage.payload_editor.system.*

import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.internal.KComposableFunction7
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.window.rememberWindowState

import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.window.WindowPosition
import kotlinx.coroutines.launch

import androidx.compose.ui.draw.*
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.*
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.window.WindowState
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import kotlinx.coroutines.CoroutineScope
import midvightmirage.payload.client.handler.PackInfo
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.client.resources.language.I18n
import java.nio.file.Path
import kotlin.io.path.exists
import kotlin.io.path.isDirectory
import kotlin.io.path.listDirectoryEntries


import midvightmirage.payload_editor.screens.*
import midvightmirage.payload_editor.util.AppFunction
import midvightmirage.payload_editor.util.ValidScreen
import midvightmirage.payload_editor.util.functions.*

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

object PayloadEditor {
    @JvmField
    /// Fallback, placeholder translations
    var translations = mapOf(
        "search" to "Search",

        "view.list"   to "List",
        "view.grid"   to "Grid",
        "view.agenda" to "Agenda",

        "footer.create"  to "Create",
        "footer.refresh" to "Refresh",
        "footer.exit"    to "Exit",

        "create"                          to "Create Pack",
        "create.pack_id"                  to "Pack ID",
        "create.pack_id.tooltip"          to "e.g. \"example_pack\"",
        "create.pack_id.error"            to "Pack ID contains invalid characters or is empty.",
        "create.pack_id.default"          to "example_pack",
        "create.pack_name"                to "Pack Name",
        "create.pack_name.tooltip"        to "e.g. \"Example Pack\"",
        "create.pack_name.error"          to "Pack Name can't be empty.",
        "create.pack_name.default"        to "Example Pack",
        "create.pack_description"         to "Pack Description",
        "create.pack_description.tooltip" to "Type in the description of your mod",
        "create.pack_description.error"   to "Pack Description can't be empty",
        "create.pack_version"             to "Pack Version",
        "create.pack_version.tooltip"     to "e.g. \"1.0.0\"",

        "editing" to "Editing \"%s\""
    )

    fun convertIcon(icon: ImageVector): @Composable (() -> Unit) {
        return {
            Icon(icon, contentDescription = null)
        }
    }

    fun translate(id: String, vararg args: Any): String {
        val key = "payload_editor.$id"

        try {
            val translated = I18n.get(key, *args)
            if (translated != key) return translated
        } catch (_: Exception) {
            // fall back to the built-in translations
        }

        return translations.getOrDefault(id, key).format(*args)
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

    fun getPacksDir(): Path {
        lateinit var gameDir: Path
        try {
            gameDir = FabricLoader.getInstance().gameDir
        } catch (_: Exception) {
            gameDir = Path.of("run/")
        }
        return gameDir.resolve("payload/packs/")
    }

    val gson: Gson = GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create()

    @Volatile
    private var running = false

    private var composeWindow: ComposeWindow? = null

    var packMap: MutableMap<String, PackInfo> = mutableMapOf()
    lateinit var currentlyEditing: MutableState<String?>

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

    private lateinit var selectedElement: MutableState<String>
    private lateinit var currentScreen: MutableState<ValidScreen>

    @Suppress("UNCHECKED_CAST")
    private fun parseAppFunction(action: AppFunction?) {
        if (action is MultiAppFunction) {
            for (f in action.functions) {
                parseAppFunction(f)
            }
            return
        }
        if (action is SwitchSelectedElementFunction) {
            selectedElement.value = action.newValue
            return
        }
        if (action is SwitchScreenFunction) {
            currentScreen.value = action.screen as KComposableFunction7<WindowState, CoroutineScope, FocusManager, () -> Unit, @Composable () -> Unit, @Composable () -> Unit, MutableState<AppFunction?>, String?>
            return
        }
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
            composeWindow = LocalAwtWindow.current as ComposeWindow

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

                    val drawerState = rememberDrawerState(DrawerValue.Closed)

                    val action: MutableState<AppFunction?> = remember { mutableStateOf(null) }
                    currentScreen = remember { mutableStateOf(::PacksScreen) }

                    val additionalTitle: MutableState<String?> = remember { mutableStateOf(null) }

                    selectedElement = remember { mutableStateOf("packs") }

                    currentlyEditing = remember { mutableStateOf(null) }

                    LaunchedEffect(isDarkMode) {
                        WindowsDwm.setDarkMode(composeWindow!!, isDarkMode)
                    }

                    ModalNavigationDrawer(
                        drawerState = drawerState,
                        drawerContent = {
                            ModalDrawerSheet {
                                Text(
                                    "Payload Editor" + (
                                            if (additionalTitle.value != null) " - ${additionalTitle.value}" else ""
                                    ),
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
                                        selected = selectedElement.value == "editor",
                                        enabled = currentlyEditing.value != null,
                                        onClick = {
                                            scope.launch {
                                                if (selectedElement.value == "packs") {
                                                    action.value = SwitchScreenAndElementFunction(
                                                        ::EditScreen,
                                                        "editor"
                                                    )
                                                }
                                                drawerState.close()
                                            }
                                        }
                                    )
                                    DrawerItem(
                                        label = "Packs",
                                        icon = Icons.Default.Folder,
                                        selected = selectedElement.value == "packs",
                                        onClick = {
                                            scope.launch {
                                                if (selectedElement.value == "editor") {
                                                    action.value = SwitchScreenAndElementFunction(
                                                        ::PacksScreen,
                                                        "packs"
                                                    )
                                                }
                                                drawerState.close()
                                            }
                                        }
                                    )
                                    DrawerItem(
                                        label = "Settings",
                                        icon = Icons.Default.Settings,
                                        selected = false,
                                        enabled = false,
                                        onClick = { scope.launch { drawerState.close() } }
                                    )
                                }
                            }
                        }
                    ) {
                        additionalTitle.value = currentScreen.value(
                            windowState,
                            scope,
                            focusManager,
                            ::exitApplication,
                            {
                                IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                    Icon(Icons.Default.Menu, contentDescription = "Menu")
                                }

                                Text(
                                    text = "Payload Editor" + (if (additionalTitle.value != null) " - ${additionalTitle.value}" else ""),
                                    modifier = Modifier.padding(start = 8.dp),
                                    style = MaterialTheme.typography.titleMedium
                                )
                            },
                            {},
                            action
                        )

                        composeWindow!!.title = "Payload Editor" + (if (additionalTitle.value != null) " - ${additionalTitle.value}" else "")

                        if (action.value != null) {
                            parseAppFunction(action.value)
                            action.value = null
                        }
                    }
                }
            }
        }
    }
}