package net.kdt.pojavlaunch;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

/**
 * Banana Client cosmetics studio (Volt+/Fast-Client style):
 * skin import + slim/classic, built-in capes, FPS presets,
 * Puffer SMP preset and Discord Rich Presence settings.
 * Cosmetics are stored locally; other players only see your
 * real Mojang skin/cape unless a cape service is added later.
 */
public class BananaCosmeticsActivity extends Activity {
    private static final int REQ_SKIN = 42;
    public static final String PREFS = "banana_client";
    public static final String PUFFER_SMP = "puffersmp.mcsh.gg";
    private ImageView skinPreview;
    private SharedPreferences prefs;

    private File cosmeticsDir() {
        File dir = new File(getFilesDir(), "banana_cosmetics");
        if (!dir.exists()) dir.mkdirs();
        return dir;
    }

    private TextView label(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(18);
        tv.setTextColor(BananaUi.ACCENT);
        tv.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        tv.setPadding(0, 28, 0, 8);
        return tv;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(BananaUi.BG);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(48, 48, 48, 48);
        scroll.addView(root);

        TextView title = label("🍌 Banana Client — Cosmetics");
        title.setTextSize(24);
        root.addView(title);
        TextView about = new TextView(this);
        about.setText("Banana Client — Made by Jodxbanana and Muse");
        about.setTextColor(BananaUi.MUTED);
        root.addView(about);

        // --- Skin studio ---
        root.addView(label("Skin"));
        skinPreview = new ImageView(this);
        skinPreview.setLayoutParams(new LinearLayout.LayoutParams(256, 256));
        skinPreview.setScaleType(ImageView.ScaleType.FIT_CENTER);
        File skin = new File(cosmeticsDir(), "skin.png");
        if (skin.exists()) skinPreview.setImageBitmap(BitmapFactory.decodeFile(skin.getAbsolutePath()));
        root.addView(skinPreview);

        Button importSkin = new Button(this);
        importSkin.setText("Import skin PNG (64x64)");
        importSkin.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.setType("image/png");
            startActivityForResult(intent, REQ_SKIN);
        });
        root.addView(importSkin);

        Switch slim = new Switch(this);
        slim.setText("Slim arms (Alex model)");
        slim.setChecked(prefs.getBoolean("skin_slim", false));
        slim.setOnCheckedChangeListener((b, checked) ->
                prefs.edit().putBoolean("skin_slim", checked).apply());
        slim.setTextColor(BananaUi.TEXT);
        root.addView(slim);

        // --- Capes ---
        root.addView(label("Capes"));
        String[] capeNames = {"banana_gold", "sensei_red", "puffer_teal",
                "midnight", "muse_violet", "forest"};
        for (String cape : capeNames) {
            Button btn = new Button(this);
            btn.setText("Cape: " + cape.replace('_', ' '));
            btn.setOnClickListener(v -> selectCape(cape));
            root.addView(btn);
        }

        // --- FPS presets ---
        root.addView(label("FPS preset"));
        String[] presets = {"Battery saver (30 FPS)", "Balanced (60 FPS)", "Max FPS (uncapped)"};
        for (String preset : presets) {
            Button btn = new Button(this);
            btn.setText(preset);
            btn.setOnClickListener(v -> {
                prefs.edit().putString("fps_preset", preset).apply();
                Toast.makeText(this, "FPS preset: " + preset, Toast.LENGTH_SHORT).show();
            });
            root.addView(btn);
        }

        // --- Puffer SMP preset ---
        root.addView(label("Puffer SMP"));
        TextView server = new TextView(this);
        server.setText("Java: " + PUFFER_SMP + "  •  Bedrock port: 19132");
        server.setTextColor(BananaUi.TEXT);
        root.addView(server);
        Button copyIp = new Button(this);
        copyIp.setText("Copy Puffer SMP IP");
        copyIp.setOnClickListener(v -> {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("Puffer SMP", PUFFER_SMP));
            Toast.makeText(this, "Copied: " + PUFFER_SMP, Toast.LENGTH_SHORT).show();
        });
        root.addView(copyIp);

        // --- Side banana logo (Fast-Client style in-game watermark) ---
        root.addView(label("In-game side logo"));
        Switch sideLogo = new Switch(this);
        sideLogo.setText("Show banana logo on side during gameplay");
        sideLogo.setChecked(prefs.getBoolean("side_logo_enabled", true));
        sideLogo.setOnCheckedChangeListener((b, checked) ->
                prefs.edit().putBoolean("side_logo_enabled", checked).apply());
        sideLogo.setTextColor(BananaUi.TEXT);
        root.addView(sideLogo);

        // --- Discord Rich Presence ---
        root.addView(label("Discord Rich Presence"));
        Switch rpc = new Switch(this);
        rpc.setText("Show Discord status (Playing Banana Client)");
        rpc.setChecked(prefs.getBoolean("discord_rpc_enabled", false));
        rpc.setOnCheckedChangeListener((b, checked) -> {
            prefs.edit().putBoolean("discord_rpc_enabled", checked).apply();
            BananaRichPresence.update(this, checked);
        });
        rpc.setTextColor(BananaUi.TEXT);
        root.addView(rpc);

        EditText appId = new EditText(this);
        appId.setHint("Discord application ID");
        appId.setText(prefs.getString("discord_app_id", ""));
        root.addView(appId);
        Button saveAppId = new Button(this);
        saveAppId.setText("Save Discord app ID");
        saveAppId.setOnClickListener(v -> {
            prefs.edit().putString("discord_app_id", appId.getText().toString().trim()).apply();
            Toast.makeText(this, "Discord app ID saved", Toast.LENGTH_SHORT).show();
        });
        root.addView(saveAppId);

        root.addView(label("HUD Mods (Lunar-style)"));
        Button hudMods = new Button(this);
        hudMods.setText("🎛 Open HUD Mods menu");
        hudMods.setOnClickListener(v ->
                startActivity(new Intent(this, BananaHudModsActivity.class)));
        root.addView(hudMods);

        setContentView(scroll);
    }

    private void selectCape(String cape) {
        try (InputStream in = getAssets().open("banana_capes/" + cape + ".png");
             FileOutputStream out = new FileOutputStream(new File(cosmeticsDir(), "cape.png"))) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            prefs.edit().putString("cape_selected", cape).apply();
            Toast.makeText(this, "Cape selected: " + cape, Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Cape failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQ_SKIN || resultCode != RESULT_OK || data == null) return;
        Uri uri = data.getData();
        if (uri == null) return;
        try (InputStream in = getContentResolver().openInputStream(uri);
             FileOutputStream out = new FileOutputStream(new File(cosmeticsDir(), "skin.png"))) {
            byte[] buf = new byte[8192];
            int n;
            while (in != null && (n = in.read(buf)) > 0) out.write(buf, 0, n);
            Bitmap bmp = BitmapFactory.decodeFile(new File(cosmeticsDir(), "skin.png").getAbsolutePath());
            if (bmp != null) skinPreview.setImageBitmap(bmp);
            Toast.makeText(this, "Skin imported 🍌", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Skin import failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}
