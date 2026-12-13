"""Recreate still references from the owner's original MP4 files.

python -m pip install opencv-python-headless Pillow
python tools/extract_references.py --source-dir /path/to/videos

No network access, downloads, AI reconstruction or watermark removal.
Requires references/sources.json and extraction-plan.json. Originals are not in Git.
"""
import argparse
import hashlib
import json
from pathlib import Path

import cv2
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[1]


def contact_sheet(items, output, columns=3, width=520, height=330):
    sheet = Image.new('RGB', (columns*width, ((len(items)+columns-1)//columns)*height), '#141820')
    draw = ImageDraw.Draw(sheet)
    for index, (label, original) in enumerate(items):
        im = original.copy()
        im.thumbnail((width-12, height-34), Image.Resampling.LANCZOS)
        x, y = (index % columns)*width, (index//columns)*height
        sheet.paste(im, (x+(width-im.width)//2, y+30+(height-34-im.height)//2))
        draw.text((x+8, y+8), label, fill='white')
    sheet.save(output, quality=92, subsampling=0)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--source-dir', required=True, type=Path)
    args = parser.parse_args()
    refs = ROOT/'references'
    sources = {s['id']: s for s in json.loads((refs/'sources.json').read_text(encoding='utf-8'))}
    plan = json.loads((refs/'extraction-plan.json').read_text(encoding='utf-8'))
    frame_dir, sheet_dir = refs/'frames', refs/'contact-sheets'
    frame_dir.mkdir(parents=True, exist_ok=True)
    sheet_dir.mkdir(parents=True, exist_ok=True)
    caps, manifests, rendered = {}, [], {}
    for source_id in sorted({p['source'] for p in plan}):
        source = sources[source_id]
        path = args.source_dir/source['source_filename']
        with path.open('rb') as f:
            actual_hash = hashlib.file_digest(f, 'sha256').hexdigest()
        if actual_hash != source['sha256']:
            raise ValueError(f'Source hash mismatch: {source_id}')
        cap = cv2.VideoCapture(str(path))
        if not cap.isOpened():
            raise RuntimeError(f'Cannot open source: {source_id}')
        caps[source_id] = cap
    try:
        for entry in plan:
            cap = caps[entry['source']]
            fps = cap.get(cv2.CAP_PROP_FPS)
            index = round(entry['seconds']*fps)
            cap.set(cv2.CAP_PROP_POS_FRAMES, index)
            ok, pixels = cap.read()
            if not ok:
                raise RuntimeError(f'Cannot decode {entry["source"]} frame {index}')
            decoded_index = round(cap.get(cv2.CAP_PROP_POS_FRAMES))-1
            im = Image.fromarray(cv2.cvtColor(pixels, cv2.COLOR_BGR2RGB))
            if entry['source'] == 'V02':
                im = im.transpose(Image.Transpose.ROTATE_90)
            crop = entry.get('crop')
            if crop:
                im = im.crop(tuple(crop))
            file_name = f'{entry["source"]}_{round(entry["seconds"]*1000):05d}ms_{entry["slug"]}.jpg'
            path = frame_dir/file_name
            im.save(path, quality=95, subsampling=0)
            rendered[entry['slug']] = (entry, im, file_name)
            manifests.append({
                'file': f'frames/{file_name}', 'source_id': entry['source'],
                'requested_seconds': entry['seconds'], 'decoded_frame_index': decoded_index,
                'decoded_seconds_by_fps': decoded_index/fps,
                'rotation_ccw_degrees': 90 if entry['source']=='V02' else 0,
                'crop_ltrb_after_rotation': crop, 'width': im.width, 'height': im.height,
                'purpose': entry['purpose'], 'groups': entry['groups'],
                'sha256': hashlib.sha256(path.read_bytes()).hexdigest(),
            })
        for group in sorted({g for p in plan for g in p['groups']}):
            items = [(f'{p["source"]} {p["seconds"]:05.2f}s | {p["slug"]}', im)
                     for p, im, _ in rendered.values() if group in p['groups']]
            contact_sheet(items, sheet_dir/f'{group}.jpg')
        (refs/'frames.json').write_text(json.dumps(manifests, ensure_ascii=False, indent=2)+'\n', encoding='utf-8')
        print(f'Extracted {len(manifests)} original-size stills and {len(list(sheet_dir.glob("*.jpg")))} sheets.')
    finally:
        for cap in caps.values():
            cap.release()


if __name__ == '__main__':
    main()
