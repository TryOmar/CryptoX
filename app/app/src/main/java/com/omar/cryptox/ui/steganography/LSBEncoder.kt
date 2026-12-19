package com.omar.cryptox.ui.steganography

import android.graphics.Bitmap
import android.graphics.Color
import kotlin.math.log10
import kotlin.math.pow

object LSBEncoder {
    private const val LENGTH_BYTES = 4 // Use 4 bytes to store length (supports up to 2^32 bytes)

    fun encode(bitmap: Bitmap, bytes: ByteArray): Pair<Bitmap, Double> {
        // Convert length to bytes and prepend to data (zero boxed bit-list allocation)
        val lengthBytes = bytes.size.toByteArray()
        val dataWithLength = ByteArray(LENGTH_BYTES + bytes.size)
        System.arraycopy(lengthBytes, 0, dataWithLength, 0, LENGTH_BYTES)
        System.arraycopy(bytes, 0, dataWithLength, LENGTH_BYTES, bytes.size)

        val totalBits = dataWithLength.size.toLong() * 8L
        val maxBits = bitmap.width.toLong() * bitmap.height.toLong() * 3L * 8L
        require(totalBits <= maxBits) { "Image is too small to hide this data" }

        // Create mutable copy of bitmap
        val resultBitmap = bitmap.copy(Bitmap.Config.ARGB_8888, true)
        var bitIndex = 0L
        var mseSum = 0.0
        var pixelCount = 0L

        fun nextBit(): Int {
            val byteIdx = (bitIndex ushr 3).toInt()
            val shift = 7 - (bitIndex and 7L).toInt()
            bitIndex++
            return (dataWithLength[byteIdx].toInt() shr shift) and 1
        }

        // Embed bits into the image (preserves v1.x bit-plane order)
        for (bitPos in 0 until 8) {
            for (y in 0 until bitmap.height) {
                for (x in 0 until bitmap.width) {
                    if (bitIndex >= totalBits) break
                    val pixel = resultBitmap.getPixel(x, y)
                    val originalRed = Color.red(pixel)
                    val originalGreen = Color.green(pixel)
                    val originalBlue = Color.blue(pixel)

                    fun embed(channel: Int) = if (bitIndex < totalBits)
                        (channel and (1 shl bitPos).inv()) or (nextBit() shl bitPos)
                    else channel

                    val newRed = embed(originalRed)
                    val newGreen = embed(originalGreen)
                    val newBlue = embed(originalBlue)

                    val redDiff = (originalRed - newRed).toDouble()
                    val greenDiff = (originalGreen - newGreen).toDouble()
                    val blueDiff = (originalBlue - newBlue).toDouble()
                    val squaredDiff = (redDiff * redDiff + greenDiff * greenDiff + blueDiff * blueDiff) / 3.0
                    pixelCount++
                    mseSum += (squaredDiff - mseSum) / pixelCount

                    resultBitmap.setPixel(x, y, Color.argb(Color.alpha(pixel), newRed, newGreen, newBlue))
                }
                if (bitIndex >= totalBits) break
            }
            if (bitIndex >= totalBits) break
        }

        val psnr = when {
            mseSum < 1e-10 -> Double.POSITIVE_INFINITY
            mseSum > 255.0 * 255.0 -> 0.0
            else -> 10 * log10((255.0 * 255.0) / mseSum)
        }

        return Pair(resultBitmap, psnr)
    }

    fun decode(bitmap: Bitmap): ByteArray {
        val maxPayloadBytes = (bitmap.width.toLong() * bitmap.height.toLong() * 3L - LENGTH_BYTES)
        require(maxPayloadBytes >= 0) { "Image is too small to contain hidden data" }

        val lengthHeader = ByteArray(LENGTH_BYTES)
        var payload: ByteArray? = null
        var expectedLength = 0
        var headerBytesRead = 0
        var payloadBytesRead = 0
        var currentByte = 0
        var bitsInByte = 0

        fun processBit(bit: Int): ByteArray? {
            currentByte = (currentByte shl 1) or (bit and 1)
            bitsInByte++
            if (bitsInByte < 8) return null
            val byteVal = currentByte.toByte()
            currentByte = 0
            bitsInByte = 0

            if (payload == null) {
                lengthHeader[headerBytesRead++] = byteVal
                if (headerBytesRead == LENGTH_BYTES) {
                    val parsedLen = lengthHeader.toInt()
                    require(parsedLen in 0..maxPayloadBytes.toInt()) {
                        "No valid hidden data found in this image"
                    }
                    expectedLength = parsedLen
                    if (expectedLength == 0) return ByteArray(0)
                    payload = ByteArray(expectedLength)
                }
            } else {
                val out = payload!!
                out[payloadBytesRead++] = byteVal
                if (payloadBytesRead == expectedLength) {
                    return out
                }
            }
            return null
        }

        for (bitPos in 0 until 8) {
            for (y in 0 until bitmap.height) {
                for (x in 0 until bitmap.width) {
                    val pixel = bitmap.getPixel(x, y)
                    processBit((Color.red(pixel) shr bitPos) and 1)?.let { return it }
                    processBit((Color.green(pixel) shr bitPos) and 1)?.let { return it }
                    processBit((Color.blue(pixel) shr bitPos) and 1)?.let { return it }
                }
            }
        }

        throw IllegalArgumentException("Hidden data appears corrupted or incomplete")
    }

    // Extension function to convert Int to ByteArray
    private fun Int.toByteArray(): ByteArray = ByteArray(LENGTH_BYTES) { i ->
        (this shr (8 * (LENGTH_BYTES - 1 - i))).toByte()
    }

    // Extension function to convert ByteArray to Int
    private fun ByteArray.toInt(): Int {
        require(size == LENGTH_BYTES) { "ByteArray must have exactly $LENGTH_BYTES bytes" }
        return (0 until LENGTH_BYTES).fold(0) { acc, i ->
            (acc shl 8) or (this[i].toInt() and 0xFF)
        }
    }
}
