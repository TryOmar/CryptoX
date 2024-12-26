package com.omar.cryptox.data

data class QuizItem(
    val fact: String,
    val question: String,
    val options: List<String>,
    val correctAnswer: Int // Index of correct option (0-3)
)

object QuizData {
    val cryptoQuizData = listOf(
        QuizItem(
            fact = "Caesar cipher shifts letters by a fixed number in the alphabet",
            question = "What is the main operation performed in a Caesar cipher?",
            options = listOf(
                "Shifting letters by a fixed number",
                "Replacing letters with numbers",
                "Reversing the message",
                "Adding random characters"
            ),
            correctAnswer = 0
        ),
        QuizItem(
            fact = "LSB steganography modifies least significant bits in images",
            question = "Which part of image data does LSB steganography modify?",
            options = listOf(
                "The most significant bits",
                "The least significant bits",
                "The image header",
                "The image format"
            ),
            correctAnswer = 1
        ),
        QuizItem(
            fact = "RSA encryption relies on prime factorization difficulty",
            question = "What mathematical problem makes RSA encryption secure?",
            options = listOf(
                "Square roots",
                "Matrix multiplication",
                "Prime factorization",
                "Linear equations"
            ),
            correctAnswer = 2
        ),
        QuizItem(
            fact = "True random numbers come from physical processes",
            question = "What is the best source of true random numbers?",
            options = listOf(
                "Mathematical formulas",
                "Computer algorithms",
                "User input",
                "Physical processes"
            ),
            correctAnswer = 3
        ),
        QuizItem(
            fact = "DES uses a 56-bit key for encryption",
            question = "What is the key size used in DES encryption?",
            options = listOf(
                "128 bits",
                "64 bits",
                "56 bits",
                "32 bits"
            ),
            correctAnswer = 2
        ),
        QuizItem(
            fact = "AES is a symmetric encryption algorithm",
            question = "What type of encryption algorithm is AES?",
            options = listOf(
                "Asymmetric",
                "Symmetric",
                "Hash function",
                "Digital signature"
            ),
            correctAnswer = 1
        ),
        QuizItem(
            fact = "Hash functions are one-way mathematical operations",
            question = "What is a key characteristic of hash functions?",
            options = listOf(
                "They are reversible",
                "They produce fixed-size output",
                "They require a key",
                "They are slow by design"
            ),
            correctAnswer = 1
        ),
        QuizItem(
            fact = "Public key cryptography uses key pairs",
            question = "How many keys are used in public key cryptography?",
            options = listOf(
                "One key",
                "Two keys",
                "Three keys",
                "Four keys"
            ),
            correctAnswer = 1
        ),
        QuizItem(
            fact = "Digital signatures ensure message authenticity",
            question = "What is the main purpose of digital signatures?",
            options = listOf(
                "Message encryption",
                "Data compression",
                "Authentication",
                "Key exchange"
            ),
            correctAnswer = 2
        ),
        QuizItem(
            fact = "SSL/TLS protects internet communications",
            question = "What protocol secures web browsing?",
            options = listOf(
                "FTP",
                "HTTP",
                "SSL/TLS",
                "SMTP"
            ),
            correctAnswer = 2
        )
        // Add more items as needed...
    )
} 