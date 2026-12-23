package net.kdt.pojavlaunch;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Space;
import android.widget.Toast;

import net.kdt.pojavlaunch.value.launcherprofiles.LauncherProfiles;
import net.kdt.pojavlaunch.value.launcherprofiles.MinecraftProfile;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

/**
 * Banana Client home — landscape, scenic background, character on the
 * left, big Play pill and a bottom nav bar. Structured weighted layout
 * (no absolute positioning) so pills never overlap at any size.
 * Original code/assets only.
 */
public class BananaHomeActivity extends Activity {
    private static final int REQ_WALLPAPER = 43;
    private SharedPreferences prefs;
    private LinearLayout uiLayer;

    private int dp(float v) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics()));
    }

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

    private LinearLayout row() {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setGravity(Gravity.CENTER_VERTICAL);
        return r;
    }

    private LinearLayout col() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        return c;
    }

    private LinearLayout.LayoutParams lp(int w, int h, float weight) {
        return new LinearLayout.LayoutParams(w, h, weight);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle("Banana Client");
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

        uiLayer = col();
        uiLayer.setPadding(dp(10), dp(8), dp(10), dp(8));
        root.addView(uiLayer, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        root.setOnClickListener(v -> uiLayer.setVisibility(View.VISIBLE));

        // ---- Top bar: brand + Discord | spacer | compact actions ----
        LinearLayout top = row();
        Button brand = BananaUi.pill(this, "🍌 Banana Client", () -> {});
        brand.setTypeface(Typeface.DEFAULT_BOLD);
        top.addView(brand);
        top.addView(BananaUi.pill(this, "💬 Discord", () ->
                Toast.makeText(this, "Discord: SENSEI x VANSH NATION 🍌", Toast.LENGTH_SHORT).show()));
        top.addView(new Space(this), lp(0, 1, 1f));
        top.addView(BananaUi.pill(this, "🎵 Music", () ->
                Toast.makeText(this, "Music jald aa raha hai 🎵", Toast.LENGTH_SHORT).show()));
        top.addView(BananaUi.pill(this, "🎒 Worlds", () ->
                Tools.openPath(this, gameFolder("saves"), false)));
        top.addView(BananaUi.pill(this, "🖼 Background", this::pickWallpaper));
        top.addView(BananaUi.pill(this, "Hide UI", () -> {
            uiLayer.setVisibility(View.INVISIBLE);
            Toast.makeText(this, "Screen tap karo, UI wapas aayega", Toast.LENGTH_SHORT).show();
        }));
        uiLayer.addView(top, lp(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT, 0f));

        // ---- Middle: left character | center Play | right toggles ----
        LinearLayout middle = row();
        middle.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout left = col();
        left.setGravity(Gravity.CENTER_HORIZONTAL);
        left.addView(BananaUi.pill(this, "👤 jodxbanana", () -> {}));
        ImageView character = new ImageView(this);
        character.setScaleType(ImageView.ScaleType.FIT_CENTER);
        File skin = new File(new File(getFilesDir(), "banana_cosmetics"), "skin.png");
        Bitmap skinBmp = skin.exists() ? BitmapFactory.decodeFile(skin.getAbsolutePath()) : null;
        if (skinBmp != null) character.setImageBitmap(skinBmp);
        else character.setImageResource(R.drawable.banana_logo);
        left.addView(character, lp(dp(130), 0, 1f));
        LinearLayout leftBtns = row();
        leftBtns.setGravity(Gravity.CENTER);
        leftBtns.addView(BananaUi.pill(this, "✨ Skin", () ->
                startActivity(new Intent(this, BananaCosmeticsActivity.class))));
        leftBtns.addView(BananaUi.pill(this, "🕹 Controls", () ->
                startActivity(new Intent(this, CustomControlsActivity.class))));
        left.addView(leftBtns);
        middle.addView(left, lp(dp(210), LinearLayout.LayoutParams.MATCH_PARENT, 0f));

        LinearLayout center = col();
        center.setGravity(Gravity.CENTER_HORIZONTAL | Gravity.BOTTOM);
        center.setPadding(dp(8), 0, dp(8), dp(10));
        Button play = new Button(this);
        play.setText("▶  Play Minecraft " + version());
        play.setAllCaps(false);
        play.setSingleLine(true);
        play.setTextSize(19);
        play.setTypeface(Typeface.DEFAULT_BOLD);
        play.setTextColor(Color.BLACK);
        play.setBackground(BananaUi.rounded(BananaUi.ACCENT, dp(40)));
        play.setPadding(dp(36), dp(14), dp(36), dp(14));
        play.setOnClickListener(v -> openLauncher());
        center.addView(play);
        LinearLayout centerBtns = row();
        centerBtns.setGravity(Gravity.CENTER);
        centerBtns.addView(BananaUi.pill(this, "📁 Profile: Default", this::openLauncher));
        centerBtns.addView(BananaUi.pill(this, "⚡ Renderer: Banana Fast", () ->
                Toast.makeText(this, "Renderer settings launcher mein hain ⚡", Toast.LENGTH_SHORT).show()));
        center.addView(centerBtns);
        middle.addView(center, lp(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f));

        LinearLayout right = col();
        right.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        right.addView(togglePill("Rich Presence", "rich_presence", true, on ->
                BananaRichPresence.update(this, on)));
        right.addView(togglePill("Keep screen on", "keep_screen_on", true, on -> {
            if (on) getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        }));
        LinearLayout gyro = row();
        gyro.setGravity(Gravity.END);
        gyro.addView(BananaUi.pill(this, "−", () -> stepGyro(-1)));
        gyro.addView(BananaUi.pill(this, gyroLabel(), () -> {}));
        gyro.addView(BananaUi.pill(this, "+", () -> stepGyro(1)));
        right.addView(gyro);
        middle.addView(right, lp(dp(215), LinearLayout.LayoutParams.MATCH_PARENT, 0f));

        uiLayer.addView(middle, lp(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        // ---- Bottom nav: horizontal scroll, fixed-size items ----
        LinearLayout nav = row();
        nav.setBackground(BananaUi.glass());
        nav.setPadding(dp(8), dp(4), dp(8), dp(4));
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
        HorizontalScrollView navScroll = new HorizontalScrollView(this);
        navScroll.setHorizontalScrollBarEnabled(false);
        navScroll.setFillViewport(true);
        navScroll.addView(nav);
        uiLayer.addView(navScroll, lp(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT, 0f));

        setContentView(root);
    }

    private Button navBtn(String label, boolean selected, Runnable action) {
        Button b = BananaUi.pill(this, label, action);
        LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(dp(118), dp(44));
        nlp.setMargins(dp(4), dp(4), dp(4), dp(4));
        b.setLayoutParams(nlp);
        if (selected) {
            b.setBackground(BananaUi.rounded(BananaUi.ACCENT, dp(30)));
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
        return g == 0 ? "Gyro Off" : "Gyro " + g;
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
