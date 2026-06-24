package io.zaie.cufukaifai.core.util

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.ByteArrayOutputStream
import java.util.Locale

object ImageUtils {
    fun compressImage(bytes: ByteArray, quality: Int = 70, maxDimension: Int = 1200): ByteArray {
        val options = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)

        var width = options.outWidth
        var height = options.outHeight

        if (width <= 0 || height <= 0) return bytes

        // Scale down if too large
        if (width > maxDimension || height > maxDimension) {
            if (width > height) {
                height = (height * maxDimension.toDouble() / width).toInt()
                width = maxDimension
            } else {
                width = (width * maxDimension.toDouble() / height).toInt()
                height = maxDimension
            }
        }

        val originalBitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return bytes
        val scaledBitmap = Bitmap.createScaledBitmap(
            originalBitmap,
            width,
            height,
            true
        )

        val outputStream = ByteArrayOutputStream()
        scaledBitmap.compress(Bitmap.CompressFormat.JPEG, quality, outputStream)
        return outputStream.toByteArray()
    }

    fun isMoreThanMb(bytes: ByteArray, mb: Int = 1): Boolean {
        return bytes.size > mb * 1024 * 1024
    }

    fun bytesToSizeString(bytes: ByteArray): String {
        val sizeKb = bytes.size / 1024
        return if (sizeKb > 1024) {
            String.format(Locale.getDefault(), "%.2f MB", sizeKb / 1024.0)
        } else {
            "$sizeKb KB"
        }
    }
}
