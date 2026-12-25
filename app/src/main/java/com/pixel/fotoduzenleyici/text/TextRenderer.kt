package com.pixel.fotoduzenleyici.text

import android.graphics.Canvas
import android.graphics.Paint
import com.pixel.fotoduzenleyici.data.Align
import com.pixel.fotoduzenleyici.data.TextLayer

object TextRenderer {

    fun blockSize(layer: TextLayer, canvasWidth: Float): Float =
        layer.fontSize * canvasWidth * layer.scale / PixelFont.ROWS.toFloat()

    fun lineWidth(line: String, block: Float, advance: Float): Float =
        if (line.isEmpty()) 0f else line.length * advance * block

    fun textWidth(layer: TextLayer, canvasWidth: Float): Float {
        val block = blockSize(layer, canvasWidth)
        val adv = PixelFont.advanceFactor(layer.fontStyle, layer.letterSpacing)
        return layer.text.split("\n").maxOfOrNull { lineWidth(it, block, adv) } ?: 0f
    }

    fun textHeight(layer: TextLayer, canvasWidth: Float): Float {
        val block = blockSize(layer, canvasWidth)
        val lines = layer.text.split("\n").size
        return lines * PixelFont.ROWS * block * layer.lineSpacing
    }

    fun draw(canvas: Canvas, layer: TextLayer, canvasWidth: Float, canvasHeight: Float) {
        if (layer.text.isEmpty() || !layer.visible) return
        val block = blockSize(layer, canvasWidth)
        if (block <= 0.01f) return

        val adv = PixelFont.advanceFactor(layer.fontStyle, layer.letterSpacing)
        val lines = layer.text.split("\n")
        val lineHeight = PixelFont.ROWS * block * layer.lineSpacing
        val widths = lines.map { lineWidth(it, block, adv) }
        val maxWidth = widths.maxOrNull() ?: 0f
        val totalHeight = lineHeight * lines.size
        val expand = block * PixelFont.weightExtra(layer.fontStyle, layer.weight)

        val paint = Paint()
        paint.isAntiAlias = false
        paint.style = Paint.Style.FILL
        paint.color = argb(layer.color, layer.alpha)

        canvas.save()
        canvas.translate(layer.x * canvasWidth, layer.y * canvasHeight)
        if (layer.rotation != 0f) canvas.rotate(layer.rotation)
        if (layer.italic) canvas.skew(-0.3f, 0f)

        if (layer.shadow.enabled) {
            val shadowPaint = Paint(paint)
            val ox = layer.shadow.dx * canvasWidth
            val oy = layer.shadow.dy * canvasHeight
            val baseAlpha = ((argb(layer.shadow.color, layer.alpha) ushr 24) and 0xFF).toFloat()
            for (pass in 0 until 3) {
                val fade = 1f - pass * (0.35f * layer.shadow.blur)
                shadowPaint.alpha = (baseAlpha * fade).toInt().coerceIn(0, 255)
                drawLines(
                    canvas, lines, widths, maxWidth, lineHeight, totalHeight,
                    block, adv, expand, layer.align, shadowPaint, ox, oy
                )
            }
        }

        drawLines(
            canvas, lines, widths, maxWidth, lineHeight, totalHeight,
            block, adv, expand, layer.align, paint, 0f, 0f
        )
        canvas.restore()
    }

    private fun drawLines(
        canvas: Canvas,
        lines: List<String>,
        widths: List<Float>,
        maxWidth: Float,
        lineHeight: Float,
        totalHeight: Float,
        block: Float,
        adv: Float,
        expand: Float,
        align: Align,
        paint: Paint,
        offX: Float,
        offY: Float
    ) {
        lines.forEachIndexed { index, line ->
            val startX = when (align) {
                Align.SOL -> -maxWidth / 2f
                Align.ORTA -> -widths[index] / 2f
                Align.SAG -> maxWidth / 2f - widths[index]
            }
            val topY = -totalHeight / 2f + index * lineHeight
            line.forEachIndexed { ci, ch ->
                val glyph = PixelFont.glyph(ch)
                val gx = startX + ci * adv * block
                glyph.forEachIndexed { row, bits ->
                    bits.forEachIndexed { col, bit ->
                        if (bit == '#') {
                            val left = gx + col * block - expand + offX
                            val top = topY + row * block - expand + offY
                            canvas.drawRect(
                                left,
                                top,
                                left + block + expand * 2f,
                                top + block + expand * 2f,
                                paint
                            )
                        }
                    }
                }
            }
        }
    }

    fun argb(color: Long, alpha: Float): Int {
        val a = (((color ushr 24) and 0xFF) * alpha).toInt().coerceIn(0, 255)
        return (a shl 24) or (color and 0xFFFFFF).toInt()
    }
}
