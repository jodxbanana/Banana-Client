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

# --- Volt+-style scenic background (original, blocky house/trees) ---
import random
random.seed(7)
BW, BH = 1600, 900
bg = Image.new("RGB", (BW, BH))
bd = ImageDraw.Draw(bg)
for y in range(BH):  # warm sky gradient
    t = y / BH
    bd.line([(0, y), (BW, y)], fill=(int(120+60*t), int(190+30*t), int(235-40*t)))
# distant blocky trees
for _ in range(260):
    x, y, s = random.randint(0, BW), random.randint(60, 560), random.randint(28, 90)
    g = random.randint(110, 190)
    bd.rectangle([x, y, x+s, y+s], fill=(g//3, g, g//3))
# wooden house center
bd.rectangle([430, 180, 1170, 720], fill=(165, 118, 72))
for yy in range(180, 720, 54):
    bd.line([(430, yy), (1170, yy)], fill=(140, 96, 56), width=5)
bd.polygon([(380, 190), (800, 40), (1220, 190)], fill=(150, 80, 50))  # roof
bd.rectangle([640, 330, 960, 720], fill=(90, 150, 70))  # open doorway to green
for _ in range(120):
    x, y, s = random.randint(640, 930), random.randint(330, 690), random.randint(20, 55)
    g = random.randint(130, 210)
    bd.rectangle([x, y, x+s, y+s], fill=(g//3, g, g//3))
bd.rectangle([500, 300, 600, 430], fill=(255, 214, 130))  # lit window
bd.rectangle([1000, 300, 1100, 430], fill=(255, 214, 130))
# ground + flowers
bd.rectangle([0, 720, BW, BH], fill=(105, 175, 75))
for _ in range(90):
    x, y = random.randint(0, BW), random.randint(730, BH-12)
    bd.ellipse([x, y, x+14, y+14], fill=random.choice([(150,90,220),(255,120,160),(255,220,90)]))
# vignette darken edges for UI readability
shade = Image.new("RGBA", (BW, BH), (255, 250, 220, 25))
bg = Image.alpha_composite(bg.convert("RGBA"), shade).convert("RGB")
nodpi = os.path.join(res, "drawable-nodpi")
os.makedirs(nodpi, exist_ok=True)
bg.save(os.path.join(nodpi, "banana_bg.png"))
print("background generated")

# --- Force app name "Banana Client" in every locale (recents/launcher) ---
import glob, re
for f in glob.glob(os.path.join(res, "values*", "strings.xml")):
    txt = open(f, encoding="utf-8").read()
    new = re.sub(r'(<string name="app_(?:short_)?name">).*?(</string>)',
                 r'\g<1>Banana Client\g<2>', txt)
    if new != txt:
        open(f, "w", encoding="utf-8").write(new)
print("app name forced to Banana Client in all locales")
