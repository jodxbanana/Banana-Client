#!/usr/bin/env python3
"""Rebrand Volt+ (MIT) tree into Banana Client. Run inside the cloned volt tree:
    python3 rebrand.py <volt-tree-root>
Text-only replacements in user-visible places + watermark patch + icon swap.
Internal identifiers (crate names, volt_extras module, file names like
volt-touch.json) are intentionally left alone so the build does not break.
"""
import sys
from pathlib import Path

ROOT = Path(sys.argv[1] if len(sys.argv) > 1 else ".").resolve()

# Ordered: longest first.
REPLACEMENTS = [
    ("Volt Launcher Plus", "Banana Client"),
    ("Volt Plus Debug", "Banana Client"),
    ("Volt Plus", "Banana Client"),
    ("VOLT PLUS", "BANANA CLIENT"),
    ("Volt+", "Banana"),
    ("VOLT+", "BANANA"),
    ("vp.net.voltplus.debug", "com.jodxbanana.bananaclient"),
    ("vp.net.voltplus", "com.jodxbanana.bananaclient"),
    ("VoltIntro", "BananaIntro"),
    ("Starting volt...", "Starting Banana Client..."),
    ('with_title("Volt Plus")', 'with_title("Banana Client")'),
    ("[Volt+]", "[Banana]"),
    ("Volt+ Extras", "Banana Extras"),
    ("Volt Extras", "Banana Extras"),
]

TEXT_EXT = {".rs", ".java", ".kt", ".xml", ".gradle", ".properties", ".json",
            ".toml", ".md", ".txt", ".yml", ".yaml", ".py", ".html", ".css", ".js"}
SKIP_DIRS = {".git", ".local", "target", "node_modules"}
SKIP_FILES = {"LICENSE", "THIRD_PARTY_NOTICES.md", "Cargo.lock"}

changed = 0
for path in ROOT.rglob("*"):
    if not path.is_file() or path.suffix not in TEXT_EXT:
        continue
    if any(part in SKIP_DIRS for part in path.parts) or path.name in SKIP_FILES:
        continue
    try:
        text = path.read_text(encoding="utf-8")
    except (UnicodeDecodeError, OSError):
        continue
    new = text
    for old, repl in REPLACEMENTS:
        new = new.replace(old, repl)
    if new != text:
        path.write_text(new, encoding="utf-8")
        changed += 1
print(f"rebrand: {changed} text files updated")

# --- In-game watermark: banana tag + username, top-left of HUD ---
hud = ROOT / "crates/horizon-client/src/game/volt_extras.rs"
if hud.is_file():
    text = hud.read_text(encoding="utf-8")
    anchor = "        // 1) Coords + Biome + Facing"
    watermark = """        // Banana Client watermark: banana tag beside the username.
        {
            let name = self.own_profile_name();
            let label = if name.is_empty() {
                "Banana Client".to_string()
            } else {
                format!("[Banana] {name}")
            };
            let tw = HudBatch::text_width(atlas, &label);
            batch.fill(atlas, 6.0, 6.0, tw + 10.0, 14.0, rgba(24, 20, 8, 175));
            batch.text(atlas, &label, 11.0, 9.0, rgba(255, 205, 40, 255), true);
        }

"""
    if anchor in text and "Banana Client watermark" not in text:
        hud.write_text(text.replace(anchor, watermark + anchor, 1), encoding="utf-8")
        print("rebrand: watermark patch applied")
    else:
        print("rebrand: WARNING watermark anchor not found / already applied")
else:
    print("rebrand: WARNING volt_extras.rs not found")
