package vn.edu.mobile.spatialmap.map;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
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
import vn.edu.mobile.spatialmap.model.Session;

/** The entire floor plan is drawn on this single Canvas, with no child Views. */
public final class ConferenceMapView extends View {
    public interface Listener { void onSelection(String objectId); }
    private static final int INK = Color.rgb(16, 41, 59);
    private static final int MUTED = Color.rgb(91, 107, 120);
    private static final int OPEN = Color.rgb(20, 163, 139);
    private static final int FULL = Color.rgb(198, 126, 18);
    private static final int CLOSED = Color.rgb(117, 131, 143);
    private static final int[] ZONE_COLORS = {0xffeef0ff, 0xfffdeef1, 0xffe8f6ee, 0xffeaf3fb};
    private final ConferenceData data;
    private final MapCamera camera = new MapCamera();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final DashPathEffect dashed = new DashPathEffect(new float[]{4, 3}, 0);
    private final float density, fontScale, touchSlop;
    private final ScaleGestureDetector scaler;
    private Listener listener;
    private String selectedId;
    private float downX, downY, lastX, lastY;
    private boolean dragged;
    private ValueAnimator animation;
    private float[] pendingCamera;

    public ConferenceMapView(Context context) {
        this(context, ConferenceData.createDemo());
    }

    public ConferenceMapView(Context context, ConferenceData data) {
        super(context);
        this.data = data;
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
    public void setSelectedId(String id) { selectedId = id; invalidate(); }

    public float[] saveCamera() {
        if (camera.scale() == 0) return pendingCamera;
        return new float[]{camera.worldX(camera.width() / 2), camera.worldY(camera.height() / 2),
                camera.scale() / camera.fitScale()};
    }

    public void restoreCamera(float[] state) { pendingCamera = state; }

    @Override protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        cancelAnimation();
        camera.resize(w / density, h / density);
        if (pendingCamera != null && pendingCamera.length == 3) {
            camera.setCenter(pendingCamera[0], pendingCamera[1], pendingCamera[2] * camera.fitScale());
            pendingCamera = null;
        }
    }

    public void resetView() {
        animateTo(MapCamera.WORLD_WIDTH / 2, MapCamera.WORLD_HEIGHT / 2, camera.fitScale());
    }

    public void zoomBy(float factor) {
        cancelAnimation();
        camera.zoom(factor, camera.width() / 2, camera.height() / 2);
        invalidate();
    }

    public void focusObject(MapObject object) {
        Bounds b = object.bounds;
        float target = object.type == MapObject.Type.POSTER_BOARD ? 1.2f
                : object.type == MapObject.Type.MEETING_ROOM ? .8f : .6f;
        animateTo((b.left + b.right) / 2, (b.top + b.bottom) / 2, target);
    }

    private void animateTo(float cx, float cy, float targetScale) {
        if (camera.scale() == 0) return;
        cancelAnimation();
        float sx = camera.worldX(camera.width() / 2), sy = camera.worldY(camera.height() / 2);
        float startScale = camera.scale();
        float endScale = Math.max(camera.fitScale(), Math.min(MapCamera.MAX_SCALE, targetScale));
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
        animation.start();
    }

    private void cancelAnimation() {
        if (animation != null) { animation.cancel(); animation = null; }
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
            label(canvas, "KHU " + zone.id, (zone.bounds.left + zone.bounds.right) / 2,
                    zone.bounds.top + 33, 11, INK, zone.bounds.width() * camera.scale() - 6);
            if (camera.scale() >= .35f) {
                label(canvas, zone.topic, (zone.bounds.left + zone.bounds.right) / 2,
                        zone.bounds.bottom - 30, 11, MUTED, zone.bounds.width() * camera.scale() - 12);
            }
        }
        if (camera.scale() >= .25f) {
            label(canvas, "HÀNH LANG BẮC", 450, 408, 10, MUTED, 170);
            label(canvas, "HÀNH LANG NAM", 1450, 889, 10, MUTED, 170);
            label(canvas, "THÔNG TIN · CHECK-IN", 600, 1250, 11, MUTED, 220);
        }
        label(canvas, "↑ LỐI VÀO", 1100, 1300, 11, INK, 110);
        // Draw selection last so its outline stays clear at every scale.
        MapObject selected = data.object(selectedId);
        if (selected != null) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(8);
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
        Session session = data.session(object.sessionId);
        int color = session == null ? CLOSED : session.status == Session.Status.OPEN ? OPEN
                : session.status == Session.Status.FULL ? FULL : CLOSED;
        boolean board = object.type == MapObject.Type.POSTER_BOARD;
        fill(session == null ? Color.WHITE : board ? color : pale(color));
        objectBox(canvas, object, board ? 2 : 5);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(board ? 1 : 1.5f);
        paint.setColor(color);
        paint.setPathEffect(session == null ? dashed : null);
        objectBox(canvas, object, board ? 2 : 5);
        paint.setPathEffect(null);
        if (session != null && session.status == Session.Status.FULL) {
            // One continuous hatch pattern, clipped to each object's screen rectangle.
            canvas.save();
            canvas.clipRect(l + 1, t + 1, r - 1, bottom - 1);
            paint.setColor(board ? 0x55ffffff : 0x30c67e12);
            paint.setStrokeWidth(1);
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
            float cy = (b.top + b.bottom) / 2;
            label(canvas, object.code, (b.left + b.right) / 2, cy - 14 / camera.scale(),
                    13, INK, r - l - 8);
            if (bottom - t > 70) {
                label(canvas, object.name, (b.left + b.right) / 2, cy + 5 / camera.scale(),
                        11, MUTED, r - l - 10);
                String status = session == null ? "— Trống" : session.status == Session.Status.OPEN
                        ? "+ Còn nhận" : session.status == Session.Status.FULL ? "= Đủ chỗ" : "× Đã đóng";
                label(canvas, status, (b.left + b.right) / 2, cy + 24 / camera.scale(),
                        10, color, r - l - 10);
            }
        } else if (camera.scale() >= .6f) {
            label(canvas, object.code, (b.left + b.right) / 2, (b.top + b.bottom) / 2 + 4 / camera.scale(),
                    10, session == null ? MUTED : Color.WHITE, r - l - 3);
        } else if (session != null && session.status == Session.Status.CLOSED && r - l >= 5) {
            paint.setColor(0xffe7ecef);
            paint.setStrokeWidth(1);
            canvas.drawLine(l + 2, t + 2, r - 2, bottom - 2, paint);
        }
    }

    private static int pale(int color) {
        return Color.rgb((Color.red(color) + 255 * 8) / 9,
                (Color.green(color) + 255 * 8) / 9, (Color.blue(color) + 255 * 8) / 9);
    }

    private void fill(int color) { paint.setColor(color); paint.setStyle(Paint.Style.FILL); }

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
        text.setColor(color);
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
                    animateTo((b.left + b.right) / 2, (b.top + b.bottom) / 2,
                            Math.min(camera.width() / (b.width() + 80), camera.height() / (b.height() + 80)));
                    return;
                }
            }
        }
        String id = object == null || object.id.equals(selectedId) ? null : object.id;
        if (listener != null) listener.onSelection(id);
    }

    @Override public boolean performClick() { super.performClick(); return true; }
}
