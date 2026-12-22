"""
Upload a signed Android App Bundle (AAB) for CryptoX (com.omar.cryptox) to Google Play.

Usage:
  python upload_play_aab.py --aab path/to/app-release.aab --dry-run
  python upload_play_aab.py --aab path/to/app-release.aab --track production --status draft
  python upload_play_aab.py --aab path/to/app-release.aab --all-active-tracks --status draft
  python upload_play_aab.py --aab path/to/app-release.aab --tracks production,beta,alpha,internal,CryptoX_Track --status draft
"""

import argparse
import pathlib
import sys
from google.oauth2 import service_account
from googleapiclient.discovery import build
from googleapiclient.errors import HttpError
from googleapiclient.http import MediaFileUpload

DEFAULT_SA = r"D:\Projects\Products\_archive\play-store-private\play-service-account.json"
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
    parser.add_argument("--track", default="production", help="Single target track (default: production)")
    parser.add_argument("--tracks", default="", help="Comma-separated list of target tracks (overrides --track)")
    parser.add_argument(
        "--all-active-tracks",
        action="store_true",
        help="Update every track that currently has an active release (clears old versionCodes across all tracks)",
    )
    parser.add_argument("--status", default="draft", choices=["draft", "completed", "inProgress", "halted"])
    parser.add_argument("--release-name", default="4 (1.2.0)")
    parser.add_argument("--notes", default=DEFAULT_RELEASE_NOTES)
    parser.add_argument("--dry-run", action="store_true")
    parser.add_argument(
        "--changes-not-sent-for-review",
        action="store_true",
        help="Commit edit without automatically sending changes for Play review",
    )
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

    creds = service_account.Credentials.from_service_account_file(
        str(sa_path), scopes=["https://www.googleapis.com/auth/androidpublisher"]
    )
    pub = build("androidpublisher", "v3", credentials=creds)
    edit = pub.edits().insert(body={}, packageName=PKG).execute()
    eid = edit["id"]

    try:
        tracks_resp = pub.edits().tracks().list(packageName=PKG, editId=eid).execute()
        all_tracks = {}
        for t in tracks_resp.get("tracks", []):
            name = t.get("track")
            codes = []
            for rel in t.get("releases", []):
                codes.extend(rel.get("versionCodes", []))
            if name:
                all_tracks[name] = codes

        if args.all_active_tracks:
            target_tracks = [name for name, codes in all_tracks.items() if codes]
        elif args.tracks.strip():
            target_tracks = [t.strip() for t in args.tracks.split(",") if t.strip()]
        else:
            target_tracks = [args.track]

        if not target_tracks:
            raise RuntimeError("No target tracks selected.")

        print(f"TARGET: pkg={PKG} tracks={target_tracks} status={args.status} name='{args.release_name}'")
        for name in target_tracks:
            print(f"CURRENT_TRACK_VERSION_CODES ({name}): {all_tracks.get(name, [])}")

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

        release_name = args.release_name
        release_body = {
            "name": release_name,
            "versionCodes": [vc],
            "status": args.status,
            "releaseNotes": [{"language": "en-US", "text": args.notes}],
        }
        for track_name in target_tracks:
            pub.edits().tracks().update(
                packageName=PKG,
                editId=eid,
                track=track_name,
                body={"track": track_name, "releases": [release_body]},
            ).execute()
            print(f"TRACK_STAGED: {track_name} -> versionCode={vc} ({args.status})")

        commit_kwargs = {"packageName": PKG, "editId": eid}
        if args.changes_not_sent_for_review:
            commit_kwargs["changesNotSentForReview"] = True
        try:
            committed = pub.edits().commit(**commit_kwargs).execute()
        except HttpError as commit_err:
            commit_detail = commit_err.content.decode("utf-8", errors="replace")
            if (
                commit_err.resp.status == 400
                and "changesNotSentForReview" in commit_detail
                and not args.changes_not_sent_for_review
            ):
                print("COMMIT_RETRY: Retrying commit with changesNotSentForReview=True")
                commit_kwargs["changesNotSentForReview"] = True
                committed = pub.edits().commit(**commit_kwargs).execute()
            else:
                raise
        print("PLAY_UPLOAD_COMMIT_OK:", committed)
    except HttpError as e:
        detail = e.content.decode("utf-8", errors="replace")
        if "recently reset" in detail:
            print(
                "UPLOAD_KEY_PENDING: Your new upload certificate is still in Google Play's 48-hour activation window.",
                file=sys.stderr,
            )
        try:
            pub.edits().delete(packageName=PKG, editId=eid).execute()
        except Exception:
            pass
        raise
    except Exception:
        try:
            pub.edits().delete(packageName=PKG, editId=eid).execute()
        except Exception:
            pass
        raise


if __name__ == "__main__":
    main()
