package vn.edu.mobile.spatialmap.map;

import android.annotation.SuppressLint;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.animation.DecelerateInterpolator;

import vn.edu.mobile.spatialmap.model.Bounds;
import vn.edu.mobile.spatialmap.model.ConferenceData;
import vn.edu.mobile.spatialmap.model.MapObject;
import vn.edu.mobile.spatialmap.model.PosterPresentation;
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
    private static final int BRAND = Color.rgb(15, 143, 132);
    private static final int WALL = Color.rgb(180, 193, 201);
    private static final int CORRIDOR = 0xffe7ecef;
    /** Track colours of zones A-D (and of halls and rooms with the same topic). */
    public static final int[] TRACK = {0xff5b63d3, 0xffd0506e, 0xff2e9e62, 0xff3b82c4};
    /** Side faces of the 2.5D blocks, by Availability ordinal: OPEN, FULL, CLOSED, NONE. */
    private static final int[] BOARD_SIDE = {0xff0d7a68, 0xff9c6210, 0xff5e6b75, 0xffc8d2d8};
    private static final int[] ROOM_SIDE = {0xff9fd6cb, 0xffe8c68c, 0xffc3ccd2, 0xffd5dee3};
    private static final int SLAB = 0xffc9d5da;
    private static final int[] ZONE_COLORS = {0xffeef0ff, 0xfffdeef1, 0xffe8f6ee, 0xffeaf3fb};
    /** Indexed by {@link ConferenceState.Availability#ordinal()}: OPEN, FULL, CLOSED, NONE. */
    private static final String[] STATUS_TEXT = {"+ Còn nhận", "= Đủ chỗ", "× Đã đóng", "— Trống"};
    private static final String[] STATUS_MARK = {"+", "=", "×", "—"};
    private static final String ELLIPSIS = "…";
    private static final float DIM = .22f;
    /** Map labels follow the system font size up to this factor; beyond it they would overlap the plan. */
    private static final float MAX_LABEL_SCALE = 1.3f;
    private final ConferenceState state;
    private final ConferenceData data;
    private final MapCamera camera = new MapCamera();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    /** Codes, zone names and the entrance marker. */
    private final Paint bold = new Paint(Paint.ANTI_ALIAS_FLAG);
    /** Spaced capitals for corridors and lobby landmarks. */
    private final Paint caption = new Paint(Paint.ANTI_ALIAS_FLAG);
    /** Dot grid outside the building, anchored to the world like the plan itself. */
    private final Paint grid = new Paint();
    private final Paint vignette = new Paint();
    private final Matrix gridOrigin = new Matrix();
    private final RectF rect = new RectF();
    private final Path check = new Path();
    private final DashPathEffect dashed = new DashPathEffect(new float[]{4, 3}, 0);
    /** Hatch for FULL objects: one shader fill per object instead of clipped line loops. */
    private final Paint hatch = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Shader boardHatch = stripes(0x55ffffff), roomHatch = stripes(0x30c67e12);
    private final Matrix hatchOrigin = new Matrix();
    private final float density, fontScale, touchSlop;
    private final String[] zoneLabels;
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
        fontScale = Math.min(getResources().getConfiguration().fontScale, MAX_LABEL_SCALE);
        zoneLabels = new String[data.zones.size()];
        for (int i = 0; i < zoneLabels.length; i++) zoneLabels[i] = "KHU " + data.zones.get(i).id;
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop() / density;
        for (Paint p : new Paint[]{text, bold, caption}) p.setTextAlign(Paint.Align.CENTER);
        bold.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        caption.setLetterSpacing(.08f);
        grid.setShader(dotGrid(density));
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

    public void restoreCamera(float[] saved) {
        pendingCamera = saved;
        if (getWidth() > 0 && getHeight() > 0) applyGeometry();
    }

    @Override protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        cancelAnimation();
        // Table-top lighting: brighter behind the plan, darker towards the edges. Rebuilt per size only.
        vignette.setShader(new RadialGradient(w / 2f, h * .45f, Math.max(1, Math.max(w, h) * .75f),
                0xfff8fbfb, 0xffdde6e9, Shader.TileMode.CLAMP));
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
        gridOrigin.setTranslate(camera.screenX(0) * density, camera.screenY(0) * density);
        grid.getShader().setLocalMatrix(gridOrigin);
        if (vignette.getShader() != null) canvas.drawPaint(vignette);
        canvas.drawPaint(grid);
        canvas.save();
        canvas.scale(density, density);
        // Anchor the hatch to the world origin so it moves with the plan while panning.
        hatchOrigin.setTranslate(camera.screenX(0), camera.screenY(0));
        boardHatch.setLocalMatrix(hatchOrigin);
        roomHatch.setLocalMatrix(hatchOrigin);
        floorShadow(canvas);
        fill(0xffffffff);
        box(canvas, 20, 20, 1980, 1340, 10);
        fill(CORRIDOR);
        box(canvas, 20, 360, 1980, 440, 0);
        box(canvas, 20, 840, 1980, 920, 0);
        box(canvas, 940, 20, 1060, 1340, 0);
        box(canvas, 20, 1160, 1980, 1340, 0);
        for (int i = 0; i < data.zones.size(); i++) {
            PosterZone zone = data.zones.get(i);
            fill(ZONE_COLORS[i]);
            box(canvas, zone.bounds.left, zone.bounds.top, zone.bounds.right, zone.bounds.bottom, 8);
        }
        walls(canvas);
        lobby(canvas);
        for (MapObject object : data.objects) drawObject(canvas, object);
        for (int i = 0; i < data.zones.size(); i++) {
            PosterZone zone = data.zones.get(i);
            float zx = zone.bounds.centerX();
            alpha = zoneHasMatch(zone) ? 1 : DIM;
            float right = pill(canvas, zoneLabels[i], camera.screenX(zx), camera.screenY(zone.bounds.top + 28),
                    TRACK[i], zone.bounds.width() * camera.scale() - 6);
            alpha = 1;
            if (right > 0 && state.isRegistered(zone.sessionId)) {
                // Registration belongs to the poster session, so its badge sits on the zone label.
                registeredBadge(canvas, right + 10, camera.screenY(zone.bounds.top + 28));
            }
            if (camera.scale() >= .35f) {
                label(canvas, text, zone.topic, zx, zone.bounds.bottom - 30, 11, MUTED,
                        zone.bounds.width() * camera.scale() - 12);
            }
        }
        if (camera.scale() >= .25f) {
            label(canvas, caption, "HÀNH LANG BẮC", 450, 408, 10, MUTED, 170);
            label(canvas, caption, "HÀNH LANG NAM", 1450, 889, 10, MUTED, 170);
            label(canvas, caption, "SẢNH ĐÓN", 1450, 1256, 10, MUTED, 170);
        }
        entrance(canvas);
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
        // 2.5D: the block is extruded towards the lower right, so its right and bottom faces show
        // under the top face. Hit-testing uses the top face (the object's bounds) only.
        float depth = board ? depth(7, 2, 6) : depth(14, 4, 11);
        if (!board) {
            fill(0x1810293b); // soft cast shadow on the floor
            rect.set(l + depth, t + depth * 1.4f, r + depth * 1.1f, bottom + depth * 1.4f);
            canvas.drawRoundRect(rect, 8, 8, paint);
        }
        fill(board ? BOARD_SIDE[availability.ordinal()] : ROOM_SIDE[availability.ordinal()]);
        extrusion(canvas, l, t, r, bottom, depth * .55f, depth);
        fill(none ? Color.WHITE : board ? color : pale(color));
        objectBox(canvas, object, board ? 2 : 5);
        stroke(color, board ? 1 : 1.5f);
        paint.setPathEffect(none ? dashed : null);
        objectBox(canvas, object, board ? 2 : 5);
        paint.setPathEffect(null);
        if (availability == ConferenceState.Availability.FULL) {
            hatch.setShader(board ? boardHatch : roomHatch);
            hatch.setAlpha(Math.round(255 * alpha));
            rect.set(l + 1, t + 1, r - 1, bottom - 1);
            float radius = board ? 1 : 4;
            canvas.drawRoundRect(rect, radius, radius, hatch);
        }
        if (object.type == MapObject.Type.HALL) {
            fill(color);
            box(canvas, b.left + 45, b.top + 22, b.right - 45, b.top + 31, 1);
        }
        if (!board) {
            placeLabels(canvas, object, availability, color, (l + r) / 2, (t + bottom) / 2, r - l - 6, bottom - t);
            if (state.isRegistered(object.sessionId)) registeredBadge(canvas, l + 12, t + 12);
        } else if (camera.scale() >= .6f) {
            int ink = none ? MUTED : Color.WHITE;
            float cx = (l + r) / 2, cy = (t + bottom) / 2;
            PosterPresentation poster = data.poster(object.posterId);
            if (poster != null && bottom - t >= 40 * fontScale && r - l >= 72) {
                // Close up, a board shows its code and the start of its title.
                textAt(canvas, bold, object.code, cx, cy - 3 * fontScale, 12, ink, r - l - 8);
                ellipsized(canvas, poster.title, cx, cy + 12 * fontScale, 10,
                        none ? MUTED : 0xe6ffffff, r - l - 12);
            } else {
                textAt(canvas, bold, object.code, cx, cy + 3.5f * fontScale, 10, ink, r - l - 3);
            }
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

    /** Diagonal 1 dp stripes, 9 dp apart horizontally, as a repeating gradient. */
    private static Shader stripes(int color) {
        return new LinearGradient(0, 0, 4.5f, 4.5f, new int[]{color, color, 0, 0},
                new float[]{0, .16f, .16f, 1}, Shader.TileMode.REPEAT);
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

    /**
     * Code, name and status of a hall or room, centred on (cx, cy) in screen dp. The name is
     * dropped when it does not fit whole; the status falls back to its symbol.
     */
    private void placeLabels(Canvas canvas, MapObject object, ConferenceState.Availability availability,
                             int color, float cx, float cy, float width, float height) {
        float k = fontScale;
        if (height < 30 * k) {
            textAt(canvas, bold, object.code, cx, cy + 4.5f * k, 13, INK, width);
            return;
        }
        boolean named = height >= 66 * k && fits(text, object.name, 11, width);
        float statusY;
        if (named) {
            textAt(canvas, bold, object.code, cx, cy - 14 * k, 13, INK, width);
            textAt(canvas, text, object.name, cx, cy + 5 * k, 11, MUTED, width);
            statusY = cy + 24 * k;
        } else {
            textAt(canvas, bold, object.code, cx, cy - 2 * k, 13, INK, width);
            statusY = cy + 14 * k;
        }
        int index = availability.ordinal();
        if (!textAt(canvas, text, STATUS_TEXT[index], cx, statusY, 10, color, width)) {
            textAt(canvas, bold, STATUS_MARK[index], cx, statusY, 11, color, width);
        }
    }

    private boolean label(Canvas canvas, Paint p, String value, float wx, float wy, float size, int color,
                          float maxWidth) {
        return textAt(canvas, p, value, camera.screenX(wx), camera.screenY(wy), size, color, maxWidth);
    }

    /** Draws the whole label centred at (x, y) in screen dp, or nothing when it is wider than maxWidth. */
    private boolean textAt(Canvas canvas, Paint p, String value, float x, float y, float size, int color,
                           float maxWidth) {
        if (!fits(p, value, size, maxWidth)) return false;
        p.setColor(faded(color));
        canvas.drawText(value, x, y, p);
        return true;
    }

    /** One centred line cut with "…" when too wide; draws from the original string without copying it. */
    private void ellipsized(Canvas canvas, String value, float x, float y, float size, int color, float maxWidth) {
        text.setTextSize(size * fontScale);
        text.setColor(faded(color));
        if (text.measureText(value) <= maxWidth) {
            canvas.drawText(value, x, y, text);
            return;
        }
        float dots = text.measureText(ELLIPSIS);
        int count = text.breakText(value, true, maxWidth - dots, null);
        if (count <= 0) return;
        float start = x - (text.measureText(value, 0, count) + dots) / 2;
        text.setTextAlign(Paint.Align.LEFT);
        canvas.drawText(value, 0, count, start, y, text);
        canvas.drawText(ELLIPSIS, start + text.measureText(value, 0, count), y, text);
        text.setTextAlign(Paint.Align.CENTER);
    }

    private boolean fits(Paint p, String value, float size, float maxWidth) {
        if (maxWidth < 8) return false;
        p.setTextSize(size * fontScale);
        return p.measureText(value) <= maxWidth;
    }

    // ---- Building and landmarks: drawn only, never counted as objects or hit ----------------

    /** The building as a raised slab: a soft ground shadow and a visible side face. */
    private void floorShadow(Canvas canvas) {
        float depth = depth(24, 6, 16);
        float l = camera.screenX(20), t = camera.screenY(20), r = camera.screenX(1980), b = camera.screenY(1340);
        fill(0x1a10293b);
        rect.set(l + depth, t + depth * 1.6f, r + depth * 1.2f, b + depth * 1.6f);
        canvas.drawRoundRect(rect, 18, 18, paint);
        fill(SLAB);
        extrusion(canvas, l, t, r, b, depth * .55f, depth);
    }

    /**
     * Silhouette of a box (l, t, r, b) extruded by (dx, dy): the top face plus its right and
     * bottom sides, as one reused path. The caller draws the top face over it.
     */
    private void extrusion(Canvas canvas, float l, float t, float r, float b, float dx, float dy) {
        check.rewind();
        check.moveTo(l, t);
        check.lineTo(r, t);
        check.lineTo(r + dx, t + dy);
        check.lineTo(r + dx, b + dy);
        check.lineTo(l + dx, b + dy);
        check.lineTo(l, b);
        check.close();
        canvas.drawPath(check, paint);
    }

    /** Extrusion in screen dp: grows with zoom like a model, within readable limits. */
    private float depth(float world, float min, float max) {
        return Math.max(min, Math.min(max, world * camera.scale()));
    }

    /** Outer wall; the entrance sign sits on it at the main axis. */
    private void walls(Canvas canvas) {
        stroke(WALL, 2.5f);
        box(canvas, 20, 20, 1980, 1340, 10);
    }

    /** Information and check-in desk in the lobby: a counter with an information mark. */
    private void lobby(Canvas canvas) {
        if (camera.scale() < .25f) return;
        fill(Color.WHITE);
        box(canvas, 440, 1222, 760, 1272, 6);
        stroke(WALL, 1);
        box(canvas, 440, 1222, 760, 1272, 6);
        float cy = camera.screenY(1247), icon = camera.screenX(440) + 14 * fontScale;
        fill(BRAND);
        canvas.drawCircle(icon, cy, 7 * fontScale, paint);
        textAt(canvas, bold, "i", icon, cy + 3.5f * fontScale, 10, Color.WHITE, 20);
        float start = icon + 9 * fontScale, end = camera.screenX(760) - 8;
        float baseline = cy + 3.5f * fontScale;
        if (!textAt(canvas, caption, "THÔNG TIN · CHECK-IN", (start + end) / 2, baseline, 10, INK, end - start)) {
            textAt(canvas, caption, "THÔNG TIN", (start + end) / 2, baseline, 10, INK, end - start);
        }
    }

    /** Brand pill centred on the outer wall where the main axis (x 940-1060) meets it. */
    private void entrance(Canvas canvas) {
        pill(canvas, "↑ LỐI VÀO", camera.screenX(1000), camera.screenY(1340), BRAND, Float.MAX_VALUE);
    }

    /** White bold label on a rounded colour pill centred at (x, y); returns its right edge or 0. */
    private float pill(Canvas canvas, String value, float x, float y, int color, float maxWidth) {
        bold.setTextSize(10 * fontScale);
        float w = bold.measureText(value) + 18 * fontScale, h = 20 * fontScale;
        if (w > maxWidth) return 0;
        fill(color);
        rect.set(x - w / 2, y - h / 2, x + w / 2, y + h / 2);
        canvas.drawRoundRect(rect, h / 2, h / 2, paint);
        textAt(canvas, bold, value, x, y + 3.5f * fontScale, 10, Color.WHITE, w);
        return x + w / 2;
    }

    /** A zone label stays bright while any board of the zone passes the filter. */
    private boolean zoneHasMatch(PosterZone zone) {
        for (MapObject object : data.objects) {
            if (zone.id.equals(object.zoneId) && object.type == MapObject.Type.POSTER_BOARD
                    && state.matches(object.id)) return true;
        }
        return false;
    }

    /** One repeating tile with a single dot; drawn with drawPaint, so the whole grid is one call. */
    private static Shader dotGrid(float density) {
        int tile = Math.max(8, Math.round(22 * density));
        Bitmap dot = Bitmap.createBitmap(tile, tile, Bitmap.Config.ARGB_8888);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(0xffd3dce2);
        new Canvas(dot).drawCircle(tile / 2f, tile / 2f, 1.1f * density, p);
        return new BitmapShader(dot, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT);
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
