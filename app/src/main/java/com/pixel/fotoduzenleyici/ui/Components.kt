package com.pixel.fotoduzenleyici.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixel.fotoduzenleyici.data.TextLayer
import com.pixel.fotoduzenleyici.text.PixelFont
import com.pixel.fotoduzenleyici.text.TextRenderer

@Composable
fun PixelText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = TextMain,
    block: Float = 2.2f,
    letterSpacing: Float = 0.2f
) {
    val density = LocalDensity.current
    val widthPx = text.length * (5f + letterSpacing) * block
    val heightPx = PixelFont.ROWS * block
    val w = with(density) { widthPx.toDp() }.coerceAtLeast(1.dp)
    val h = with(density) { heightPx.toDp() }.coerceAtLeast(1.dp)
    Canvas(modifier.size(w, h)) {
        drawIntoCanvas { canvas ->
            val paint = android.graphics.Paint().apply {
                isAntiAlias = false
                this.color = color.toArgb()
            }
            text.split("\n").forEachIndexed { li, line ->
                line.forEachIndexed { ci, ch ->
                    val glyph = PixelFont.glyph(ch)
                    val gx = ci * (5f + letterSpacing) * block
                    val gy = li * PixelFont.ROWS * block
                    glyph.forEachIndexed { row, bits ->
                        bits.forEachIndexed { col, bit ->
                            if (bit == '#') {
                                canvas.nativeCanvas.drawRect(
                                    gx + col * block, gy + row * block,
                                    gx + (col + 1) * block, gy + (row + 1) * block, paint
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PixelButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    filled: Boolean = false,
    enabled: Boolean = true
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (filled) Accent else Surface2)
            .border(1.dp, if (filled) Accent else StrokeC, RoundedCornerShape(10.dp))
            .clickable(enabled = enabled) { onClick() }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (filled) Color(0xFF04120E) else TextMain,
            fontSize = 13.sp,
            fontFamily = FontFamily.SansSerif
        )
    }
}

@Composable
fun SliderRow(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit,
    onCommit: () -> Unit
) {
    Column(Modifier.padding(vertical = 4.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, color = TextDim, fontSize = 12.sp)
            Text(fmt(value), color = TextMain, fontSize = 12.sp)
        }
        Slider(
            value = value,
            onValueChange = onChange,
            onValueChangeFinished = onCommit,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = Accent,
                activeTrackColor = Accent,
                inactiveTrackColor = StrokeC
            )
        )
    }
}

fun fmt(v: Float): String = String.format("%.2f", v)

@Composable
fun HexField(value: Long, onHex: (Long) -> Unit) {
    var text = String.format("%06X", value and 0xFFFFFF)
    BasicTextField(
        value = text,
        onValueChange = { raw ->
            val cleaned = raw.uppercase().filter { it.isDigit() || it in 'A'..'F' }.take(6)
            text = cleaned
            if (cleaned.length == 6) onHex(0xFF000000L or cleaned.toLong(16))
        },
        singleLine = true,
        textStyle = TextStyle(color = TextMain, fontSize = 14.sp),
        modifier = Modifier
            .width(110.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Surface2)
            .border(1.dp, StrokeC, RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) { inner ->
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("#", color = TextDim, fontSize = 14.sp)
            Box(Modifier.width(4.dp))
            if (text.isEmpty()) Text("FFFFFF", color = TextDim, fontSize = 14.sp)
            inner()
        }
    }
}

val Palette64: List<Long> = listOf(
    0xFF000000, 0xFF111111, 0xFF222222, 0xFF333333, 0xFF444444, 0xFF555555, 0xFF666666, 0xFF777777,
    0xFF888888, 0xFF999999, 0xFFAAAAAA, 0xFFBBBBBB, 0xFFCCCCCC, 0xFFDDDDDD, 0xFFEEEEEE, 0xFFFFFFFF,
    0xFF7F0000, 0xFFB30000, 0xFFE60000, 0xFFFF1A1A, 0xFFFF6666, 0xFFFF9999, 0xFFFFCCCC, 0xFFFFE5E5,
    0xFF7F3F00, 0xFFB35A00, 0xFFE67300, 0xFFFF8C1A, 0xFFFFAA55, 0xFFFFC999, 0xFFFFE0CC, 0xFFFFF0E5,
    0xFF7F7F00, 0xFFB3B300, 0xFFE6E600, 0xFFFFFF1A, 0xFFFFFF66, 0xFFFFFF99, 0xFFFFFFCC, 0xFFFFFFE5,
    0xFF007F00, 0xFF00B300, 0xFF00E600, 0xFF1AFF1A, 0xFF66FF66, 0xFF99FF99, 0xFFCCFFCC, 0xFFE5FFE5,
    0xFF007F7F, 0xFF00B3B3, 0xFF00E6E6, 0xFF1AFFFF, 0xFF66FFFF, 0xFF99FFFF, 0xFFCCFFFF, 0xFFE5FFFF,
    0xFF00007F, 0xFF0000B3, 0xFF0000E6, 0xFF1A1AFF, 0xFF6666FF, 0xFF9999FF, 0xFFCCCCFF, 0xFFE5E5FF,
    0xFF7F007F, 0xFFB300B3, 0xFFE600E6, 0xFFFF1AFF, 0xFFFF66FF, 0xFFFF99FF, 0xFFFFCCFF, 0xFFFFE5FF
)

@Composable
fun ColorPicker(
    color: Long,
    alpha: Float,
    onColor: (Long) -> Unit,
    onAlpha: (Float) -> Unit,
    onCommit: () -> Unit
) {
    Column {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HexField(color) { onColor(it); onCommit() }
            Spacer(Modifier.weight(1f))
            Box(
                Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(color))
                    .border(1.dp, StrokeC, RoundedCornerShape(8.dp))
            )
        }
        Spacer(Modifier.height(8.dp))
        val cols = 8
        Palette64.chunked(cols).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                row.forEach { c ->
                    Box(
                        Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(c))
                            .border(
                                1.dp,
                                if (c == color) Accent else StrokeC,
                                RoundedCornerShape(6.dp)
                            )
                            .clickable { onColor(c); onCommit() }
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
        }
        Spacer(Modifier.height(6.dp))
        SliderRow("Saydamlık", alpha, 0f..1f, onAlpha, onCommit)
    }
}

fun TextLayer.previewLabel(): String = text.replace("\n", " ").take(18).ifEmpty { "(boş)" }
