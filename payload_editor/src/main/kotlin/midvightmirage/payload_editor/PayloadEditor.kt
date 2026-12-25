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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.window.rememberWindowState

import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.window.WindowPosition
import kotlinx.coroutines.launch

import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.*
import androidx.compose.ui.semantics.disabled
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import midvightmirage.payload.client.handler.PackInfo
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.client.resources.language.I18n
import java.nio.file.Path
import kotlin.io.path.exists
import kotlin.io.path.isDirectory
import kotlin.io.path.listDirectoryEntries


import midvightmirage.payload_editor.screens.*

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
                        PacksScreen(
                            windowState,
                            scope,
                            focusManager,
                            drawerState,
                            ::exitApplication
                        )
                    }
                }
            }
        }
    }
}