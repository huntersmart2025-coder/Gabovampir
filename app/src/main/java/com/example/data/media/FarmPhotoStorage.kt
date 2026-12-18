package com.example.data.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.FileOutputStream

object FarmPhotoStorage {
    private const val PHOTOS_DIR = "farm_photos"
    private const val MAX_DIMENSION_PX = 960

    fun savePickedPhoto(context: Context, uri: Uri, prefix: String): String? {
        return runCatching {
            val dir = File(context.filesDir, PHOTOS_DIR).apply { if (!exists()) mkdirs() }
            val tempBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: return null

            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(tempBytes, 0, tempBytes.size, bounds)
            var sampleSize = 1
            while (bounds.outWidth / sampleSize > MAX_DIMENSION_PX * 2 ||
                bounds.outHeight / sampleSize > MAX_DIMENSION_PX * 2
            ) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val rawBitmap = BitmapFactory.decodeByteArray(tempBytes, 0, tempBytes.size, decodeOpts)
                ?: return null

            val scale = minOf(
                1f,
                MAX_DIMENSION_PX.toFloat() / maxOf(rawBitmap.width, rawBitmap.height).toFloat()
            )
            val scaled = if (scale < 1f) {
                Bitmap.createScaledBitmap(
                    rawBitmap,
                    (rawBitmap.width * scale).toInt().coerceAtLeast(1),
                    (rawBitmap.height * scale).toInt().coerceAtLeast(1),
                    true
                ).also { if (it != rawBitmap) rawBitmap.recycle() }
            } else {
                rawBitmap
            }

            val fileName = "${prefix}_${System.currentTimeMillis()}.jpg"
            val destFile = File(dir, fileName)
            FileOutputStream(destFile).use { out ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 82, out)
            }
            scaled.recycle()
            destFile.absolutePath
        }.getOrNull()
    }

    fun loadBitmap(path: String): Bitmap? {
        if (path.isBlank()) return null
        val file = File(path)
        if (!file.exists()) return null
        return runCatching {
            val opts = BitmapFactory.Options().apply { inSampleSize = 2 }
            BitmapFactory.decodeFile(file.absolutePath, opts)
        }.getOrNull()
    }

    fun deletePhotoIfExists(path: String) {
        if (path.isBlank()) return
        runCatching {
            val file = File(path)
            if (file.exists() && file.absolutePath.contains(PHOTOS_DIR)) {
                file.delete()
            }
        }
    }
}
