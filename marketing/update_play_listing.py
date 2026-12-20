"""
One-command Google Play Console listing + contact updater for CryptoX (com.omar.cryptox).
Run after Photo & Video Permissions declaration OR Upload Key Reset + v1.2.0 AAB upload.
"""

from google.oauth2 import service_account
from googleapiclient.discovery import build

SA = r"D:\Projects\Products\chess-speed-ecosystem\tools\play-store\play-service-account.json"
PKG = "com.omar.cryptox"

FULL_DESC = """CryptoX is a free, ad-free, 100% offline Android toolkit for classical cryptography, LSB image steganography, secure random generators, and cryptography trivia.

Built for students, developers, cybersecurity learners, and anyone who wants to explore encryption and data hiding with zero accounts, zero tracking, and zero broad media permissions.

KEY FEATURES

11 Real Ciphers (Encryption & Decryption)
- Substitution (8): Caesar, Monoalphabetic, Simple Substitution, Polyalphabetic (Vigenere), Hill 2x2 Matrix, DES, Binary One-Time Pad, and Alphabetical One-Time Pad (mod 26 fixed in v1.2.0).
- Transposition (3): Simple Transposition, Rail Fence, and Row-Column Transposition.

LSB Image & File Steganography
- Hide secret text or files inside the least significant bits of ordinary images.
- Optional DES encryption layer for extra privacy.
- Live PSNR image quality verification (e.g. 83.98 dB).
- Uses Android's native system file picker only (no broad photo library permissions).

Secure Offline Generators
- Generate strong, unpredictable passwords, random numbers, names, and sample text offline using Java SecureRandom.

Cryptography Facts & Interactive Quiz
- Swipeable history facts deck and multiple-choice quiz with instant Light and OLED Dark feedback.

LINKS & COMMUNITY
- Website & Live Web Lab: https://cryptox-x.vercel.app/
- Privacy Policy: https://cryptox-x.vercel.app/privacy
- Discord Community & Feedback: https://discord.gg/p7ccrzb8jM
- Watch Demo Video: https://youtu.be/sdryW-rBB_4
- Open Source Kotlin Code: https://github.com/TryOmar/CryptoX
- Support Development (Buy Me a Coffee): https://buymeacoffee.com/tryomar

Created by Omar Abbas. Free forever, zero ads, works completely offline."""


def main():
    creds = service_account.Credentials.from_service_account_file(
        SA, scopes=["https://www.googleapis.com/auth/androidpublisher"]
    )
    pub = build("androidpublisher", "v3", credentials=creds)
    edit = pub.edits().insert(body={}, packageName=PKG).execute()
    eid = edit["id"]

    pub.edits().details().update(
        packageName=PKG,
        editId=eid,
        body={
            "defaultLanguage": "en-US",
            "contactEmail": "tryomarabbas@gmail.com",
            "contactWebsite": "https://cryptox-x.vercel.app/",
            "contactPhone": "",
        },
    ).execute()

    pub.edits().listings().update(
        packageName=PKG,
        editId=eid,
        language="en-US",
        body={
            "language": "en-US",
            "title": "CryptoX - Crypto & Stego",
            "shortDescription": "11 offline ciphers, LSB image steganography, password generator & quiz. No ads.",
            "fullDescription": FULL_DESC,
            "video": "https://youtu.be/sdryW-rBB_4",
        },
    ).execute()

    committed = pub.edits().commit(packageName=PKG, editId=eid).execute()
    print("PLAY_COMMIT_OK:", committed)


if __name__ == "__main__":
    main()
