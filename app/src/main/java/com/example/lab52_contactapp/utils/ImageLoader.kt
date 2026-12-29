package com.example.lab52_contactapp.utils

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.exifinterface.media.ExifInterface
import java.io.File

object ImageLoader {
    /**
     * Đọc ảnh đã thu nhỏ (gần [targetPx]) để không tốn bộ nhớ, và xoay đúng chiều theo EXIF.
     * Trả về null nếu file không tồn tại hoặc hỏng. Gọi trên luồng nền.
     */
    fun loadAvatar(path: String, targetPx: Int): Bitmap? = try {
        val file = File(path)
        if (!file.exists() || file.length() == 0L) {
            null
        } else {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(path, bounds)
            var sample = 1
            while (bounds.outWidth / (sample * 2) >= targetPx && bounds.outHeight / (sample * 2) >= targetPx) {
                sample *= 2
            }
            val bitmap = BitmapFactory.decodeFile(path, BitmapFactory.Options().apply { inSampleSize = sample })
            bitmap?.let { rotateIfNeeded(path, it) }
        }
    } catch (e: Exception) {
        null
    }

    private fun rotateIfNeeded(path: String, bitmap: Bitmap): Bitmap {
        val degrees = when (
            ExifInterface(path).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
        ) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> return bitmap
        }
        val matrix = Matrix().apply { postRotate(degrees) }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }
}
