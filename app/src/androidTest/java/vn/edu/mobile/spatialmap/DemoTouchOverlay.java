package vn.edu.mobile.spatialmap;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

/**
 * Draws injected fingers on the window overlay so a recorded demo shows where it touches.
 * Injected events bypass the system "show touches" layer, hence this test-only drawable.
 */
final class DemoTouchOverlay extends Drawable {
    private static final long RIPPLE_MS = 420;

    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint flashPaint = new Paint();
    private final float radius;
    private final Object lock = new Object();
    private float[] fingersX = new float[0], fingersY = new float[0];
    private final List<float[]> ripples = new ArrayList<>(); // x, y, start time
    private boolean flash;
    private View host;

    DemoTouchOverlay(float density) {
        radius = 19 * density;
        fill.setColor(0x66FFFFFF);
        ring.setStyle(Paint.Style.STROKE);
        ring.setStrokeWidth(2.2f * density);
        ring.setColor(0xCC1F2937);
        flashPaint.setColor(0xFF000000);
    }

    /** Re-attach after each Activity recreation; the new decor view owns a new overlay. */
    void attach(View decor) {
        if (host != null) host.getOverlay().remove(this);
        host = decor;
        setBounds(0, 0, decor.getWidth(), decor.getHeight());
        decor.getOverlay().add(this);
    }

    void setFlash(boolean on) {
        synchronized (lock) { flash = on; }
        refresh();
    }

    /** Mirrors the pointer state of every injected MotionEvent (screen coordinates). */
    void onPointer(int action, float[] xs, float[] ys) {
        int masked = action & MotionEvent.ACTION_MASK;
        int index = (action & MotionEvent.ACTION_POINTER_INDEX_MASK) >> MotionEvent.ACTION_POINTER_INDEX_SHIFT;
        synchronized (lock) {
            long now = SystemClock.uptimeMillis();
            if (masked == MotionEvent.ACTION_UP || masked == MotionEvent.ACTION_CANCEL) {
                for (int i = 0; i < xs.length; i++) ripples.add(new float[]{xs[i], ys[i], now});
                fingersX = new float[0];
                fingersY = new float[0];
            } else if (masked == MotionEvent.ACTION_POINTER_UP) {
                ripples.add(new float[]{xs[index], ys[index], now});
                fingersX = without(xs, index);
                fingersY = without(ys, index);
            } else {
                fingersX = xs.clone();
                fingersY = ys.clone();
            }
        }
        refresh();
    }

    private static float[] without(float[] values, int index) {
        float[] result = new float[values.length - 1];
        for (int i = 0, j = 0; i < values.length; i++) if (i != index) result[j++] = values[i];
        return result;
    }

    private void refresh() {
        View view = host;
        if (view != null) view.post(this::invalidateSelf);
    }

    @Override public void draw(Canvas canvas) {
        boolean animating;
        synchronized (lock) {
            if (flash) {
                canvas.drawRect(getBounds(), flashPaint);
                return;
            }
            long now = SystemClock.uptimeMillis();
            for (int i = ripples.size() - 1; i >= 0; i--) {
                float[] r = ripples.get(i);
                float t = (now - r[2]) / (float) RIPPLE_MS;
                if (t >= 1) { ripples.remove(i); continue; }
                float eased = 1 - (1 - t) * (1 - t);
                int alpha = (int) (255 * (1 - t));
                fill.setAlpha(alpha * 0x66 / 255);
                ring.setAlpha(alpha * 0xCC / 255);
                float size = radius * (1 + .55f * eased);
                canvas.drawCircle(r[0], r[1], size, fill);
                canvas.drawCircle(r[0], r[1], size, ring);
            }
            fill.setAlpha(0x66);
            ring.setAlpha(0xCC);
            for (int i = 0; i < fingersX.length; i++) {
                canvas.drawCircle(fingersX[i], fingersY[i], radius, fill);
                canvas.drawCircle(fingersX[i], fingersY[i], radius, ring);
            }
            animating = !ripples.isEmpty();
        }
        if (animating) invalidateSelf();
    }

    @Override public void setAlpha(int alpha) { }
    @Override public void setColorFilter(ColorFilter filter) { }
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
