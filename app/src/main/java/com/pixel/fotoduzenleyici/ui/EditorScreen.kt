package com.pixel.fotoduzenleyici.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Redo
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pixel.fotoduzenleyici.EditorViewModel
import com.pixel.fotoduzenleyici.data.Project
import com.pixel.fotoduzenleyici.text.TextRenderer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun EditorScreen(
    projectId: String,
    vm: EditorViewModel = viewModel(),
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val project = vm.project
    val photo = vm.photo

    LaunchedEffect(projectId) { vm.open(projectId) }

    BackHandler {
        vm.saveNow()
        onBack()
    }

    fun doExport() {
        scope.launch {
            val uri = withContext(Dispatchers.IO) { vm.exportTo(context) }
            Toast.makeText(
                context,
                if (uri != null) "Galeriye kaydedildi" else "Dışa aktarılamadı",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> if (granted) doExport() }

    fun onExportClick() {
        val needsPermission = Build.VERSION.SDK_INT < Build.VERSION_CODES.Q &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) != PackageManager.PERMISSION_GRANTED
        if (needsPermission) {
            permissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        } else {
            doExport()
        }
    }

    Column(Modifier.fillMaxSize().background(Bg)) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            IconBox(onClick = { vm.saveNow(); onBack() }) {
                Icon(Icons.Filled.ArrowBack, "Geri", tint = TextMain)
            }
            Text(
                project?.name ?: "Yükleniyor",
                color = TextMain,
                fontSize = 14.sp,
                modifier = Modifier.weight(1f)
            )
            IconBox(onClick = { vm.undo() }, enabled = vm.canUndo) {
                Icon(
                    Icons.Filled.Undo,
                    "Geri al",
                    tint = if (vm.canUndo) TextMain else TextDim
                )
            }
            IconBox(onClick = { vm.redo() }, enabled = vm.canRedo) {
                Icon(
                    Icons.Filled.Redo,
                    "İleri al",
                    tint = if (vm.canRedo) TextMain else TextDim
                )
            }
            IconBox(onClick = { onExportClick() }) {
                Icon(Icons.Filled.SaveAlt, "Kaydet", tint = Accent)
            }
        }

        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            if (vm.loading || photo == null || project == null) {
                CircularProgressIndicator(color = Accent)
            } else {
                PhotoCanvas(vm, photo, project)
            }
        }

        ToolbarRow(vm) { onExportClick() }

        if (vm.panelOpen) {
            StylePanel(vm)
        }

        if (vm.keyboardVisible) {
            PixelKeyboard(
                onKey = { vm.type(it) },
                onBackspace = { vm.backspace() },
                onNewline = { vm.newline() }
            )
        }
    }
}

@Composable
private fun IconBox(
    onClick: () -> Unit,
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    Box(
        Modifier
            .size(40.dp)
            .pointerInput(enabled) {
                if (enabled) detectTapGestures { onClick() }
            },
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun BoxScope.PhotoCanvas(
    vm: EditorViewModel,
    photo: android.graphics.Bitmap,
    project: Project
) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val containerW = constraints.maxWidth.toFloat()
        val containerH = constraints.maxHeight.toFloat()
        val aspect = photo.width.toFloat() / photo.height.toFloat()
        val drawW: Float
        val drawH: Float
        if (containerW / containerH > aspect) {
            drawH = containerH
            drawW = drawH * aspect
        } else {
            drawW = containerW
            drawH = drawW / aspect
        }
        val offX = (containerW - drawW) / 2f
        val offY = (containerH - drawH) / 2f

        Box(
            Modifier
                .offset(x = with(density) { offX.toDp() }, y = with(density) { offY.toDp() })
                .size(
                    width = with(density) { drawW.toDp() },
                    height = with(density) { drawH.toDp() }
                )
        ) {
            Image(
                bitmap = photo.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.matchParentSize()
            )

            Canvas(Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height
                vm.layers.forEach { layer ->
                    if (!layer.visible) {
                        vm.bounds.remove(layer.id)
                    } else {
                        val tw = TextRenderer.textWidth(layer, w)
                        val th = TextRenderer.textHeight(layer, w)
                        vm.bounds[layer.id] = Rect(
                            layer.x * w - tw / 2f,
                            layer.y * h - th / 2f,
                            layer.x * w + tw / 2f,
                            layer.y * h + th / 2f
                        )
                        drawIntoCanvas { canvas ->
                            TextRenderer.draw(canvas.nativeCanvas, layer, w, h)
                        }
                        if (layer.id == vm.selectedId) {
                            val pad = 6f
                            drawRect(
                                color = Accent,
                                topLeft = Offset(
                                    layer.x * w - tw / 2f - pad,
                                    layer.y * h - th / 2f - pad
                                ),
                                size = Size(tw + pad * 2, th + pad * 2),
                                style = Stroke(width = 2f)
                            )
                        }
                    }
                }
            }

            if (project.gridEnabled) {
                Canvas(Modifier.matchParentSize()) {
                    val cols = project.gridCols
                    val stepX = size.width / cols
                    val stepY = size.height / cols
                    val stroke = if (size.width > 1200f) 2f else 1f
                    var x = 0f
                    while (x <= size.width) {
                        drawLine(
                            Color.White.copy(alpha = project.gridAlpha),
                            Offset(x, 0f),
                            Offset(x, size.height),
                            stroke
                        )
                        x += stepX
                    }
                    var y = 0f
                    while (y <= size.height) {
                        drawLine(
                            Color.White.copy(alpha = project.gridAlpha),
                            Offset(0f, y),
                            Offset(size.width, y),
                            stroke
                        )
                        y += stepY
                    }
                    drawLine(
                        Color(0xFFFFD54F).copy(alpha = 0.85f),
                        Offset(size.width / 2f, 0f),
                        Offset(size.width / 2f, size.height),
                        stroke
                    )
                    drawLine(
                        Color(0xFFFFD54F).copy(alpha = 0.85f),
                        Offset(0f, size.height / 2f),
                        Offset(size.width, size.height / 2f),
                        stroke
                    )
                }
            }

            Box(
                Modifier
                    .matchParentSize()
                    .pointerInput(Unit) {
                        detectTapGestures { point -> vm.select(vm.hitTest(point)) }
                    }
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoom, rotation ->
                            vm.transformSelected(
                                pan.x / size.width,
                                pan.y / size.height,
                                zoom,
                                rotation
                            )
                        }
                    }
            )
        }
    }
}

@Composable
private fun ToolbarRow(vm: EditorViewModel, onExport: () -> Unit) {
    val project = vm.project ?: return
    Row(
        Modifier
            .fillMaxWidth()
            .background(Surface1)
            .padding(horizontal = 6.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ToolButton("Izgara", project.gridEnabled) { vm.setGrid(!project.gridEnabled) }
        ToolButton("Yapıştır", project.snap) { vm.setSnap(!project.snap) }
        ToolButton("Ortala", false) { vm.centerSelected() }
        Spacer(Modifier.weight(1f))
        ToolButton("Katmanlar", vm.panelOpen) { vm.panelOpen = !vm.panelOpen }
        ToolButton("Yazı ekle", true) { vm.addLayer() }
        ToolButton("Kaydet", false) { onExport() }
    }
}

@Composable
private fun ToolButton(label: String, active: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .background(
                if (active) Accent else Surface2,
                RoundedCornerShape(8.dp)
            )
            .pointerInput(Unit) { detectTapGestures { onClick() } }
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Text(
            label,
            color = if (active) Color(0xFF04120E) else TextMain,
            fontSize = 12.sp
        )
    }
}
