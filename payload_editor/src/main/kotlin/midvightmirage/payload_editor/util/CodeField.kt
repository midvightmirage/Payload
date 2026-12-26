package midvightmirage.payload_editor.util

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalScrollbarStyle
import androidx.compose.foundation.VerticalScrollbar
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.rememberScrollbarAdapter
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val STRING = Color(0xFF6A8759)
private val NUMBER = Color(0xFF6897BB)
private val KEYWORD = Color(0xFFCC7832)
private val COMMENT = Color(0xFF808080)
private val KEY = Color(0xFF9876AA)

private const val QUOTED = """"(?:\\.|[^"\\\n])*""""
private const val NUM = """-?\b\d+(?:\.\d+)?[bslfdBSLFD]?\b"""

// Order matters: the first rule that matches at a position wins.
// Use only non-capturing groups (?: ) inside patterns.
enum class Language(vararg val rules: Pair<String, Color>) {
    PLAIN,
    JSON(
        "$QUOTED(?=\\s*:)" to KEY,
        QUOTED to STRING,
        NUM to NUMBER,
        """\b(?:true|false|null)\b""" to KEYWORD,
    ),
    KOTLIN(
        """//.*|/\*[\s\S]*?\*/""" to COMMENT,
        QUOTED to STRING,
        """\b(?:val|var|fun|class|object|if|else|when|for|while|return|import|package|private|true|false|null)\b""" to KEYWORD,
        NUM to NUMBER,
    ),
    MCFUNCTION(
        """^[ \t]*#.*""" to COMMENT,
        QUOTED to STRING,
        """^[ \t]*/?[a-z_]+""" to KEYWORD,
        """@[aeprsn]\b""" to KEY,
        NUM to NUMBER,
    );

    private val regex: Regex? =
        if (rules.isEmpty()) null
        else Regex(rules.joinToString("|") { "(${it.first})" }, RegexOption.MULTILINE)

    fun highlight(buffer: TextFieldBuffer) {
        regex?.findAll(buffer.asCharSequence())?.forEach { match ->
            val i = rules.indices.first { match.groups[it + 1] != null }
            buffer.addStyle(SpanStyle(color = rules[i].second), match.range.first, match.range.last + 1)
        }
    }
}

@Composable
fun CodeField(
    state: TextFieldState,
    language: Language,
    modifier: Modifier = Modifier,
) {
    val highlighting = remember(language) {
        OutputTransformation { language.highlight(this) }
    }
    val style = TextStyle(
        color = Color(0xFFA9B7C6),
        fontFamily = FontFamily.Monospace,
        fontSize = 14.sp,
    )
    val scrollState = rememberScrollState()
    val measurer = rememberTextMeasurer()
    var layout by remember { mutableStateOf<(() -> TextLayoutResult?)?>(null) }

    Row(modifier.background(Color(0xFF2B2B2B)).padding(8.dp)) {
        Canvas(Modifier.width(48.dp).fillMaxHeight().clipToBounds()) {
            val result = layout?.invoke() ?: return@Canvas
            val text = result.layoutInput.text.text
            var start = 0
            var number = 1

            while (true) {
                val line = result.getLineForOffset(start)
                val top = result.getLineTop(line) - scrollState.value
                if (top > size.height) break

                if (result.getLineBottom(line) - scrollState.value > 0) {
                    val label = measurer.measure(number.toString(), style.copy(color = COMMENT))
                    drawText(label, topLeft = Offset(size.width - label.size.width - 8.dp.toPx(), top))
                }

                val newline = text.indexOf('\n', start)
                if (newline < 0) break
                start = newline + 1
                number++
            }
        }

        BasicTextField(
            state = state,
            modifier = Modifier.weight(1f).fillMaxHeight(),
            textStyle = style,
            lineLimits = TextFieldLineLimits.MultiLine(),
            onTextLayout = { getResult -> layout = getResult },
            scrollState = scrollState,
            cursorBrush = SolidColor(Color.White),
            outputTransformation = highlighting,
        )

        VerticalScrollbar(
            adapter = rememberScrollbarAdapter(scrollState),
            modifier = Modifier.fillMaxHeight().padding(start = 4.dp),
            style = LocalScrollbarStyle.current.copy(
                unhoverColor = Color.White.copy(alpha = 0.25f),
                hoverColor = Color.White.copy(alpha = 0.5f),
            ),
        )
    }
}