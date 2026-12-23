# Banana Client 🍌

Mobile Minecraft Java client by jodxbanana — banana-yellow theme, banana
loading animation, in-game `[Banana] username` watermark.

Built on the open-source Volt+ / Horizon / Starling engine (MIT license,
see `LICENSE` and `THIRD_PARTY_NOTICES.md`). This repo is an overlay:
GitHub Actions clones the upstream source, applies `overlay/` +
`rebrand.py` + `generate_assets.py`, then builds the arm64 APK.
Download it from Actions → latest run → `banana-client-apk` artifact.
