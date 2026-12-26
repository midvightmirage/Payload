package midvightmirage.payload_editor.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.window.WindowState
import kotlinx.coroutines.CoroutineScope

typealias ValidScreen = @Composable (
    windowState: WindowState,
    scope: CoroutineScope,
    focusManager: FocusManager,
    exitApplication: () -> Unit,

    leftHeaderSide: @Composable () -> Unit,
    rightHeaderSide: @Composable () -> Unit,

    action: MutableState<AppFunction?>
) -> String?