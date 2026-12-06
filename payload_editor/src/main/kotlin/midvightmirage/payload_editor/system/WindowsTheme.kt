package midvightmirage.payload_editor.system

import com.sun.jna.platform.win32.Advapi32Util
import com.sun.jna.platform.win32.WinReg

object WindowsTheme {
    private const val REGISTRY_PATH =
        "Software\\Microsoft\\Windows\\CurrentVersion\\Themes\\Personalize"

    fun isDarkMode(): Boolean {
        return try {
            Advapi32Util.registryGetIntValue(
                WinReg.HKEY_CURRENT_USER,
                REGISTRY_PATH,
                "AppsUseLightTheme"
            ) == 0
        } catch (_: Exception) {
            false
        }
    }
}