package com.omar.cryptox.ui.steganography

import android.graphics.Bitmap
import android.graphics.Color
import kotlin.math.min

object LSBEncoder {
    private const val END_MARKER = "#END#"

    fun encode(bitmap: Bitmap, message: String): Bitmap {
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

        return resultBitmap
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