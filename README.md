# CryptoX

Classical cryptography, LSB image steganography, secure random generators, and cryptography trivia for Android.

[![Google Play](https://img.shields.io/badge/Google%20Play-Download-10B981?style=for-the-badge&logo=googleplay&logoColor=white)](https://play.google.com/store/apps/details?id=com.omar.cryptox)
[![License](https://img.shields.io/badge/Open%20Source-GitHub-181717?style=for-the-badge&logo=github&logoColor=white)](https://github.com/TryOmar/CryptoX)

![CryptoX interactive demo](marketing/cryptox-demo.gif)

---

## Monorepo Layout

Unified monorepo following the AmeerJoy Product Ecosystem Standard:

```text
cryptox/
├── app/                      # Native Kotlin/Android app (v1.2.0, versionCode 4, API 36)
├── website/                  # Zero-build static landing page, privacy.html & assets/
├── discord/                  # Modular Discord server architect scaffold
├── marketing/                # Play Store screenshots, banners & visual assets
├── .github/workflows/ci.yml  # Android unit tests + debug build + JS syntax check
├── .gitignore
├── cryptox.code-workspace
└── README.md
```

---

## Core Features

- **Substitution Ciphers:** Simple Substitution, Monoalphabetic, Caesar, Polyalphabetic, Hill (2x2 matrix), DES, Binary One-Time Pad, and alphabetical One-Time Pad (mod 26).
- **Transposition Ciphers:** Simple Transposition, Rail Fence, and Row-Column.
- **Image Steganography:** LSB encoding/decoding for text and files with optional DES encryption, using Android's system file picker (zero broad media permissions).
- **Generators:** Cryptographically secure (`SecureRandom`) password, number, name, and text generators.
- **Trivia & Quiz:** Cryptography history facts and multiple-choice quiz.

---

## Free, Privacy-First & Offline

- **100% Free & Ad-Free:** No accounts, no analytics, no tracking database.
- **Offline-First:** Everything runs locally on your Android device. See [`website/privacy.html`](website/privacy.html).

---

## Contributing & Support

- **Contributions:** Pull requests are welcome! Please align on scope in Discord before opening large PRs.
- **Support:** Help keep CryptoX free and maintained on [Buy Me a Coffee](https://buymeacoffee.com/tryomar). Supporters are added manually to the supporters wall and Discord `Supporter` role.

---

## Quick Verification

```bash
cd app
./gradlew testDebugUnitTest assembleDebug
```
