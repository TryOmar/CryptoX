# CryptoX

CryptoX is a modern Android application that combines classical cryptography with digital steganography. It provides a comprehensive suite of encryption tools and image-based data hiding techniques in a clean, Material Design 3 interface.

## Features

### Cryptography Section

#### Substitution Ciphers
- **Simple Substitution**: Custom alphabet substitution with random key generation
- **Caesar Cipher**: Classic shift cipher with values 0-25
- **Polyalphabetic Cipher**: Multiple shift values for enhanced security
- **One-Time Pad**: Perfect secrecy with random key generation
- **Binary One-Time Pad**: Binary data encryption with XOR operation
- **Hill Cipher**: 2x2 matrix-based encryption system

#### Transposition Ciphers
- **Simple Transposition**: Key-based column arrangement
- **Rail Fence**: Zigzag pattern encryption with 2-5 rails
- **Row-Column**: Matrix-based transposition with custom dimensions

### Steganography Section

#### LSB (Least Significant Bit)
- Hide text within image pixels
- Minimal visual impact
- Support for PNG format
- Image capture and gallery selection
- Save and share capabilities

#### PVD (Pixel Value Differencing)
- Advanced data hiding using pixel differences
- Higher capacity than LSB
- Better resistance to statistical analysis
- Maintains image quality

## Technical Implementation

### Built With
```kotlin
dependencies {
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0")
    implementation("androidx.navigation:navigation-fragment-ktx:2.7.6")
    implementation("androidx.navigation:navigation-ui-ktx:2.7.6")
}
```

### Architecture
- Single Activity Architecture with Navigation Component
- MVVM pattern with ViewBinding
- Fragment-based UI components
- Material Design 3 theming

### Key Components
- `MainActivity`: Single activity host
- `MainFragment`: Home screen with main navigation
- `CryptographyFragment`: Cryptography section handler
- `SteganographyFragment`: Steganography section handler
- Custom encoders for each cipher type
- Image processing utilities for steganography

## Getting Started

### Prerequisites
- Android Studio Hedgehog or later
- Minimum SDK: 21 (Android 5.0)
- Target SDK: 34 (Android 14)
- Kotlin version: 1.9.0

### Installation
1. Clone the repository
```bash
git clone https://github.com/Omar7001-B
```
2. Open in Android Studio
3. Sync project with Gradle files
4. Run on device or emulator

## Project Structure
```
app/src/main/
├── java/com/omar/cryptox/
│   ├── MainActivity.kt
│   ├── ui/
│   │   ├── main/
│   │   ├── cryptography/
│   │   │   ├── substitution/
│   │   │   └── transposition/
│   │   └── steganography/
│   └── utils/
└── res/
    ├── layout/
    ├── navigation/
    └── values/
```

## Required Permissions
```xml
<uses-permission android:name="android.permission.CAMERA" />
<uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" />
<uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" />
```

## Contributing
Contributions are welcome! Please feel free to submit issues and pull requests.

## License
This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## Author
Omar Abbas
- GitHub: [Omar Abbas](https://github.com/Omar7001-B)

## Acknowledgments
- Material Design 3 for modern UI components
- Android Jetpack libraries
- Navigation Component for seamless navigation
- ViewBinding for type-safe view access

## Screenshots
[Coming Soon]