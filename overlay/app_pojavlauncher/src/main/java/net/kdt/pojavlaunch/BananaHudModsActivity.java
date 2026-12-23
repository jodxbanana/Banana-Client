package net.kdt.pojavlaunch;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

/**
 * Banana Client HUD mod menu (Lunar-style): list of HUD modules
 * with on/off toggles. Settings apply next time the game starts.
 */
public class BananaHudModsActivity extends Activity {

    private void moduleRow(LinearLayout root, SharedPreferences prefs,
                           String title, String desc, String key, boolean def) {
        LinearLayout card = BananaUi.cardLayout(this);
        card.addView(BananaUi.text(this, title, 17, BananaUi.TEXT, true));
        card.addView(BananaUi.text(this, desc, 13, BananaUi.MUTED, false));
        Switch toggle = new Switch(this);
        toggle.setText("Enabled");
        toggle.setTextColor(BananaUi.TEXT);
        toggle.setChecked(prefs.getBoolean(key, def));
        toggle.setOnCheckedChangeListener((b, checked) ->
                prefs.edit().putBoolean(key, checked).apply());
        card.addView(toggle);
        root.addView(card);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SharedPreferences prefs = getSharedPreferences(BananaCosmeticsActivity.PREFS, MODE_PRIVATE);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(BananaUi.BG);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(44, 40, 44, 40);
        scroll.addView(root);

        root.addView(BananaUi.text(this, "🎛 HUD Mods", 26, BananaUi.TEXT, true));
        TextView sub = BananaUi.text(this,
                "Lunar-style HUD modules. Changes game dobara start karne pe lagenge.",
                13, BananaUi.MUTED, false);
        sub.setPadding(0, 6, 0, 18);
        root.addView(sub);

        moduleRow(root, prefs, "Banana HUD", "Master switch — pura HUD on/off.", "hud_enabled", true);
        moduleRow(root, prefs, "FPS Counter", "Screen frame rate dikhata hai.", "hud_fps", true);
        moduleRow(root, prefs, "CPS Counter", "Per-second touches/clicks count karta hai.", "hud_cps", true);
        moduleRow(root, prefs, "Keystrokes", "W A S D + LMB/RMB boxes, dabane pe yellow.", "hud_keystrokes", true);
        moduleRow(root, prefs, "Coordinates", "XYZ position (abhi placeholder, mod bridge lagega).", "hud_coords", true);
        moduleRow(root, prefs, "Armor Status", "Armor durability (abhi placeholder, mod bridge lagega).", "hud_armor", true);
        moduleRow(root, prefs, "Potion Effects", "Effect timers (abhi placeholder, mod bridge lagega).", "hud_potions", true);
        moduleRow(root, prefs, "Side Banana Logo", "Game ke side mein banana watermark.", "side_logo_enabled", true);

        setContentView(scroll);
    }
}
