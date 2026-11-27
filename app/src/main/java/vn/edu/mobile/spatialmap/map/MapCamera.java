package vn.edu.mobile.spatialmap.map;

/** World units and screen dp; Android density is applied once by the View. */
public final class MapCamera {
    public static final float WORLD_WIDTH = 2000f;
    public static final float WORLD_HEIGHT = 1360f;
    public static final float MAX_SCALE = 2.5f;
    private float width, height, scale, x, y, fitScale;

    public float scale() { return scale; }
    public float x() { return x; }
    public float y() { return y; }
    public float fitScale() { return fitScale; }
    public float width() { return width; }
    public float height() { return height; }
    public float worldX(float screenX) { return (screenX - x) / scale; }
    public float worldY(float screenY) { return (screenY - y) / scale; }
    public float screenX(float worldX) { return worldX * scale + x; }
    public float screenY(float worldY) { return worldY * scale + y; }

    public void resize(float newWidth, float newHeight) {
        float cx = scale > 0 ? worldX(width / 2) : WORLD_WIDTH / 2;
        float cy = scale > 0 ? worldY(height / 2) : WORLD_HEIGHT / 2;
        float relative = fitScale > 0 ? scale / fitScale : 1;
        width = Math.max(1, newWidth);
        height = Math.max(1, newHeight);
        fitScale = Math.min(MAX_SCALE, Math.min(width / 2080f, height / 1440f));
        setCenter(cx, cy, fitScale * relative);
    }

    public void setCenter(float cx, float cy, float requestedScale) {
        scale = Math.max(fitScale, Math.min(MAX_SCALE, requestedScale));
        x = width / 2 - cx * scale;
        y = height / 2 - cy * scale;
        constrain();
    }

    public void pan(float dx, float dy) {
        x += dx;
        y += dy;
        constrain();
    }

    public void zoom(float factor, float focusX, float focusY) {
        float wx = worldX(focusX), wy = worldY(focusY);
        scale = Math.max(fitScale, Math.min(MAX_SCALE, scale * factor));
        x = focusX - wx * scale;
        y = focusY - wy * scale;
        constrain();
    }

    private void constrain() {
        x = constrainAxis(x, width, WORLD_WIDTH * scale);
        y = constrainAxis(y, height, WORLD_HEIGHT * scale);
    }

    private static float constrainAxis(float offset, float viewport, float content) {
        if (content <= viewport) return (viewport - content) / 2;
        float margin = Math.min(48, viewport / 4);
        return Math.max(viewport - content - margin, Math.min(margin, offset));
    }
}
