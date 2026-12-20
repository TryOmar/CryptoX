"""
Upload a signed Android App Bundle (AAB) for CryptoX (com.omar.cryptox) to Google Play.

Usage:
  python upload_play_aab.py --aab path/to/app-release.aab --dry-run
  python upload_play_aab.py --aab path/to/app-release.aab --track production --status draft
"""

import argparse
import pathlib
import sys
from google.oauth2 import service_account
from googleapiclient.discovery import build
from googleapiclient.http import MediaFileUpload

DEFAULT_SA = r"D:\Projects\Products\chess-speed-ecosystem\tools\play-store\play-service-account.json"
DEFAULT_AAB = r"D:\Projects\Products\cryptox\app\app\build\outputs\bundle\release\app-release.aab"
PKG = "com.omar.cryptox"

DEFAULT_RELEASE_NOTES = (
    "v1.2.0 update:\n"
    "- Targets Android 16 (API 36) for full Play compatibility.\n"
    "- Fixed Alphabetical One-Time Pad (mod 26) decryption.\n"
    "- Removed broad photo permissions in favor of the Android system file picker.\n"
    "- Upgraded LSB Steganography buttons to crisp monochrome Light and OLED Dark styles.\n"
    "- Added Links & Community card in About (Website, Discord, Video Demo, GitHub, Support)."
)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--aab", default=DEFAULT_AAB, help="Path to signed release .aab")
    parser.add_argument("--sa", default=DEFAULT_SA, help="Path to Play service account JSON")
    parser.add_argument("--track", default="production", choices=["internal", "alpha", "beta", "production"])
    parser.add_argument("--status", default="draft", choices=["draft", "completed", "inProgress", "halted"])
    parser.add_argument("--release-name", default="4 (1.2.0)")
    parser.add_argument("--notes", default=DEFAULT_RELEASE_NOTES)
    parser.add_argument("--dry-run", action="store_true")
    args = parser.parse_args()

    aab_path = pathlib.Path(args.aab)
    if not aab_path.exists():
        print(f"ERROR: AAB not found at {aab_path}", file=sys.stderr)
        sys.exit(1)

    sa_path = pathlib.Path(args.sa)
    if not sa_path.exists():
        print(f"ERROR: Service account JSON not found at {sa_path}", file=sys.stderr)
        sys.exit(1)

    size_mb = aab_path.stat().st_size / (1024 * 1024)
    print(f"AAB: {aab_path} ({size_mb:.2f} MB)")
    print(f"TARGET: pkg={PKG} track={args.track} status={args.status} name='{args.release_name}'")

    creds = service_account.Credentials.from_service_account_file(
        str(sa_path), scopes=["https://www.googleapis.com/auth/androidpublisher"]
    )
    pub = build("androidpublisher", "v3", credentials=creds)
    edit = pub.edits().insert(body={}, packageName=PKG).execute()
    eid = edit["id"]

    try:
        tracks = pub.edits().tracks().list(packageName=PKG, editId=eid).execute()
        live_codes = []
        for t in tracks.get("tracks", []):
            if t.get("track") == args.track:
                for rel in t.get("releases", []):
                    live_codes.extend(rel.get("versionCodes", []))
        print(f"CURRENT_TRACK_VERSION_CODES ({args.track}): {live_codes}")

        if args.dry_run:
            print("DRY_RUN_OK: Auth and edit access verified. No bundle uploaded.")
            pub.edits().delete(packageName=PKG, editId=eid).execute()
            return

        media = MediaFileUpload(
            str(aab_path),
            mimetype="application/octet-stream",
            resumable=True,
        )
        bundle = pub.edits().bundles().upload(
            packageName=PKG,
            editId=eid,
            media_body=media,
        ).execute()
        vc = str(bundle["versionCode"])
        print(f"UPLOADED_BUNDLE: versionCode={vc} sha256={bundle.get('sha256', '')[:16]}...")

        release_body = {
            "name": args.release_name,
            "versionCodes": [vc],
            "status": args.status,
            "releaseNotes": [{"language": "en-US", "text": args.notes}],
        }
        pub.edits().tracks().update(
            packageName=PKG,
            editId=eid,
            track=args.track,
            body={"track": args.track, "releases": [release_body]},
        ).execute()

        committed = pub.edits().commit(packageName=PKG, editId=eid).execute()
        print("PLAY_UPLOAD_COMMIT_OK:", committed)
    except Exception:
        try:
            pub.edits().delete(packageName=PKG, editId=eid).execute()
        except Exception:
            pass
        raise


if __name__ == "__main__":
    main()
