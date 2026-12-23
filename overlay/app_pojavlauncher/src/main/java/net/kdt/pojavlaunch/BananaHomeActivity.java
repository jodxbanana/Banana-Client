package net.kdt.pojavlaunch;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import net.kdt.pojavlaunch.value.launcherprofiles.LauncherProfiles;
import net.kdt.pojavlaunch.value.launcherprofiles.MinecraftProfile;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

/**
 * Banana Client home — landscape, scenic background, character on the
 * left, big Play pill and a bottom nav bar. Inspired by modern mobile
 * launchers but with Banana's own yellow theme, labels and layout.
 * Original code/assets only.
 */
public class BananaHomeActivity extends Activity {
    private static final int REQ_WALLPAPER = 43;
    private SharedPreferences prefs;
    private LinearLayout uiLayer;

    private File gameFolder(String name) {
        File dir = new File(Tools.DIR_GAME_NEW, name);
        if (!dir.exists()) dir.mkdirs();
        return dir;
    }

    private String version() {
        try {
            LauncherProfiles.load();
            MinecraftProfile p = LauncherProfiles.getCurrentProfile();
            return p.lastVersionId != null ? p.lastVersionId : "26.3";
        } catch (Throwable t) {
            return "26.3";
        }
    }

    private FrameLayout.LayoutParams at(int gravity, int l, int t, int r, int b) {
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT);
        lp.gravity = gravity;
        lp.setMargins(l, t, r, b);
        return lp;
    }

    private LinearLayout row() {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        return r;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences(BananaCosmeticsActivity.PREFS, MODE_PRIVATE);
        if (prefs.getBoolean("keep_screen_on", true))
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        FrameLayout root = new FrameLayout(this);
        ImageView bg = new ImageView(this);
        bg.setScaleType(ImageView.ScaleType.CENTER_CROP);
        File wallpaper = new File(getFilesDir(), "banana_wallpaper.png");
        Bitmap bmp = wallpaper.exists() ? BitmapFactory.decodeFile(wallpaper.getAbsolutePath()) : null;
        if (bmp != null) bg.setImageBitmap(bmp);
        else bg.setImageResource(R.drawable.banana_bg);
        root.addView(bg, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        uiLayer = new LinearLayout(this);
        uiLayer.setOrientation(LinearLayout.VERTICAL);
        root.addView(uiLayer, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        FrameLayout stage = new FrameLayout(this);
        uiLayer.addView(stage, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        // Top-left: brand + Discord
        LinearLayout topLeft = row();
        Button brand = BananaUi.pill(this, "🍌 Banana Client\nAndroid 1.0", () -> {});
        brand.setTextSize(16);
        topLeft.addView(brand);
        topLeft.addView(BananaUi.pill(this, "💬 Sensei Nation Discord", () ->
                Toast.makeText(this, "Discord: SENSEI x VANSH NATION 🍌", Toast.LENGTH_SHORT).show()));
        stage.addView(topLeft, at(Gravity.TOP | Gravity.START, 24, 20, 0, 0));

        // Top-right buttons
        LinearLayout topRight = row();
        topRight.addView(BananaUi.pill(this, "🎵 Music", () ->
                Toast.makeText(this, "Music jald aa raha hai 🎵", Toast.LENGTH_SHORT).show()));
        topRight.addView(BananaUi.pill(this, "🎒 Inventory", () ->
                Tools.openPath(this, gameFolder("saves"), false)));
        topRight.addView(BananaUi.pill(this, "🖼 Background", this::pickWallpaper));
        stage.addView(topRight, at(Gravity.TOP | Gravity.END, 0, 20, 24, 0));

        Button hide = BananaUi.pill(this, "Hide UI", () -> {
            uiLayer.setVisibility(View.INVISIBLE);
            Toast.makeText(this, "Screen tap karo, UI wapas aayega", Toast.LENGTH_SHORT).show();
        });
        stage.addView(hide, at(Gravity.TOP | Gravity.END, 0, 120, 24, 0));
        root.setOnClickListener(v -> uiLayer.setVisibility(View.VISIBLE));

        // Left: username + skin, character preview
        LinearLayout left = new LinearLayout(this);
        left.setOrientation(LinearLayout.VERTICAL);
        LinearLayout userRow = row();
        userRow.addView(BananaUi.pill(this, "👤 jodxbanana", () -> {}));
        userRow.addView(BananaUi.pill(this, "✨ My Skin", () ->
                startActivity(new Intent(this, BananaCosmeticsActivity.class))));
        left.addView(userRow);
        ImageView character = new ImageView(this);
        character.setLayoutParams(new LinearLayout.LayoutParams(300, 460));
        character.setScaleType(ImageView.ScaleType.FIT_CENTER);
        File skin = new File(new File(getFilesDir(), "banana_cosmetics"), "skin.png");
        Bitmap skinBmp = skin.exists() ? BitmapFactory.decodeFile(skin.getAbsolutePath()) : null;
        if (skinBmp != null) character.setImageBitmap(Bitmap.createScaledBitmap(skinBmp, 300, 460, false));
        else character.setImageResource(R.drawable.banana_logo);
        left.addView(character);
        stage.addView(left, at(Gravity.TOP | Gravity.START, 24, 150, 0, 0));

        // Bottom-left: controls / profile / renderer
        LinearLayout bottomLeft = new LinearLayout(this);
        bottomLeft.setOrientation(LinearLayout.VERTICAL);
        LinearLayout blRow = row();
        blRow.addView(BananaUi.pill(this, "🕹 Touch Controls", () ->
                startActivity(new Intent(this, CustomControlsActivity.class))));
        blRow.addView(BananaUi.pill(this, "📁 Profile: Default", this::openLauncher));
        bottomLeft.addView(blRow);
        bottomLeft.addView(BananaUi.pill(this, "⚡ Renderer: Banana Fast", () ->
                Toast.makeText(this, "Renderer settings launcher mein hain ⚡", Toast.LENGTH_SHORT).show()));
        stage.addView(bottomLeft, at(Gravity.BOTTOM | Gravity.START, 24, 0, 0, 16));

        // Center: big Play pill (banana yellow, our own)
        Button play = new Button(this);
        play.setText("▶   Play Minecraft " + version());
        play.setAllCaps(false);
        play.setTextSize(22);
        play.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        play.setTextColor(Color.BLACK);
        play.setBackground(BananaUi.rounded(BananaUi.ACCENT, 80f));
        play.setPadding(90, 34, 90, 34);
        play.setOnClickListener(v -> openLauncher());
        stage.addView(play, at(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0, 0, 0, 28));

        // Bottom-right: toggles
        LinearLayout bottomRight = new LinearLayout(this);
        bottomRight.setOrientation(LinearLayout.VERTICAL);
        bottomRight.setGravity(Gravity.END);
        bottomRight.addView(togglePill("Discord Rich Presence", "rich_presence", true, on ->
                BananaRichPresence.update(this, on)));
        bottomRight.addView(togglePill("Keep screen on", "keep_screen_on", true, on -> {
            if (on) getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        }));
        LinearLayout gyro = row();
        gyro.addView(BananaUi.pill(this, "−", () -> stepGyro(-1)));
        gyro.addView(BananaUi.pill(this, gyroLabel(), () -> {}));
        gyro.addView(BananaUi.pill(this, "+", () -> stepGyro(1)));
        bottomRight.addView(gyro);
        stage.addView(bottomRight, at(Gravity.BOTTOM | Gravity.END, 0, 0, 24, 16));

        // Bottom nav bar
        LinearLayout nav = row();
        nav.setGravity(Gravity.CENTER);
        nav.setBackground(BananaUi.glass());
        nav.setPadding(18, 8, 18, 8);
        nav.addView(navBtn("▶ Play", true, this::openLauncher));
        nav.addView(navBtn("🌍 Worlds", false, () -> Tools.openPath(this, gameFolder("saves"), false)));
        nav.addView(navBtn("🧩 Mods", false, () -> Tools.openPath(this, gameFolder("mods"), false)));
        nav.addView(navBtn("🎨 Packs", false, () -> Tools.openPath(this, gameFolder("resourcepacks"), false)));
        nav.addView(navBtn("✨ Studio", false, () ->
                startActivity(new Intent(this, BananaCosmeticsActivity.class))));
        nav.addView(navBtn("🌈 Shaders", false, () -> Tools.openPath(this, gameFolder("shaderpacks"), false)));
        nav.addView(navBtn("⬇ Install", false, this::openLauncher));
        nav.addView(navBtn("🎬 Replays", false, () ->
                Toast.makeText(this, "Replays jald aa rahe hain 🎬", Toast.LENGTH_SHORT).show()));
        nav.addView(navBtn("👕 Skins", false, () ->
                startActivity(new Intent(this, BananaCosmeticsActivity.class))));
        nav.addView(navBtn("⚙ Settings", false, () ->
                startActivity(new Intent(this, BananaHudModsActivity.class))));
        LinearLayout navWrap = new LinearLayout(this);
        navWrap.setGravity(Gravity.CENTER);
        navWrap.setPadding(0, 6, 0, 18);
        navWrap.addView(nav);
        uiLayer.addView(navWrap);

        setContentView(root);
    }

    private Button navBtn(String label, boolean selected, Runnable action) {
        Button b = BananaUi.pill(this, label, action);
        if (selected) {
            b.setBackground(BananaUi.rounded(BananaUi.ACCENT, 60f));
            b.setTextColor(Color.BLACK);
        }
        return b;
    }

    private interface ToggleListener { void onToggle(boolean on); }

    private Button togglePill(String label, String key, boolean def, ToggleListener listener) {
        boolean[] state = {prefs.getBoolean(key, def)};
        Button b = BananaUi.pill(this, label + ": " + (state[0] ? "ON" : "OFF"), () -> {});
        b.setOnClickListener(v -> {
            state[0] = !state[0];
            prefs.edit().putBoolean(key, state[0]).apply();
            b.setText(label + ": " + (state[0] ? "ON" : "OFF"));
            listener.onToggle(state[0]);
        });
        return b;
    }

    private String gyroLabel() {
        int g = prefs.getInt("gyroscope", 0);
        return g == 0 ? "Gyroscope Off" : "Gyroscope " + g;
    }

    private void stepGyro(int delta) {
        int g = Math.max(0, Math.min(10, prefs.getInt("gyroscope", 0) + delta));
        prefs.edit().putInt("gyroscope", g).apply();
        Toast.makeText(this, gyroLabel(), Toast.LENGTH_SHORT).show();
        recreate();
    }

    private void pickWallpaper() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("image/*");
        startActivityForResult(intent, REQ_WALLPAPER);
    }

    private void openLauncher() {
        startActivity(new Intent(this, LauncherActivity.class));
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQ_WALLPAPER || resultCode != RESULT_OK || data == null) return;
        Uri uri = data.getData();
        if (uri == null) return;
        try (InputStream in = getContentResolver().openInputStream(uri);
             FileOutputStream out = new FileOutputStream(new File(getFilesDir(), "banana_wallpaper.png"))) {
            byte[] buf = new byte[8192];
            int n;
            while (in != null && (n = in.read(buf)) > 0) out.write(buf, 0, n);
            Toast.makeText(this, "Background set 🍌", Toast.LENGTH_SHORT).show();
            recreate();
        } catch (Exception e) {
            Toast.makeText(this, "Background failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}
