package com.omar.cryptox.ui.steganography

import android.graphics.Bitmap
import android.graphics.Color
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.log2

object PVDEncoder {
    private const val END_MARKER = "#END#"
    private val ranges = listOf(
        0..7,      // 3 bits
        8..15,     // 3 bits
        16..31,    // 4 bits
        32..63,    // 5 bits
        64..127,   // 6 bits
        128..255   // 7 bits
    )

    fun encode(bitmap: Bitmap, message: String): Bitmap {
        val messageWithMarker = "$message$END_MARKER"
        val messageBits = messageWithMarker.flatMap { char ->
            char.code.toString(2).padStart(8, '0').map { it == '1' }
        }

        val resultBitmap = bitmap.copy(Bitmap.Config.ARGB_8888, true)
        var bitIndex = 0

        for (y in 0 until bitmap.height - 1) {
            for (x in 0 until bitmap.width - 1) {
                if (bitIndex >= messageBits.size) break

                val pixel1 = bitmap.getPixel(x, y)
                val pixel2 = bitmap.getPixel(x + 1, y)

                val gray1 = getGrayValue(pixel1)
                val gray2 = getGrayValue(pixel2)
                val diff = abs(gray1 - gray2)

                val range = ranges.find { diff in it } ?: ranges.last()
                val capacity = floor(log2((range.last - range.first + 1).toDouble())).toInt()

                if (bitIndex + capacity > messageBits.size) break

                val bits = messageBits.subList(bitIndex, bitIndex + capacity)
                val newDiff = embedBits(diff, bits, range)
                bitIndex += capacity

                val (newGray1, newGray2) = adjustPixels(gray1, gray2, diff, newDiff)

                resultBitmap.setPixel(x, y, grayToColor(newGray1))
                resultBitmap.setPixel(x + 1, y, grayToColor(newGray2))
            }
        }

        return resultBitmap
    }

    fun decode(bitmap: Bitmap): String {
        val bits = mutableListOf<Boolean>()
        val messageBuilder = StringBuilder()
        var endMarkerFound = false

        pixelLoop@ for (y in 0 until bitmap.height - 1) {
            for (x in 0 until bitmap.width - 1) {
                val gray1 = getGrayValue(bitmap.getPixel(x, y))
                val gray2 = getGrayValue(bitmap.getPixel(x + 1, y))
                val diff = abs(gray1 - gray2)

                val range = ranges.find { diff in it } ?: ranges.last()
                val capacity = floor(log2((range.last - range.first + 1).toDouble())).toInt()

                val extractedBits = extractBits(diff, capacity, range)
                bits.addAll(extractedBits)

                while (bits.size >= 8) {
                    val char = bitsToChar(bits.take(8))
                    messageBuilder.append(char)
                    repeat(8) { bits.removeAt(0) }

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

    private fun getGrayValue(pixel: Int): Int {
        val red = Color.red(pixel)
        val green = Color.green(pixel)
        val blue = Color.blue(pixel)
        return (red + green + blue) / 3
    }

    private fun grayToColor(gray: Int): Int {
        return Color.rgb(gray, gray, gray)
    }

    private fun embedBits(diff: Int, bits: List<Boolean>, range: IntRange): Int {
        val binaryValue = bits.fold(0) { acc, bit -> (acc shl 1) or if (bit) 1 else 0 }
        return range.first + binaryValue
    }

    private fun extractBits(diff: Int, capacity: Int, range: IntRange): List<Boolean> {
        val value = diff - range.first
        return (capacity - 1 downTo 0).map { i ->
            ((value shr i) and 1) == 1
        }
    }

    private fun adjustPixels(gray1: Int, gray2: Int, oldDiff: Int, newDiff: Int): Pair<Int, Int> {
        val m = if (gray1 >= gray2) 1 else -1
        val delta = newDiff - oldDiff
        val adjustment = delta / 2

        val newGray1 = (gray1 + m * adjustment).coerceIn(0..255)
        val newGray2 = (gray2 - m * (delta - adjustment)).coerceIn(0..255)

        return newGray1 to newGray2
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