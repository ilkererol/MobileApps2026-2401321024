package com.example.mypetapp.ui.qr

import android.graphics.Bitmap
import android.graphics.Color
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import java.io.File
import java.io.FileOutputStream

object QrGenerator {
    private const val MARGIN = 2
    private const val PNG_QUALITY = 100

    fun generate(
        content: String,
        size: Int,
    ): Bitmap {
        val hints =
            mapOf(
                EncodeHintType.CHARACTER_SET to "UTF-8",
                EncodeHintType.MARGIN to MARGIN,
                EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
            )
        val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, size, size, hints)
        val pixels =
            IntArray(size * size) { index ->
                if (matrix[index % size, index / size]) Color.BLACK else Color.WHITE
            }
        return Bitmap.createBitmap(pixels, size, size, Bitmap.Config.ARGB_8888)
    }

    fun saveAsPng(
        bitmap: Bitmap,
        dir: File,
        fileName: String,
    ): File {
        dir.mkdirs()
        val file = File(dir, fileName)
        FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, PNG_QUALITY, it) }
        return file
    }
}
