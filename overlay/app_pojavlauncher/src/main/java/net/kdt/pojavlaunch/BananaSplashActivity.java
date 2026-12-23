package net.kdt.pojavlaunch;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;

/**
 * Banana Client loading screen: original animated banana drawn on Canvas.
 * The banana bounces in, its peel opens, sparkles pop, then we move on.
 */
public class BananaSplashActivity extends Activity {
    private static final long DURATION_MS = 1900;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean navigated = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(new BananaLoadingView(this));
        handler.postDelayed(this::goNext, DURATION_MS);
    }

    private void goNext() {
        if (navigated || isFinishing()) return;
        navigated = true;
        // Keep Pojav's storage/asset init, it then opens Banana home.
        startActivity(new Intent(this, TestStorageActivity.class));
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    /** Lightweight Canvas animation, no assets needed. */
    static final class BananaLoadingView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final long start = System.currentTimeMillis();

        BananaLoadingView(Activity ctx) {
            super(ctx);
            setBackgroundColor(BananaUi.BG);
        }

        @Override
        protected void onDraw(Canvas c) {
            super.onDraw(c);
            float t = Math.min(1f, (System.currentTimeMillis() - start) / (float) DURATION_MS);
            float w = getWidth(), h = getHeight();
            float cx = w / 2f, cy = h * 0.42f;
            float density = getResources().getDisplayMetrics().density;
            float size = 90f * density;

            // soft glow circle behind banana
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.argb(40, 255, 201, 40));
            c.drawCircle(cx, cy, size * (1.25f + 0.08f * (float) Math.sin(t * Math.PI * 4)), paint);

            // bounce + gentle tilt
            float bounce = (float) Math.abs(Math.sin(t * Math.PI * 3)) * -26f * density * (1f - t * 0.5f);
            float tilt = (float) Math.sin(t * Math.PI * 2) * 10f;
            c.save();
            c.translate(cx, cy + bounce);
            c.rotate(tilt);
            drawBanana(c, size, t);
            c.restore();

            // sparkles
            paint.setColor(BananaUi.ACCENT);
            for (int i = 0; i < 6; i++) {
                double a = i * Math.PI / 3 + t * 2.2;
                float r = size * (1.35f + 0.15f * (float) Math.sin(t * Math.PI * 6 + i));
                float sx = cx + (float) Math.cos(a) * r;
                float sy = cy + bounce + (float) Math.sin(a) * r * 0.7f;
                float s = (3f + 3f * (float) Math.abs(Math.sin(t * Math.PI * 5 + i))) * density;
                Path star = new Path();
                star.moveTo(sx, sy - s * 2);
                star.lineTo(sx + s * 0.6f, sy - s * 0.6f);
                star.lineTo(sx + s * 2, sy);
                star.lineTo(sx + s * 0.6f, sy + s * 0.6f);
                star.lineTo(sx, sy + s * 2);
                star.lineTo(sx - s * 0.6f, sy + s * 0.6f);
                star.lineTo(sx - s * 2, sy);
                star.lineTo(sx - s * 0.6f, sy - s * 0.6f);
                star.close();
                c.drawPath(star, paint);
            }

            // title + animated dots
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setTypeface(Typeface.DEFAULT_BOLD);
            paint.setTextSize(34f * density);
            paint.setColor(BananaUi.TEXT);
            c.drawText("Banana Client", cx, h * 0.68f, paint);
            int dots = 1 + (int) (t * 9) % 3;
            StringBuilder sb = new StringBuilder("Loading");
            for (int i = 0; i < dots; i++) sb.append('.');
            paint.setTypeface(Typeface.DEFAULT);
            paint.setTextSize(16f * density);
            paint.setColor(BananaUi.MUTED);
            c.drawText(sb.toString(), cx, h * 0.68f + 34f * density, paint);

            // progress bar
            float barW = Math.min(w * 0.55f, 340f * density);
            float barY = h * 0.68f + 58f * density;
            float barH = 8f * density;
            paint.setColor(BananaUi.CARD_LIGHT);
            c.drawRoundRect(new RectF(cx - barW / 2, barY, cx + barW / 2, barY + barH),
                    barH / 2, barH / 2, paint);
            float eased = 1f - (1f - t) * (1f - t);
            paint.setColor(BananaUi.ACCENT);
            c.drawRoundRect(new RectF(cx - barW / 2, barY, cx - barW / 2 + barW * eased, barY + barH),
                    barH / 2, barH / 2, paint);

            if (t < 1f) postInvalidateOnAnimation();
        }

        private void drawBanana(Canvas c, float size, float t) {
            float peel = Math.min(1f, Math.max(0f, (t - 0.25f) / 0.6f)); // 0 closed -> 1 open
            // peel leaves (open outward as peel grows)
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.rgb(245, 180, 20));
            for (int side = -1; side <= 1; side += 2) {
                c.save();
                c.rotate(side * (18f + peel * 42f), 0, -size * 0.55f);
                Path leaf = new Path();
                leaf.moveTo(0, -size * 0.55f);
                leaf.quadTo(side * size * 0.42f, -size * 0.1f, side * size * 0.30f, size * 0.55f);
                leaf.quadTo(side * size * 0.08f, size * 0.05f, 0, -size * 0.55f);
                c.drawPath(leaf, paint);
                c.restore();
            }
            // banana body (curved crescent)
            paint.setColor(BananaUi.ACCENT);
            Path body = new Path();
            body.moveTo(-size * 0.15f, -size * 0.62f);
            body.quadTo(size * 0.85f, -size * 0.25f, size * 0.55f, size * 0.72f);
            body.quadTo(size * 0.42f, size * 0.88f, size * 0.28f, size * 0.70f);
            body.quadTo(size * 0.42f, -size * 0.05f, -size * 0.28f, -size * 0.45f);
            body.close();
            c.drawPath(body, paint);
            // highlight stripe
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(size * 0.10f);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setColor(Color.rgb(255, 230, 120));
            Path hi = new Path();
            hi.moveTo(size * 0.02f, -size * 0.42f);
            hi.quadTo(size * 0.58f, -size * 0.12f, size * 0.42f, size * 0.58f);
            c.drawPath(hi, paint);
            // stem
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.rgb(90, 160, 60));
            c.save();
            c.rotate(-18f, 0, -size * 0.6f);
            c.drawRoundRect(new RectF(-size * 0.09f, -size * 0.88f, size * 0.09f, -size * 0.52f),
                    size * 0.06f, size * 0.06f, paint);
            c.restore();
            // happy face appears once peel opens
            if (peel > 0.4f) {
                paint.setColor(Color.rgb(60, 40, 10));
                float fy = size * 0.08f;
                c.drawCircle(size * 0.16f, fy, size * 0.045f, paint);
                c.drawCircle(size * 0.38f, fy, size * 0.045f, paint);
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(size * 0.045f);
                c.drawArc(new RectF(size * 0.17f, fy, size * 0.37f, fy + size * 0.20f),
                        15f, 150f, false, paint);
            }
        }
    }
}
