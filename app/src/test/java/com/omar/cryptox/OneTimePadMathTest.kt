package com.omar.cryptox

import org.junit.Assert.assertEquals
import org.junit.Test

class OneTimePadMathTest {
    private fun encryptMod26(text: String, key: String): String {
        val processedText = text.uppercase().filter { it.isLetter() }
        return processedText.mapIndexed { index, char ->
            val p = char.code - 'A'.code
            val k = key[index].code - 'A'.code
            (((p + k).mod(26)) + 'A'.code).toChar()
        }.joinToString("")
    }

    private fun decryptMod26(text: String, key: String): String {
        val processedText = text.uppercase().filter { it.isLetter() }
        return processedText.mapIndexed { index, char ->
            val c = char.code - 'A'.code
            val k = key[index].code - 'A'.code
            (((c - k).mod(26)) + 'A'.code).toChar()
        }.joinToString("")
    }

    @Test
    fun allSingleLetterPairsRoundTrip() {
        for (p in 'A'..'Z') {
            for (k in 'A'..'Z') {
                val cipher = encryptMod26(p.toString(), k.toString())
                val plain = decryptMod26(cipher, k.toString())
                assertEquals("Failed for p=$p k=$k", p.toString(), plain)
            }
        }
    }

    @Test
    fun knownWordRoundTrip() {
        val msg = "CRYPTOX"
        val key = "ZEBRAQX"
        val cipher = encryptMod26(msg, key)
        assertEquals(msg, decryptMod26(cipher, key))
    }
}
