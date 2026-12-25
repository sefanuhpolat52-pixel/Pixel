package com.pixel.fotoduzenleyici.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Row1 = "qwertyuıopğü"
private val Row2 = "asdfghjklşi"
private val Row3 = "zxcvbnmöç"
private val Numbers = "1234567890"
private val Symbols = "!\"#$%&'()*+,-./:;<=>?@[\\]^_`{|}~"
private val Extra = "★♥✓•°±×÷₺€←↑→↓─│┌┐└┘├┤┬┴┼"

@Composable
fun PixelKeyboard(
    onKey: (String) -> Unit,
    onBackspace: () -> Unit,
    onNewline: () -> Unit
) {
    var shift by remember { mutableStateOf(false) }
    var page by remember { mutableIntStateOf(0) }

    Column(
        Modifier
            .fillMaxWidth()
            .background(Surface1)
            .padding(6.dp)
    ) {
        if (page == 0) {
            KeyRow(Numbers.map { it.toString() }) { onKey(it) }
            KeyRow(Row1.map { c -> applyShift(c.toString(), shift) }) { onKey(it) }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(Modifier.weight(0.5f)) {
                    KeyRow(listOf(applyShift("i", shift))) { onKey(it) }
                }
                Box(Modifier.weight(4f)) {
                    KeyRow(Row2.map { c -> applyShift(c.toString(), shift) }) { onKey(it) }
                }
                Box(Modifier.weight(0.5f)) {
                    KeyRow(listOf(applyShift("ı", shift))) { onKey(it) }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Key("⇧", active = shift, weight = 1.3f) { shift = !shift }
                Box(Modifier.weight(6f)) {
                    KeyRow(Row3.map { c -> applyShift(c.toString(), shift) }) { onKey(it) }
                }
                Key("⌫", weight = 1.3f) { onBackspace() }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Key("123", weight = 1.4f) { page = 1 }
                Key("boşluk", weight = 4f) { onKey(" ") }
                Key("↵", weight = 1.4f) { onNewline() }
            }
        } else {
            val chunks = Symbols.chunked(10)
            chunks.forEach { line ->
                KeyRow(line.map { it.toString() }) { onKey(it) }
            }
            KeyRow(Extra.chunked(6).map { it.joinToString("") }) { chunk ->
                chunk.forEach { c -> onKey(c.toString()) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Key("abc", weight = 1.4f) { page = 0 }
                Key("boşluk", weight = 4f) { onKey(" ") }
                Key("⌫", weight = 1.4f) { onBackspace() }
            }
        }
    }
}

private fun applyShift(s: String, shift: Boolean): String =
    if (shift && s.length == 1) s.uppercase().replace("İ", "İ") else s

@Composable
private fun KeyRow(keys: List<String>, onKey: (String) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        keys.forEach { k ->
            Key(k, weight = 1f) { onKey(k) }
        }
    }
}

@Composable
private fun Key(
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
