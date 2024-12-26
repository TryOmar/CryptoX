package com.omar.cryptox.ui.steganography

import android.graphics.Bitmap
import android.graphics.Color
import kotlin.math.log10
import kotlin.math.pow

object LSBEncoder {
    private const val LENGTH_BYTES = 4 // Use 4 bytes to store length (supports up to 2^32 bytes)

    fun encode(bitmap: Bitmap, bytes: ByteArray): Pair<Bitmap, Double> {
        // Convert length to bytes and prepend to data
        val lengthBytes = bytes.size.toByteArray()
        val dataWithLength = lengthBytes + bytes

        // Convert bytes to bits
        val bits = dataWithLength.flatMap { byte ->
            (7 downTo 0).map { (byte.toInt() shr it) and 1 }
        }

        // Check if image has enough capacity
        val maxBits = bitmap.width * bitmap.height * 3 * 8 // 3 channels (RGB) * 8 bits per channel
        require(bits.size <= maxBits) { "Image is too small to hide this data" }

        // Create mutable copy of bitmap
        val resultBitmap = bitmap.copy(Bitmap.Config.ARGB_8888, true)
        var bitIndex = 0
        var mseSum = 0.0
        var pixelCount = 0L

        // Embed bits into the image
        for (bitPos in 0 until 8) { // Iterate over all 8 bits (LSB to MSB)
            for (y in 0 until bitmap.height) {
                for (x in 0 until bitmap.width) {
                    if (bitIndex >= bits.size) break
                    val pixel = resultBitmap.getPixel(x, y)
                    val originalRed = Color.red(pixel)
                    val originalGreen = Color.green(pixel)
                    val originalBlue = Color.blue(pixel)

                    // Local function using enclosing scope variables
                    fun embed(channel: Int) = if (bitIndex < bits.size)
                        (channel and (1 shl bitPos).inv()) or (bits[bitIndex++] shl bitPos)
                    else channel

                    val newRed = embed(originalRed)
                    val newGreen = embed(originalGreen)
                    val newBlue = embed(originalBlue)

                    // Update MSE using incremental calculation
                    val redDiff = (originalRed - newRed).toDouble()
                    val greenDiff = (originalGreen - newGreen).toDouble()
                    val blueDiff = (originalBlue - newBlue).toDouble()
                    
                    // Calculate squared differences and update running average
                    val squaredDiff = (redDiff * redDiff + greenDiff * greenDiff + blueDiff * blueDiff) / 3.0
                    pixelCount++
                    mseSum += (squaredDiff - mseSum) / pixelCount

                    // Set pixel with modified values
                    resultBitmap.setPixel(x, y, Color.argb(Color.alpha(pixel), newRed, newGreen, newBlue))
                }
                if (bitIndex >= bits.size) break
            }
            if (bitIndex >= bits.size) break
        }

        // Calculate PSNR with numerical stability check
        val psnr = when {
            mseSum < 1e-10 -> Double.POSITIVE_INFINITY  // Effectively no difference
            mseSum > 255.0 * 255.0 -> 0.0  // MSE larger than maximum possible pixel difference
            else -> 10 * log10((255.0 * 255.0) / mseSum)
        }

        return Pair(resultBitmap, psnr)
    }

    fun decode(bitmap: Bitmap): ByteArray {
        val bits = mutableListOf<Int>()
        val decodedBytes = mutableListOf<Byte>()
        var length: Int? = null
        var bytesRead = 0
        var bitIndex = 0

        // Local function to extract bits from a channel
        fun extract(channel: Int, bitPos: Int): Int = (channel shr bitPos) and 1

        for (bitPos in 0 until 8) { // Iterate over all 8 bits (LSB to MSB)
            for (y in 0 until bitmap.height) {
                for (x in 0 until bitmap.width) {
                    val pixel = bitmap.getPixel(x, y)
                    
                    bits.add(extract(Color.red(pixel), bitPos))
                    bits.add(extract(Color.green(pixel), bitPos))
                    bits.add(extract(Color.blue(pixel), bitPos))

                    while (bits.size >= 8) {
                        val byte = bits.take(8).fold(0) { acc, bit -> (acc shl 1) or bit }.toByte()
                        bits.subList(0, 8).clear()
                        decodedBytes.add(byte)
                        bytesRead++

                        // First read the length (stored in first 4 bytes)
                        if (bytesRead == LENGTH_BYTES) {
                            length = decodedBytes.toByteArray().toInt()
                            decodedBytes.clear() // Clear the length bytes
                        } else if (length != null && decodedBytes.size == length) {
                            return decodedBytes.toByteArray()
                        }
                    }
                }
            }
        }

        return decodedBytes.toByteArray()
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
