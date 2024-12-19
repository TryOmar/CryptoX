package com.omar.cryptox.ui.steganography

import android.graphics.Bitmap
import android.graphics.Color
import kotlin.math.log10
import kotlin.math.pow
object LSBEncoder {
    fun encode(bitmap: Bitmap, bytes: ByteArray): Pair<Bitmap, Double> {
        // Add null character as a terminator
        val dataWithTerminator = bytes + 0.toByte()

        // Convert bytes to bits
        val bits = dataWithTerminator.flatMap { byte ->
            (7 downTo 0).map { (byte.toInt() shr it) and 1 }
        }

        // Check if image has enough capacity (now considering all 8 bits per channel)
        val maxBits = bitmap.width * bitmap.height * 3 * 8 // 3 channels (RGB) * 8 bits per channel
        require(bits.size <= maxBits) { "Image is too small to hide this data" }

        // Create mutable copy of bitmap
        val resultBitmap = bitmap.copy(Bitmap.Config.ARGB_8888, true)
        var bitIndex = 0
        var mse = 0.0

        // Embed bits into the image
        for (bitPos in 0 until 8) { // Iterate over all 8 bits (LSB to MSB)
            for (y in 0 until bitmap.height) {
                for (x in 0 until bitmap.width) {
                    if (bitIndex >= bits.size) break

                    val pixel = bitmap.getPixel(x, y)
                    val originalRed = Color.red(pixel)
                    val originalGreen = Color.green(pixel)
                    val originalBlue = Color.blue(pixel)

                    // Modify each channel bit by bit
                    val newRed = if (bitIndex < bits.size) (originalRed and (1 shl bitPos).inv()) or (bits[bitIndex++] shl bitPos) else originalRed
                    val newGreen = if (bitIndex < bits.size) (originalGreen and (1 shl bitPos).inv()) or (bits[bitIndex++] shl bitPos) else originalGreen
                    val newBlue = if (bitIndex < bits.size) (originalBlue and (1 shl bitPos).inv()) or (bits[bitIndex++] shl bitPos) else originalBlue

                    // Update MSE
                    mse += (originalRed - newRed).toDouble().pow(2)
                    mse += (originalGreen - newGreen).toDouble().pow(2)
                    mse += (originalBlue - newBlue).toDouble().pow(2)

                    // Set pixel with modified values
                    resultBitmap.setPixel(x, y, Color.argb(Color.alpha(pixel), newRed, newGreen, newBlue))
                }
                if (bitIndex >= bits.size) break
            }
            if (bitIndex >= bits.size) break
        }

        // Calculate PSNR
        mse /= (3 * bitmap.width * bitmap.height)
        val psnr = if (mse > 0) 10 * log10((255.0 * 255.0) / mse) else Double.POSITIVE_INFINITY

        return Pair(resultBitmap, psnr)
    }

    fun decode(bitmap: Bitmap): ByteArray {
        val bits = mutableListOf<Int>()
        val decodedBytes = mutableListOf<Byte>()

        outer@ for (y in 0 until bitmap.height) {
            for (x in 0 until bitmap.width) {
                val pixel = bitmap.getPixel(x, y)
                bits.add(Color.red(pixel) and 1)
                bits.add(Color.green(pixel) and 1)
                bits.add(Color.blue(pixel) and 1)

                while (bits.size >= 8) {
                    val byte = bits.take(8).fold(0) { acc, bit -> (acc shl 1) or bit }.toByte()
                    bits.subList(0, 8).clear()
                    decodedBytes.add(byte)
                    if (byte == 0.toByte()) return decodedBytes.toByteArray()
                }
            }
        }
        return decodedBytes.toByteArray()
    }
}
