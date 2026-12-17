// ImageShrinker.kt: Shrinks photos so they fit the server's upload limits.
package com.example.frankiefinder

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import java.io.ByteArrayOutputStream
import java.io.IOException
import androidx.core.graphics.scale

/**
 * Shrinks a photo so the server's upload script will accept it.
 * The script rejects images over 5 MB, 5000 px per side, or 12 million total pixels.
 * Must be called off the main thread, since it reads and compresses a full image.
 * @param context (Context) used to open the photo's Uri.
 * @param uri (Uri) the photo to shrink.
 * @param maxBytes (Int) the largest file size allowed for the result.
 * @param maxSide (Int) the longest side allowed for the result, in pixels.
 * @return (ByteArray) the shrunken photo as JPEG data.
 * @throws IOException if the photo can't be read.
 */
fun shrinkPhoto(
    context: Context,
    uri: Uri,
    maxBytes: Int = 1_500_000, // 1.5 MB, well under the server's 5 MB limit
    maxSide: Int = 1920       // longest side in pixels
): ByteArray {
    val resolver = context.contentResolver

    // Read only the dimensions, not the whole image
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }

    // Load a smaller version so a huge photo doesn't run out of memory.
    // sample = 2 loads the photo at half its width and height, 4 at a quarter, and so on
    var sample = 1
    while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= maxSide) sample *= 2
    val options = BitmapFactory.Options().apply { inSampleSize = sample }
    val original = resolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, options)
    } ?: throw IOException("Couldn't read photo")

    // Resize to maxSide and fix the rotation. Cameras often save photos sideways and store
    // the angle in the EXIF data, which is lost when the photo is compressed again
    val degrees = resolver.openInputStream(uri)?.use { ExifInterface(it).rotationDegrees } ?: 0
    val scale = minOf(1f, maxSide.toFloat() / maxOf(original.width, original.height))
    val matrix = Matrix().apply {
        postScale(scale, scale)
        postRotate(degrees.toFloat())
    }
    var bitmap = Bitmap.createBitmap(
        original, 0, 0, original.width, original.height, matrix, true
    )

    // Lower the quality, then the dimensions, until it fits
    var quality = 90
    while (true) {
        val out = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
        if (out.size() <= maxBytes) return out.toByteArray()

        if (quality > 50) {
            // Try lower quality first, since it keeps the photo's full dimensions
            quality -= 10
        } else {
            // Quality is as low as it should go, so make the photo 25% smaller and try again
            bitmap = bitmap.scale(
                (bitmap.width * 0.75f).toInt().coerceAtLeast(1),
                (bitmap.height * 0.75f).toInt().coerceAtLeast(1)
            )
            quality = 80
        }
    }
}