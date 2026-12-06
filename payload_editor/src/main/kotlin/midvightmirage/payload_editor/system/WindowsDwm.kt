package midvightmirage.payload_editor.system

import com.sun.jna.Native
import com.sun.jna.Pointer
import com.sun.jna.win32.StdCallLibrary
import com.sun.jna.ptr.IntByReference

import androidx.compose.ui.awt.ComposeWindow

private interface DwmApi : StdCallLibrary {
    fun DwmSetWindowAttribute(
        hwnd: Pointer,
        attribute: Int,
        value: Pointer,
        size: Int
    ): Int
}

object WindowsDwm {
    private const val DWMWA_USE_IMMERSIVE_DARK_MODE = 20

    private val dwm = Native.load(
        "dwmapi",
        DwmApi::class.java
    )

    fun setDarkMode(window: ComposeWindow, enabled: Boolean) {
        val value = IntByReference(if (enabled) 1 else 0)

        dwm.DwmSetWindowAttribute(
            Pointer.createConstant(window.windowHandle),
            DWMWA_USE_IMMERSIVE_DARK_MODE,
            value.pointer,
            Int.SIZE_BYTES
        )
    }
}