package vn.edu.mobile.spatialmap.model;

/** Immutable world-coordinate rectangle. Its boundary belongs to the object. */
public final class Bounds {
    public final float left;
    public final float top;
    public final float right;
    public final float bottom;

    public Bounds(float left, float top, float right, float bottom) {
        if (!Float.isFinite(left) || !Float.isFinite(top) || !Float.isFinite(right)
                || !Float.isFinite(bottom) || right <= left || bottom <= top) {
            throw new IllegalArgumentException("Bounds must be finite and have positive area");
        }
        this.left = left;
        this.top = top;
        this.right = right;
        this.bottom = bottom;
    }

    public float width() { return right - left; }
    public float height() { return bottom - top; }
    public float centerX() { return (left + right) / 2f; }
    public float centerY() { return (top + bottom) / 2f; }
    public float area() { return width() * height(); }

    public boolean contains(float x, float y) {
        return x >= left && x <= right && y >= top && y <= bottom;
    }

    /** Squared shortest distance to the closed rectangle; zero inside it. */
    public float distanceSquared(float x, float y) {
        float dx = Math.max(Math.max(left - x, 0f), x - right);
        float dy = Math.max(Math.max(top - y, 0f), y - bottom);
        return dx * dx + dy * dy;
    }
}
