#!/usr/bin/env python3
"""Create a metadata-only APK inventory. Does not extract or execute APK contents."""
from __future__ import annotations
import argparse
import csv
import hashlib
import json
import sys
import zipfile
from pathlib import Path

def sha256_stream(stream) -> str:
    digest = hashlib.sha256()
    while True:
        chunk = stream.read(1024 * 1024)
        if not chunk:
            break
        digest.update(chunk)
    return digest.hexdigest()

def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("apk", type=Path, help="Path to the APK file")
    parser.add_argument("--output", type=Path, default=Path("apk_entries.csv"))
    args = parser.parse_args()
    if not args.apk.is_file():
        parser.error(f"APK not found: {args.apk}")
    digest = hashlib.sha256()
    with args.apk.open("rb") as source:
        for chunk in iter(lambda: source.read(1024 * 1024), b""):
            digest.update(chunk)
    try:
        args.output.parent.mkdir(parents=True, exist_ok=True)
        total_uncompressed = 0
        file_count = 0
        with zipfile.ZipFile(args.apk) as archive, args.output.open("w", newline="", encoding="utf-8") as handle:
            writer = csv.DictWriter(handle, fieldnames=[
                "path", "size_uncompressed", "size_compressed", "compression", "sha256"
            ])
            writer.writeheader()
            for entry in archive.infolist():
                if entry.is_dir():
                    continue
                with archive.open(entry) as member:
                    member_hash = sha256_stream(member)
                writer.writerow({
                    "path": entry.filename,
                    "size_uncompressed": entry.file_size,
                    "size_compressed": entry.compress_size,
                    "compression": entry.compress_type,
                    "sha256": member_hash,
                })
                total_uncompressed += entry.file_size
                file_count += 1
        print(json.dumps({
            "apk": str(args.apk),
            "apk_size_bytes": args.apk.stat().st_size,
            "apk_sha256": digest.hexdigest(),
            "file_count": file_count,
            "total_uncompressed_bytes": total_uncompressed,
            "inventory_csv": str(args.output),
        }, indent=2))
        return 0
    except (OSError, zipfile.BadZipFile, RuntimeError) as exc:
        print(f"audit failed: {exc}", file=sys.stderr)
        return 1

if __name__ == "__main__":
    raise SystemExit(main())
