package vn.edu.mobile.spatialmap.map;

import android.annotation.SuppressLint;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.animation.DecelerateInterpolator;

import vn.edu.mobile.spatialmap.model.Bounds;
import vn.edu.mobile.spatialmap.model.ConferenceData;
import vn.edu.mobile.spatialmap.model.MapObject;
import vn.edu.mobile.spatialmap.model.PosterZone;
import vn.edu.mobile.spatialmap.state.ConferenceState;

/**
 * The entire floor plan is drawn on this single Canvas, with no child Views.
 * The view reads {@link ConferenceState} but never changes it; taps are
 * reported to the listener, which owns every state transition.
 */
@SuppressLint("ViewConstructor") // Created in code with its state; never inflated from XML.
public final class ConferenceMapView extends View {
    public interface Listener { void onSelection(String objectId); }
    private static final int INK = Color.rgb(16, 41, 59);
    private static final int MUTED = Color.rgb(91, 107, 120);
    private static final int OPEN = Color.rgb(20, 163, 139);
    private static final int FULL = Color.rgb(198, 126, 18);
    private static final int CLOSED = Color.rgb(117, 131, 143);
    private static final int INTEREST = Color.rgb(91, 91, 214);
    private static final int[] ZONE_COLORS = {0xffeef0ff, 0xfffdeef1, 0xffe8f6ee, 0xffeaf3fb};
    private static final float DIM = .22f;
    private final ConferenceState state;
    private final ConferenceData data;
    private final MapCamera camera = new MapCamera();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Path check = new Path();
    private final DashPathEffect dashed = new DashPathEffect(new float[]{4, 3}, 0);
    private final float density, fontScale, touchSlop;
    private final ScaleGestureDetector scaler;
    private Listener listener;
    private float downX, downY, lastX, lastY;
    private boolean dragged;
    private ValueAnimator animation, pulse;
    private float pulseValue;
    private float alpha = 1;
    private float[] pendingCamera;
    private final float[] insets = new float[4];

    public ConferenceMapView(Context context, ConferenceState state) {
        super(context);
        this.state = state;
        this.data = state.data;
        density = getResources().getDisplayMetrics().density;
        fontScale = getResources().getConfiguration().fontScale;
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop() / density;
        setBackgroundColor(0xfff2f5f7);
        setFocusable(true);
        setContentDescription("Sơ đồ hội nghị: 180 địa điểm. Kéo để di chuyển, dùng hai ngón để thu phóng.");
        scaler = new ScaleGestureDetector(context, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
            private float previousX, previousY;
            @Override public boolean onScaleBegin(ScaleGestureDetector detector) {
                dragged = true;
                previousX = detector.getFocusX() / density;
                previousY = detector.getFocusY() / density;
                return true;
            }
            @Override public boolean onScale(ScaleGestureDetector detector) {
                float fx = detector.getFocusX() / density, fy = detector.getFocusY() / density;
                camera.pan(fx - previousX, fy - previousY);
                camera.zoom(detector.getScaleFactor(), fx, fy);
                previousX = fx;
                previousY = fy;
                invalidate();
                return true;
            }
        });
        scaler.setQuickScaleEnabled(false);
    }

    public void setListener(Listener listener) { this.listener = listener; }

    /** Call after any state change; the view only redraws. */
    public void refresh() { invalidate(); }

    /** Areas covered by overlays, in pixels. Fit, reset and pan limits use the rest (V). */
    public void setViewportInsets(float left, float top, float right, float bottom) {
        if (insets[0] == left / density && insets[1] == top / density
                && insets[2] == right / density && insets[3] == bottom / density) return;
        cancelAnimation();
        insets[0] = left / density;
        insets[1] = top / density;
        insets[2] = right / density;
        insets[3] = bottom / density;
        if (getWidth() > 0) applyGeometry();
    }

    /** Effective viewport V in view pixels: left, top, right, bottom. */
    public float[] viewport() {
        float l = camera.viewportLeft(), t = camera.viewportTop();
        return new float[]{l * density, t * density, (l + camera.viewportWidth()) * density,
                (t + camera.viewportHeight()) * density};
    }

    /** World centre of V and zoom relative to fit: {x, y, s / fitScale}. */
    public float[] saveCamera() {
        if (camera.scale() == 0) return pendingCamera;
        return new float[]{camera.worldX(camera.viewportCenterX()), camera.worldY(camera.viewportCenterY()),
                camera.scale() / camera.fitScale()};
    }

    public void restoreCamera(float[] saved) { pendingCamera = saved; }

    @Override protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        cancelAnimation();
        applyGeometry();
    }

    private void applyGeometry() {
        camera.setGeometry(getWidth() / density, getHeight() / density,
                insets[0], insets[1], insets[2], insets[3]);
        if (pendingCamera != null && pendingCamera.length == 3) {
            camera.setCenter(pendingCamera[0], pendingCamera[1], pendingCamera[2] * camera.fitScale());
            pendingCamera = null;
        }
        invalidate();
    }

    public void resetView() {
        animateTo(MapCamera.WORLD_WIDTH / 2, MapCamera.WORLD_HEIGHT / 2, camera.fitScale(), false);
    }

    public void zoomBy(float factor) {
        cancelAnimation();
        camera.zoom(factor, camera.viewportCenterX(), camera.viewportCenterY());
        invalidate();
    }

    /** Centres the object in V, which already excludes the sheet at its current position. */
    public void focusObject(MapObject object) {
        Bounds b = object.bounds;
        float target = object.type == MapObject.Type.POSTER_BOARD ? 1.2f
                : object.type == MapObject.Type.MEETING_ROOM ? .8f : .6f;
        animateTo(b.centerX(), b.centerY(), Math.max(target, camera.scale()), true);
    }

    private void animateTo(float cx, float cy, float targetScale, boolean pulseAfter) {
        if (camera.scale() == 0) return;
        cancelAnimation();
        float sx = camera.worldX(camera.viewportCenterX()), sy = camera.worldY(camera.viewportCenterY());
        float startScale = camera.scale();
        float endScale = camera.clampScale(targetScale);
        if (!ValueAnimator.areAnimatorsEnabled()) {
            camera.setCenter(cx, cy, endScale);
            invalidate();
            return;
        }
        animation = ValueAnimator.ofFloat(0, 1);
        animation.setDuration(300);
        animation.setInterpolator(new DecelerateInterpolator());
        animation.addUpdateListener(value -> {
            float t = (float) value.getAnimatedValue();
            camera.setCenter(sx + (cx - sx) * t, sy + (cy - sy) * t,
                    startScale + (endScale - startScale) * t);
            invalidate();
        });
        if (pulseAfter) {
            animation.addListener(new AnimatorListenerAdapter() {
                private boolean cancelled;
                @Override public void onAnimationCancel(Animator a) { cancelled = true; }
                @Override public void onAnimationEnd(Animator a) { if (!cancelled) pulseSelection(); }
            });
        }
        animation.start();
    }

    /** Two short flashes of the selection outline after locating an object. */
    private void pulseSelection() {
        pulse = ValueAnimator.ofFloat(0, 1, 0, 1, 0);
        pulse.setDuration(700);
        pulse.addUpdateListener(value -> { pulseValue = (float) value.getAnimatedValue(); invalidate(); });
        pulse.start();
    }

    private void cancelAnimation() {
        if (animation != null) { animation.cancel(); animation = null; }
        if (pulse != null) { pulse.cancel(); pulse = null; pulseValue = 0; }
    }

    @Override protected void onDetachedFromWindow() {
        cancelAnimation();
        super.onDetachedFromWindow();
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (camera.scale() <= 0) return;
        canvas.save();
        canvas.scale(density, density);
        fill(0xffffffff);
        box(canvas, 20, 20, 1980, 1340, 10);
        fill(0xffe7ecef);
        box(canvas, 20, 360, 1980, 440, 0);
        box(canvas, 20, 840, 1980, 920, 0);
        box(canvas, 940, 20, 1060, 1340, 0);
        box(canvas, 20, 1160, 1980, 1340, 0);
        for (int i = 0; i < data.zones.size(); i++) {
            PosterZone zone = data.zones.get(i);
            fill(ZONE_COLORS[i]);
            box(canvas, zone.bounds.left, zone.bounds.top, zone.bounds.right, zone.bounds.bottom, 8);
        }
        for (MapObject object : data.objects) drawObject(canvas, object);
        for (PosterZone zone : data.zones) {
            float zx = zone.bounds.centerX();
            label(canvas, "KHU " + zone.id, zx, zone.bounds.top + 33, 11, INK,
                    zone.bounds.width() * camera.scale() - 6);
            if (state.isRegistered(zone.sessionId)) {
                // Registration belongs to the poster session, so its badge sits on the zone label.
                registeredBadge(canvas, camera.screenX(zx) + 30, camera.screenY(zone.bounds.top + 29));
            }
            if (camera.scale() >= .35f) {
                label(canvas, zone.topic, zx, zone.bounds.bottom - 30, 11, MUTED,
                        zone.bounds.width() * camera.scale() - 12);
            }
        }
        if (camera.scale() >= .25f) {
            label(canvas, "HÀNH LANG BẮC", 450, 408, 10, MUTED, 170);
            label(canvas, "HÀNH LANG NAM", 1450, 889, 10, MUTED, 170);
            label(canvas, "THÔNG TIN · CHECK-IN", 600, 1250, 11, MUTED, 220);
        }
        label(canvas, "↑ LỐI VÀO", 1100, 1300, 11, INK, 110);
        // Draw selection last so its outline stays clear at every scale and filter.
        MapObject selected = state.selected();
        if (selected != null) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(8 + 6 * pulseValue);
            paint.setColor(0x3010293b);
            objectBox(canvas, selected, 3);
            paint.setStrokeWidth(2.5f);
            paint.setColor(INK);
            objectBox(canvas, selected, 3);
        }
        canvas.restore();
    }

    private void drawObject(Canvas canvas, MapObject object) {
        Bounds b = object.bounds;
        float l = camera.screenX(b.left), r = camera.screenX(b.right);
        float t = camera.screenY(b.top), bottom = camera.screenY(b.bottom);
        if (r < -12 || bottom < -12 || l > camera.width() + 12 || t > camera.height() + 12) return;
        alpha = state.matches(object.id) ? 1 : DIM;
        ConferenceState.Availability availability = state.availability(object.sessionId);
        boolean none = availability == ConferenceState.Availability.NONE;
        int color = availability == ConferenceState.Availability.OPEN ? OPEN
                : availability == ConferenceState.Availability.FULL ? FULL : CLOSED;
        boolean board = object.type == MapObject.Type.POSTER_BOARD;
        fill(none ? Color.WHITE : board ? color : pale(color));
        objectBox(canvas, object, board ? 2 : 5);
        stroke(color, board ? 1 : 1.5f);
        paint.setPathEffect(none ? dashed : null);
        objectBox(canvas, object, board ? 2 : 5);
        paint.setPathEffect(null);
        if (availability == ConferenceState.Availability.FULL) {
            // One continuous hatch pattern, clipped to each object's screen rectangle.
            canvas.save();
            canvas.clipRect(l + 1, t + 1, r - 1, bottom - 1);
            stroke(board ? 0x55ffffff : 0x30c67e12, 1);
            for (float dx = l - (bottom - t); dx < r; dx += 9) {
                canvas.drawLine(dx, bottom, dx + bottom - t, t, paint);
            }
            canvas.restore();
        }
        if (object.type == MapObject.Type.HALL) {
            fill(color);
            box(canvas, b.left + 45, b.top + 22, b.right - 45, b.top + 31, 1);
        }
        if (!board) {
            float cy = b.centerY();
            label(canvas, object.code, b.centerX(), cy - 14 / camera.scale(), 13, INK, r - l - 8);
            if (bottom - t > 70) {
                label(canvas, object.name, b.centerX(), cy + 5 / camera.scale(), 11, MUTED, r - l - 10);
                String status = none ? "— Trống" : availability == ConferenceState.Availability.OPEN
                        ? "+ Còn nhận" : availability == ConferenceState.Availability.FULL ? "= Đủ chỗ" : "× Đã đóng";
                label(canvas, status, b.centerX(), cy + 24 / camera.scale(), 10, color, r - l - 10);
            }
            if (state.isRegistered(object.sessionId)) registeredBadge(canvas, l + 12, t + 12);
        } else if (camera.scale() >= .6f) {
            label(canvas, object.code, b.centerX(), b.centerY() + 4 / camera.scale(),
                    10, none ? MUTED : Color.WHITE, r - l - 3);
        } else if (availability == ConferenceState.Availability.CLOSED && r - l >= 5) {
            stroke(0xffe7ecef, 1);
            canvas.drawLine(l + 2, t + 2, r - 2, bottom - 2, paint);
        }
        if (state.isInterest(object.id)) interestBadge(canvas, r, t, board);
        alpha = 1;
    }

    /** Small bookmark at the top-right corner; constant size on screen. */
    private void interestBadge(Canvas canvas, float right, float top, boolean board) {
        float w = board ? 5 : 8, h = board ? 7 : 11;
        float x = right - w - (board ? 1 : 6), y = top - (board ? 2 : 0);
        check.rewind();
        check.moveTo(x, y);
        check.lineTo(x + w, y);
        check.lineTo(x + w, y + h);
        check.lineTo(x + w / 2, y + h * .7f);
        check.lineTo(x, y + h);
        check.close();
        fill(Color.WHITE);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2);
        canvas.drawPath(check, paint);
        fill(INTEREST);
        canvas.drawPath(check, paint);
    }

    private void registeredBadge(Canvas canvas, float cx, float cy) {
        fill(INK);
        canvas.drawCircle(cx, cy, 7, paint);
        stroke(Color.WHITE, 1.8f);
        paint.setStrokeCap(Paint.Cap.ROUND);
        check.rewind();
        check.moveTo(cx - 3.2f, cy + .2f);
        check.lineTo(cx - .9f, cy + 2.5f);
        check.lineTo(cx + 3.4f, cy - 2.3f);
        canvas.drawPath(check, paint);
        paint.setStrokeCap(Paint.Cap.BUTT);
    }

    private static int pale(int color) {
        return Color.rgb((Color.red(color) + 255 * 8) / 9,
                (Color.green(color) + 255 * 8) / 9, (Color.blue(color) + 255 * 8) / 9);
    }

    private int faded(int color) {
        if (alpha >= 1) return color;
        return (Math.round(Color.alpha(color) * alpha) << 24) | (color & 0xffffff);
    }

    private void fill(int color) { paint.setColor(faded(color)); paint.setStyle(Paint.Style.FILL); }

    private void stroke(int color, float width) {
        paint.setColor(faded(color));
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(width);
    }

    private void objectBox(Canvas canvas, MapObject object, float radius) {
        Bounds b = object.bounds;
        box(canvas, b.left, b.top, b.right, b.bottom, radius);
    }

    private void box(Canvas canvas, float l, float t, float r, float b, float radius) {
        rect.set(camera.screenX(l), camera.screenY(t), camera.screenX(r), camera.screenY(b));
        canvas.drawRoundRect(rect, radius, radius, paint);
    }

    private void label(Canvas canvas, String value, float wx, float wy, float size, int color, float maxWidth) {
        if (maxWidth < 8) return;
        text.setColor(faded(color));
        text.setTextSize(size * fontScale);
        text.setTextAlign(Paint.Align.CENTER);
        int count = text.breakText(value, true, maxWidth, null);
        if (count == 0) return;
        canvas.drawText(value, 0, count, camera.screenX(wx), camera.screenY(wy), text);
    }

    @Override public boolean onTouchEvent(MotionEvent event) {
        if (camera.scale() <= 0) return false;
        int action = event.getActionMasked();
        float px = event.getX() / density, py = event.getY() / density;
        if (action == MotionEvent.ACTION_DOWN) {
            cancelAnimation();
            getParent().requestDisallowInterceptTouchEvent(true);
            downX = lastX = px;
            downY = lastY = py;
            dragged = false;
        }
        scaler.onTouchEvent(event);
        switch (action) {
            case MotionEvent.ACTION_POINTER_DOWN:
                dragged = true;
                break;
            case MotionEvent.ACTION_MOVE:
                if (event.getPointerCount() == 1 && !scaler.isInProgress()) {
                    if (!dragged && Math.hypot(px - downX, py - downY) > touchSlop) dragged = true;
                    if (dragged) { camera.pan(px - lastX, py - lastY); invalidate(); }
                }
                lastX = px;
                lastY = py;
                break;
            case MotionEvent.ACTION_POINTER_UP:
                int remaining = event.getActionIndex() == 0 ? 1 : 0;
                lastX = event.getX(remaining) / density;
                lastY = event.getY(remaining) / density;
                dragged = true;
                break;
            case MotionEvent.ACTION_UP:
                if (!dragged) {
                    performClick();
                    handleTap(px, py);
                }
                getParent().requestDisallowInterceptTouchEvent(false);
                break;
            case MotionEvent.ACTION_CANCEL:
                dragged = true;
                getParent().requestDisallowInterceptTouchEvent(false);
                break;
            default: break;
        }
        return true;
    }

    private void handleTap(float px, float py) {
        float wx = camera.worldX(px), wy = camera.worldY(py);
        MapObject object = HitTester.hit(data.objects, wx, wy, camera.scale());
        if (object == null && camera.scale() < .35f) {
            for (PosterZone zone : data.zones) {
                Bounds b = zone.bounds;
                if (b.contains(wx, wy)) {
                    animateTo(b.centerX(), b.centerY(), Math.min(camera.viewportWidth() / (b.width() + 80),
                            camera.viewportHeight() / (b.height() + 80)), false);
                    return;
                }
            }
        }
        String id = object == null || object.id.equals(state.selectedId()) ? null : object.id;
        if (listener != null) listener.onSelection(id);
    }

    @Override public boolean performClick() { super.performClick(); return true; }
}
