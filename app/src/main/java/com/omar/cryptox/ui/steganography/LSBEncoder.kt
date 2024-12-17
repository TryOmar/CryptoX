package com.omar.cryptox.ui.steganography

import android.graphics.Bitmap
import android.graphics.Color
import kotlin.math.log10
import kotlin.math.pow

object LSBEncoder {
    private const val END_MARKER = "#END#"

    fun encode(bitmap: Bitmap, message: String): Pair<Bitmap, Double> {
        val messageWithMarker = "$message$END_MARKER"
        val messageBits = messageWithMarker.flatMap { char ->
            char.code.toString(2).padStart(8, '0').map { it == '1' }
        }

        if (messageBits.size > bitmap.width * bitmap.height * 3) {
            throw Exception("Message is too large for this image")
        }

        val resultBitmap = bitmap.copy(Bitmap.Config.ARGB_8888, true)
        var bitIndex = 0

        for (y in 0 until bitmap.height) {
            for (x in 0 until bitmap.width) {
                if (bitIndex >= messageBits.size) break

                val pixel = bitmap.getPixel(x, y)
                var red = Color.red(pixel)
                var green = Color.green(pixel)
                var blue = Color.blue(pixel)

                // Modify red component
                if (bitIndex < messageBits.size) {
                    red = (red and 0xFE) or (if (messageBits[bitIndex]) 1 else 0)
                    bitIndex++
                }

                // Modify green component
                if (bitIndex < messageBits.size) {
                    green = (green and 0xFE) or (if (messageBits[bitIndex]) 1 else 0)
                    bitIndex++
                }

                // Modify blue component
                if (bitIndex < messageBits.size) {
                    blue = (blue and 0xFE) or (if (messageBits[bitIndex]) 1 else 0)
                    bitIndex++
                }

                resultBitmap.setPixel(x, y, Color.argb(
                    Color.alpha(pixel),
                    red,
                    green,
                    blue
                ))
            }
        }

        val psnr = calculatePSNR(bitmap, resultBitmap)
        return Pair(resultBitmap, psnr)
    }

    private fun calculatePSNR(original: Bitmap, modified: Bitmap): Double {
        var mse = 0.0
        val width = original.width
        val height = original.height

        for (y in 0 until height) {
            for (x in 0 until width) {
                val originalPixel = original.getPixel(x, y)
                val modifiedPixel = modified.getPixel(x, y)

                val rDiff = Color.red(originalPixel) - Color.red(modifiedPixel)
                val gDiff = Color.green(originalPixel) - Color.green(modifiedPixel)
                val bDiff = Color.blue(originalPixel) - Color.blue(modifiedPixel)

                mse += (rDiff * rDiff + gDiff * gDiff + bDiff * bDiff).toDouble()
            }
        }

        // MSE per channel
        mse /= (width * height * 3)

        // Avoid division by zero and log of zero
        if (mse == 0.0) return Double.POSITIVE_INFINITY

        // PSNR calculation: 10 * log10(MAX^2 / MSE), where MAX is 255 for 8-bit images
        return 10 * log10(255.0.pow(2) / mse)
    }

    fun decode(bitmap: Bitmap): String {
        val bits = mutableListOf<Boolean>()
        var messageBuilder = StringBuilder()
        var endMarkerFound = false

        pixelLoop@ for (y in 0 until bitmap.height) {
            for (x in 0 until bitmap.width) {
                val pixel = bitmap.getPixel(x, y)
                
                // Extract from red component
                bits.add((Color.red(pixel) and 1) == 1)
                if (bits.size == 8) {
                    val char = bitsToChar(bits)
                    messageBuilder.append(char)
                    bits.clear()

                    if (messageBuilder.endsWith(END_MARKER)) {
                        endMarkerFound = true
                        break@pixelLoop
                    }
                }

                // Extract from green component
                bits.add((Color.green(pixel) and 1) == 1)
                if (bits.size == 8) {
                    val char = bitsToChar(bits)
                    messageBuilder.append(char)
                    bits.clear()

                    if (messageBuilder.endsWith(END_MARKER)) {
                        endMarkerFound = true
                        break@pixelLoop
                    }
                }

                // Extract from blue component
                bits.add((Color.blue(pixel) and 1) == 1)
                if (bits.size == 8) {
                    val char = bitsToChar(bits)
                    messageBuilder.append(char)
                    bits.clear()

                    if (messageBuilder.endsWith(END_MARKER)) {
                        endMarkerFound = true
                        break@pixelLoop
                    }
                }
            }
        }

        if (!endMarkerFound) {
            throw Exception("No hidden message found in this image")
        }

        return messageBuilder.toString().removeSuffix(END_MARKER)
    }

    private fun bitsToChar(bits: List<Boolean>): Char {
        var value = 0
        for (i in bits.indices) {
            if (bits[i]) {
                value = value or (1 shl (7 - i))
            }
        }
        return value.toChar()
    }
} 