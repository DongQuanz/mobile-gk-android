package vn.edu.mobile.spatialmap;

import android.app.Activity;
import android.app.Application;
import android.app.Instrumentation;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.InputDevice;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import java.util.concurrent.atomic.AtomicReference;
import vn.edu.mobile.spatialmap.map.ConferenceMapView;
import vn.edu.mobile.spatialmap.model.ConferenceData;
import vn.edu.mobile.spatialmap.model.MapObject;

/** Device smoke checks using real MotionEvents, without an external test framework. */
public final class MapSmokeInstrumentation extends Instrumentation {
    private final AtomicReference<Activity> current = new AtomicReference<>();
    private int checks;

    @Override public void onCreate(Bundle arguments) { super.onCreate(arguments); start(); }

    @Override public void onStart() {
        Bundle result = new Bundle();
        int resultCode = Activity.RESULT_CANCELED;
        Application.ActivityLifecycleCallbacks callbacks = new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityResumed(Activity activity) { current.set(activity); }
            @Override public void onActivityCreated(Activity activity, Bundle state) { }
            @Override public void onActivityStarted(Activity activity) { }
            @Override public void onActivityPaused(Activity activity) { }
            @Override public void onActivityStopped(Activity activity) { }
            @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) { }
            @Override public void onActivityDestroyed(Activity activity) { }
        };
        Application application = null;
        try {
            Intent intent = new Intent(getTargetContext(), MainActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            Activity first = startActivitySync(intent);
            current.set(first);
            application = first.getApplication();
            application.registerActivityLifecycleCallbacks(callbacks);
            rotate(Configuration.ORIENTATION_PORTRAIT);
            await(() -> map() != null && map().getWidth() > 0);
            check(hasText("Khám phá hội nghị"), "initial empty selection");
            ConferenceData data = ConferenceData.createDemo();
            tapObject(data.object("H1"));
            check(hasText("H1 · Hội trường 1"), "hall selection updates details");
            check(hasText("Học máy có trách nhiệm trong nghiên cứu"), "correct hall session");
            tapObject(data.object("H1"));
            check(hasText("Khám phá hội nghị"), "second tap deselects");

            float[] before = camera();
            pinch();
            float[] zoomed = camera();
            check(zoomed[2] > before[2] * 1.2f, "two-pointer pinch increases zoom: before="
                    + java.util.Arrays.toString(before) + ", after=" + java.util.Arrays.toString(zoomed));
            check(Math.abs(zoomed[0] - before[0]) < 2 && Math.abs(zoomed[1] - before[1]) < 2,
                    "stationary pinch keeps world focus");
            check(hasText("Khám phá hội nghị"), "pinch release does not select");

            float[] frame = frame();
            drag(frame[0] + frame[2] / 2, frame[1] + frame[3] / 2,
                    frame[0] + frame[2] / 2 + 110, frame[1] + frame[3] / 2);
            check(Math.abs(camera()[0] - zoomed[0]) > 10, "one-finger drag pans zoomed map");
            check(hasText("Khám phá hội nghị"), "drag release does not select");
            tapObject(data.object("B-17"));
            check(hasText("B-17 · Bảng poster B-17"), "hit after pan and pinch selects correct board");
            check(hasText("P-B · 09:00–10:30 · 64/80 chỗ"), "poster uses shared session");

            clickText("Toàn cảnh");
            await(() -> Math.abs(map().saveCamera()[2] - 1) < .005f);
            check(hasText("B-17 · Bảng poster B-17"), "reset preserves selection");
            clickText("+");
            float[] saved = camera();
            capture("map-smoke-portrait.png");
            rotate(Configuration.ORIENTATION_LANDSCAPE);
            check(hasText("B-17 · Bảng poster B-17"), "rotation preserves selected poster");
            check(Math.abs(camera()[2] - saved[2]) < .01f, "rotation preserves relative zoom");
            float[] landscape = frame();
            check(landscape[2] >= current.get().getResources().getDisplayMetrics().widthPixels * .5f,
                    "landscape reserves at least half width for map");
            capture("map-smoke-landscape.png");
            rotate(Configuration.ORIENTATION_PORTRAIT);
            check(hasText("B-17 · Bảng poster B-17"), "return to portrait preserves selection");
            check(Math.abs(camera()[2] - saved[2]) < .01f, "relative zoom survives both rotations");
            clickText("Toàn cảnh");
            await(() -> Math.abs(map().saveCamera()[2] - 1) < .005f);
            tapObject(data.object("R6"));
            check(hasText("Chưa có phiên trong khung giờ này."), "empty room shows reason");
            tapObject(data.object("H2"));
            check(hasText("= Đủ chỗ"), "full session remains inspectable");
            tapObject(data.object("H4"));
            check(hasText("× Đã đóng đăng ký"), "closed session remains inspectable");

            result.putString("stream", "PASS: " + checks + " device checks (tap, pan, real pinch, reset, rotation, states)\n");
            resultCode = Activity.RESULT_OK;
        } catch (Throwable failure) {
            result.putString("stream", "FAIL after " + checks + " checks: " + failure + "\n"
                    + android.util.Log.getStackTraceString(failure));
        } finally {
            if (application != null) application.unregisterActivityLifecycleCallbacks(callbacks);
            getUiAutomation().setRotation(android.app.UiAutomation.ROTATION_UNFREEZE);
        }
        finish(resultCode, result);
    }

    private interface Condition { boolean get(); }

    private void await(Condition condition) {
        long deadline = SystemClock.uptimeMillis() + 12000;
        while (SystemClock.uptimeMillis() < deadline) {
            AtomicReference<Boolean> value = new AtomicReference<>(false);
            runOnMainSync(() -> value.set(condition.get()));
            if (value.get()) { waitForIdleSync(); return; }
            SystemClock.sleep(60);
        }
        throw new AssertionError("UI condition timed out");
    }

    private void rotate(int expected) {
        Activity previous = current.get();
        int oldOrientation = previous.getResources().getConfiguration().orientation;
        // Rotate the device display, as a user would; do not request an Activity orientation lock.
        getUiAutomation().setRotation(expected == Configuration.ORIENTATION_PORTRAIT
                ? android.app.UiAutomation.ROTATION_FREEZE_0 : android.app.UiAutomation.ROTATION_FREEZE_90);
        await(() -> current.get().getResources().getConfiguration().orientation == expected
                && (oldOrientation == expected || current.get() != previous)
                && map() != null && map().getWidth() > 0);
        SystemClock.sleep(250);
        waitForIdleSync();
    }

    private ConferenceMapView map() {
        return findMap(current.get().getWindow().getDecorView());
    }

    private ConferenceMapView findMap(View view) {
        if (view instanceof ConferenceMapView) return (ConferenceMapView) view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                ConferenceMapView found = findMap(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    private View findText(View view, String value) {
        if (view instanceof TextView && ((TextView) view).getText().toString().equals(value)) return view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = findText(group.getChildAt(i), value);
                if (found != null) return found;
            }
        }
        return null;
    }

    private boolean hasText(String value) {
        AtomicReference<Boolean> found = new AtomicReference<>(false);
        runOnMainSync(() -> found.set(findText(current.get().getWindow().getDecorView(), value) != null));
        return found.get();
    }

    private void clickText(String value) {
        runOnMainSync(() -> {
            View button = findText(current.get().getWindow().getDecorView(), value);
            if (button == null) throw new AssertionError("Missing button: " + value);
            button.performClick();
        });
        waitForIdleSync();
    }

    private float[] camera() {
        AtomicReference<float[]> result = new AtomicReference<>();
        runOnMainSync(() -> result.set(map().saveCamera()));
        return result.get();
    }

    private float[] frame() {
        float[] result = new float[5];
        runOnMainSync(() -> {
            int[] location = new int[2];
            map().getLocationOnScreen(location);
            result[0] = location[0]; result[1] = location[1];
            result[2] = map().getWidth(); result[3] = map().getHeight();
            result[4] = map().getResources().getDisplayMetrics().density;
        });
        return result;
    }

    private void tapObject(MapObject object) {
        float[] f = frame(), c = camera();
        float fit = Math.min(f[2] / 2080, f[3] / 1440);
        float scale = c[2] * fit;
        float x = f[0] + f[2] / 2 + (object.bounds.centerX() - c[0]) * scale;
        float y = f[1] + f[3] / 2 + (object.bounds.centerY() - c[1]) * scale;
        if (x < f[0] || x > f[0] + f[2] || y < f[1] || y > f[1] + f[3]) {
            throw new AssertionError("Test target outside viewport: " + object.id);
        }
        long now = SystemClock.uptimeMillis();
        pointer(now, now, MotionEvent.ACTION_DOWN, new float[]{x}, new float[]{y});
        SystemClock.sleep(40);
        pointer(now, SystemClock.uptimeMillis(), MotionEvent.ACTION_UP, new float[]{x}, new float[]{y});
        waitForIdleSync();
    }

    private void pinch() {
        float[] f = frame();
        // Scaling has a device-specific minimum finger span; do not assume a fixed pixel size.
        float minSpan = android.os.Build.VERSION.SDK_INT >= 29
                ? android.view.ViewConfiguration.get(getTargetContext()).getScaledMinimumScalingSpan()
                : Math.min(f[2], f[3]) * .4f;
        float startSpread = Math.max(f[2] * .28f, minSpan * .55f);
        float endSpread = Math.min(f[2] * .46f, startSpread * 1.8f);
        if (endSpread <= startSpread) throw new AssertionError("Viewport too narrow for pinch test");
        float x = f[0] + f[2] / 2, y = f[1] + f[3] / 2;
        long down = SystemClock.uptimeMillis();
        pointer(down, down, MotionEvent.ACTION_DOWN, new float[]{x - startSpread}, new float[]{y});
        SystemClock.sleep(20);
        pointer(down, SystemClock.uptimeMillis(), MotionEvent.ACTION_POINTER_DOWN | (1 << MotionEvent.ACTION_POINTER_INDEX_SHIFT),
                new float[]{x - startSpread, x + startSpread}, new float[]{y, y});
        for (int i = 1; i <= 20; i++) {
            SystemClock.sleep(16);
            float spread = startSpread + (endSpread - startSpread) * i / 20;
            pointer(down, SystemClock.uptimeMillis(), MotionEvent.ACTION_MOVE,
                    new float[]{x - spread, x + spread}, new float[]{y, y});
        }
        pointer(down, SystemClock.uptimeMillis(), MotionEvent.ACTION_POINTER_UP | (1 << MotionEvent.ACTION_POINTER_INDEX_SHIFT),
                new float[]{x - endSpread, x + endSpread}, new float[]{y, y});
        pointer(down, SystemClock.uptimeMillis(), MotionEvent.ACTION_UP, new float[]{x - endSpread}, new float[]{y});
        waitForIdleSync();
    }

    private void drag(float sx, float sy, float ex, float ey) {
        long down = SystemClock.uptimeMillis();
        pointer(down, down, MotionEvent.ACTION_DOWN, new float[]{sx}, new float[]{sy});
        for (int i = 1; i <= 12; i++) {
            SystemClock.sleep(16);
            pointer(down, SystemClock.uptimeMillis(), MotionEvent.ACTION_MOVE,
                    new float[]{sx + (ex - sx) * i / 12}, new float[]{sy + (ey - sy) * i / 12});
        }
        pointer(down, SystemClock.uptimeMillis(), MotionEvent.ACTION_UP, new float[]{ex}, new float[]{ey});
        waitForIdleSync();
    }

    private void pointer(long down, long time, int action, float[] xs, float[] ys) {
        MotionEvent.PointerProperties[] properties = new MotionEvent.PointerProperties[xs.length];
        MotionEvent.PointerCoords[] coords = new MotionEvent.PointerCoords[xs.length];
        for (int i = 0; i < xs.length; i++) {
            properties[i] = new MotionEvent.PointerProperties();
            properties[i].id = i;
            properties[i].toolType = MotionEvent.TOOL_TYPE_FINGER;
            coords[i] = new MotionEvent.PointerCoords();
            coords[i].x = xs[i]; coords[i].y = ys[i]; coords[i].pressure = 1; coords[i].size = .1f;
        }
        MotionEvent event = MotionEvent.obtain(down, time, action, xs.length, properties, coords,
                0, 0, 1, 1, 0, 0, InputDevice.SOURCE_TOUCHSCREEN, 0);
        try { sendPointerSync(event); } finally { event.recycle(); }
    }

    private void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
        checks++;
    }

    private void capture(String name) throws java.io.IOException {
        android.graphics.Bitmap bitmap = getUiAutomation().takeScreenshot();
        if (bitmap == null) throw new AssertionError("Screenshot unavailable");
        java.io.File file = new java.io.File(getTargetContext().getExternalFilesDir(null), name);
        try (java.io.FileOutputStream output = new java.io.FileOutputStream(file)) {
            bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, output);
        } finally { bitmap.recycle(); }
    }
}
