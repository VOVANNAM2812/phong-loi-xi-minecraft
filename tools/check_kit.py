#!/usr/bin/env python3
"""Validate the Phong Loi Xi reference kit without third-party dependencies.

Checks (all local, no network):
  1. JSON manifests parse (sources.json, frames.json, extraction-plan.json).
  2. Every frame listed in frames.json exists and its SHA-256 matches.
  3. JPEG dimensions (parsed from the SOF marker) match frames.json.
  4. extraction-plan.json entries map 1:1 onto frames.json entries.
  5. Contact sheets exist on disk.
  6. Every relative Markdown link in the repo resolves to a real path.

Usage: python3 tools/check_kit.py
Exit code 0 = all checks passed, 1 = at least one failure.
"""
import hashlib
import json
import re
import struct
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
REF = ROOT / "references"

failures = []
passes = 0


def ok(msg):
    global passes
    passes += 1
    print(f"  PASS  {msg}")


def fail(msg):
    failures.append(msg)
    print(f"  FAIL  {msg}")


def jpeg_size(path):
    """Return (width, height) parsed from the JPEG SOF marker, or None."""
    data = path.read_bytes()
    if data[:2] != b"\xff\xd8":
        return None
    i = 2
    while i < len(data) - 1:
        if data[i] != 0xFF:
            i += 1
            continue
        marker = data[i + 1]
        if marker in (0xC0, 0xC1, 0xC2):  # SOF0/1/2
            h, w = struct.unpack(">HH", data[i + 5 : i + 9])
            return w, h
        if marker in (0xD8, 0x01) or 0xD0 <= marker <= 0xD7:
            i += 2
            continue
        if i + 3 >= len(data):
            return None
        seg_len = struct.unpack(">H", data[i + 2 : i + 4])[0]
        i += 2 + seg_len
    return None


def sha256_of(path):
    h = hashlib.sha256()
    with path.open("rb") as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()


print("== 1. JSON manifests ==")
manifests = {}
for name in ("sources.json", "frames.json", "extraction-plan.json"):
    try:
        manifests[name] = json.loads((REF / name).read_text(encoding="utf-8"))
        ok(f"{name} parses ({len(manifests[name])} entries)")
    except Exception as e:  # noqa: BLE001 - report any parse problem
        fail(f"{name} does not parse: {e}")
        sys.exit(1)

sources = manifests["sources.json"]
frames = manifests["frames.json"]
plan = manifests["extraction-plan.json"]

if len(sources) == 5 and all(s.get("sha256") for s in sources):
    ok("sources.json has 5 entries, each with a sha256")
else:
    fail("sources.json must have 5 entries with sha256")

print("== 2/3. Frame files: existence, SHA-256, JPEG dimensions ==")
for entry in frames:
    rel = entry["file"]
    path = REF / rel
    if not path.exists():
        fail(f"{rel} missing on disk")
        continue
    digest = sha256_of(path)
    if digest != entry["sha256"]:
        fail(f"{rel} sha256 mismatch (manifest {entry['sha256'][:12]}..., actual {digest[:12]}...)")
        continue
    size = jpeg_size(path)
    if size is None:
        fail(f"{rel} is not a parseable JPEG")
        continue
    if size != (entry["width"], entry["height"]):
        fail(f"{rel} dimensions {size} != manifest {(entry['width'], entry['height'])}")
        continue
    ok(f"{rel} hash + dimensions {size[0]}x{size[1]}")

print("== 4. extraction-plan <-> frames.json cross-check ==")
plan_keys = {(p["source"], round(p["seconds"] * 1000), p["slug"]) for p in plan}
frame_keys = set()
for entry in frames:
    stem = Path(entry["file"]).stem  # e.g. V04_04500ms_burst_00
    m = re.match(r"(V\d+)_(\d+)ms_(.+)", stem)
    if not m:
        fail(f"unparseable frame filename: {entry['file']}")
        continue
    frame_keys.add((m.group(1), int(m.group(2)), m.group(3)))
if plan_keys == frame_keys:
    ok(f"plan and frames.json agree 1:1 ({len(plan_keys)} entries)")
else:
    fail(f"plan/frames mismatch: only-in-plan={sorted(plan_keys - frame_keys)}, "
         f"only-in-frames={sorted(frame_keys - plan_keys)}")

print("== 5. Contact sheets ==")
for name in ("essential.jpg", "wing-poses.jpg", "burst-sequence.jpg",
             "high-quality-flight.jpg", "supplementary.jpg"):
    path = REF / "contact-sheets" / name
    if path.exists() and jpeg_size(path) is not None:
        ok(f"contact-sheets/{name} exists and is a JPEG")
    else:
        fail(f"contact-sheets/{name} missing or not a JPEG")

print("== 6. Relative Markdown links ==")
link_re = re.compile(r"\[[^\]]*\]\(([^)]+)\)")
checked = 0
for md in sorted(ROOT.rglob("*.md")):
    if any(part in {".git", ".gradle", "run", "run-server", "build", ".venv"} for part in md.relative_to(ROOT).parts):
        continue
    text = md.read_text(encoding="utf-8", errors="replace")
    for target in link_re.findall(text):
        target = target.split("#")[0].strip()
        if not target or "://" in target or target.startswith(("mailto:", "data:")):
            continue
        checked += 1
        resolved = (md.parent / target).resolve()
        if not resolved.exists():
            fail(f"{md.relative_to(ROOT)} -> {target} does not resolve")
if checked:
    ok(f"{checked} relative Markdown links checked")

print()
print(f"RESULT: {passes} passed, {len(failures)} failed")
sys.exit(1 if failures else 0)
