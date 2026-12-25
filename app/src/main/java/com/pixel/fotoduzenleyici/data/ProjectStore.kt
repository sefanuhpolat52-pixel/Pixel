package com.pixel.fotoduzenleyici.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

object ProjectStore {

    private fun root(ctx: Context) = File(ctx.filesDir, "projects").apply { mkdirs() }

    private fun dir(ctx: Context, id: String) = File(root(ctx), id).apply { mkdirs() }

    fun photoFile(ctx: Context, id: String): File = File(dir(ctx, id), "photo.img")

    fun list(ctx: Context): List<Project> =
        root(ctx).listFiles().orEmpty()
            .filter { it.isDirectory && File(it, "project.json").exists() }
            .mapNotNull { runCatching { load(ctx, it.name) }.getOrNull() }
            .sortedByDescending { it.updatedAt }

    fun create(ctx: Context, uri: Uri, name: String): Project? {
        return runCatching {
            val id = java.util.UUID.randomUUID().toString()
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            ctx.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
            if (opts.outWidth <= 0 || opts.outHeight <= 0) return null
            ctx.contentResolver.openInputStream(uri)?.use { input ->
                photoFile(ctx, id).outputStream().use { output -> input.copyTo(output) }
            }
            val project = Project(
                id = id,
                name = name,
                photoWidth = opts.outWidth,
                photoHeight = opts.outHeight
            )
            save(ctx, project)
            project
        }.getOrNull()
    }

    fun load(ctx: Context, id: String): Project {
        val file = File(dir(ctx, id), "project.json")
        val json = JSONObject(file.readText())
        val layers = mutableListOf<TextLayer>()
        val arr = json.optJSONArray("layers") ?: JSONArray()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            layers.add(
                TextLayer(
                    id = o.getString("id"),
                    text = o.optString("text"),
                    x = o.optDouble("x", 0.5).toFloat(),
                    y = o.optDouble("y", 0.5).toFloat(),
                    scale = o.optDouble("scale", 1.0).toFloat(),
                    rotation = o.optDouble("rotation", 0.0).toFloat(),
                    fontSize = o.optDouble("fontSize", 0.11).toFloat(),
                    weight = o.optDouble("weight", 0.35).toFloat(),
                    italic = o.optBoolean("italic", false),
                    letterSpacing = o.optDouble("letterSpacing", 0.0).toFloat(),
                    lineSpacing = o.optDouble("lineSpacing", 1.2).toFloat(),
                    align = runCatching { Align.valueOf(o.optString("align", "ORTA")) }.getOrDefault(Align.ORTA),
                    fontStyle = runCatching { FontStyle.valueOf(o.optString("fontStyle", "KLASIK")) }.getOrDefault(FontStyle.KLASIK),
                    color = o.optLong("color", 0xFFFFFFFFL),
                    alpha = o.optDouble("alpha", 1.0).toFloat(),
                    shadow = o.optJSONObject("shadow")?.let { s ->
                        Shadow(
                            enabled = s.optBoolean("enabled", false),
                            color = s.optLong("color", 0xFF000000L),
                            dx = s.optDouble("dx", 0.006).toFloat(),
                            dy = s.optDouble("dy", 0.006).toFloat(),
                            blur = s.optDouble("blur", 0.3).toFloat()
                        )
                    } ?: Shadow(),
                    visible = o.optBoolean("visible", true),
                    locked = o.optBoolean("locked", false)
                )
            )
        }
        return Project(
            id = id,
            name = json.optString("name", "Proje"),
            createdAt = json.optLong("createdAt", System.currentTimeMillis()),
            updatedAt = json.optLong("updatedAt", System.currentTimeMillis()),
            photoWidth = json.optInt("photoWidth", 0),
            photoHeight = json.optInt("photoHeight", 0),
            layers = layers,
            gridEnabled = json.optBoolean("gridEnabled", false),
            gridCols = json.optInt("gridCols", 8),
            gridAlpha = json.optDouble("gridAlpha", 0.4).toFloat(),
            snap = json.optBoolean("snap", true)
        )
    }

    fun save(ctx: Context, project: Project) {
        val json = JSONObject().apply {
            put("id", project.id)
            put("name", project.name)
            put("createdAt", project.createdAt)
            put("updatedAt", System.currentTimeMillis())
            put("photoWidth", project.photoWidth)
            put("photoHeight", project.photoHeight)
            put("gridEnabled", project.gridEnabled)
            put("gridCols", project.gridCols)
            put("gridAlpha", project.gridAlpha.toDouble())
            put("snap", project.snap)
            val arr = JSONArray()
            project.layers.forEach { l ->
                arr.put(JSONObject().apply {
                    put("id", l.id)
                    put("text", l.text)
                    put("x", l.x.toDouble())
                    put("y", l.y.toDouble())
                    put("scale", l.scale.toDouble())
                    put("rotation", l.rotation.toDouble())
                    put("fontSize", l.fontSize.toDouble())
                    put("weight", l.weight.toDouble())
                    put("italic", l.italic)
                    put("letterSpacing", l.letterSpacing.toDouble())
                    put("lineSpacing", l.lineSpacing.toDouble())
                    put("align", l.align.name)
                    put("fontStyle", l.fontStyle.name)
                    put("color", l.color)
                    put("alpha", l.alpha.toDouble())
                    put("visible", l.visible)
                    put("locked", l.locked)
                    put("shadow", JSONObject().apply {
                        put("enabled", l.shadow.enabled)
                        put("color", l.shadow.color)
                        put("dx", l.shadow.dx.toDouble())
                        put("dy", l.shadow.dy.toDouble())
                        put("blur", l.shadow.blur.toDouble())
                    })
                })
            }
            put("layers", arr)
        }
        File(dir(ctx, project.id), "project.json").writeText(json.toString())
    }

    fun delete(ctx: Context, id: String) {
        File(root(ctx), id).deleteRecursively()
    }

    fun loadPhoto(ctx: Context, id: String, maxSide: Int): Bitmap? {
        val file = photoFile(ctx, id)
        if (!file.exists()) return null
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, opts)
        var sample = 1
        while (maxOf(opts.outWidth, opts.outHeight) / sample > maxSide) sample *= 2
        val opts2 = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        return BitmapFactory.decodeFile(file.absolutePath, opts2)
    }
}
