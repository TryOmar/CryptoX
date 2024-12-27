package com.omar.cryptox.data

data class TriviaItem(
    val fact: String,
    val question: String,
    val options: List<String>,
    val correctAnswer: Int, // Index of correct option (0-3)
    var selectedAnswer: Int = -1, // For tracking user's selected answer
    var isAnswered: Boolean = false, // For tracking if question has been answered
    var questionNumber: Int = 0 // For displaying question number in UI
)

object TriviaData {
    val allTriviaData = listOf(
        //  Classical Cryptography
        TriviaItem(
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
        TriviaItem(
            fact = "Substitution ciphers replace each letter with another letter or symbol",
            question = "What is the basic principle of substitution ciphers?",
            options = listOf(
                "Replacing each letter with another letter or symbol",
                "Shifting letters in the alphabet",
                "Rearranging the order of letters",
                "Converting letters to numbers"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Vigenère cipher uses multiple Caesar ciphers for better security",
            question = "How does the Vigenère cipher improve upon the Caesar cipher?",
            options = listOf(
                "Uses multiple Caesar ciphers",
                "Uses a single fixed shift",
                "Reverses the alphabet",
                "Adds random numbers"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Transposition ciphers rearrange letters without replacing them",
            question = "What happens to letters in a transposition cipher?",
            options = listOf(
                "They are rearranged without substitution",
                "They are replaced with new letters",
                "They are converted to numbers",
                "They are deleted randomly"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Playfair cipher encrypts pairs of letters together",
            question = "What is unique about the Playfair cipher's encryption method?",
            options = listOf(
                "It encrypts pairs of letters together",
                "It encrypts single letters only",
                "It encrypts three letters at once",
                "It encrypts whole words at once"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Rail fence cipher writes text in zigzag pattern",
            question = "What pattern is used in the rail fence cipher?",
            options = listOf(
                "Zigzag pattern",
                "Straight lines",
                "Circular pattern",
                "Random pattern"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Scytale cipher wraps messages around wooden rods",
            question = "What physical tool is essential for the Scytale cipher?",
            options = listOf(
                "A wooden rod",
                "A piece of paper",
                "A metal key",
                "A special pen"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "ADFGVX cipher combines substitution and transposition methods",
            question = "What makes the ADFGVX cipher unique?",
            options = listOf(
                "It combines substitution and transposition",
                "It uses only numbers",
                "It only uses vowels",
                "It requires no key"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Pigpen cipher replaces letters with geometric symbols",
            question = "What type of symbols does the Pigpen cipher use?",
            options = listOf(
                "Geometric symbols",
                "Numbers",
                "Other letters",
                "Musical notes"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Polybius square arranges alphabet in 5x5 grid",
            question = "How is the alphabet arranged in a Polybius square?",
            options = listOf(
                "In a 5x5 grid",
                "In a straight line",
                "In a circle",
                "In a 3x3 grid"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Route cipher rearranges text using specific paths",
            question = "How does the Route cipher encrypt messages?",
            options = listOf(
                "By following specific paths to rearrange text",
                "By substituting letters",
                "By using numbers only",
                "By reversing the text"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Four-square cipher uses four 5x5 matrices",
            question = "How many matrices does the Four-square cipher use?",
            options = listOf(
                "Four 5x5 matrices",
                "Two 5x5 matrices",
                "Three 5x5 matrices",
                "One 5x5 matrix"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Hill cipher uses matrix multiplication for encryption",
            question = "What mathematical operation is central to the Hill cipher?",
            options = listOf(
                "Matrix multiplication",
                "Addition",
                "Division",
                "Square root"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Bifid cipher combines fractionation with transposition",
            question = "What two techniques does the Bifid cipher combine?",
            options = listOf(
                "Fractionation and transposition",
                "Substitution and addition",
                "Multiplication and division",
                "Rotation and reflection"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Trifid cipher extends bifid cipher to three dimensions",
            question = "How does the Trifid cipher differ from the Bifid cipher?",
            options = listOf(
                "It extends to three dimensions",
                "It uses only two dimensions",
                "It uses one dimension",
                "It uses four dimensions"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Running key cipher uses text as encryption key",
            question = "What serves as the key in a Running key cipher?",
            options = listOf(
                "A text",
                "A number",
                "A symbol",
                "A pattern"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Autokey cipher uses message itself as encryption key",
            question = "What unique feature defines the Autokey cipher?",
            options = listOf(
                "It uses the message itself as the key",
                "It uses a random key",
                "It uses no key",
                "It uses multiple keys"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Book cipher uses reference text for encryption",
            question = "What is required to decrypt a Book cipher?",
            options = listOf(
                "A reference text or book",
                "A special device",
                "A mathematical formula",
                "A computer program"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Nihilist cipher combines substitution with addition",
            question = "What operations are combined in the Nihilist cipher?",
            options = listOf(
                "Substitution and addition",
                "Multiplication and division",
                "Subtraction and multiplication",
                "Division and addition"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Gronsfeld cipher uses numbers instead of letters",
            question = "What makes the Gronsfeld cipher different from other similar ciphers?",
            options = listOf(
                "It uses numbers instead of letters",
                "It uses symbols instead of letters",
                "It uses colors instead of letters",
                "It uses shapes instead of letters"
            ),
            correctAnswer = 0
        ),
        // Modern Cryptography
        TriviaItem(
            fact = "RSA encryption relies on prime factorization difficulty",
            question = "What mathematical problem forms the basis of RSA encryption?",
            options = listOf(
                "Prime factorization difficulty",
                "Matrix multiplication",
                "Linear equations",
                "Square root calculation"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "AES processes data in 128-bit blocks",
            question = "What is the block size used in AES encryption?",
            options = listOf(
                "128 bits",
                "64 bits",
                "256 bits",
                "512 bits"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "DES uses 56-bit keys for encryption",
            question = "What is the key length in the DES encryption algorithm?",
            options = listOf(
                "56 bits",
                "128 bits",
                "32 bits",
                "64 bits"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Blowfish supports variable key lengths up to 448 bits",
            question = "What is the maximum key length supported by Blowfish?",
            options = listOf(
                "448 bits",
                "256 bits",
                "512 bits",
                "128 bits"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Twofish encrypts data in 128-bit blocks",
            question = "What block size does Twofish use for encryption?",
            options = listOf(
                "128-bit blocks",
                "64-bit blocks",
                "256-bit blocks",
                "32-bit blocks"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "RC4 generates pseudorandom stream for encryption",
            question = "What type of encryption stream does RC4 generate?",
            options = listOf(
                "Pseudorandom stream",
                "Fixed pattern stream",
                "Alternating stream",
                "Binary stream"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "ChaCha20 provides fast software encryption",
            question = "What is a key feature of ChaCha20 encryption?",
            options = listOf(
                "Fast software encryption",
                "Slow but secure encryption",
                "Hardware-only encryption",
                "Variable block sizes"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Serpent offers strong security with slower speed",
            question = "What is the trade-off in the Serpent algorithm?",
            options = listOf(
                "Strong security but slower speed",
                "Fast speed but weaker security",
                "Medium security and speed",
                "Variable security levels"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "IDEA uses 128-bit keys and 64-bit blocks",
            question = "What combination of key and block sizes does IDEA use?",
            options = listOf(
                "128-bit keys and 64-bit blocks",
                "64-bit keys and 128-bit blocks",
                "256-bit keys and 128-bit blocks",
                "128-bit keys and 128-bit blocks"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Camellia provides high security for embedded systems",
            question = "What type of systems is Camellia designed for?",
            options = listOf(
                "Embedded systems",
                "Cloud systems",
                "Desktop systems",
                "Mobile systems"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "PRESENT works efficiently on hardware implementations",
            question = "Where does PRESENT cipher perform most efficiently?",
            options = listOf(
                "Hardware implementations",
                "Software implementations",
                "Cloud platforms",
                "Mobile devices"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "PRINCE enables low-latency encryption for hardware",
            question = "What is the main advantage of PRINCE encryption?",
            options = listOf(
                "Low-latency hardware encryption",
                "High-security software encryption",
                "Fast cloud encryption",
                "Flexible key sizes"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "LED cipher targets lightweight applications",
            question = "What type of applications is LED cipher designed for?",
            options = listOf(
                "Lightweight applications",
                "Heavy-duty applications",
                "Server applications",
                "Desktop applications"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "KLEIN suits resource-constrained devices",
            question = "What types of devices is KLEIN designed for?",
            options = listOf(
                "Resource-constrained devices",
                "High-performance servers",
                "Desktop computers",
                "Gaming systems"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "KATAN family provides compact hardware encryption",
            question = "What is the main characteristic of the KATAN family of ciphers?",
            options = listOf(
                "Compact hardware encryption",
                "Large software encryption",
                "Cloud-based encryption",
                "Mobile encryption"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "XTEA improves upon TEA cipher",
            question = "What is XTEA in relation to TEA cipher?",
            options = listOf(
                "An improvement of TEA",
                "A replacement for TEA",
                "An alternative to TEA",
                "A subset of TEA"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Skipjack was developed by NSA",
            question = "Which organization developed the Skipjack cipher?",
            options = listOf(
                "NSA",
                "FBI",
                "CIA",
                "NIST"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "3DES applies DES encryption three times",
            question = "How many times does 3DES apply the DES encryption?",
            options = listOf(
                "Three times",
                "Two times",
                "Four times",
                "One time"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "CAST-128 uses variable key sizes",
            question = "What feature of key sizes does CAST-128 support?",
            options = listOf(
                "Variable key sizes",
                "Fixed key sizes",
                "Single key size",
                "Dual key sizes"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "RC5 allows variable block sizes",
            question = "What is flexible in RC5's encryption structure?",
            options = listOf(
                "Block sizes",
                "Key types",
                "Encryption speed",
                "Security levels"
            ),
            correctAnswer = 0
        ),
        // Digital Steganography
        TriviaItem(
            fact = "LSB steganography modifies least significant bits in images",
            question = "Which bits are modified in LSB steganography?",
            options = listOf(
                "Least significant bits",
                "Most significant bits",
                "Middle bits",
                "Random bits"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "DCT coefficients hide data in JPEG images",
            question = "What component of JPEG images is used for hiding data in DCT steganography?",
            options = listOf(
                "DCT coefficients",
                "Color values",
                "File headers",
                "Pixel positions"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Echo hiding embeds data in audio signals",
            question = "What type of audio modification is used in echo hiding?",
            options = listOf(
                "Adding echoes to the signal",
                "Changing volume levels",
                "Modifying frequencies",
                "Altering bit rates"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Spread spectrum adds noise-like signals",
            question = "What type of signals are added in spread spectrum steganography?",
            options = listOf(
                "Noise-like signals",
                "Pure tones",
                "Voice patterns",
                "Musical notes"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Phase coding modifies audio phase values",
            question = "What aspect of audio is modified in phase coding steganography?",
            options = listOf(
                "Phase values",
                "Amplitude values",
                "Frequency values",
                "Time values"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Network steganography hides data in protocols",
            question = "Where is data hidden in network steganography?",
            options = listOf(
                "Network protocols",
                "File systems",
                "User interfaces",
                "Operating systems"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Text steganography changes letter spacing or font",
            question = "What text elements are modified in text steganography?",
            options = listOf(
                "Letter spacing or font",
                "Word meanings",
                "Paragraph order",
                "Text color"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Video steganography uses frame differences",
            question = "What aspect of video is used for hiding data in video steganography?",
            options = listOf(
                "Frame differences",
                "Audio track",
                "File size",
                "Video length"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Frequency domain steganography modifies signal components",
            question = "What does frequency domain steganography modify?",
            options = listOf(
                "Signal components",
                "File names",
                "Data headers",
                "Storage locations"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Spatial domain steganography changes pixel values directly",
            question = "How does spatial domain steganography modify images?",
            options = listOf(
                "Changes pixel values directly",
                "Modifies file metadata",
                "Alters image format",
                "Adjusts file size"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Transform domain steganography modifies frequency coefficients",
            question = "What does transform domain steganography alter?",
            options = listOf(
                "Frequency coefficients",
                "File permissions",
                "Image dimensions",
                "Color depth"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "File structure steganography uses metadata fields",
            question = "Which part of files does file structure steganography utilize?",
            options = listOf(
                "Metadata fields",
                "File content",
                "File extension",
                "File name"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Protocol steganography exploits network packet headers",
            question = "What network component is used in protocol steganography?",
            options = listOf(
                "Packet headers",
                "Network cables",
                "Router settings",
                "Firewall rules"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Linguistic steganography changes word patterns",
            question = "What linguistic element is modified in linguistic steganography?",
            options = listOf(
                "Word patterns",
                "Page numbers",
                "Paper size",
                "Text alignment"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Quantum steganography uses quantum states",
            question = "What is used to hide information in quantum steganography?",
            options = listOf(
                "Quantum states",
                "Digital signals",
                "Analog waves",
                "Binary code"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "DNA steganography stores data in genetic code",
            question = "Where is data stored in DNA steganography?",
            options = listOf(
                "Genetic code",
                "Protein structures",
                "Cell membranes",
                "RNA sequences"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Database steganography hides in unused fields",
            question = "Which database elements are used for database steganography?",
            options = listOf(
                "Unused fields",
                "Primary keys",
                "Table names",
                "Index values"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Audio steganography embeds in sound waves",
            question = "What is the carrier medium in audio steganography?",
            options = listOf(
                "Sound waves",
                "Text files",
                "Image pixels",
                "Video frames"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Color palette steganography modifies image colors",
            question = "What aspect of images does color palette steganography modify?",
            options = listOf(
                "Image colors",
                "Image size",
                "Image format",
                "Image resolution"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Compression steganography uses redundant data",
            question = "What type of data is utilized in compression steganography?",
            options = listOf(
                "Redundant data",
                "Encrypted data",
                "Compressed data",
                "Random data"
            ),
            correctAnswer = 0
        ),

        // Physical Steganography
        TriviaItem(
            fact = "Invisible ink appears under special conditions",
            question = "When does invisible ink become visible?",
            options = listOf(
                "Under special conditions",
                "In normal daylight",
                "When wet with water",
                "At night only"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Microdots reduce messages to microscopic size",
            question = "What is the key characteristic of microdot messages?",
            options = listOf(
                "They are microscopic in size",
                "They are written in code",
                "They use special ink",
                "They change color"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Null ciphers hide messages in innocent text",
            question = "What type of text is used to conceal messages in null ciphers?",
            options = listOf(
                "Innocent-looking text",
                "Random characters",
                "Mathematical formulas",
                "Foreign languages"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Acrostics encode messages in first letters",
            question = "Which part of the text contains the hidden message in acrostics?",
            options = listOf(
                "First letters",
                "Last words",
                "Middle characters",
                "Punctuation marks"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Watermarks embed patterns in paper",
            question = "Where are watermark patterns embedded?",
            options = listOf(
                "In the paper itself",
                "On the paper surface",
                "In the ink",
                "Between paper layers"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Typewriter correction tape conceals messages",
            question = "What office supply is used in this concealment method?",
            options = listOf(
                "Typewriter correction tape",
                "Printer ink",
                "Rubber stamps",
                "Paper clips"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Dot patterns encode information visibly",
            question = "How is information encoded in this method?",
            options = listOf(
                "Through patterns of dots",
                "Through color changes",
                "Through letter spacing",
                "Through line thickness"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Chemical developers reveal hidden writing",
            question = "What is used to make hidden writing visible?",
            options = listOf(
                "Chemical developers",
                "Sunlight",
                "Water",
                "Heat"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "UV ink becomes visible under blacklight",
            question = "What light source reveals UV ink?",
            options = listOf(
                "Blacklight",
                "Natural sunlight",
                "Regular lamp",
                "LED light"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Heat-sensitive ink changes with temperature",
            question = "What triggers changes in heat-sensitive ink?",
            options = listOf(
                "Temperature changes",
                "Pressure",
                "Light exposure",
                "Moisture"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Microfilm stores tiny document copies",
            question = "What is the main purpose of microfilm?",
            options = listOf(
                "Storing tiny document copies",
                "Creating invisible text",
                "Encoding messages",
                "Hiding pictures"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Grille ciphers reveal messages through holes",
            question = "How do grille ciphers show hidden messages?",
            options = listOf(
                "Through holes in a template",
                "Through chemical reaction",
                "Through heat application",
                "Through light exposure"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Hidden compartments physically conceal messages",
            question = "How are messages concealed in this method?",
            options = listOf(
                "In physical compartments",
                "In invisible ink",
                "In code words",
                "In special paper"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Stenography uses shorthand to hide meaning",
            question = "What writing technique is used in stenography?",
            options = listOf(
                "Shorthand",
                "Cursive",
                "Block letters",
                "Mirror writing"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Knot patterns encode information in rope",
            question = "What physical medium is used to encode messages in this method?",
            options = listOf(
                "Rope knots",
                "Paper folds",
                "String colors",
                "Thread patterns"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Morse code blinks messages with light",
            question = "How are Morse code messages transmitted with light?",
            options = listOf(
                "Through light blinks",
                "Through color changes",
                "Through light intensity",
                "Through light angles"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Semaphore signals messages with flags",
            question = "What objects are used to send semaphore messages?",
            options = listOf(
                "Flags",
                "Lights",
                "Smoke",
                "Mirrors"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Drum beats transmit coded messages",
            question = "What sound-based medium is used in this communication method?",
            options = listOf(
                "Drum beats",
                "Whistles",
                "Bell rings",
                "Voice calls"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Smoke signals communicate secretly",
            question = "What visual medium is used in this traditional communication method?",
            options = listOf(
                "Smoke patterns",
                "Fire colors",
                "Light flashes",
                "Flag movements"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Hand signals convey hidden meanings",
            question = "What physical gestures are used to communicate secretly?",
            options = listOf(
                "Hand signals",
                "Foot movements",
                "Head nods",
                "Eye blinks"
            ),
            correctAnswer = 0
        ),

        // Cryptography Attacks
        TriviaItem(
            fact = "Frequency analysis breaks substitution ciphers",
            question = "What type of analysis is used to break substitution ciphers?",
            options = listOf(
                "Frequency analysis",
                "Pattern matching",
                "Key guessing",
                "Alphabet mapping"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Brute force tries every possible key",
            question = "What is the main characteristic of a brute force attack?",
            options = listOf(
                "Trying every possible key",
                "Analyzing patterns",
                "Using known passwords",
                "Exploiting weaknesses"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Dictionary attacks use common passwords",
            question = "What type of data is used in dictionary attacks?",
            options = listOf(
                "Common passwords",
                "Random characters",
                "Encryption keys",
                "System files"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Side-channel attacks monitor power consumption",
            question = "What physical parameter is monitored in side-channel attacks?",
            options = listOf(
                "Power consumption",
                "Network traffic",
                "CPU temperature",
                "Memory usage"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Timing attacks measure operation duration",
            question = "What do timing attacks analyze to break encryption?",
            options = listOf(
                "Operation duration",
                "Data size",
                "Memory access",
                "Network latency"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Man-in-the-middle intercepts communications",
            question = "What is the primary action in a man-in-the-middle attack?",
            options = listOf(
                "Intercepting communications",
                "Generating fake keys",
                "Crashing systems",
                "Deleting data"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Birthday attacks exploit hash collisions",
            question = "What cryptographic weakness do birthday attacks exploit?",
            options = listOf(
                "Hash collisions",
                "Weak passwords",
                "Encryption keys",
                "Protocol flaws"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Replay attacks retransmit captured data",
            question = "What action defines a replay attack?",
            options = listOf(
                "Retransmitting captured data",
                "Creating new data",
                "Modifying existing data",
                "Deleting stored data"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Chosen-plaintext attacks use selected messages",
            question = "What type of messages are used in chosen-plaintext attacks?",
            options = listOf(
                "Selected messages",
                "Random messages",
                "Intercepted messages",
                "Encrypted messages"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Known-plaintext attacks use message pairs",
            question = "What information is required for known-plaintext attacks?",
            options = listOf(
                "Message pairs",
                "Single messages",
                "Encryption keys",
                "System passwords"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Differential cryptanalysis studies input differences",
            question = "What does differential cryptanalysis analyze?",
            options = listOf(
                "Input differences",
                "Output patterns",
                "Key lengths",
                "Message content"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Linear cryptanalysis finds statistical relationships",
            question = "What type of relationships does linear cryptanalysis seek?",
            options = listOf(
                "Statistical relationships",
                "Mathematical equations",
                "Binary patterns",
                "Key sequences"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Meet-in-the-middle attacks split encryption",
            question = "How do meet-in-the-middle attacks approach encryption?",
            options = listOf(
                "By splitting encryption",
                "By combining keys",
                "By analyzing patterns",
                "By guessing passwords"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Related-key attacks use similar keys",
            question = "What type of keys are exploited in related-key attacks?",
            options = listOf(
                "Similar keys",
                "Random keys",
                "Strong keys",
                "Complex keys"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Padding oracle attacks exploit error messages",
            question = "What information is exploited in padding oracle attacks?",
            options = listOf(
                "Error messages",
                "System logs",
                "Network traffic",
                "Memory dumps"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Length extension attacks modify hash inputs",
            question = "What do length extension attacks modify?",
            options = listOf(
                "Hash inputs",
                "Key lengths",
                "Message content",
                "Output size"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Cold boot attacks recover memory data",
            question = "What type of data do cold boot attacks target?",
            options = listOf(
                "Memory data",
                "Hard drive data",
                "Network packets",
                "Encrypted files"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Fault injection causes hardware errors",
            question = "What is the target of fault injection attacks?",
            options = listOf(
                "Hardware operation",
                "Software execution",
                "Network communication",
                "Data storage"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Statistical attacks analyze data patterns",
            question = "What do statistical attacks look for?",
            options = listOf(
                "Data patterns",
                "Hardware flaws",
                "Software bugs",
                "Network vulnerabilities"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Algebraic attacks solve cipher equations",
            question = "What mathematical approach do algebraic attacks use?",
            options = listOf(
                "Solving cipher equations",
                "Counting frequencies",
                "Measuring timing",
                "Analyzing power usage"
            ),
            correctAnswer = 0
        ),

        // Security Concepts
        TriviaItem(
            fact = "Zero-knowledge proofs verify without revealing information",
            question = "What is the key feature of zero-knowledge proofs?",
            options = listOf(
                "Verification without revealing information",
                "Fast verification of large data",
                "Multiple verification steps",
                "Complex mathematical calculations"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Perfect forward secrecy protects past communications",
            question = "What does perfect forward secrecy protect?",
            options = listOf(
                "Past communications",
                "Future messages",
                "Current transactions",
                "Stored passwords"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Post-quantum cryptography resists quantum attacks",
            question = "What is post-quantum cryptography designed to resist?",
            options = listOf(
                "Quantum computer attacks",
                "Traditional hacking",
                "Network intrusions",
                "Physical tampering"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Key stretching strengthens weak passwords",
            question = "What is the purpose of key stretching?",
            options = listOf(
                "Strengthening weak passwords",
                "Generating random keys",
                "Encrypting long messages",
                "Verifying user identity"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Salt values prevent rainbow table attacks",
            question = "What type of attack do salt values prevent?",
            options = listOf(
                "Rainbow table attacks",
                "Brute force attacks",
                "Timing attacks",
                "Social engineering"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Nonce values prevent message replay",
            question = "What security threat do nonce values address?",
            options = listOf(
                "Message replay",
                "Data corruption",
                "Password cracking",
                "Network sniffing"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Initialization vectors randomize encryption",
            question = "What is the purpose of initialization vectors?",
            options = listOf(
                "Randomizing encryption",
                "Strengthening passwords",
                "Verifying messages",
                "Generating keys"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Key derivation functions generate keys from passwords",
            question = "What do key derivation functions produce?",
            options = listOf(
                "Keys from passwords",
                "Random numbers",
                "Digital signatures",
                "Hash values"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Message authentication codes verify integrity",
            question = "What do message authentication codes verify?",
            options = listOf(
                "Message integrity",
                "User identity",
                "Encryption strength",
                "Network security"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Digital signatures prove message origin",
            question = "What do digital signatures prove?",
            options = listOf(
                "Message origin",
                "Message content",
                "Encryption method",
                "Transmission time"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Hash functions create fixed-size message digests",
            question = "What do hash functions produce?",
            options = listOf(
                "Fixed-size message digests",
                "Variable-length codes",
                "Encryption keys",
                "Digital certificates"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Merkle trees efficiently verify data structures",
            question = "What do Merkle trees verify efficiently?",
            options = listOf(
                "Data structures",
                "User passwords",
                "Network packets",
                "Encryption keys"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Ring signatures hide signer identity",
            question = "What aspect does a ring signature conceal?",
            options = listOf(
                "Signer identity",
                "Message content",
                "Signature time",
                "Key length"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Threshold signatures require multiple parties",
            question = "What is required for threshold signatures?",
            options = listOf(
                "Multiple parties",
                "Single authority",
                "Special hardware",
                "Complex algorithms"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Blind signatures maintain anonymity",
            question = "What do blind signatures protect?",
            options = listOf(
                "Anonymity",
                "Message content",
                "Signature validity",
                "Key security"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Homomorphic encryption allows computation on encrypted data",
            question = "What unique capability does homomorphic encryption provide?",
            options = listOf(
                "Computing on encrypted data",
                "Faster encryption",
                "Stronger keys",
                "Better compression"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Secret sharing splits keys among parties",
            question = "How are keys handled in secret sharing?",
            options = listOf(
                "Split among parties",
                "Stored centrally",
                "Generated randomly",
                "Encrypted individually"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Commitment schemes bind to values secretly",
            question = "What do commitment schemes do with values?",
            options = listOf(
                "Bind to them secretly",
                "Encrypt them publicly",
                "Share them openly",
                "Delete them permanently"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Oblivious transfer hides information choices",
            question = "What does oblivious transfer conceal?",
            options = listOf(
                "Information choices",
                "Data content",
                "Transfer speed",
                "File size"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Secure multiparty computation preserves privacy",
            question = "What does secure multiparty computation maintain?",
            options = listOf(
                "Privacy during computation",
                "Network speed",
                "Data integrity",
                "System security"
            ),
            correctAnswer = 0
        ),
        // Random Number Generation
        TriviaItem(
            fact = "True random numbers come from physical processes",
            question = "What is the source of true random numbers?",
            options = listOf(
                "Physical processes",
                "Computer algorithms",
                "Mathematical formulas",
                "Program loops"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Pseudo-random numbers use deterministic algorithms",
            question = "What is used to generate pseudo-random numbers?",
            options = listOf(
                "Deterministic algorithms",
                "Physical events",
                "Natural phenomena",
                "Random processes"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Entropy pools collect random system events",
            question = "What do entropy pools gather?",
            options = listOf(
                "Random system events",
                "User passwords",
                "Network data",
                "Program code"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Hardware generators use electronic noise",
            question = "What source do hardware random number generators utilize?",
            options = listOf(
                "Electronic noise",
                "Software algorithms",
                "User input",
                "System clock"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Software generators use mathematical formulas",
            question = "What do software random number generators rely on?",
            options = listOf(
                "Mathematical formulas",
                "Physical events",
                "Hardware noise",
                "Natural phenomena"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Quantum generators use quantum mechanics",
            question = "What principle do quantum random number generators use?",
            options = listOf(
                "Quantum mechanics",
                "Classical physics",
                "Statistical analysis",
                "Mathematical algorithms"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Atmospheric noise provides random data",
            question = "What type of noise serves as a source of random data?",
            options = listOf(
                "Atmospheric noise",
                "Computer fans",
                "User typing",
                "System beeps"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Radioactive decay generates random numbers",
            question = "What physical process is used in this random number generation method?",
            options = listOf(
                "Radioactive decay",
                "Chemical reactions",
                "Electrical current",
                "Mechanical motion"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Clock drift creates unpredictable values",
            question = "What timing phenomenon generates random values?",
            options = listOf(
                "Clock drift",
                "Regular intervals",
                "Fixed timestamps",
                "Scheduled events"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Mouse movements add randomness to systems",
            question = "What user input action contributes to system randomness?",
            options = listOf(
                "Mouse movements",
                "Screen brightness",
                "Speaker volume",
                "Monitor resolution"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Keyboard timing patterns generate entropy",
            question = "What aspect of keyboard use generates entropy?",
            options = listOf(
                "Timing patterns",
                "Key colors",
                "Letter frequency",
                "Keyboard size"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Network packet timing adds randomness",
            question = "What network characteristic contributes to randomness?",
            options = listOf(
                "Packet timing",
                "Packet size",
                "IP addresses",
                "Protocol types"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Hard drive timing varies randomly",
            question = "What storage device behavior provides randomness?",
            options = listOf(
                "Hard drive timing variations",
                "Storage capacity",
                "File names",
                "Folder structure"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Temperature sensors provide random values",
            question = "What type of sensor is used for random value generation?",
            options = listOf(
                "Temperature sensors",
                "Light sensors",
                "Pressure sensors",
                "Motion sensors"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Sound input creates random data",
            question = "What type of input is used to generate random data?",
            options = listOf(
                "Sound input",
                "Text input",
                "Image input",
                "Video input"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Camera sensors capture random noise",
            question = "What do camera sensors capture for randomness?",
            options = listOf(
                "Random noise",
                "Light patterns",
                "Color values",
                "Image content"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Lava lamps generate random patterns",
            question = "What unusual device is used for random pattern generation?",
            options = listOf(
                "Lava lamps",
                "LED lights",
                "Digital clocks",
                "Computer screens"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Dice rolls produce random numbers physically",
            question = "What physical method generates random numbers through rolling?",
            options = listOf(
                "Dice rolls",
                "Ball bounces",
                "Wheel spins",
                "Pendulum swings"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Coin flips create binary random values",
            question = "What simple physical method generates binary random values?",
            options = listOf(
                "Coin flips",
                "Switch toggles",
                "Button presses",
                "Light flashes"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Card shuffling generates random permutations",
            question = "What physical process creates random permutations?",
            options = listOf(
                "Card shuffling",
                "Paper sorting",
                "Object arranging",
                "List randomizing"
            ),
            correctAnswer = 0
        ),

        // Network Steganography
        TriviaItem(
            fact = "TCP/IP headers can hide covert data in unused or optional fields",
            question = "Which part of network packets can be used to hide steganographic data?",
            options = listOf(
                "TCP/IP headers",
                "File extensions",
                "Program memory",
                "System registry"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "DNS queries can encode hidden messages within domain name requests",
            question = "Which network protocol can hide data within name resolution requests?",
            options = listOf(
                "DNS queries",
                "ARP requests",
                "DHCP offers",
                "MAC addresses"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "ICMP packets can carry steganographic content in their payload",
            question = "Which type of network packet, commonly used for ping, can hide steganographic data?",
            options = listOf(
                "ICMP packets",
                "UDP datagrams",
                "TCP segments",
                "ARP packets"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "HTTP headers can conceal information in custom fields",
            question = "Where can steganographic data be hidden in web traffic?",
            options = listOf(
                "HTTP headers",
                "Browser cache",
                "Cookie files",
                "SSL certificates"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Network timing intervals between packets can convey hidden data",
            question = "What network characteristic can be manipulated to transmit secret information?",
            options = listOf(
                "Packet timing intervals",
                "Router firmware",
                "Network cables",
                "WiFi signals"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Protocol fields in network packets can store concealed bits",
            question = "Which component of network communications can hide steganographic bits?",
            options = listOf(
                "Protocol fields",
                "Hardware addresses",
                "Network switches",
                "Fiber optics"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Packet fragmentation patterns can hide information",
            question = "What aspect of packet handling can be used for steganography?",
            options = listOf(
                "Packet fragmentation",
                "Router configuration",
                "Network topology",
                "Bandwidth allocation"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Traffic patterns and flow can encode hidden messages",
            question = "Which network behavior can be manipulated to hide data?",
            options = listOf(
                "Traffic patterns",
                "Cable length",
                "Power consumption",
                "Heat dissipation"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Network routing paths can convey concealed information",
            question = "What network infrastructure element can be used to hide data?",
            options = listOf(
                "Routing paths",
                "Network cards",
                "Power supplies",
                "Cooling systems"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Protocol handshakes can contain hidden information in their sequence",
            question = "Which network communication process can hide steganographic data?",
            options = listOf(
                "Protocol handshakes",
                "Cable connections",
                "Power cycles",
                "Reset sequences"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Checksums can store additional data beyond their verification purpose",
            question = "Which error-checking mechanism can be used to hide data?",
            options = listOf(
                "Checksums",
                "Voltage levels",
                "Clock signals",
                "Heat sensors"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "TCP sequence numbers can encode hidden messages",
            question = "Which TCP component can be manipulated for steganography?",
            options = listOf(
                "Sequence numbers",
                "Cable quality",
                "Signal strength",
                "Power output"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "TCP window sizes can carry hidden values",
            question = "Which TCP flow control mechanism can hide steganographic data?",
            options = listOf(
                "Window sizes",
                "Packet colors",
                "Cable types",
                "Signal phases"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "TCP/IP flag combinations can hide information",
            question = "Which packet header elements can be used for steganography?",
            options = listOf(
                "Flag combinations",
                "Voltage readings",
                "Temperature data",
                "Power levels"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Port numbers can encode secret data through specific patterns",
            question = "Which network addressing component can hide steganographic information?",
            options = listOf(
                "Port numbers",
                "MAC addresses",
                "IP versions",
                "Subnet masks"
            ),
            correctAnswer = 0
        ),
        // Blockchain Security
        TriviaItem(
            fact = "Hash chains cryptographically link blocks together in a blockchain",
            question = "What mechanism ensures blocks are securely connected in a blockchain?",
            options = listOf(
                "Hash chains",
                "Data arrays",
                "Random numbers",
                "Binary trees"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Proof-of-work consensus mechanism prevents double spending in blockchain",
            question = "Which blockchain mechanism prevents the same cryptocurrency from being spent twice?",
            options = listOf(
                "Proof-of-work",
                "Data encryption",
                "Password hashing",
                "Key generation"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Public keys are used to create unique blockchain addresses",
            question = "What cryptographic element is used to generate blockchain wallet addresses?",
            options = listOf(
                "Public keys",
                "Random seeds",
                "Hash functions",
                "Digital certificates"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Private keys are essential for signing blockchain transactions",
            question = "What is required to authorize and sign a blockchain transaction?",
            options = listOf(
                "Private keys",
                "Public keys",
                "Block hashes",
                "Timestamps"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Merkle trees efficiently verify multiple blockchain transactions",
            question = "Which data structure is used to verify transactions in a block?",
            options = listOf(
                "Merkle trees",
                "Linear arrays",
                "Hash tables",
                "Linked lists"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Ring signatures provide transaction anonymity in blockchain",
            question = "Which cryptographic technique hides the true source of a blockchain transaction?",
            options = listOf(
                "Ring signatures",
                "Digital stamps",
                "Hash functions",
                "Encryption keys"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Zero-knowledge proofs allow transaction verification without revealing details",
            question = "What cryptographic method proves transaction validity while maintaining privacy?",
            options = listOf(
                "Zero-knowledge proofs",
                "Public key encryption",
                "Digital signatures",
                "Hash algorithms"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Multisignature transactions require multiple keys for approval",
            question = "Which security feature requires multiple parties to approve a transaction?",
            options = listOf(
                "Multisignature",
                "Single key signing",
                "Hash verification",
                "Block mining"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Threshold signatures distribute control among multiple parties",
            question = "What cryptographic technique splits transaction control among participants?",
            options = listOf(
                "Threshold signatures",
                "Single signatures",
                "Block validation",
                "Hash checking"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Homomorphic encryption enables computation on encrypted blockchain data",
            question = "Which encryption type allows calculations on encrypted blockchain data?",
            options = listOf(
                "Homomorphic encryption",
                "Symmetric encryption",
                "Public key encryption",
                "Hash encryption"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Schnorr signatures can aggregate multiple signatures into one",
            question = "Which signature scheme can combine multiple signatures efficiently?",
            options = listOf(
                "Schnorr signatures",
                "ECDSA signatures",
                "RSA signatures",
                "DSA signatures"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Bulletproofs provide zero-knowledge range proofs for transaction amounts",
            question = "What cryptographic protocol proves transaction amounts are valid without revealing them?",
            options = listOf(
                "Bulletproofs",
                "Hash proofs",
                "Key proofs",
                "Block proofs"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Atomic swaps enable trustless cryptocurrency exchange",
            question = "Which blockchain feature allows direct cryptocurrency exchange without intermediaries?",
            options = listOf(
                "Atomic swaps",
                "Token bridges",
                "Smart contracts",
                "Mining pools"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Hash time-locked contracts ensure fair exchange in blockchain transactions",
            question = "What smart contract mechanism guarantees fair exchange between parties?",
            options = listOf(
                "Hash time-locked contracts",
                "Regular contracts",
                "Simple transfers",
                "Basic transactions"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Hierarchical deterministic wallets systematically derive multiple keys",
            question = "Which wallet type can generate multiple keys from a single seed?",
            options = listOf(
                "Hierarchical deterministic wallets",
                "Simple wallets",
                "Paper wallets",
                "Hardware wallets"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Elliptic curve cryptography secures blockchain transactions efficiently",
            question = "Which cryptographic system is commonly used to secure blockchain transactions?",
            options = listOf(
                "Elliptic curve cryptography",
                "RSA encryption",
                "AES encryption",
                "DES encryption"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Shamir's secret sharing splits private keys into multiple shares",
            question = "Which cryptographic technique divides a private key into multiple parts?",
            options = listOf(
                "Shamir's secret sharing",
                "Key encryption",
                "Hash splitting",
                "Key generation"
            ),
            correctAnswer = 0
        ),
        // Image Steganography
        TriviaItem(
            fact = "Pixel values in images can store hidden messages through subtle modifications",
            question = "Which basic image component can be modified to hide secret messages?",
            options = listOf(
                "Pixel values",
                "File names",
                "Image dimensions",
                "Creation date"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "RGB color channels can each contain different secret data",
            question = "Which image components can independently store steganographic information?",
            options = listOf(
                "Color channels",
                "File headers",
                "Image borders",
                "Brightness levels"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Image metadata can contain hidden information in its fields",
            question = "Where in an image file can data be hidden without modifying the visual content?",
            options = listOf(
                "Image metadata",
                "Screen resolution",
                "Monitor settings",
                "Graphic cards"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Transform coefficients in image compression can embed secret messages",
            question = "Which mathematical components of image processing can hide data?",
            options = listOf(
                "Transform coefficients",
                "Screen brightness",
                "Monitor contrast",
                "Display gamma"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Quantization tables in JPEG images can store hidden bits",
            question = "Which JPEG compression component can be used for steganography?",
            options = listOf(
                "Quantization tables",
                "File extensions",
                "Image names",
                "Directory paths"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Image filtering processes can be used to conceal data",
            question = "Which image processing technique can be used to hide information?",
            options = listOf(
                "Image filtering",
                "Screen capture",
                "File copying",
                "Image printing"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Edge detection in images can be used to mask hidden information",
            question = "Which image analysis technique can be utilized for steganography?",
            options = listOf(
                "Edge detection",
                "File sharing",
                "Image viewing",
                "Photo editing"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Image histograms can be modified to hide secret messages",
            question = "Which statistical representation of an image can contain hidden data?",
            options = listOf(
                "Image histogram",
                "File size",
                "Creation time",
                "Access permissions"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Wavelet transforms in images can embed secret information",
            question = "Which mathematical transformation can hide data in images?",
            options = listOf(
                "Wavelet transforms",
                "File compression",
                "Image rotation",
                "Color balance"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Image palette modifications can store steganographic data",
            question = "Which color-related component can be used to hide information?",
            options = listOf(
                "Color palette",
                "Screen resolution",
                "Image format",
                "File type"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Alpha channels in images can hide additional information",
            question = "Which transparency-related channel can store hidden data?",
            options = listOf(
                "Alpha channel",
                "File header",
                "Image size",
                "Color depth"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Image compression algorithms can preserve hidden steganographic data",
            question = "Which image processing operation can maintain hidden information?",
            options = listOf(
                "Image compression",
                "File deletion",
                "Format conversion",
                "Size reduction"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Noise patterns in images can contain encoded messages",
            question = "Which image artifact can be used to hide information?",
            options = listOf(
                "Noise patterns",
                "File dates",
                "Image names",
                "Directory locations"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Texture modifications in images can hide steganographic content",
            question = "Which visual characteristic can be altered to conceal data?",
            options = listOf(
                "Image texture",
                "File permissions",
                "Creation time",
                "Access date"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Image segmentation can be used to conceal secret data",
            question = "Which image analysis process can be used for hiding information?",
            options = listOf(
                "Image segmentation",
                "File transfer",
                "Photo viewing",
                "Picture saving"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Feature points in images can store steganographic secrets",
            question = "Which image characteristics can be used to embed hidden data?",
            options = listOf(
                "Feature points",
                "File sizes",
                "Image formats",
                "Color modes"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Color space conversions can be used to hide secret messages",
            question = "Which color-related transformation can conceal information?",
            options = listOf(
                "Color space conversion",
                "File compression",
                "Image scaling",
                "Format changing"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Dithering patterns in images can embed steganographic data",
            question = "Which image effect can be used to hide secret information?",
            options = listOf(
                "Dithering patterns",
                "File attributes",
                "Image properties",
                "Save formats"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Image rotation can be used to conceal hidden information",
            question = "Which geometric transformation can hide steganographic data?",
            options = listOf(
                "Image rotation",
                "File renaming",
                "Format changing",
                "Size adjustment"
            ),
            correctAnswer = 0
        ),

        // Security Principles
        TriviaItem(
            fact = "Defense in depth implements multiple layers of security controls",
            question = "Which security principle involves using multiple protective layers?",
            options = listOf(
                "Defense in depth",
                "Single protection",
                "Basic security",
                "Simple defense"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Least privilege principle ensures users have minimum necessary access rights",
            question = "Which security principle minimizes user access permissions?",
            options = listOf(
                "Least privilege",
                "Full access",
                "Open permissions",
                "Maximum rights"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Need-to-know basis limits information access to essential personnel",
            question = "Which principle restricts information access to only necessary individuals?",
            options = listOf(
                "Need-to-know basis",
                "Open sharing",
                "Full disclosure",
                "Complete access"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Separation of duties prevents single users from controlling entire processes",
            question = "Which principle divides critical tasks among multiple users?",
            options = listOf(
                "Separation of duties",
                "Single control",
                "Unified access",
                "Central authority"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Security through obscurity relies on keeping security mechanisms secret",
            question = "Which security approach is considered a weak protection strategy?",
            options = listOf(
                "Security through obscurity",
                "Open security",
                "Strong encryption",
                "Access control"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Zero trust security model assumes no trusted zones exist",
            question = "Which security model requires verification of every access attempt?",
            options = listOf(
                "Zero trust",
                "Full trust",
                "Partial trust",
                "Basic trust"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Privacy by design incorporates privacy protection from the start",
            question = "Which approach integrates privacy protection during system development?",
            options = listOf(
                "Privacy by design",
                "Reactive privacy",
                "Late protection",
                "Optional security"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Security by default ensures protective measures are enabled automatically",
            question = "Which principle ensures security features are active by default?",
            options = listOf(
                "Security by default",
                "Optional security",
                "Manual protection",
                "User choice"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Fail-safe defaults ensure system fails to secure state",
            question = "Which principle ensures safety during system failures?",
            options = listOf(
                "Fail-safe defaults",
                "Fail-open",
                "System continuation",
                "Error ignoring"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Complete mediation verifies every access to protected resources",
            question = "Which principle requires checking all access attempts?",
            options = listOf(
                "Complete mediation",
                "Partial checking",
                "Random verification",
                "Occasional testing"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Open design allows public review of security mechanisms",
            question = "Which principle promotes transparency in security design?",
            options = listOf(
                "Open design",
                "Secret design",
                "Hidden security",
                "Private methods"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Psychological acceptability ensures security measures are user-friendly",
            question = "Which principle focuses on making security usable?",
            options = listOf(
                "Psychological acceptability",
                "Technical complexity",
                "System difficulty",
                "User confusion"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Work factor balances security strength against implementation cost",
            question = "Which principle considers the cost-benefit ratio of security measures?",
            options = listOf(
                "Work factor",
                "Cost ignoring",
                "Unlimited budget",
                "Resource waste"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Economy of mechanism keeps security systems simple and small",
            question = "Which principle promotes simplicity in security design?",
            options = listOf(
                "Economy of mechanism",
                "Complex systems",
                "Elaborate design",
                "Complicated security"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Least common mechanism minimizes shared system components",
            question = "Which principle reduces shared access paths?",
            options = listOf(
                "Least common mechanism",
                "Maximum sharing",
                "Full access",
                "Common usage"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Forward secrecy protects past communications if keys are compromised",
            question = "Which principle ensures past communications remain secure?",
            options = listOf(
                "Forward secrecy",
                "Backward protection",
                "Current security",
                "Present safety"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Defense in breadth protects against various attack vectors",
            question = "Which principle covers multiple attack surfaces?",
            options = listOf(
                "Defense in breadth",
                "Single defense",
                "Narrow protection",
                "Limited security"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Security awareness educates users about security practices",
            question = "Which principle focuses on user security education?",
            options = listOf(
                "Security awareness",
                "Technical focus",
                "System updates",
                "Hardware protection"
            ),
            correctAnswer = 0
        ),
        TriviaItem(
            fact = "Incident response prepares for security breaches",
            question = "Which principle involves planning for security incidents?",
            options = listOf(
                "Incident response",
                "Prevention only",
                "Attack ignorance",
                "Breach denial"
            ),
            correctAnswer = 0
        ),
    )
}