package net.kdt.pojavlaunch;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Handler;
import android.os.Looper;
import android.view.Choreographer;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayDeque;

/**
 * Banana Client in-game HUD (Lunar-style): FPS, CPS, keystrokes,
 * armor status, potion timers and coordinates as launcher-side
 * overlay views over the game surface.
 *
 * Honest limits: this is NOT true in-game mod rendering. FPS is the
 * display frame rate, CPS counts screen touches, keystrokes react to
 * hardware keys + touch halves, and armor/potion/coords have no game
 * state access from the launcher so they show placeholders until a
 * Fabric HUD mod bridge is added.
 */
public final class BananaHud {
    private static BananaHud instance;

    private final TextView fpsView;
    private final TextView cpsView;
    private final TextView armorView;
    private final TextView potionView;
    private final TextView coordsView;
    private final TextView keyW, keyA, keyS, keyD, keyLmb, keyRmb;
    private final ArrayDeque<Long> clicks = new ArrayDeque<>();
    private int frames;
    private long fpsWindowStart = System.nanoTime();
    private boolean running = true;

    private BananaHud(Activity activity, FrameLayout parent, SharedPreferences prefs) {
        LinearLayout hud = new LinearLayout(activity);
        hud.setOrientation(LinearLayout.VERTICAL);
        hud.setPadding(18, 14, 18, 14);
        hud.setBackground(BananaUi.rounded(Color.argb(150, 16, 17, 22), 20f));
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT);
        lp.gravity = Gravity.TOP | Gravity.START;
        lp.setMargins(16, 16, 0, 0);
        hud.setLayoutParams(lp);
        hud.setClickable(false);
        hud.setFocusable(false);

        fpsView = module(activity, hud, prefs, "hud_fps", "FPS: --");
        cpsView = module(activity, hud, prefs, "hud_cps", "CPS: 0");
        coordsView = module(activity, hud, prefs, "hud_coords", "XYZ: -- / -- / --");
        armorView = module(activity, hud, prefs, "hud_armor", "🛡 Armor: --");
        potionView = module(activity, hud, prefs, "hud_potions", "🧪 Effects: --");

        // Keystrokes (Lunar-style WASD + mouse buttons)
        LinearLayout keys = new LinearLayout(activity);
        keys.setOrientation(LinearLayout.VERTICAL);
        keys.setVisibility(prefs.getBoolean("hud_keystrokes", true) ? View.VISIBLE : View.GONE);
        LinearLayout row1 = keyRow(activity);
        row1.addView(spacer(activity));
        keyW = keyBox(activity, "W");
        row1.addView(keyW);
        row1.addView(spacer(activity));
        LinearLayout row2 = keyRow(activity);
        keyA = keyBox(activity, "A");
        keyS = keyBox(activity, "S");
        keyD = keyBox(activity, "D");
        row2.addView(keyA);
        row2.addView(keyS);
        row2.addView(keyD);
        LinearLayout row3 = keyRow(activity);
        keyLmb = keyBox(activity, "LMB");
        keyRmb = keyBox(activity, "RMB");
        row3.addView(keyLmb);
        row3.addView(keyRmb);
        keys.addView(row1);
        keys.addView(row2);
        keys.addView(row3);
        hud.addView(keys);

        parent.addView(hud);
        startFpsCounter();
        startCpsTicker();
    }

    private TextView module(Activity a, LinearLayout parent, SharedPreferences prefs,
                            String key, String initial) {
        TextView tv = BananaUi.text(a, initial, 14, BananaUi.TEXT, true);
        tv.setPadding(4, 3, 4, 3);
        tv.setVisibility(prefs.getBoolean(key, true) ? View.VISIBLE : View.GONE);
        parent.addView(tv);
        return tv;
    }

    private LinearLayout keyRow(Activity a) {
        LinearLayout row = new LinearLayout(a);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER);
        return row;
    }

    private View spacer(Activity a) {
        View v = new View(a);
        v.setLayoutParams(new LinearLayout.LayoutParams(64, 64));
        return v;
    }

    private TextView keyBox(Activity a, String label) {
        TextView tv = BananaUi.text(a, label, 13, BananaUi.TEXT, true);
        tv.setGravity(Gravity.CENTER);
        tv.setBackground(BananaUi.rounded(Color.argb(160, 38, 41, 54), 12f));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                label.length() > 1 ? 98 : 64, 64);
        lp.setMargins(3, 3, 3, 3);
        tv.setLayoutParams(lp);
        return tv;
    }

    private void setKey(TextView box, boolean down) {
        if (box == null) return;
        box.setBackground(BananaUi.rounded(down ? BananaUi.ACCENT : Color.argb(160, 38, 41, 54), 12f));
        box.setTextColor(down ? Color.BLACK : BananaUi.TEXT);
    }

    private void startFpsCounter() {
        Choreographer.getInstance().postFrameCallback(new Choreographer.FrameCallback() {
            @Override
            public void doFrame(long frameTimeNanos) {
                if (!running) return;
                frames++;
                long now = System.nanoTime();
                if (now - fpsWindowStart >= 500_000_000L) {
                    int fps = (int) Math.round(frames * 1_000_000_000.0 / (now - fpsWindowStart));
                    fpsView.setText("FPS: " + fps);
                    frames = 0;
                    fpsWindowStart = now;
                }
                Choreographer.getInstance().postFrameCallback(this);
            }
        });
    }

    private void startCpsTicker() {
        Handler handler = new Handler(Looper.getMainLooper());
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (!running) return;
                long cutoff = System.currentTimeMillis() - 1000;
                while (!clicks.isEmpty() && clicks.peekFirst() < cutoff) clicks.pollFirst();
                cpsView.setText("CPS: " + clicks.size());
                handler.postDelayed(this, 250);
            }
        }, 250);
    }

    /** Attach HUD if enabled in prefs. Call from MainActivity.initLayout. */
    public static void attach(Activity activity, FrameLayout parent) {
        SharedPreferences prefs = activity.getSharedPreferences(
                BananaCosmeticsActivity.PREFS, Activity.MODE_PRIVATE);
        if (!prefs.getBoolean("hud_enabled", true) || parent == null) return;
        instance = new BananaHud(activity, parent, prefs);
    }

    /** Feed touches for CPS + LMB/RMB approximation. */
    public static void onTouch(MotionEvent event, int screenWidth) {
        if (instance == null) return;
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
            instance.clicks.addLast(System.currentTimeMillis());
            boolean left = event.getX() < screenWidth / 2f;
            instance.setKey(left ? instance.keyLmb : instance.keyRmb, true);
        } else if (event.getActionMasked() == MotionEvent.ACTION_UP
                || event.getActionMasked() == MotionEvent.ACTION_CANCEL) {
            instance.setKey(instance.keyLmb, false);
            instance.setKey(instance.keyRmb, false);
        }
    }

    /** Feed hardware keys for keystrokes overlay. */
    public static void onKey(KeyEvent event) {
        if (instance == null) return;
        boolean down = event.getAction() == KeyEvent.ACTION_DOWN;
        switch (event.getKeyCode()) {
            case KeyEvent.KEYCODE_W: instance.setKey(instance.keyW, down); break;
            case KeyEvent.KEYCODE_A: instance.setKey(instance.keyA, down); break;
            case KeyEvent.KEYCODE_S: instance.setKey(instance.keyS, down); break;
            case KeyEvent.KEYCODE_D: instance.setKey(instance.keyD, down); break;
            default: break;
        }
    }

    public static void detach() {
        if (instance != null) instance.running = false;
        instance = null;
    }
}
