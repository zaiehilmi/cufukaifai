package com.zaie.cufukaifai.core.util

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.core.graphics.scale
import androidx.exifinterface.media.ExifInterface
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.Locale

object ImageUtils {
    fun compressImage(bytes: ByteArray, quality: Int = 70, maxDimension: Int = 1200): ByteArray {
        val orientation = try {
            ByteArrayInputStream(bytes).use { inputStream ->
                ExifInterface(inputStream).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            }
        } catch (_: Exception) {
            ExifInterface.ORIENTATION_NORMAL
        }

        val options = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)

        var width = options.outWidth
        var height = options.outHeight

        if (width <= 0 || height <= 0) return bytes

        val isRotated90or270 = orientation == ExifInterface.ORIENTATION_ROTATE_90 ||
                orientation == ExifInterface.ORIENTATION_ROTATE_270 ||
                orientation == ExifInterface.ORIENTATION_TRANSPOSE ||
                orientation == ExifInterface.ORIENTATION_TRANSVERSE

        val effectiveWidth = if (isRotated90or270) height else width
        val effectiveHeight = if (isRotated90or270) width else height

        if (effectiveWidth > maxDimension || effectiveHeight > maxDimension) {
            if (effectiveWidth > effectiveHeight) {
                height = (height * maxDimension.toDouble() / effectiveWidth).toInt()
                width = maxDimension
            } else {
                width = (width * maxDimension.toDouble() / effectiveHeight).toInt()
                height = maxDimension
            }
        }

        val originalBitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return bytes

        val scaledBitmap = if (width != originalBitmap.width || height != originalBitmap.height) {
            originalBitmap.scale(width, height).also {
                if (it != originalBitmap) originalBitmap.recycle()
            }
        } else {
            originalBitmap
        }

        val matrix = Matrix().apply {
            when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> postRotate(90f)
                ExifInterface.ORIENTATION_ROTATE_180 -> postRotate(180f)
                ExifInterface.ORIENTATION_ROTATE_270 -> postRotate(270f)
                ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> postScale(-1f, 1f)
                ExifInterface.ORIENTATION_FLIP_VERTICAL -> postScale(1f, -1f)
                ExifInterface.ORIENTATION_TRANSPOSE -> {
                    postRotate(90f); postScale(-1f, 1f)
                }

                ExifInterface.ORIENTATION_TRANSVERSE -> {
                    postRotate(270f); postScale(-1f, 1f)
                }
            }
        }

        val finalBitmap = if (orientation != ExifInterface.ORIENTATION_NORMAL &&
            orientation != ExifInterface.ORIENTATION_UNDEFINED
        ) {
            Bitmap.createBitmap(
                scaledBitmap,
                0,
                0,
                scaledBitmap.width,
                scaledBitmap.height,
                matrix,
                true
            )
                .also { if (it != scaledBitmap) scaledBitmap.recycle() }
        } else {
            scaledBitmap
        }

        val outputStream = ByteArrayOutputStream()
        finalBitmap.compress(Bitmap.CompressFormat.JPEG, quality, outputStream)
        finalBitmap.recycle()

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
