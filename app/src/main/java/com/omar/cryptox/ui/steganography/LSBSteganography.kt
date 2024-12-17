package com.omar.cryptox.ui.steganography

import android.graphics.Bitmap
import android.graphics.Color
import java.nio.charset.StandardCharsets

object LSBSteganography {
    private const val END_MARKER = "#END#"

    fun hideText(bitmap: Bitmap, text: String): Bitmap {
        val textToHide = text + END_MARKER
        val binaryText = textToBinary(textToHide)
        
        if (binaryText.length > bitmap.width * bitmap.height) {
            throw IllegalArgumentException("Image is too small to hide this message")
        }

        val resultBitmap = bitmap.copy(Bitmap.Config.ARGB_8888, true)
        var binaryIndex = 0

        for (x in 0 until bitmap.width) {
            for (y in 0 until bitmap.height) {
                if (binaryIndex < binaryText.length) {
                    val pixel = bitmap.getPixel(x, y)
                    val newPixel = if (binaryText[binaryIndex] == '1') {
                        Color.argb(
                            Color.alpha(pixel),
                            Color.red(pixel) or 1,
                            Color.green(pixel) or 1,
                            Color.blue(pixel) or 1
                        )
                    } else {
                        Color.argb(
                            Color.alpha(pixel),
                            Color.red(pixel) and 254,
                            Color.green(pixel) and 254,
                            Color.blue(pixel) and 254
                        )
                    }
                    resultBitmap.setPixel(x, y, newPixel)
                    binaryIndex++
                } else {
                    break
                }
            }
            if (binaryIndex >= binaryText.length) break
        }

        return resultBitmap
    }

    fun extractText(bitmap: Bitmap): String {
        val binaryBuilder = StringBuilder()
        var endFound = false
        var invalidDataCount = 0
        val maxInvalidData = 1000 // Threshold for invalid data before giving up

        try {
            outer@ for (x in 0 until bitmap.width) {
                for (y in 0 until bitmap.height) {
                    val pixel = bitmap.getPixel(x, y)
                    val bit = if ((Color.red(pixel) and 1) == 1 &&
                        (Color.green(pixel) and 1) == 1 &&
                        (Color.blue(pixel) and 1) == 1
                    ) '1' else '0'
                    binaryBuilder.append(bit)

                    try {
                        val currentText = binaryToText(binaryBuilder.toString())
                        if (currentText.endsWith(END_MARKER)) {
                            endFound = true
                            break@outer
                        }
                    } catch (e: Exception) {
                        invalidDataCount++
                        if (invalidDataCount > maxInvalidData) {
                            throw IllegalArgumentException("No valid hidden message found")
                        }
                    }

                    // Prevent processing too much data
                    if (binaryBuilder.length > bitmap.width * bitmap.height) {
                        throw IllegalArgumentException("Data exceeds image capacity")
                    }
                }
            }

            if (!endFound) {
                throw IllegalArgumentException("No hidden message found")
            }

            val extractedText = binaryToText(binaryBuilder.toString())
            return extractedText.substring(0, extractedText.length - END_MARKER.length)
        } catch (e: Exception) {
            when (e) {
                is IllegalArgumentException -> throw e
                else -> throw IllegalArgumentException("Failed to process image data")
            }
        }
    }

    private fun textToBinary(text: String): String {
        return text.toByteArray(StandardCharsets.UTF_8)
            .joinToString("") { byte ->
                String.format("%8s", byte.toString(2))
                    .replace(' ', '0')
            }
    }

    private fun binaryToText(binary: String): String {
        try {
            val paddedBinary = if (binary.length % 8 != 0) {
                binary.padEnd((binary.length / 8 + 1) * 8, '0')
            } else {
                binary
            }

            val bytes = paddedBinary.chunked(8)
                .map { it.toInt(2).toByte() }
                .toByteArray()
            return String(bytes, StandardCharsets.UTF_8)
        } catch (e: Exception) {
            throw IllegalArgumentException("Invalid binary data")
        }
    }
} 