package com.pixel.fotoduzenleyici.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Row1 = listOf("q", "w", "e", "r", "t", "y", "u", "ı", "o", "p", "ğ", "ü")
private val Row2 = listOf("a", "s", "d", "f", "g", "h", "j", "k", "l", "ş", "i")
private val Row3 = listOf("z", "x", "c", "v", "b", "n", "m", "ö", "ç")
private val Numbers = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
private val Symbols = "!\"#$%&'()*+,-./:;<=>?@[\\]^_`{|}~".map { it.toString() }
private val Extra = listOf(
    "★", "♥", "✓", "•", "°", "±", "×", "÷", "₺", "€",
    "←", "↑", "→", "↓", "─", "│", "┌", "┐", "└", "┘",
    "├", "┤", "┬", "┴", "┼"
)

private val UpperMap = mapOf(
    "i" to "İ", "ı" to "I", "ğ" to "Ğ", "ü" to "Ü",
    "ş" to "Ş", "ö" to "Ö", "ç" to "Ç"
)

@Composable
fun PixelKeyboard(
    onKey: (String) -> Unit,
    onBackspace: () -> Unit,
    onNewline: () -> Unit
) {
    var shift by remember { mutableStateOf(false) }
    var page by remember { mutableIntStateOf(0) }

    fun send(base: String) {
        if (shift && base.length == 1) {
            onKey(UpperMap[base] ?: base.uppercase())
        } else {
            onKey(base)
        }
    }

    Column(
        Modifier
            .fillMaxWidth()
            .background(Surface1)
            .padding(6.dp)
    ) {
        if (page == 0) {
            KeyRow(Numbers) { send(it) }
            KeyRow(Row1) { send(it) }
            KeyRow(Row2) { send(it) }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Key("⇧", weight = 1.4f, active = shift) { shift = !shift }
                Box(Modifier.weight(8f)) {
                    KeyRow(Row3) { send(it) }
                }
                Key("⌫", weight = 1.4f) { onBackspace() }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Key("123", weight = 1.4f) { page = 1 }
                Key("boşluk", weight = 5f) { onKey(" ") }
                Key("↵", weight = 1.4f) { onNewline() }
            }
        } else {
            Symbols.chunked(10).forEach { line ->
                KeyRow(line) { onKey(it) }
            }
            Extra.chunked(7).forEach { line ->
                KeyRow(line) { onKey(it) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Key("abc", weight = 1.4f) { page = 0 }
                Key("boşluk", weight = 4f) { onKey(" ") }
                Key("⌫", weight = 1.4f) { onBackspace() }
            }
        }
    }
}

@Composable
private fun KeyRow(keys: List<String>, onKey: (String) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        keys.forEach { key ->
            Key(key, weight = 1f) { onKey(key) }
        }
    }
}

@Composable
private fun RowScope.Key(
    label: String,
    weight: Float = 1f,
    active: Boolean = false,
    onClick: () -> Unit
) {
    Box(
        Modifier
            .weight(weight)
            .height(42.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(if (active) Accent else Surface2)
            .border(1.dp, if (active) Accent else StrokeC, RoundedCornerShape(6.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (active) Color(0xFF04120E) else TextMain,
            fontSize = if (label.length > 1) 11.sp else 15.sp,
            fontFamily = FontFamily.SansSerif
        )
    }
}
