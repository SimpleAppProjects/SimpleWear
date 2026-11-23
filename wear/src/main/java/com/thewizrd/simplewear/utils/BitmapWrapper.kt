package com.thewizrd.simplewear.utils

import android.graphics.Bitmap
import com.thewizrd.shared_resources.utils.ImageUtils.toBitmap
import java.security.MessageDigest

/**
 * A wrapper class for [Bitmap] that implements [equals] and [hashCode] for use in data classes
 * and StateFlows.
 *
 * Bitmaps normally use reference equality, which can cause issues with StateFlow distinctUntilChanged()
 * if a new Bitmap instance is created with the same pixels, or if you want to avoid unnecessary
 * recompositions in Jetpack Compose.
 */
class BitmapWrapper(val bitmap: Bitmap?, val hash: String? = null) {

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as BitmapWrapper

        if (bitmap == null && other.bitmap == null) return true
        if (bitmap == null || other.bitmap == null) return false

        // If we have a hash for both, compare the hashes for fast equality
        if (hash != null && other.hash != null) {
            return hash == other.hash
        }

        // Fallback to referential equality to avoid expensive pixel comparison
        return bitmap === other.bitmap
    }

    override fun hashCode(): Int {
        if (hash != null) return hash.hashCode()
        var result = bitmap?.width ?: 0
        result = 31 * result + (bitmap?.height ?: 0)
        result = 31 * result + bitmap?.config.hashCode()
        return result
    }
}

/**
 * Convenience extension function to wrap a Bitmap
 */
fun Bitmap.wrapBitmap(hash: String? = null): BitmapWrapper = BitmapWrapper(this, hash)

/**
 * Convenience extension function to convert a ByteArray to a BitmapWrapper
 */
suspend fun ByteArray?.wrapBitmap(): BitmapWrapper {
    val bitmap = this?.toBitmap()
    val hash = this?.let {
        val md = MessageDigest.getInstance("MD5")
        md.update(it)
        val digest = md.digest()
        digest.joinToString("") { byte -> "%02x".format(byte) }
    }
    return BitmapWrapper(bitmap, hash)
}
