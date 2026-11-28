package vn.edu.mobile.spatialmap.map;

/**
 * World units and screen dp; Android density is applied once by the View.
 * Fit, centering and pan limits use the effective viewport V: the view minus
 * insets covered by overlays such as the collapsed Bottom Sheet.
 */
public final class MapCamera {
    public static final float WORLD_WIDTH = 2000f;
    public static final float WORLD_HEIGHT = 1360f;
    public static final float MAX_SCALE = 2.5f;
    private float width, height, scale, x, y, fitScale;
    private float insetLeft, insetTop, insetRight, insetBottom;

    public float scale() { return scale; }
    public float x() { return x; }
    public float y() { return y; }
    public float fitScale() { return fitScale; }
    public float width() { return width; }
    public float height() { return height; }
    public float viewportLeft() { return insetLeft; }
    public float viewportTop() { return insetTop; }
    public float viewportWidth() { return Math.max(1, width - insetLeft - insetRight); }
    public float viewportHeight() { return Math.max(1, height - insetTop - insetBottom); }
    public float viewportCenterX() { return insetLeft + viewportWidth() / 2; }
    public float viewportCenterY() { return insetTop + viewportHeight() / 2; }
    public float worldX(float screenX) { return (screenX - x) / scale; }
    public float worldY(float screenY) { return (screenY - y) / scale; }
    public float screenX(float worldX) { return worldX * scale + x; }
    public float screenY(float worldY) { return worldY * scale + y; }

    public void resize(float newWidth, float newHeight) {
        setGeometry(newWidth, newHeight, insetLeft, insetTop, insetRight, insetBottom);
    }

    /** Keeps the world point at the centre of V and the relative zoom s / fitScale. */
    public void setGeometry(float newWidth, float newHeight, float left, float top, float right, float bottom) {
        float cx = scale > 0 ? worldX(viewportCenterX()) : WORLD_WIDTH / 2;
        float cy = scale > 0 ? worldY(viewportCenterY()) : WORLD_HEIGHT / 2;
        float relative = fitScale > 0 ? scale / fitScale : 1;
        width = Math.max(1, newWidth);
        height = Math.max(1, newHeight);
        // An expanded sheet can cover more than half the view. Keep one dp
        // available even for invalid or overlapping insets.
        insetLeft = clampInset(left, width);
        insetRight = clampInset(right, width - insetLeft);
        insetTop = clampInset(top, height);
        insetBottom = clampInset(bottom, height - insetTop);
        fitScale = Math.min(MAX_SCALE, Math.min(viewportWidth() / 2080f, viewportHeight() / 1440f));
        setCenter(cx, cy, fitScale * relative);
    }

    private static float clampInset(float value, float size) {
        return Math.max(0, Math.min(size - 1, Float.isFinite(value) ? value : 0));
    }

    /** Places world point (cx, cy) at the centre of V. */
    public void setCenter(float cx, float cy, float requestedScale) {
        scale = clampScale(requestedScale);
        x = viewportCenterX() - cx * scale;
        y = viewportCenterY() - cy * scale;
        constrain();
    }

    public float clampScale(float requestedScale) {
        return Math.max(fitScale, Math.min(MAX_SCALE, requestedScale));
    }

    public void pan(float dx, float dy) {
        x += dx;
        y += dy;
        constrain();
    }

    public void zoom(float factor, float focusX, float focusY) {
        float wx = worldX(focusX), wy = worldY(focusY);
        scale = clampScale(scale * factor);
        x = focusX - wx * scale;
        y = focusY - wy * scale;
        constrain();
    }

    private void constrain() {
        x = constrainAxis(x, insetLeft, viewportWidth(), WORLD_WIDTH * scale);
        y = constrainAxis(y, insetTop, viewportHeight(), WORLD_HEIGHT * scale);
    }

    private static float constrainAxis(float offset, float start, float viewport, float content) {
        if (content <= viewport) return start + (viewport - content) / 2;
        float margin = Math.min(48, viewport / 4);
        return Math.max(start + viewport - content - margin, Math.min(start + margin, offset));
    }
}
