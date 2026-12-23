#!/usr/bin/env python3
"""Generate Banana Client icons, logo and capes into the Pojav tree (arg 1)."""
import os, sys
from PIL import Image, ImageDraw

root = sys.argv[1] if len(sys.argv) > 1 else "pojav"
res = os.path.join(root, "app_pojavlauncher/src/main/res")
assets = os.path.join(root, "app_pojavlauncher/src/main/assets")

def banana(size, bg=(24, 24, 32, 255)):
    img = Image.new("RGBA", (size, size), bg)
    d = ImageDraw.Draw(img)
    s = size / 512.0
    # banana body: thick yellow arc
    d.arc([90*s, 60*s, 430*s, 450*s], start=300, end=170, fill=(255, 205, 40, 255), width=int(95*s))
    d.arc([90*s, 60*s, 430*s, 450*s], start=300, end=170, fill=(255, 225, 90, 255), width=int(55*s))
    # stem
    d.rectangle([330*s, 45*s, 375*s, 120*s], fill=(90, 160, 60, 255))
    return img

sizes = {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}
for name, px in sizes.items():
    folder = os.path.join(res, f"mipmap-{name}")
    os.makedirs(folder, exist_ok=True)
    banana(px).save(os.path.join(folder, "ic_launcher.png"))
    banana(px).save(os.path.join(folder, "ic_launcher_round.png"))
    banana(px * 2, bg=(0, 0, 0, 0)).save(os.path.join(folder, "ic_launcher_foreground.png"))

for folder in ["drawable", "drawable-xxhdpi"]:
    os.makedirs(os.path.join(res, folder), exist_ok=True)
    banana(256, bg=(0, 0, 0, 0)).save(os.path.join(res, folder, "banana_logo.png"))

capes = {
    "banana_gold": (255, 205, 40), "forest": (40, 140, 70), "midnight": (30, 30, 70),
    "muse_violet": (130, 80, 220), "puffer_teal": (0, 180, 180), "sensei_red": (200, 40, 40),
}
cape_dir = os.path.join(assets, "banana_capes")
os.makedirs(cape_dir, exist_ok=True)
for name, color in capes.items():
    img = Image.new("RGBA", (64, 32), color + (255,))
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 63, 6], fill=(255, 255, 255, 255))
    img.save(os.path.join(cape_dir, name + ".png"))
print("assets generated")
