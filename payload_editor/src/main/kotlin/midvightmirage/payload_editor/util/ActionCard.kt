package midvightmirage.payload_editor.util

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.gson.*
import com.mojang.serialization.JsonOps
import kotlinx.coroutines.flow.drop
import net.minecraft.network.chat.ComponentSerialization

private val BG = Color(0xFF1B1B1B)
private val INPUT = Color(0xFF242424)
private val LABEL = Color(0xFF383838)
private val BORDER = Color(0xFF4D4D4D)
private val FG = Color(0xFFDDDDDD)
private val ACTIVE = Color(0xFF3B728A)
private val ADD = Color(0xFF3F7D4A)
private val REMOVE = Color(0xFF8F3838)
private val ERROR = Color(0xFFFF7B72)
private val SHAPE = RoundedCornerShape(5.dp)
private val STYLE = TextStyle(color = FG, fontSize = 13.sp)

private val json5 = GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create()

// ---------- JSON ----------

private fun parseObject(text: String): JsonObject? =
    if (text.isBlank()) JsonObject()
    else runCatching { JsonParser.parseString(text) as? JsonObject }.getOrNull()

private fun regenerateJson(state: TextFieldState, key: String, value: JsonElement?) {
    val root = parseObject(state.text.toString()) ?: return
    if (value == null) root.remove(key) else root.add(key, value)
    state.setTextAndPlaceCursorAtEnd(json5.toJson(root))
}

private fun JsonElement?.string() = (this as? JsonPrimitive)?.asString.orEmpty()

// ---------- Component validation ----------

// False in tests or previews where Minecraft isn't available
private val codecAvailable by lazy {
    runCatching {
        ComponentSerialization.CODEC.parse(JsonOps.INSTANCE, JsonPrimitive("x")).result().isPresent
    }.getOrDefault(false)
}

private fun componentError(value: JsonElement): String? {
    if (!codecAvailable) return basicComponentError(value)
    val result = ComponentSerialization.CODEC.parse(JsonOps.INSTANCE, value)
    return if (result.result().isPresent) null
    else result.error().map { it.message() }.orElse("Invalid component")
}

private fun basicComponentError(value: JsonElement): String? = when (value) {
    is JsonPrimitive -> if (value.isString) null else "Expected text"
    is JsonArray ->
        if (value.isEmpty) "List can't be empty"
        else value.firstNotNullOfOrNull { basicComponentError(it) }
    is JsonObject -> {
        val contentKeys = listOf("text", "translate", "keybind", "score", "selector", "nbt")
        when {
            contentKeys.none { value.has(it) } -> "Needs one of: ${contentKeys.joinToString()}"
            listOf("text", "translate", "keybind", "selector", "color").any {
                val v = value.get(it)
                v != null && !(v is JsonPrimitive && v.isString)
            } -> "Expected a string value"
            listOf("bold", "italic").any {
                val v = value.get(it)
                v != null && !(v is JsonPrimitive && v.isBoolean)
            } -> "bold and italic must be true or false"
            else -> value.get("extra")?.let { basicComponentError(it) }
        }
    }
    else -> "Invalid component"
}

// ---------- Widgets ----------

@Composable
private fun Button(text: String, color: Color = LABEL, onClick: () -> Unit) {
    Box(
        Modifier.height(30.dp).clip(SHAPE).background(color).border(1.dp, BORDER, SHAPE)
            .clickable(onClick = onClick).padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center,
    ) { Text(text, style = STYLE) }
}

@Composable
private fun Node(label: String, content: @Composable RowScope.() -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.height(30.dp).background(LABEL).border(1.dp, BORDER).padding(horizontal = 10.dp),
            contentAlignment = Alignment.Center,
        ) { Text(label, style = STYLE) }
        content()
    }
}

@Composable
private fun Input(value: String, modifier: Modifier = Modifier, onChange: (String) -> Unit) {
    val state = rememberTextFieldState(value)
    val currentValue by rememberUpdatedState(value)
    val currentChange by rememberUpdatedState(onChange)

    LaunchedEffect(value) {
        if (state.text.toString() != value) state.setTextAndPlaceCursorAtEnd(value)
    }
    LaunchedEffect(state) {
        snapshotFlow { state.text.toString() }.drop(1)
            .collect { if (it != currentValue) currentChange(it) }
    }

    BasicTextField(
        state = state,
        textStyle = STYLE,
        cursorBrush = SolidColor(FG),
        lineLimits = TextFieldLineLimits.SingleLine,
        modifier = modifier.height(30.dp).background(INPUT).border(1.dp, BORDER)
            .padding(horizontal = 8.dp, vertical = 6.dp),
    )
}

@Composable
private fun Toggle(value: Boolean?, onChange: (Boolean?) -> Unit) {
    listOf(false, true).forEach { option ->
        Button(if (option) "True" else "False", if (value == option) ACTIVE else INPUT) {
            onChange(if (value == option) null else option) // click again to unset
        }
    }
}

@Composable
private fun JsonBox(current: JsonElement?, validate: (JsonElement) -> String?, onChange: (JsonElement?) -> Unit) {
    fun parse(text: String): JsonElement? {
        if (text.isBlank()) return null
        val value = JsonParser.parseString(text)
        validate(value)?.let { throw IllegalArgumentException(it) }
        return value
    }
    fun format(value: JsonElement?) = value?.let(json5::toJson).orEmpty()

    val state = rememberTextFieldState(format(current))
    val latest by rememberUpdatedState(current)
    val change by rememberUpdatedState(onChange)

    LaunchedEffect(current) {
        val same = runCatching { parse(state.text.toString()) == current }.getOrDefault(false)
        if (!same) state.setTextAndPlaceCursorAtEnd(format(current))
    }
    LaunchedEffect(state) {
        snapshotFlow { state.text.toString() }.drop(1).collect { text ->
            runCatching { parse(text) }.onSuccess { if (it != latest) change(it) }
        }
    }

    val error = runCatching { parse(state.text.toString()) }.exceptionOrNull()

    BasicTextField(
        state = state,
        textStyle = STYLE,
        cursorBrush = SolidColor(FG),
        lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = 4, maxHeightInLines = 12),
        modifier = Modifier.fillMaxWidth().background(INPUT)
            .border(1.dp, if (error != null) ERROR else BORDER).padding(8.dp),
    )
    error?.let { Text(it.message ?: "Invalid JSON", color = ERROR, fontSize = 12.sp) }
}

@Composable
private fun ComponentEditor(value: JsonElement?, onChange: (JsonElement?) -> Unit) {
    val obj = value as? JsonObject
    val simple = value == null || (value is JsonPrimitive && value.isString) ||
            (obj != null && (obj.has("text") || obj.has("translate")) &&
                    obj.keySet().all { it in setOf("type", "text", "translate", "color", "bold", "italic") })
    var raw by remember { mutableStateOf(!simple) }

    val key = if (obj?.has("translate") == true) "translate" else "text"
    val content = if (obj != null) obj.get(key).string() else value.string()

    fun build(newKey: String, text: String, styleKey: String? = null, styleValue: JsonElement? = null) {
        val result = obj?.deepCopy() ?: JsonObject()
        listOf("type", "text", "translate").forEach { result.remove(it) }
        result.addProperty(newKey, text)
        if (styleKey != null) {
            if (styleValue == null) result.remove(styleKey) else result.add(styleKey, styleValue)
        }
        val plain = newKey == "text" && result.size() == 1
        onChange(if (plain) JsonPrimitive(text) else result)
    }

    Node("Title") {
        Button("Text", if (!raw && key == "text") ACTIVE else INPUT) {
            if (simple) { raw = false; build("text", content) }
        }
        Button("Translate", if (!raw && key == "translate") ACTIVE else INPUT) {
            if (simple) { raw = false; build("type", "translatable"); build("translate", content) }
        }
        Button("JSON", if (raw || !simple) ACTIVE else INPUT) { raw = true }
    }

    Column(
        Modifier.padding(start = 14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (raw || !simple) {
            JsonBox(value, ::componentError, onChange)
        } else {
            Node(if (key == "text") "Text" else "Key") {
                Input(content, Modifier.weight(1f)) { build(key, it) }
            }
            Node("Color") {
                Input(obj?.get("color").string(), Modifier.weight(1f)) {
                    build(key, content, "color", if (it.isEmpty()) null else JsonPrimitive(it))
                }
            }
            listOf("bold", "italic").forEach { style ->
                Node(style.replaceFirstChar { it.uppercase() }) {
                    Toggle((obj?.get(style) as? JsonPrimitive)?.asBoolean) {
                        build(key, content, style, it?.let(::JsonPrimitive))
                    }
                }
            }
            value?.let(::componentError)?.let { Text(it, color = ERROR, fontSize = 12.sp) }
        }
    }
}

@Composable
private fun StringList(label: String, current: JsonArray?, onChange: (JsonElement?) -> Unit) {
    val array = current ?: JsonArray()

    Node(label) {
        Button("+", ADD) { onChange(array.deepCopy().apply { add("") }) }
    }
    Column(
        Modifier.padding(start = 14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        array.forEachIndexed { index, item ->
            Row {
                Button("✕", REMOVE) {
                    val copy = array.deepCopy().apply { remove(index) }
                    onChange(if (copy.isEmpty) null else copy)
                }
                if (item is JsonPrimitive) {
                    Input(item.asString, Modifier.weight(1f)) {
                        onChange(array.deepCopy().apply { set(index, JsonPrimitive(it)) })
                    }
                } else {
                    Text(item.toString(), style = STYLE, modifier = Modifier.padding(6.dp))
                }
            }
        }
    }
}

// ---------- Card ----------

@Composable
fun ActionCard(state: TextFieldState, path: String, modifier: Modifier = Modifier) {
    val root = parseObject(state.text.toString())

    Column(
        modifier.background(BG).verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (root == null) {
            Text("Fix the JSON to use this form", color = ERROR)
            return@Column
        }

        fun set(key: String, value: JsonElement?) = regenerateJson(state, key, value)

        @Composable
        fun field(key: String, label: String) = Node(label) {
            Input(root.get(key).string(), Modifier.weight(1f)) {
                set(key, if (it.isEmpty()) null else JsonPrimitive(it))
            }
        }

        @Composable
        fun properties() {
            Node("Properties") {}
            JsonBox(
                root.get("properties"),
                { if (it is JsonObject) null else "Expected an object" },
                { set("properties", it) },
            )
        }

        field("id", "ID")

        when {
            path.startsWith("data/blocks/types") -> properties()
            path.startsWith("data/blocks") -> {
                Node("With Item") {
                    Toggle((root.get("withItem") as? JsonPrimitive)?.asBoolean) {
                        set("withItem", it?.let(::JsonPrimitive))
                    }
                }
                field("type", "Type")
                properties()
            }
            path.startsWith("data/items") -> properties()
            path.startsWith("data/tabs") -> {
                ComponentEditor(root.get("title")) { set("title", it) }
                field("icon", "Icon")
                StringList("Display Items", root.get("displayItems") as? JsonArray) {
                    set("displayItems", it)
                }
            }
        }
    }
}