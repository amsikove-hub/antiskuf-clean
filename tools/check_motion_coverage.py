#!/usr/bin/env python3
"""Check an actual private APK before distribution. Never infer visual approval
from a directory name or from successful compilation."""
import argparse
import re
import sys
import zipfile
import collections
from pathlib import Path

def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("apk")
    parser.add_argument("--catalog", default="AntiskufClean/app/src/main/java/com/antiskuf/app/ExerciseMedia.java")
    parser.add_argument("--reviewed", help="Local UTF-8 file: one visually reviewed exercise ID per line")
    args = parser.parse_args()
    catalog = re.findall(r'\bitem\("([^"]+)","([^"]+)","([^"]+)"', Path(args.catalog).read_text(encoding="utf-8"))
    if not catalog or len({i[0] for i in catalog}) != len(catalog):
        raise SystemExit("Invalid exercise catalog")
    reviewed = set(Path(args.reviewed).read_text(encoding="utf-8").split()) if args.reviewed else set()
    valid, clean, missing, invalid = [], [], [], []
    with zipfile.ZipFile(args.apk) as apk:
        names = set(apk.namelist())
        for ident, label, category in catalog:
            found = False
            for root in ("verified_motion", "approved_motion", "photo_motion", "original_smooth", "smooth"):
                prefix = f"assets/{root}/{ident}/"
                frames = sorted(int(m.group(1)) for n in names if (m := re.fullmatch(re.escape(prefix)+r"(\d+)\.jpg", n)))
                if not frames:
                    continue
                try:
                    duration_line, offsets_line = apk.read(prefix+"timing.txt").decode("utf-8").splitlines()
                    duration = int(duration_line)
                    offsets = [int(x) for x in offsets_line.split(",")]
                    if not (12 <= len(frames) <= 240 and frames == list(range(len(frames))) and len(offsets) == len(frames)
                            and offsets[0] == 0 and offsets[-1] < duration and all(b > a for a,b in zip(offsets,offsets[1:]))):
                        raise ValueError("Invalid frame indices or timing")
                except (KeyError, ValueError, UnicodeError) as exc:
                    invalid.append((ident, str(exc)))
                    continue
                valid.append(ident)
                if root == "verified_motion" and len(frames) >= 160 and max([b-a for a,b in zip(offsets,offsets[1:])]+[duration-offsets[-1]]) <= 25:
                    clean.append(ident)
                found = True
                break
            if not found:
                missing.append((ident,label,category))
    print(f"Photographic motion: {len(valid)}/{len(catalog)}")
    print(f"New-format motion candidates: {len(clean)}/{len(catalog)}")
    print(f"Explicitly visually reviewed new-format candidates: {len(set(clean)&reviewed)}/{len(catalog)}")
    for category,count in sorted(collections.Counter(x[2] for x in missing).items()):
        print(f"Missing in {category}: {count}")
    for ident,label,category in missing:
        print(f"MISSING {ident}: {label}")
    for ident,error in invalid:
        print(f"INVALID {ident}: {error}")
    complete = not invalid and not missing and set(clean) == {x[0] for x in catalog} and set(clean) <= reviewed
    print("Release gate:", "PASS" if complete else "BLOCKED (not all clips validated and visually reviewed)")
    return 0 if complete else 1

if __name__ == "__main__":
    sys.exit(main())
