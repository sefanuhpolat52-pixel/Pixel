package com.pixel.fotoduzenleyici.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixel.fotoduzenleyici.EditorViewModel
import com.pixel.fotoduzenleyici.data.Align
import com.pixel.fotoduzenleyici.data.FontStyle
import com.pixel.fotoduzenleyici.data.TextLayer

@Composable
fun StylePanel(vm: EditorViewModel) {
    val layer = vm.selected
    Column(
        Modifier
            .fillMaxWidth()
            .heightIn(max = 320.dp)
            .background(Surface1)
            .verticalScroll(rememberScrollState())
            .padding(10.dp)
    ) {
        LayerStrip(vm)
        Spacer(Modifier.height(8.dp))

        if (layer == null) {
            Text("Düzenlemek için bir yazı seç", color = TextDim, fontSize = 12.sp)
        } else {
            SectionTitle("Yazı tipi")
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FontStyle.entries.forEach { style ->
                    Chip(
                        label = style.name.lowercase().replaceFirstChar { it.uppercase() },
                        active = layer.fontStyle == style,
                        onClick = { vm.updateSelectedCommitted { it.copy(fontStyle = style) } }
                    )
                }
            }
            Spacer(Modifier.height(8.dp))

            SectionTitle("Hizalama")
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Chip("Sol", layer.align == Align.SOL, onClick = { vm.setAlign(Align.SOL) })
                Chip("Orta", layer.align == Align.ORTA, onClick = { vm.setAlign(Align.ORTA) })
                Chip("Sağ", layer.align == Align.SAG, onClick = { vm.setAlign(Align.SAG) })
                Chip("Eğik", layer.italic, onClick = {
                    vm.updateSelectedCommitted { it.copy(italic = !it.italic) }
                })
            }
            Spacer(Modifier.height(8.dp))

            SliderRow("Boyut", layer.fontSize, 0.02f..0.6f,
                { v -> vm.updateSelected { it.copy(fontSize = v) } }) { vm.saveNow() }
            SliderRow("Kalınlık", layer.weight, 0f..1f,
                { v -> vm.updateSelected { it.copy(weight = v) } }) { vm.saveNow() }
            SliderRow("Harf aralığı", layer.letterSpacing, 0f..2f,
                { v -> vm.updateSelected { it.copy(letterSpacing = v) } }) { vm.saveNow() }
            SliderRow("Satır aralığı", layer.lineSpacing, 0.8f..2.5f,
                { v -> vm.updateSelected { it.copy(lineSpacing = v) } }) { vm.saveNow() }
            SliderRow("Döndürme", layer.rotation, -180f..180f,
                { v -> vm.updateSelected { it.copy(rotation = v) } }) { vm.saveNow() }
            SliderRow("Ölçek", layer.scale, 0.1f..6f,
                { v -> vm.updateSelected { it.copy(scale = v) } }) { vm.saveNow() }

            Spacer(Modifier.height(10.dp))
            SectionTitle("Yazı rengi")
            ColorPicker(
                color = layer.color,
                alpha = layer.alpha,
                onColor = { c -> vm.updateSelected { it.copy(color = c) } },
                onAlpha = { a -> vm.updateSelected { it.copy(alpha = a) } },
                onCommit = { vm.saveNow() }
            )

            Spacer(Modifier.height(12.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionTitle("Gölge")
                Switch(
                    checked = layer.shadow.enabled,
                    onCheckedChange = { on ->
                        vm.updateSelectedCommitted {
                            it.copy(shadow = it.shadow.copy(enabled = on))
                        }
                    },
                    colors = SwitchDefaults.colors(checkedTrackColor = Accent)
                )
            }
            if (layer.shadow.enabled) {
                SliderRow("X kaydırma", layer.shadow.dx, -0.1f..0.1f,
                    { v -> vm.updateSelected { it.copy(shadow = it.shadow.copy(dx = v)) } }) { vm.saveNow() }
                SliderRow("Y kaydırma", layer.shadow.dy, -0.1f..0.1f,
                    { v -> vm.updateSelected { it.copy(shadow = it.shadow.copy(dy = v)) } }) { vm.saveNow() }
                SliderRow("Yumuşatma", layer.shadow.blur, 0f..1f,
                    { v -> vm.updateSelected { it.copy(shadow = it.shadow.copy(blur = v)) } }) { vm.saveNow() }
                ColorPicker(
                    color = layer.shadow.color,
                    alpha = 1f,
                    onColor = { c -> vm.updateSelected { it.copy(shadow = it.shadow.copy(color = c)) } },
                    onAlpha = {},
                    onCommit = { vm.saveNow() }
                )
            }

            Spacer(Modifier.height(12.dp))
            SectionTitle("Izgara")
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(3, 4, 6, 8, 12, 16, 24, 32).forEach { cols ->
                    Chip(
                        label = cols.toString(),
                        active = vm.project?.gridCols == cols,
                        onClick = { vm.setGridCols(cols) }
                    )
                }
            }
            SliderRow("Izgara saydamlığı", vm.project?.gridAlpha ?: 0.4f, 0.05f..1f,
                { v -> vm.setGridAlpha(v) }) { vm.saveNow() }

            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PixelButton(
                    label = "Stil kaydet",
                    onClick = { vm.savePreset("Stil " + (vm.presets.size + 1)) }
                )
                if (vm.presets.isNotEmpty()) {
                    Text(
                        "${vm.presets.size} kayıtlı stil",
                        color = TextDim,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 10.dp)
                    )
                }
            }
            vm.presets.forEach { preset ->
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Surface2)
                        .clickable { vm.applyPreset(preset) }
                        .padding(8.dp)
                ) {
                    Text(preset.name, color = TextMain, fontSize = 12.sp)
                }
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun LayerStrip(vm: EditorViewModel) {
    Column {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SectionTitle("Katmanlar (${vm.layers.size})")
            Row {
                Icon(
                    Icons.Filled.Add,
                    "Kopyala",
                    tint = TextDim,
                    modifier = Modifier.size(22.dp).clickable { vm.duplicateSelected() }
                )
                Spacer(Modifier.width(10.dp))
                Icon(
                    Icons.Filled.Delete,
                    "Sil",
                    tint = Danger,
                    modifier = Modifier.size(22.dp).clickable { vm.deleteSelected() }
                )
            }
        }
        vm.layers.reversed().forEach { layer ->
            LayerRow(vm, layer)
        }
    }
}

@Composable
private fun LayerRow(vm: EditorViewModel, layer: TextLayer) {
    val active = layer.id == vm.selectedId
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (active) Surface2 else Color.Transparent)
            .border(1.dp, if (active) Accent else StrokeC, RoundedCornerShape(8.dp))
            .clickable { vm.select(layer.id) }
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            layer.previewLabel(),
            color = TextMain,
            fontSize = 12.sp,
            modifier = Modifier.weight(1f)
        )
        Icon(
            if (layer.visible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
            "Görünürlük",
            tint = TextDim,
            modifier = Modifier.size(18.dp).clickable { vm.toggleVisible(layer.id) }
        )
        Spacer(Modifier.width(8.dp))
        Icon(
            if (layer.locked) Icons.Filled.Lock else Icons.Filled.LockOpen,
            "Kilit",
            tint = TextDim,
            modifier = Modifier.size(18.dp).clickable { vm.toggleLock(layer.id) }
        )
        Spacer(Modifier.width(8.dp))
        Icon(
            Icons.Filled.KeyboardArrowUp,
            "Üste",
            tint = TextDim,
            modifier = Modifier.size(18.dp).clickable { vm.moveLayer(layer.id, true) }
        )
        Icon(
            Icons.Filled.KeyboardArrowDown,
            "Alta",
            tint = TextDim,
            modifier = Modifier.size(18.dp).clickable { vm.moveLayer(layer.id, false) }
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, color = TextDim, fontSize = 11.sp, modifier = Modifier.padding(bottom = 4.dp))
}

@Composable
private fun Chip(label: String, active: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (active) Accent else Surface2)
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(label, color = if (active) Color(0xFF04120E) else TextMain, fontSize = 12.sp)
    }
}
