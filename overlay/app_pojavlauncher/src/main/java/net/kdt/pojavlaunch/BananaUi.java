package net.kdt.pojavlaunch;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Banana Client shared Lunar-style theme: dark panels, clean cards,
 * banana-yellow accent. Original styling, no third-party assets.
 */
public final class BananaUi {
    public static final int BG = Color.rgb(16, 17, 22);
    public static final int SIDEBAR = Color.rgb(22, 23, 30);
    public static final int CARD = Color.rgb(30, 32, 42);
    public static final int CARD_LIGHT = Color.rgb(38, 41, 54);
    public static final int ACCENT = Color.rgb(255, 201, 40); // banana yellow
    public static final int TEXT = Color.WHITE;
    public static final int MUTED = Color.rgb(160, 165, 180);

    private BananaUi() {}

    public static GradientDrawable rounded(int color, float radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        return d;
    }

    public static GradientDrawable card() {
        GradientDrawable d = rounded(CARD, 28f);
        d.setStroke(2, Color.rgb(52, 56, 72));
        return d;
    }

    public static TextView text(Context ctx, String s, float size, int color, boolean bold) {
        TextView tv = new TextView(ctx);
        tv.setText(s);
        tv.setTextSize(size);
        tv.setTextColor(color);
        if (bold) tv.setTypeface(Typeface.DEFAULT_BOLD);
        return tv;
    }

    /** Lunar-style sidebar nav item; selected gets accent pill. */
    public static Button navItem(Context ctx, String label, boolean selected, Runnable action) {
        Button btn = new Button(ctx);
        btn.setText(label);
        btn.setAllCaps(false);
        btn.setTextSize(15);
        btn.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        btn.setPadding(36, 22, 24, 22);
        btn.setTextColor(selected ? Color.BLACK : TEXT);
        btn.setBackground(rounded(selected ? ACCENT : Color.TRANSPARENT, 20f));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(16, 6, 16, 6);
        btn.setLayoutParams(lp);
        btn.setOnClickListener(v -> action.run());
        return btn;
    }

    /** Big Lunar-style PLAY button. */
    public static Button playButton(Context ctx, Runnable action) {
        Button btn = new Button(ctx);
        btn.setText("▶  PLAY");
        btn.setAllCaps(false);
        btn.setTextSize(24);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setTextColor(Color.BLACK);
        btn.setBackground(rounded(ACCENT, 24f));
        btn.setPadding(0, 36, 0, 36);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 24, 0, 8);
        btn.setLayoutParams(lp);
        btn.setOnClickListener(v -> action.run());
        return btn;
    }

    /** Glassy translucent pill (home screen). */
    public static GradientDrawable glass() {
        GradientDrawable d = rounded(Color.argb(165, 30, 28, 20), 60f);
        d.setStroke(2, Color.argb(140, 255, 240, 210));
        return d;
    }

    public static int dp(Context ctx, float v) {
        return Math.round(android.util.TypedValue.applyDimension(
                android.util.TypedValue.COMPLEX_UNIT_DIP, v,
                ctx.getResources().getDisplayMetrics()));
    }

    public static Button pill(Context ctx, String label, Runnable action) {
        Button btn = new Button(ctx);
        btn.setText(label);
        btn.setAllCaps(false);
        btn.setSingleLine(true);
        btn.setMinWidth(0);
        btn.setMinimumWidth(0);
        btn.setTextSize(13);
        btn.setTextColor(TEXT);
        btn.setBackground(glass());
        btn.setPadding(dp(ctx, 14), dp(ctx, 8), dp(ctx, 14), dp(ctx, 8));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(dp(ctx, 4), dp(ctx, 4), dp(ctx, 4), dp(ctx, 4));
        btn.setLayoutParams(lp);
        btn.setOnClickListener(v -> action.run());
        return btn;
    }

    public static LinearLayout cardLayout(Context ctx) {
        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(card());
        card.setPadding(36, 30, 36, 30);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 12, 0, 12);
        card.setLayoutParams(lp);
        return card;
    }
}
