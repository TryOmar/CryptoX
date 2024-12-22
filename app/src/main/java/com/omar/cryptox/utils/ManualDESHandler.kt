package com.omar.cryptox.utils

import java.util.BitSet

object ManualDESHandler {
    // Initial and Final Permutation Tables
    private val IP = intArrayOf(
        58, 50, 42, 34, 26, 18, 10, 2,
        60, 52, 44, 36, 28, 20, 12, 4,
        62, 54, 46, 38, 30, 22, 14, 6,
        64, 56, 48, 40, 32, 24, 16, 8,
        57, 49, 41, 33, 25, 17, 9, 1,
        59, 51, 43, 35, 27, 19, 11, 3,
        61, 53, 45, 37, 29, 21, 13, 5,
        63, 55, 47, 39, 31, 23, 15, 7
    )

    // Final Permutation Table
    private val FP = intArrayOf(
        40, 8, 48, 16, 56, 24, 64, 32,
        39, 7, 47, 15, 55, 23, 63, 31,
        38, 6, 46, 14, 54, 22, 62, 30,
        37, 5, 45, 13, 53, 21, 61, 29,
        36, 4, 44, 12, 52, 20, 60, 28,
        35, 3, 43, 11, 51, 19, 59, 27,
        34, 2, 42, 10, 50, 18, 58, 26,
        33, 1, 41, 9, 49, 17, 57, 25
    )

    // Key Generation Tables
    private val PC1 = intArrayOf(
        57, 49, 41, 33, 25, 17, 9,
        1, 58, 50, 42, 34, 26, 18,
        10, 2, 59, 51, 43, 35, 27,
        19, 11, 3, 60, 52, 44, 36,
        63, 55, 47, 39, 31, 23, 15,
        7, 62, 54, 46, 38, 30, 22,
        14, 6, 61, 53, 45, 37, 29,
        21, 13, 5, 28, 20, 12, 4
    )


    // Key Generation Tables
    private val PC2 = intArrayOf(
        14, 17, 11, 24, 1, 5,
        3, 28, 15, 6, 21, 10,
        23, 19, 12, 4, 26, 8,
        16, 7, 27, 20, 13, 2,
        41, 52, 31, 37, 47, 55,
        30, 40, 51, 45, 33, 48,
        44, 49, 39, 56, 34, 53,
        46, 42, 50, 36, 29, 32
    )

    // S-boxes
    private val SBOX = arrayOf(
        // S1
        arrayOf(
            intArrayOf(14, 4, 13, 1, 2, 15, 11, 8, 3, 10, 6, 12, 5, 9, 0, 7),
            intArrayOf(0, 15, 7, 4, 14, 2, 13, 1, 10, 6, 12, 11, 9, 5, 3, 8),
            intArrayOf(4, 1, 14, 8, 13, 6, 2, 11, 15, 12, 9, 7, 3, 10, 5, 0),
            intArrayOf(15, 12, 8, 2, 4, 9, 1, 7, 5, 11, 3, 14, 10, 0, 6, 13)
        ),
        // S2
        arrayOf(
            intArrayOf(15, 1, 8, 14, 6, 11, 3, 4, 9, 7, 2, 13, 12, 0, 5, 10),
            intArrayOf(3, 13, 4, 7, 15, 2, 8, 14, 12, 0, 1, 10, 6, 9, 11, 5),
            intArrayOf(0, 14, 7, 11, 10, 4, 13, 1, 5, 8, 12, 6, 9, 3, 2, 15),
            intArrayOf(13, 8, 10, 1, 3, 15, 4, 2, 11, 6, 7, 12, 0, 5, 14, 9)
        ),
        // S3
        arrayOf(
            intArrayOf(10, 0, 9, 14, 6, 3, 15, 5, 1, 13, 12, 7, 11, 4, 2, 8),
            intArrayOf(13, 7, 0, 9, 3, 4, 6, 10, 2, 8, 5, 14, 12, 11, 15, 1),
            intArrayOf(13, 6, 4, 9, 8, 15, 3, 0, 11, 1, 2, 12, 5, 10, 14, 7),
            intArrayOf(1, 10, 13, 0, 6, 9, 8, 7, 4, 15, 14, 3, 11, 5, 2, 12)
        ),
        // S4
        arrayOf(
            intArrayOf(7, 13, 14, 3, 0, 6, 9, 10, 1, 2, 8, 5, 11, 12, 4, 15),
            intArrayOf(13, 8, 11, 5, 6, 15, 0, 3, 4, 7, 2, 12, 1, 10, 14, 9),
            intArrayOf(10, 6, 9, 0, 12, 11, 7, 13, 15, 1, 3, 14, 5, 2, 8, 4),
            intArrayOf(3, 15, 0, 6, 10, 1, 13, 8, 9, 4, 5, 11, 12, 7, 2, 14)
        ),
        // S5
        arrayOf(
            intArrayOf(2, 12, 4, 1, 7, 10, 11, 6, 8, 5, 3, 15, 13, 0, 14, 9),
            intArrayOf(14, 11, 2, 12, 4, 7, 13, 1, 5, 0, 15, 10, 3, 9, 8, 6),
            intArrayOf(4, 2, 1, 11, 10, 13, 7, 8, 15, 9, 12, 5, 6, 3, 0, 14),
            intArrayOf(11, 8, 12, 7, 1, 14, 2, 13, 6, 15, 0, 9, 10, 4, 5, 3)
        ),
        // S6
        arrayOf(
            intArrayOf(12, 1, 10, 15, 9, 2, 6, 8, 0, 13, 3, 4, 14, 7, 5, 11),
            intArrayOf(10, 15, 4, 2, 7, 12, 9, 5, 6, 1, 13, 14, 0, 11, 3, 8),
            intArrayOf(9, 14, 15, 5, 2, 8, 12, 3, 7, 0, 4, 10, 1, 13, 11, 6),
            intArrayOf(4, 3, 2, 12, 9, 5, 15, 10, 11, 14, 1, 7, 6, 0, 8, 13)
        ),
        // S7
        arrayOf(
            intArrayOf(4, 11, 2, 14, 15, 0, 8, 13, 3, 12, 9, 7, 5, 10, 6, 1),
            intArrayOf(13, 0, 11, 7, 4, 9, 1, 10, 14, 3, 5, 12, 2, 15, 8, 6),
            intArrayOf(1, 4, 11, 13, 12, 3, 7, 14, 10, 15, 6, 8, 0, 5, 9, 2),
            intArrayOf(6, 11, 13, 8, 1, 4, 10, 7, 9, 5, 0, 15, 14, 2, 3, 12)
        ),
        // S8
        arrayOf(
            intArrayOf(13, 2, 8, 4, 6, 15, 11, 1, 10, 9, 3, 14, 5, 0, 12, 7),
            intArrayOf(1, 15, 13, 8, 10, 3, 7, 4, 12, 5, 6, 11, 0, 14, 9, 2),
            intArrayOf(7, 11, 4, 1, 9, 12, 14, 2, 0, 6, 10, 13, 15, 3, 5, 8),
            intArrayOf(2, 1, 14, 7, 4, 10, 8, 13, 15, 12, 9, 0, 3, 5, 6, 11)
        )
    )

    // Expansion Table
    private val E = intArrayOf(
        32, 1, 2, 3, 4, 5,
        4, 5, 6, 7, 8, 9,
        8, 9, 10, 11, 12, 13,
        12, 13, 14, 15, 16, 17,
        16, 17, 18, 19, 20, 21,
        20, 21, 22, 23, 24, 25,
        24, 25, 26, 27, 28, 29,
        28, 29, 30, 31, 32, 1
    )

    // Permutation Tables
    private val P = intArrayOf(
        16, 7, 20, 21, 29, 12, 28, 17,
        1, 15, 23, 26, 5, 18, 31, 10,
        2, 8, 24, 14, 32, 27, 3, 9,
        19, 13, 30, 6, 22, 11, 4, 25
    )

    /**
     * Encrypts the given bytes using manual DES implementation
     */
    fun encrypt(plainBytes: ByteArray, keyBytes: ByteArray): ByteArray {
        require(keyBytes.size == 8) { "Key must be exactly 8 bytes long" }

        // Pad input if necessary to be multiple of 8 bytes
        val paddedInput = padInput(plainBytes)
        val blocks = paddedInput.toBlocks()
        val roundKeys = generateRoundKeys(keyBytes)

        return blocks.map { block ->
            processBlock(block, roundKeys, isEncryption = true)
        }.toByteArray()
    }

    /**
     * Decrypts the given encrypted bytes using manual DES implementation
     */
    fun decrypt(encryptedBytes: ByteArray, keyBytes: ByteArray): ByteArray {
        require(keyBytes.size == 8) { "Key must be exactly 8 bytes long" }
        require(encryptedBytes.size % 8 == 0) { "Encrypted data must be multiple of 8 bytes" }

        val blocks = encryptedBytes.toBlocks()
        val roundKeys = generateRoundKeys(keyBytes)

        val decryptedBytes = blocks.map { block ->
            processBlock(block, roundKeys, isEncryption = false)
        }.toByteArray()

        return removePadding(decryptedBytes)
    }

    private fun processBlock(block: BitSet, roundKeys: List<BitSet>, isEncryption: Boolean): BitSet {
        val permuted = initialPermutation(block)
        var left = permuted.get(0, 32)
        var right = permuted.get(32, 64)

        // Use keys in reverse order for decryption
        val keys = if (isEncryption) roundKeys else roundKeys.reversed()

        // 16 rounds of Feistel network
        for (i in 0..15) {
            val temp = right.clone() as BitSet
            val feistelResult = feistel(right, keys[i])
            right = left.clone() as BitSet
            right.xor(feistelResult)
            left = temp
        }

        // Combine the final blocks (swap left and right)
        val combined = BitSet(64)
        for (i in 0..31) {
            combined.set(i, right[i])
            combined.set(i + 32, left[i])
        }

        return finalPermutation(combined)
    }

    private fun padInput(input: ByteArray): ByteArray {
        val padding = 8 - (input.size % 8)
        val result = ByteArray(input.size + padding)
        System.arraycopy(input, 0, result, 0, input.size)
        // PKCS5 padding
        for (i in input.size until result.size) {
            result[i] = padding.toByte()
        }
        return result
    }

    private fun removePadding(paddedBytes: ByteArray): ByteArray {
        val lastByte = paddedBytes.last().toInt() and 0xFF
        if (lastByte in 1..8) {
            // Verify padding
            val padding = paddedBytes.takeLast(lastByte)
            if (padding.all { (it.toInt() and 0xFF) == lastByte }) {
                return paddedBytes.copyOfRange(0, paddedBytes.size - lastByte)
            }
        }
        return paddedBytes
    }

    private fun ByteArray.toBlocks(): List<BitSet> {
        val result = mutableListOf<BitSet>()
        for (i in indices step 8) {
            val block = BitSet(64)
            for (j in 0..7) {
                if (i + j < size) {
                    val b = this[i + j].toInt() and 0xFF
                    for (k in 0..7) {
                        block.set(j * 8 + k, (b shr (7 - k) and 1) == 1)
                    }
                }
            }
            result.add(block)
        }
        return result
    }

    private fun List<BitSet>.toByteArray(): ByteArray {
        val result = ByteArray(size * 8)
        forEachIndexed { blockIndex, block ->
            for (i in 0..7) {
                var b = 0
                for (j in 0..7) {
                    if (block[i * 8 + j]) {
                        b = b or (1 shl (7 - j))
                    }
                }
                result[blockIndex * 8 + i] = b.toByte()
            }
        }
        return result
    }

    private fun generateRoundKeys(keyBytes: ByteArray): List<BitSet> {
        val key = BitSet(64)
        // Convert key bytes to bits
        for (i in keyBytes.indices) {
            val b = keyBytes[i].toInt() and 0xFF
            for (j in 0..7) {
                key.set(i * 8 + j, (b shr (7 - j) and 1) == 1)
            }
        }

        // Apply PC1 permutation
        val pc1Key = permute(key, PC1)

        // Generate 16 round keys
        val roundKeys = mutableListOf<BitSet>()
        var c = pc1Key.get(0, 28)
        var d = pc1Key.get(28, 56)

        // Number of left shifts for each round
        val shifts = intArrayOf(1, 1, 2, 2, 2, 2, 2, 2, 1, 2, 2, 2, 2, 2, 2, 1)

        for (round in 0..15) {
            // Perform left shifts
            repeat(shifts[round]) {
                val c0 = c[0]
                val d0 = d[0]
                
                for (i in 0..26) {
                    c.set(i, c[i + 1])
                    d.set(i, d[i + 1])
                }
                c.set(27, c0)
                d.set(27, d0)
            }

            // Combine C and D
            val combined = BitSet(56)
            for (i in 0..27) {
                combined.set(i, c[i])
                combined.set(i + 28, d[i])
            }

            // Apply PC2 permutation
            roundKeys.add(permute(combined, PC2))
        }

        return roundKeys
    }

    private fun feistel(right: BitSet, roundKey: BitSet): BitSet {
        // Expansion
        val expanded = permute(right, E)

        // XOR with round key
        val xored = expanded.clone() as BitSet
        xored.xor(roundKey)

        // S-box substitution
        val sboxOutput = BitSet(32)
        for (i in 0..7) {
            val sixBits = xored.get(i * 6, (i + 1) * 6)
            val row = (if (sixBits[0]) 2 else 0) + (if (sixBits[5]) 1 else 0)
            val col = (if (sixBits[1]) 8 else 0) + (if (sixBits[2]) 4 else 0) +
                    (if (sixBits[3]) 2 else 0) + (if (sixBits[4]) 1 else 0)

            val sboxValue = SBOX[i][row][col]
            for (j in 0..3) {
                sboxOutput.set(i * 4 + j, (sboxValue shr (3 - j) and 1) == 1)
            }
        }

        // P-box permutation
        return permute(sboxOutput, P)
    }

    private fun initialPermutation(block: BitSet): BitSet = permute(block, IP)
    private fun finalPermutation(block: BitSet): BitSet = permute(block, FP)

    private fun permute(input: BitSet, table: IntArray): BitSet {
        val output = BitSet(table.size)
        for (i in table.indices) {
            output.set(i, input[table[i] - 1])
        }
        return output
    }

    private fun BitSet.get(fromIndex: Int, toIndex: Int): BitSet {
        val result = BitSet(toIndex - fromIndex)
        for (i in fromIndex until toIndex) {
            result.set(i - fromIndex, this[i])
        }
        return result
    }
}
