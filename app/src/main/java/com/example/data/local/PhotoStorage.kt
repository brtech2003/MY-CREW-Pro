package com.example.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.net.Uri
import android.util.LruCache
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object PhotoStorage {
    private const val PHOTOS_DIR = "crew_photos"
    private const val CAMERA_DIR = "camera"
    private const val MAX_DIM = 512
    private const val EDIT_PREVIEW_DIM = 1024

    private val bitmapCache = object : LruCache<String, Bitmap>(24) {}

    fun getCachedBitmap(path: String?): Bitmap? {
        if (path.isNullOrBlank()) return null
        bitmapCache.get(path)?.let { return it }
        val file = File(path)
        if (!file.exists()) return null
        val decoded = BitmapFactory.decodeFile(path) ?: return null
        bitmapCache.put(path, decoded)
        return decoded
    }

    fun createCameraCaptureFile(context: Context): Pair<File, Uri> {
        val dir = File(context.cacheDir, CAMERA_DIR).apply { mkdirs() }
        val file = File(dir, "capture_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        return file to uri
    }

    suspend fun loadEditableBitmapFromUri(context: Context, sourceUri: Uri): Bitmap? =
        withContext(Dispatchers.IO) {
            try {
                val bytes = context.contentResolver.openInputStream(sourceUri)?.use { it.readBytes() }
                    ?: return@withContext null
                decodeScaledBitmap(bytes, EDIT_PREVIEW_DIM)
            } catch (_: Exception) {
                null
            }
        }

    suspend fun loadEditableBitmapFromFile(sourceFile: File): Bitmap? =
        withContext(Dispatchers.IO) {
            try {
                if (!sourceFile.exists()) return@withContext null
                val bytes = sourceFile.readBytes()
                val bmp = decodeScaledBitmap(bytes, EDIT_PREVIEW_DIM)
                runCatching { sourceFile.delete() }
                bmp
            } catch (_: Exception) {
                null
            }
        }

    /**
     * Renders the user-adjusted crop (pan, zoom, 90-degree rotations) centered inside the
     * circular viewport box into a clean 512x512 JPEG stored offline in app filesDir.
     */
    suspend fun saveTransformedPhoto(
        context: Context,
        source: Bitmap,
        rotationDegrees: Float,
        scale: Float,
        offsetXNorm: Float,
        offsetYNorm: Float
    ): String? = withContext(Dispatchers.IO) {
        try {
            val outSize = MAX_DIM
            val outBitmap = Bitmap.createBitmap(outSize, outSize, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(outBitmap)
            canvas.drawColor(android.graphics.Color.WHITE)

            val matrix = Matrix()
            // Move source center to origin
            matrix.postTranslate(-source.width / 2f, -source.height / 2f)
            // Base cover-fit scale so shortest rotated dimension fills viewport
            val isSwapped = ((rotationDegrees.toInt() % 180) + 180) % 180 == 90
            val effectiveW = if (isSwapped) source.height.toFloat() else source.width.toFloat()
            val effectiveH = if (isSwapped) source.width.toFloat() else source.height.toFloat()
            val baseScale = maxOf(outSize / effectiveW, outSize / effectiveH)

            matrix.postRotate(rotationDegrees)
            matrix.postScale(baseScale * scale, baseScale * scale)
            matrix.postTranslate(
                outSize / 2f + offsetXNorm * outSize,
                outSize / 2f + offsetYNorm * outSize
            )

            val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            canvas.drawBitmap(source, matrix, paint)

            val dir = File(context.filesDir, PHOTOS_DIR).apply { mkdirs() }
            val outFile = File(dir, "crew_${UUID.randomUUID()}.jpg")
            FileOutputStream(outFile).use { fos ->
                outBitmap.compress(Bitmap.CompressFormat.JPEG, 85, fos)
            }
            bitmapCache.put(outFile.absolutePath, outBitmap)
            outFile.absolutePath
        } catch (_: Exception) {
            null
        }
    }

    suspend fun saveCompressedPhotoFromUri(context: Context, sourceUri: Uri): String? =
        withContext(Dispatchers.IO) {
            try {
                val inputBytes = context.contentResolver.openInputStream(sourceUri)?.use {
                    it.readBytes()
                } ?: return@withContext null
                val raw = decodeScaledBitmap(inputBytes, MAX_DIM) ?: return@withContext null
                val dir = File(context.filesDir, PHOTOS_DIR).apply { mkdirs() }
                val outFile = File(dir, "crew_${UUID.randomUUID()}.jpg")
                FileOutputStream(outFile).use { fos ->
                    raw.compress(Bitmap.CompressFormat.JPEG, 82, fos)
                }
                bitmapCache.put(outFile.absolutePath, raw)
                outFile.absolutePath
            } catch (_: Exception) {
                null
            }
        }

    private fun decodeScaledBitmap(bytes: ByteArray, maxDim: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sample = 1
        while (bounds.outWidth / sample > maxDim * 2 || bounds.outHeight / sample > maxDim * 2) {
            sample *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
        val raw = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOpts) ?: return null

        val maxSide = maxOf(raw.width, raw.height)
        return if (maxSide > maxDim) {
            val scale = maxDim.toFloat() / maxSide.toFloat()
            val matrix = Matrix().apply { postScale(scale, scale) }
            Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true).also {
                if (it != raw) raw.recycle()
            }
        } else {
            raw
        }
    }
}
