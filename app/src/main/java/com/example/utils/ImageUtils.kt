package com.example.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import android.util.Log
import java.io.ByteArrayOutputStream

object ImageUtils {
    private const val TAG = "ImageUtils"

    /**
     * Safely compresses any raw byte array of an image.
     */
    fun compressImageBytes(bytes: ByteArray, maxDimension: Int = 600): ByteArray? {
        return try {
            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
            
            var scale = 1
            if (options.outWidth > maxDimension || options.outHeight > maxDimension) {
                scale = Math.max(options.outWidth, options.outHeight) / maxDimension
            }
            
            val decodeOptions = BitmapFactory.Options().apply {
                inSampleSize = Math.max(1, scale)
            }
            val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOptions) ?: return null
            
            val outStream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 75, outStream)
            val result = outStream.toByteArray()
            bitmap.recycle()
            result
        } catch (t: Throwable) {
            Log.e(TAG, "Failed to compress image bytes", t)
            null
        }
    }

    /**
     * Safely reads a Uri, decodes it with a sample size (without loading the entire large image into memory),
     * compresses it, and returns a Base64 data URL.
     * Catches all [Throwable]s (including OutOfMemoryError and SecurityException) to prevent app crashes.
     */
    fun uriToCompressedBase64(context: Context, uri: Uri, maxDimension: Int = 600): String? {
        return try {
            val contentResolver = context.contentResolver
            
            // Step 1: Decode image bounds only (extremely lightweight, no OutOfMemoryError)
            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            try {
                contentResolver.openInputStream(uri)?.use { inputStream ->
                    BitmapFactory.decodeStream(inputStream, null, options)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error decoding image bounds", e)
                return null
            }
            
            // Step 2: Calculate scale (inSampleSize)
            var scale = 1
            if (options.outWidth > maxDimension || options.outHeight > maxDimension) {
                scale = Math.max(options.outWidth, options.outHeight) / maxDimension
            }
            
            // Step 3: Decode the scaled down bitmap directly from stream
            val decodeOptions = BitmapFactory.Options().apply {
                inSampleSize = Math.max(1, scale)
            }
            val bitmap = try {
                contentResolver.openInputStream(uri)?.use { inputStream ->
                    BitmapFactory.decodeStream(inputStream, null, decodeOptions)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error decoding scaled bitmap stream", e)
                null
            } ?: return null
            
            // Step 4: Compress the bitmap to JPEG
            val outStream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 75, outStream)
            val compressedBytes = outStream.toByteArray()
            bitmap.recycle()
            
            // Step 5: Encode to Base64 (using NO_WRAP to avoid newline formatting issues)
            val base64Str = Base64.encodeToString(compressedBytes, Base64.NO_WRAP)
            val mimeType = contentResolver.getType(uri) ?: "image/png"
            "data:$mimeType;base64,$base64Str"
        } catch (t: Throwable) {
            Log.e(TAG, "Critical failure resolving Uri to compressed Base64", t)
            null
        }
    }

    /**
     * Converts a Base64 data URL model into a ByteArray so that Coil can decode and display it correctly.
     */
    fun getCoilModel(model: Any?): Any? {
        if (model is String && model.startsWith("data:image")) {
            return try {
                val base64Str = model.substringAfter(",")
                Base64.decode(base64Str, Base64.DEFAULT)
            } catch (e: Exception) {
                model
            }
        }
        return model
    }
}
