package dev.horizon.android;

/** Banana Client loading screen: bouncing banana, peel opens, happy face,
 *  sparkles, "Banana Client" + Loading dots + yellow progress bar (~2s),
 *  then hands over to the launcher. Original Canvas animation. */
public final class IntroActivity extends android.app.Activity {
    private final android.os.Handler handler = new android.os.Handler(android.os.Looper.getMainLooper());
    private boolean transitioning;
    private long startMs;

    private final Runnable watchdog = () -> openLauncher();
    private final Runnable tick = new Runnable() {
        @Override public void run() {
            if (transitioning) return;
            long elapsed = android.os.SystemClock.uptimeMillis() - startMs;
            if (elapsed >= 2100) { openLauncher(); return; }
            view.invalidate();
            handler.postDelayed(this, 16);
        }
    };
    private BananaView view;

    @Override protected void onCreate(android.os.Bundle state) {
        super.onCreate(state);
        android.content.Intent launch = getIntent();
        if (!isTaskRoot() && launch != null
                && launch.hasCategory(android.content.Intent.CATEGORY_LAUNCHER)
                && android.content.Intent.ACTION_MAIN.equals(launch.getAction())) {
            finish();
            return;
        }
        getWindow().getDecorView().setSystemUiVisibility(
                android.view.View.SYSTEM_UI_FLAG_FULLSCREEN
                | android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                | android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | android.view.View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        view = new BananaView(this);
        setContentView(view);
        startMs = android.os.SystemClock.uptimeMillis();
    }

    @Override protected void onResume() {
        super.onResume();
        handler.removeCallbacks(watchdog);
        handler.postDelayed(watchdog, 6000);
        handler.removeCallbacks(tick);
        handler.post(tick);
    }
    @Override protected void onPause() {
        handler.removeCallbacks(watchdog);
        handler.removeCallbacks(tick);
        super.onPause();
    }
    @Override public void onBackPressed() { openLauncher(); }
    @Override protected void onActivityResult(int request, int result, android.content.Intent data) {
        if (request == ScreenRecorder.REQUEST_CONSENT) {
            ScreenRecorder.onActivityResult(this, request, result, data);
            return;
        }
        super.onActivityResult(request, result, data);
    }

    private void openLauncher() {
        if (transitioning) return;
        transitioning = true;
        handler.removeCallbacks(watchdog);
        handler.removeCallbacks(tick);
        startActivity(new android.content.Intent(this, HorizonActivity.class));
        overridePendingTransition(0, 0);
        finish();
    }

    private final class BananaView extends android.view.View {
        private final android.graphics.Paint p = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        BananaView(android.content.Context c) { super(c); }

        @Override protected void onDraw(android.graphics.Canvas canvas) {
            float w = getWidth(), h = getHeight();
            float t = Math.min(1f, (android.os.SystemClock.uptimeMillis() - startMs) / 2100f);
            canvas.drawColor(android.graphics.Color.rgb(24, 20, 8));
            float cx = w / 2f, cy = h / 2f - h * 0.08f;
            float bounce = (float) Math.abs(Math.sin(t * Math.PI * 3)) * h * 0.05f * (1f - t * 0.6f);
            float r = Math.min(w, h) * 0.16f;
            float peel = Math.max(0f, Math.min(1f, (t - 0.35f) / 0.4f)); // peel opens
            // sparkles
            p.setColor(android.graphics.Color.rgb(255, 230, 140));
            for (int i = 0; i < 14; i++) {
                double a = i * 2.399 + t * 4;
                float sx = cx + (float) Math.cos(a) * r * (1.5f + peel * 0.7f);
                float sy = cy - bounce + (float) Math.sin(a) * r * (1.2f + peel * 0.5f);
                canvas.drawCircle(sx, sy, 3f + 3f * peel, p);
            }
            // peel leaves
            p.setColor(android.graphics.Color.rgb(255, 205, 40));
            for (int i = -1; i <= 1; i++) {
                float ang = i * (0.5f + peel * 0.9f);
                float px = cx + (float) Math.sin(ang) * r * 0.95f;
                float py = cy - bounce + r * 0.25f + (float) Math.cos(ang) * r * 0.2f;
                canvas.save();
                canvas.rotate((float) Math.toDegrees(ang), px, py);
                canvas.drawOval(px - r * 0.22f, py - r * 0.05f, px + r * 0.22f, py + r * (0.75f + peel * 0.35f), p);
                canvas.restore();
            }
            // banana body (cream fruit revealed as peel opens)
            p.setColor(android.graphics.Color.rgb(255, 240, 190));
            canvas.drawOval(cx - r * 0.55f, cy - bounce - r * 0.95f, cx + r * 0.55f, cy - bounce + r * 0.55f, p);
            p.setColor(android.graphics.Color.rgb(255, 205, 40));
            canvas.drawOval(cx - r * 0.62f, cy - bounce - r * 0.2f, cx + r * 0.62f, cy - bounce + r * 0.75f, p);
            // stem
            p.setColor(android.graphics.Color.rgb(120, 80, 30));
            canvas.drawRect(cx - r * 0.07f, cy - bounce - r * 1.18f, cx + r * 0.07f, cy - bounce - r * 0.9f, p);
            // happy face
            p.setColor(android.graphics.Color.rgb(24, 20, 8));
            canvas.drawCircle(cx - r * 0.22f, cy - bounce - r * 0.45f, r * 0.07f, p);
            canvas.drawCircle(cx + r * 0.22f, cy - bounce - r * 0.45f, r * 0.07f, p);
            p.setStyle(android.graphics.Paint.Style.STROKE);
            p.setStrokeWidth(r * 0.06f);
            canvas.drawArc(cx - r * 0.28f, cy - bounce - r * 0.55f, cx + r * 0.28f, cy - bounce - r * 0.05f, 20, 140, false, p);
            p.setStyle(android.graphics.Paint.Style.FILL);
            // title + loading dots
            p.setTextAlign(android.graphics.Paint.Align.CENTER);
            p.setColor(android.graphics.Color.WHITE);
            p.setTextSize(Math.min(w, h) * 0.07f);
            p.setFakeBoldText(true);
            canvas.drawText("Banana Client", cx, cy + r * 1.55f, p);
            p.setFakeBoldText(false);
            p.setTextSize(Math.min(w, h) * 0.038f);
            p.setColor(android.graphics.Color.rgb(255, 220, 120));
            int dots = 1 + (int) (t * 9) % 3;
            canvas.drawText("Loading" + ".".repeat(dots), cx, cy + r * 1.95f, p);
            // progress bar
            float bw = w * 0.42f, bx = cx - bw / 2f, by = cy + r * 2.25f;
            p.setColor(android.graphics.Color.rgb(70, 60, 30));
            canvas.drawRoundRect(bx, by, bx + bw, by + 12f, 6f, 6f, p);
            p.setColor(android.graphics.Color.rgb(255, 205, 40));
            canvas.drawRoundRect(bx, by, bx + bw * t, by + 12f, 6f, 6f, p);
        }
    }
}
