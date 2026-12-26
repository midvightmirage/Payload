package midvightmirage.payload_editor.util.functions

import midvightmirage.payload_editor.util.ValidScreen

class SwitchScreenAndElementFunction(val screen: ValidScreen, element: String) : MultiAppFunction(listOf(
    SwitchSelectedElementFunction(element),
    SwitchScreenFunction(screen)
)) {
}