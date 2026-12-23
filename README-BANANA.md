# 🍌 Banana Client

Mobile Minecraft: Java Edition client based on the open-source
[PojavLauncher](https://github.com/PojavLauncherTeam/PojavLauncher)
(LGPLv3 — see `LICENSE`). Made by Jodxbanana and Muse.

## What changed vs PojavLauncher

- **Branding**: app name "Banana Client", banana launcher icons (all densities).
  Package/applicationId kept as `net.kdt.pojavlaunch` on purpose — changing it
  risks breaking JRE/native component references.
- **🍌 Cosmetics screen** (new button on the main menu,
  `BananaCosmeticsActivity`): import a 64×64 skin PNG, slim/classic toggle,
  6 built-in capes (`assets/banana_capes/`), FPS presets, Puffer SMP preset
  (`puffersmp.mcsh.gg`, Bedrock port 19132) with copy-IP button.
  Skin/cape are stored in app storage (`files/banana_cosmetics/`).
- **Launcher GUI (Lunar-style)** (`BananaHomeActivity`, opened from the
  🍌 button on the main menu; shared theme in `BananaUi.java`): dark
  theme, left sidebar navigation (Home, Play, Mods, Cosmetics, HUD Mods,
  Worlds, Packs, Shaders, Settings) with banana-yellow accent pill,
  clean cards, character preview card (your imported skin + selected
  cape), version/profile card (current Pojav profile + Minecraft
  version) with a big PLAY button, Puffer SMP server card, and a custom
  background/wallpaper image picker. Worlds/Mods/Packs/Shaders open the
  matching `.minecraft` folders (`saves/`, `mods/`, `resourcepacks/`,
  `shaderpacks/`). Cosmetics screen restyled to the same dark theme.
  Original layout/assets — no Lunar Client code or assets copied.
- **In-game GUI (Lunar-style HUD)** (`BananaHud.java` overlay attached in
  `MainActivity`, toggles in `BananaHudModsActivity` — sidebar
  "HUD Mods" or Cosmetics → "Open HUD Mods menu"): FPS counter, CPS
  counter, keystrokes (W A S D + LMB/RMB boxes that light up yellow),
  coordinates, armor status and potion-effect modules, plus the side
  banana logo. Each module has an on/off toggle in the HUD Mods menu;
  changes apply next game start.
- **Side banana logo (Fast-Client style)**: banana watermark on the left
  side of the screen during gameplay (`banana_side_logo` overlay in
  `activity_basemain.xml`, original Pillow-drawn asset
  `drawable/banana_logo.png`). Toggle in Cosmetics → "In-game side logo".
- **Discord Rich Presence**: toggle + Discord application ID field in the
  Cosmetics screen, wired to `BananaRichPresence`.

## Honest limits

- **Cosmetics visibility**: skin/cape chosen here are local. Other players
  see your real Mojang skin/cape on servers. Showing custom capes to other
  Banana Client users needs a cape service + in-game mod (like Fast Client) —
  not included yet.
- **Rich Presence**: Discord has no official mobile RPC SDK; desktop RPC
  needs the Discord desktop app's local IPC socket, which Android doesn't
  have. The toggle/app-ID are saved and the intended presence
  ("Playing Banana Client" / "Puffer SMP") is logged via `BananaRichPresence`.
  To make it live: create an app at discord.com/developers, paste its
  Application ID in the Cosmetics screen, and connect a desktop bridge
  (or a gateway presence service) in `BananaRichPresence.update()`.
  Do not put a user token in the app — automating a user account breaks
  Discord ToS.
- **FPS presets** currently save the choice; apply renderer/resolution
  defaults from them in a later version.
- **HUD overlays are launcher-side approximations**, not true in-game
  mod rendering (Lunar renders inside the game via its own mod).
  FPS = display frame rate (Choreographer), CPS = screen touches per
  second, keystrokes react to hardware keys and left/right touch
  halves for LMB/RMB — so CPS/keystrokes are approximate on touch
  controls. Coordinates, armor status and potion timers have no game
  state access from the launcher and show placeholders (`--`) until a
  Fabric HUD mod bridge is added.
- Mods/packs/shaders one-tap catalogs (Volt+ style) are not added yet —
  the home menu opens the folders, and PojavLauncher's existing mod
  installer (Fabric/Forge/Quilt/OptiFine) still works from the main menu.
  No Volt+/Fast Client code or assets were copied; features were recreated
  with original code/assets.

## Build the APK (GitHub Actions)

The APK is not compiled on the dev VM (no Android SDK / low RAM).

1. Push this repo to GitHub (your own repo, e.g. `jodxbanana/banana-client`).
2. Open **Actions → Banana Client APK → Run workflow**.
3. When it finishes, download the **banana-client-apk** artifact
   (`banana-client-debug.apk`) and install it on the phone.

The workflow (`.github/workflows/banana-build.yml`) downloads the JRE
8/17/21 components and LTW renderer from the PojavLauncherTeam releases,
then runs `gradle :app_pojavlauncher:assembleDebug` (JDK 21 + 17).
