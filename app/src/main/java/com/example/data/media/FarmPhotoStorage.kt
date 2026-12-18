package com.example.data.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import java.io.File
import java.io.FileOutputStream

object FarmPhotoStorage {
    private const val PHOTOS_DIR = "farm_photos"
    private const val CAMERA_TEMP_DIR = "camera_temp"
    private const val MAX_DIMENSION_PX = 960

    fun createTempCameraFile(context: Context, prefix: String): File {
        val cacheDir = File(context.cacheDir, CAMERA_TEMP_DIR).apply { if (!exists()) mkdirs() }
        return File(cacheDir, "${prefix}_tmp_${System.currentTimeMillis()}.jpg")
    }

    fun saveCapturedFile(context: Context, tempFile: File, prefix: String): String? {
        if (!tempFile.exists() || tempFile.length() == 0L) return null
        return processFileToPrivateStorage(context, tempFile, prefix).also {
            runCatching { tempFile.delete() }
        }
    }

    fun savePickedPhoto(context: Context, uri: Uri, prefix: String): String? {
        val tempFile = createTempCameraFile(context, "${prefix}_pick")
        return try {
            val copied = context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(tempFile).use { output -> input.copyTo(output) }
                true
            } ?: false
            if (!copied) return null
            processFileToPrivateStorage(context, tempFile, prefix)
        } catch (_: Exception) {
            null
        } finally {
            runCatching { tempFile.delete() }
        }
    }

    private fun processFileToPrivateStorage(context: Context, sourceFile: File, prefix: String): String? {
        return runCatching {
            val rotationDegrees = readExifRotation(sourceFile.absolutePath)

            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(sourceFile.absolutePath, bounds)
            var sampleSize = 1
            while (bounds.outWidth / sampleSize > MAX_DIMENSION_PX * 2 ||
                bounds.outHeight / sampleSize > MAX_DIMENSION_PX * 2
            ) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val rawBitmap = BitmapFactory.decodeFile(sourceFile.absolutePath, decodeOpts)
                ?: return null

            val rotatedBitmap = if (rotationDegrees != 0f) {
                val matrix = Matrix().apply { postRotate(rotationDegrees) }
                Bitmap.createBitmap(
                    rawBitmap, 0, 0, rawBitmap.width, rawBitmap.height, matrix, true
                ).also { if (it != rawBitmap) rawBitmap.recycle() }
            } else {
                rawBitmap
            }

            val scale = minOf(
                1f,
                MAX_DIMENSION_PX.toFloat() / maxOf(rotatedBitmap.width, rotatedBitmap.height).toFloat()
            )
            val finalBitmap = if (scale < 1f) {
                Bitmap.createScaledBitmap(
                    rotatedBitmap,
                    (rotatedBitmap.width * scale).toInt().coerceAtLeast(1),
                    (rotatedBitmap.height * scale).toInt().coerceAtLeast(1),
                    true
                ).also { if (it != rotatedBitmap) rotatedBitmap.recycle() }
            } else {
                rotatedBitmap
            }

            val dir = File(context.filesDir, PHOTOS_DIR).apply { if (!exists()) mkdirs() }
            val destFile = File(dir, "${prefix}_${System.currentTimeMillis()}.jpg")
            FileOutputStream(destFile).use { out ->
                finalBitmap.compress(Bitmap.CompressFormat.JPEG, 82, out)
            }
            finalBitmap.recycle()
            destFile.absolutePath
        }.getOrNull()
    }

    private fun readExifRotation(path: String): Float {
        return runCatching {
            val exif = ExifInterface(path)
            when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
        }.getOrDefault(0f)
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
