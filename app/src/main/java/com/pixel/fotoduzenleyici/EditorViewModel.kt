package com.pixel.fotoduzenleyici

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pixel.fotoduzenleyici.data.Align
import com.pixel.fotoduzenleyici.data.Exporter
import com.pixel.fotoduzenleyici.data.Project
import com.pixel.fotoduzenleyici.data.ProjectStore
import com.pixel.fotoduzenleyici.data.StylePreset
import com.pixel.fotoduzenleyici.data.TextLayer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.roundToInt

class EditorViewModel(app: Application) : AndroidViewModel(app) {

    var project by mutableStateOf<Project?>(null)
        private set
    val layers = mutableStateListOf<TextLayer>()
    var selectedId by mutableStateOf<String?>(null)
        private set
    var photo by mutableStateOf<Bitmap?>(null)
        private set
    var loading by mutableStateOf(true)
        private set
    var keyboardVisible by mutableStateOf(false)
    var panelOpen by mutableStateOf(false)
    var canUndo by mutableStateOf(false)
        private set
    var canRedo by mutableStateOf(false)
        private set

    val bounds = mutableStateMapOf<String, Rect>()
    val presets = mutableStateListOf<StylePreset>()

    private val undoStack = ArrayDeque<List<TextLayer>>()
    private val redoStack = ArrayDeque<List<TextLayer>>()
    private var saveJob: Job? = null
    private var opened = false

    val selected: TextLayer?
        get() = layers.firstOrNull { it.id == selectedId }

    fun open(id: String) {
        if (opened) return
        opened = true
        loading = true
        viewModelScope.launch {
            val loaded = withContext(Dispatchers.IO) {
                runCatching { ProjectStore.load(getApplication(), id) }.getOrNull()
            }
            val bitmap = withContext(Dispatchers.IO) {
                runCatching { ProjectStore.loadPhoto(getApplication(), id, 2400) }.getOrNull()
            }
            project = loaded
            layers.clear()
            loaded?.layers?.let { layers.addAll(it) }
            photo = bitmap
            selectedId = layers.lastOrNull()?.id
            loading = false
        }
    }

    private fun refreshHistory() {
        canUndo = undoStack.isNotEmpty()
        canRedo = redoStack.isNotEmpty()
    }

    private fun snapshot() {
        undoStack.addLast(layers.toList())
        while (undoStack.size > 50) undoStack.removeFirst()
        redoStack.clear()
        refreshHistory()
    }

    private fun update(id: String, block: (TextLayer) -> TextLayer) {
        val index = layers.indexOfFirst { it.id == id }
        if (index < 0) return
        layers[index] = block(layers[index])
        scheduleSave()
    }

    fun updateSelected(block: (TextLayer) -> TextLayer) {
        val id = selectedId ?: return
        update(id, block)
    }

    fun updateSelectedCommitted(block: (TextLayer) -> TextLayer) {
        snapshot()
        updateSelected(block)
    }

    fun addLayer() {
        snapshot()
        val layer = TextLayer()
        layers.add(layer)
        selectedId = layer.id
        keyboardVisible = true
        panelOpen = false
        scheduleSave()
    }

    fun select(id: String?) {
        selectedId = id
        if (id == null) keyboardVisible = false
    }

    fun deleteSelected() {
        val id = selectedId ?: return
        snapshot()
        layers.removeAll { it.id == id }
        bounds.remove(id)
        selectedId = layers.lastOrNull()?.id
        scheduleSave()
    }

    fun duplicateSelected() {
        val layer = selected ?: return
        snapshot()
        val copy = layer.copy(id = java.util.UUID.randomUUID().toString(), x = (layer.x + 0.03f).coerceAtMost(0.95f), y = (layer.y + 0.03f).coerceAtMost(0.95f))
        layers.add(copy)
        selectedId = copy.id
        scheduleSave()
    }

    fun moveLayer(id: String, up: Boolean) {
        val index = layers.indexOfFirst { it.id == id }
        if (index < 0) return
        val target = if (up) index + 1 else index - 1
        if (target !in layers.indices) return
        snapshot()
        val item = layers.removeAt(index)
        layers.add(target, item)
        scheduleSave()
    }

    fun toggleVisible(id: String) {
        update(id) { it.copy(visible = !it.visible) }
    }

    fun toggleLock(id: String) {
        update(id) { it.copy(locked = !it.locked) }
    }

    fun type(text: String) {
        val id = selectedId ?: return
        snapshot()
        update(id) { it.copy(text = it.text + text) }
    }

    fun backspace() {
        val id = selectedId ?: return
        val layer = layers.firstOrNull { it.id == id } ?: return
        if (layer.text.isEmpty()) return
        snapshot()
        update(id) { it.copy(text = it.text.dropLast(1)) }
    }

    fun newline() {
        val id = selectedId ?: return
        snapshot()
        update(id) { it.copy(text = it.text + "\n") }
    }

    fun hitTest(point: Offset): String? {
        for (index in layers.indices.reversed()) {
            val layer = layers[index]
            if (!layer.visible || layer.locked) continue
            val rect = bounds[layer.id] ?: continue
            if (rect.contains(point)) return layer.id
        }
        return null
    }

    fun beginTransform() {
        snapshot()
    }

    fun transformSelected(dx: Float, dy: Float, zoom: Float, rotation: Float) {
        val layer = selected ?: return
        if (layer.locked) return
        var nx = (layer.x + dx).coerceIn(0f, 1f)
        var ny = (layer.y + dy).coerceIn(0f, 1f)
        if (project?.snap == true) {
            val cols = project?.gridCols ?: 8
            val step = 1f / cols
            val tolerance = step * 0.3f
            val gx = (nx / step).roundToInt() * step
            val gy = (ny / step).roundToInt() * step
            if (abs(nx - gx) < tolerance) nx = gx
            if (abs(ny - gy) < tolerance) ny = gy
            if (abs(nx - 0.5f) < 0.012f) nx = 0.5f
            if (abs(ny - 0.5f) < 0.012f) ny = 0.5f
        }
        update(layer.id) {
            it.copy(
                x = nx.coerceIn(0f, 1f),
                y = ny.coerceIn(0f, 1f),
                scale = (it.scale * zoom).coerceIn(0.05f, 12f),
                rotation = it.rotation + rotation
            )
        }
    }

    fun centerSelected() {
        updateSelectedCommitted { it.copy(x = 0.5f, y = 0.5f) }
    }

    fun undo() {
        val state = undoStack.removeLastOrNull() ?: return
        redoStack.addLast(layers.toList())
        layers.clear()
        layers.addAll(state)
        refreshHistory()
        scheduleSave()
    }

    fun redo() {
        val state = redoStack.removeLastOrNull() ?: return
        undoStack.addLast(layers.toList())
        layers.clear()
        layers.addAll(state)
        refreshHistory()
        scheduleSave()
    }

    fun setGrid(enabled: Boolean) {
        project = project?.copy(gridEnabled = enabled)
        scheduleSave()
    }

    fun setGridCols(cols: Int) {
        project = project?.copy(gridCols = cols)
        scheduleSave()
    }

    fun setGridAlpha(alpha: Float) {
        project = project?.copy(gridAlpha = alpha)
    }

    fun setSnap(enabled: Boolean) {
        project = project?.copy(snap = enabled)
        scheduleSave()
    }

    fun savePreset(name: String) {
        val layer = selected ?: return
        presets.add(
            StylePreset(
                name = name,
                fontStyle = layer.fontStyle,
                weight = layer.weight,
                italic = layer.italic,
                letterSpacing = layer.letterSpacing,
                lineSpacing = layer.lineSpacing,
                color = layer.color,
                alpha = layer.alpha,
                shadow = layer.shadow
            )
        )
    }

    fun applyPreset(preset: StylePreset) {
        updateSelectedCommitted {
            it.copy(
                fontStyle = preset.fontStyle,
                weight = preset.weight,
                italic = preset.italic,
                letterSpacing = preset.letterSpacing,
                lineSpacing = preset.lineSpacing,
                color = preset.color,
                alpha = preset.alpha,
                shadow = preset.shadow
            )
        }
    }

    fun exportTo(context: Context): Uri? {
        val current = project ?: return null
        return Exporter.export(context, current.copy(layers = layers.toList()), layers.toList())
    }

    private fun scheduleSave() {
        saveJob?.cancel()
        saveJob = viewModelScope.launch {
            delay(400)
            saveNow()
        }
    }

    fun saveNow() {
        val current = project ?: return
        val updated = current.copy(layers = layers.toList())
        project = updated
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { ProjectStore.save(getApplication(), updated) }
        }
    }

    fun setAlign(align: Align) = updateSelectedCommitted { it.copy(align = align) }
}
