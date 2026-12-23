package net.kdt.pojavlaunch;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import net.kdt.pojavlaunch.value.launcherprofiles.LauncherProfiles;
import net.kdt.pojavlaunch.value.launcherprofiles.MinecraftProfile;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

/**
 * Banana Client launcher GUI (Lunar-style): dark theme, left sidebar
 * navigation, clean cards, banana-yellow accent, character preview,
 * version/profile card and a big PLAY button. Original layout/assets.
 */
public class BananaHomeActivity extends Activity {
    private static final int REQ_WALLPAPER = 43;

    private File gameFolder(String name) {
        File dir = new File(Tools.DIR_GAME_NEW, name);
        if (!dir.exists()) dir.mkdirs();
        return dir;
    }

    private String profileSummary() {
        try {
            LauncherProfiles.load();
            MinecraftProfile profile = LauncherProfiles.getCurrentProfile();
            String version = profile.lastVersionId != null ? profile.lastVersionId : "latest";
            return "Profile: " + profile.name + "  •  Version: " + version;
        } catch (Throwable t) {
            return "Profile: Default  •  Version: latest";
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.HORIZONTAL);
        root.setBackgroundColor(BananaUi.BG);
        File wallpaper = new File(getFilesDir(), "banana_wallpaper.png");
        if (wallpaper.exists()) {
            Bitmap bmp = BitmapFactory.decodeFile(wallpaper.getAbsolutePath());
            if (bmp != null) root.setBackground(
                    new android.graphics.drawable.BitmapDrawable(getResources(), bmp));
        }

        // ---------- Left sidebar (Lunar-style) ----------
        LinearLayout sidebar = new LinearLayout(this);
        sidebar.setOrientation(LinearLayout.VERTICAL);
        sidebar.setBackgroundColor(BananaUi.SIDEBAR);
        sidebar.setPadding(8, 36, 8, 24);
        sidebar.setLayoutParams(new LinearLayout.LayoutParams(430,
                LinearLayout.LayoutParams.MATCH_PARENT));

        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.banana_logo);
        logo.setLayoutParams(new LinearLayout.LayoutParams(150, 150));
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout logoRow = new LinearLayout(this);
        logoRow.setGravity(Gravity.CENTER);
        logoRow.addView(logo);
        sidebar.addView(logoRow);

        TextView brand = BananaUi.text(this, "BANANA\nCLIENT", 20, BananaUi.TEXT, true);
        brand.setGravity(Gravity.CENTER);
        brand.setPadding(0, 10, 0, 28);
        sidebar.addView(brand);

        sidebar.addView(BananaUi.navItem(this, "🏠  Home", true, () -> {}));
        sidebar.addView(BananaUi.navItem(this, "▶  Play", false, this::openLauncher));
        sidebar.addView(BananaUi.navItem(this, "🧩  Mods", false, () ->
                Tools.openPath(this, gameFolder("mods"), false)));
        sidebar.addView(BananaUi.navItem(this, "✨  Cosmetics", false, () ->
                startActivity(new Intent(this, BananaCosmeticsActivity.class))));
        sidebar.addView(BananaUi.navItem(this, "🎛  HUD Mods", false, () ->
                startActivity(new Intent(this, BananaHudModsActivity.class))));
        sidebar.addView(BananaUi.navItem(this, "🌍  Worlds", false, () ->
                Tools.openPath(this, gameFolder("saves"), false)));
        sidebar.addView(BananaUi.navItem(this, "🎨  Packs", false, () ->
                Tools.openPath(this, gameFolder("resourcepacks"), false)));
        sidebar.addView(BananaUi.navItem(this, "🌈  Shaders", false, () ->
                Tools.openPath(this, gameFolder("shaderpacks"), false)));
        sidebar.addView(BananaUi.navItem(this, "⚙  Settings", false, () ->
                startActivity(new Intent(this, BananaCosmeticsActivity.class))));

        TextView madeBy = BananaUi.text(this, "Made by Jodxbanana\nand Muse 🍌", 12, BananaUi.MUTED, false);
        madeBy.setGravity(Gravity.CENTER);
        madeBy.setPadding(0, 28, 0, 0);
        sidebar.addView(madeBy);
        root.addView(sidebar);

        // ---------- Main area ----------
        ScrollView scroll = new ScrollView(this);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.MATCH_PARENT, 1f));
        LinearLayout main = new LinearLayout(this);
        main.setOrientation(LinearLayout.VERTICAL);
        main.setPadding(44, 40, 44, 40);
        scroll.addView(main);

        main.addView(BananaUi.text(this, "Welcome back 👋", 26, BananaUi.TEXT, true));
        main.addView(BananaUi.text(this, "Banana Client — fast, clean, yours.", 14, BananaUi.MUTED, false));

        // Character preview card
        LinearLayout characterCard = BananaUi.cardLayout(this);
        characterCard.setGravity(Gravity.CENTER_HORIZONTAL);
        ImageView character = new ImageView(this);
        character.setLayoutParams(new LinearLayout.LayoutParams(380, 380));
        character.setScaleType(ImageView.ScaleType.FIT_CENTER);
        File skin = new File(new File(getFilesDir(), "banana_cosmetics"), "skin.png");
        Bitmap skinBmp = skin.exists() ? BitmapFactory.decodeFile(skin.getAbsolutePath()) : null;
        if (skinBmp != null) {
            character.setImageBitmap(Bitmap.createScaledBitmap(skinBmp, 380, 380, false));
        } else {
            character.setImageResource(R.drawable.banana_logo);
        }
        characterCard.addView(character);
        String cape = getSharedPreferences(BananaCosmeticsActivity.PREFS, MODE_PRIVATE)
                .getString("cape_selected", null);
        TextView look = BananaUi.text(this,
                cape != null ? "Cape: " + cape.replace('_', ' ') : "No cape selected — Cosmetics mein chuno ✨",
                13, BananaUi.MUTED, false);
        look.setGravity(Gravity.CENTER);
        characterCard.addView(look);
        main.addView(characterCard);

        // Version / profile card + big PLAY
        LinearLayout playCard = BananaUi.cardLayout(this);
        playCard.addView(BananaUi.text(this, profileSummary(), 16, BananaUi.TEXT, true));
        playCard.addView(BananaUi.text(this,
                "Version/profile badalna hai to Play dabao, launcher khulega.", 13, BananaUi.MUTED, false));
        playCard.addView(BananaUi.playButton(this, this::openLauncher));
        main.addView(playCard);

        // Server card
        LinearLayout serverCard = BananaUi.cardLayout(this);
        serverCard.addView(BananaUi.text(this, "🍌 Puffer SMP", 17, BananaUi.ACCENT, true));
        serverCard.addView(BananaUi.text(this,
                BananaCosmeticsActivity.PUFFER_SMP + "  •  Bedrock port 19132", 14, BananaUi.TEXT, false));
        main.addView(serverCard);

        Button wallpaperBtn = new Button(this);
        wallpaperBtn.setText("🖼  Set background / wallpaper");
        wallpaperBtn.setAllCaps(false);
        wallpaperBtn.setTextColor(BananaUi.TEXT);
        wallpaperBtn.setBackground(BananaUi.rounded(BananaUi.CARD_LIGHT, 20f));
        wallpaperBtn.setPadding(0, 24, 0, 24);
        wallpaperBtn.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.setType("image/*");
            startActivityForResult(intent, REQ_WALLPAPER);
        });
        main.addView(wallpaperBtn);

        root.addView(scroll);
        setContentView(root);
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
            Toast.makeText(this, "Wallpaper set 🍌 reopen home to see it", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Wallpaper failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}
