package com.example.mypetapp.util

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object PhotoStorage {
    private const val MAX_SIZE = 512
    private const val JPEG_QUALITY = 85

    fun calculateSampleSize(
        width: Int,
        height: Int,
        maxSize: Int = MAX_SIZE,
    ): Int {
        var sample = 1
        while (width / (sample * 2) >= maxSize && height / (sample * 2) >= maxSize) {
            sample *= 2
        }
        return sample
    }

    fun saveScaled(
        resolver: ContentResolver,
        dir: File,
        source: Uri,
    ): String? = runCatching { copyScaled(resolver, dir, source) }.getOrNull()

    private fun copyScaled(
        resolver: ContentResolver,
        dir: File,
        source: Uri,
    ): String {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(source)?.use {
            BitmapFactory.decodeStream(it, null, bounds)
        }
        val options =
            BitmapFactory.Options().apply {
                inSampleSize = calculateSampleSize(bounds.outWidth, bounds.outHeight)
            }
        val bitmap =
            checkNotNull(
                resolver.openInputStream(source)?.use {
                    BitmapFactory.decodeStream(it, null, options)
                },
            ) { "Cannot decode image" }
        dir.mkdirs()
        val file = File(dir, "${UUID.randomUUID()}.jpg")
        FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, it) }
        bitmap.recycle()
        return Uri.fromFile(file).toString()
    }
}
