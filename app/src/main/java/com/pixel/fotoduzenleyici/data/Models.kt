package com.pixel.fotoduzenleyici.data

import java.util.UUID

enum class FontStyle { KLASIK, KALIN, INCE, GENIS, DAR }

enum class Align { SOL, ORTA, SAG }

data class Shadow(
    val enabled: Boolean = false,
    val color: Long = 0xFF000000,
    val dx: Float = 0.006f,
    val dy: Float = 0.006f,
    val blur: Float = 0.3f
)

data class TextLayer(
    val id: String = UUID.randomUUID().toString(),
    val text: String = "",
    val x: Float = 0.5f,
    val y: Float = 0.5f,
    val scale: Float = 1f,
    val rotation: Float = 0f,
    val fontSize: Float = 0.11f,
    val weight: Float = 0.35f,
    val italic: Boolean = false,
    val letterSpacing: Float = 0f,
    val lineSpacing: Float = 1.2f,
    val align: Align = Align.ORTA,
    val fontStyle: FontStyle = FontStyle.KLASIK,
    val color: Long = 0xFFFFFFFF,
    val alpha: Float = 1f,
    val shadow: Shadow = Shadow(),
    val visible: Boolean = true,
    val locked: Boolean = false
)

data class Project(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "Proje",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val photoWidth: Int = 0,
    val photoHeight: Int = 0,
    val layers: List<TextLayer> = emptyList(),
    val gridEnabled: Boolean = false,
    val gridCols: Int = 8,
    val gridAlpha: Float = 0.4f,
    val snap: Boolean = true
)

data class StylePreset(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val fontStyle: FontStyle,
    val weight: Float,
    val italic: Boolean,
    val letterSpacing: Float,
    val lineSpacing: Float,
    val color: Long,
    val alpha: Float,
    val shadow: Shadow
)
