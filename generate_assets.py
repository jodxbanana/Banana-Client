#!/usr/bin/env python3
"""Generate Banana Client icons into the volt tree. Usage: python3 generate_assets.py <volt-root>
Needs Pillow (pip install pillow in CI)."""
import sys
from pathlib import Path
from PIL import Image, ImageDraw

ROOT = Path(sys.argv[1] if len(sys.argv) > 1 else ".").resolve()


def banana(size):
    img = Image.new("RGBA", (size, size), (24, 20, 8, 255))
    d = ImageDraw.Draw(img)
    s = size / 512.0
    # banana crescent: thick yellow arc + inner cut
    d.pieslice([70*s, 40*s, 460*s, 430*s], start=20, end=200, fill=(255, 205, 40, 255))
    d.pieslice([120*s, 10*s, 500*s, 390*s], start=20, end=200, fill=(24, 20, 8, 255))
    d.ellipse([330*s, 60*s, 390*s, 130*s], fill=(120, 80, 30, 255))  # stem
    # happy face
    d.ellipse([180*s, 300*s, 215*s, 335*s], fill=(24, 20, 8, 255))
    d.ellipse([260*s, 300*s, 295*s, 335*s], fill=(24, 20, 8, 255))
    d.arc([195*s, 320*s, 285*s, 385*s], start=15, end=165, fill=(24, 20, 8, 255), width=max(2, int(10*s)))
    return img


icon = banana(512)
targets = [
    ROOT / "packaging/android/res/drawable-nodpi/launcher_icon.png",
    ROOT / "packaging/android/engine-ui/assets/volt-mark.png",
]
for t in targets:
    t.parent.mkdir(parents=True, exist_ok=True)
    icon.save(t)
    print("wrote", t)
# raw RGBA variant used by engine-ui
rgba = ROOT / "packaging/android/engine-ui/assets/volt-mark.rgba"
if rgba.parent.is_dir():
    rgba.write_bytes(icon.tobytes())
    print("wrote", rgba)
