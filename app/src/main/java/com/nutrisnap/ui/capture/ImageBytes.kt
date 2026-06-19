package com.nutrisnap.ui.capture

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.ByteArrayOutputStream
import java.io.File
import kotlin.math.max
import kotlin.math.min

/** Create a temp file + content Uri for the camera to write into. */
fun createTempImageUri(context: Context): Uri {
    val file = File.createTempFile("snap_", ".jpg", context.cacheDir)
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
}

/**
 * Read an image Uri, downscale it, and return JPEG bytes — keeps the upload
 * small (the iOS app did the same with jpegData(0.7)).
 */
fun uriToJpegBytes(context: Context, uri: Uri, maxDim: Int = 1280, quality: Int = 80): ByteArray {
    val bitmap = context.contentResolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it)
    } ?: return ByteArray(0)

    val scale = min(1f, maxDim.toFloat() / max(bitmap.width, bitmap.height))
    val scaled = if (scale < 1f) {
        Bitmap.createScaledBitmap(bitmap, (bitmap.width * scale).toInt(), (bitmap.height * scale).toInt(), true)
    } else {
        bitmap
    }
    return ByteArrayOutputStream().use { out ->
        scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
        out.toByteArray()
    }
}
