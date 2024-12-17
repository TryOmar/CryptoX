package com.omar.cryptox.ui.steganography

import android.graphics.Bitmap
import android.graphics.Color
import kotlin.math.log10
import kotlin.math.pow

object LSBEncoder {
    fun encode(bitmap: Bitmap, bytes: ByteArray): Pair<Bitmap, Double> {
        // Create mutable copy of bitmap
        val resultBitmap = bitmap.copy(Bitmap.Config.ARGB_8888, true)
        
        // Convert bytes to bits
        val bits = bytes.flatMap { byte ->
            (7 downTo 0).map { (byte.toInt() shr it) and 1 }
        }

        // Check if image has enough capacity
        if (bits.size > bitmap.width * bitmap.height) {
            throw IllegalArgumentException("Image is too small to hide this data")
        }

        var bitIndex = 0
        var mse = 0.0 // Mean Square Error for PSNR calculation

        // Embed bits into least significant bits of pixel RGB values
        for (y in 0 until bitmap.height) {
            for (x in 0 until bitmap.width) {
                if (bitIndex >= bits.size) break

                val pixel = bitmap.getPixel(x, y)
                val originalRed = Color.red(pixel)
                val originalGreen = Color.green(pixel)
                val originalBlue = Color.blue(pixel)

                // Modify RGB values to store bits
                val newRed = if (bitIndex < bits.size) {
                    (originalRed and 0xFE) or bits[bitIndex++]
                } else originalRed

                val newGreen = if (bitIndex < bits.size) {
                    (originalGreen and 0xFE) or bits[bitIndex++]
                } else originalGreen

                val newBlue = if (bitIndex < bits.size) {
                    (originalBlue and 0xFE) or bits[bitIndex++]
                } else originalBlue

                // Calculate MSE contribution
                mse += (originalRed - newRed).toDouble().pow(2)
                mse += (originalGreen - newGreen).toDouble().pow(2)
                mse += (originalBlue - newBlue).toDouble().pow(2)

                // Set modified pixel
                resultBitmap.setPixel(x, y, Color.argb(
                    Color.alpha(pixel),
                    newRed,
                    newGreen,
                    newBlue
                ))
            }
            if (bitIndex >= bits.size) break
        }

        // Calculate PSNR
        mse /= (3 * bitmap.width * bitmap.height) // Normalize MSE
        val psnr = if (mse > 0) {
            10 * log10((255.0 * 255.0) / mse)
        } else {
            Double.POSITIVE_INFINITY
        }

        return Pair(resultBitmap, psnr)
    }

    fun decode(bitmap: Bitmap): ByteArray {
        val bits = mutableListOf<Int>()

        // Extract bits from least significant bits of pixel RGB values
        for (y in 0 until bitmap.height) {
            for (x in 0 until bitmap.width) {
                val pixel = bitmap.getPixel(x, y)
                
                // Extract LSB from each color channel
                bits.add(Color.red(pixel) and 1)
                bits.add(Color.green(pixel) and 1)
                bits.add(Color.blue(pixel) and 1)
            }
        }

        // Convert bits back to bytes
        return bits.chunked(8) { chunk ->
            chunk.foldIndexed(0) { index, acc, bit ->
                acc or (bit shl (7 - index))
            }.toByte()
        }.toByteArray()
    }
} 