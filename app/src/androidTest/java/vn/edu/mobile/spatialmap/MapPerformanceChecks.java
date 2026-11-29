package vn.edu.mobile.spatialmap;

import android.app.Activity;
import android.app.Instrumentation;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.ParcelFileDescriptor;
import android.os.SystemClock;
import android.view.FrameMetrics;
import android.view.InputDevice;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;

import java.io.File;
import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import vn.edu.mobile.spatialmap.map.ConferenceMapView;

/** Repeatable real-input benchmark. Run against debug or a locally signed release APK. */
final class MapPerformanceChecks {
    private MapPerformanceChecks() { }

    static String run(Instrumentation instrumentation, Activity activity) throws Exception {
        ConferenceMapView map = findMap(activity.getWindow().getDecorView());
        if (map == null) throw new AssertionError("Map is unavailable");
        HandlerThread collector = new HandlerThread("frame-metrics");
        collector.start();
        StringBuilder report = new StringBuilder("FrameMetrics, 180 objects, real one-finger input\n");
        List<long[]> frames = Collections.synchronizedList(new ArrayList<>());
        int[] dropped = {0};
        Window.OnFrameMetricsAvailableListener listener = (window, metrics, missed) -> {
            synchronized (frames) {
                dropped[0] += missed;
                if (metrics.getMetric(FrameMetrics.FIRST_DRAW_FRAME) == 0) {
                    frames.add(new long[]{metrics.getMetric(FrameMetrics.TOTAL_DURATION),
                            metrics.getMetric(FrameMetrics.DRAW_DURATION),
                            metrics.getMetric(FrameMetrics.COMMAND_ISSUE_DURATION),
                            metrics.getMetric(FrameMetrics.SWAP_BUFFERS_DURATION)});
                }
            }
        };
        // Keep one observer for the whole run. Re-registering an observer on the same
        // emulator window can silently stop callbacks after the first scenario.
        instrumentation.runOnMainSync(() -> activity.getWindow()
                .addOnFrameMetricsAvailableListener(listener, new Handler(collector.getLooper())));
        try {
            for (int repeat = 1; repeat <= 2; repeat++) {
                for (float relativeZoom : new float[]{1.4f, 6f}) {
                    instrumentation.runOnMainSync(map::resetView);
                    SystemClock.sleep(450);
                    instrumentation.runOnMainSync(() -> map.zoomBy(relativeZoom));
                    instrumentation.waitForIdleSync();
                    int[] location = new int[2];
                    float[] viewport = new float[4];
                    instrumentation.runOnMainSync(() -> {
                        map.getLocationOnScreen(location);
                        System.arraycopy(map.viewport(), 0, viewport, 0, 4);
                    });
                    float x = location[0] + (viewport[0] + viewport[2]) / 2;
                    float y = location[1] + (viewport[1] + viewport[3]) / 2;
                    float amplitude = Math.min(viewport[2] - viewport[0], viewport[3] - viewport[1]) * .18f;
                    // Warm up shaders, glyphs and the input path before collecting.
                    drag(instrumentation, x, y, amplitude, 40);
                    shell(instrumentation, "dumpsys gfxinfo " + activity.getPackageName() + " reset");
                    synchronized (frames) { frames.clear(); dropped[0] = 0; }
                    long start = SystemClock.uptimeMillis();
                    drag(instrumentation, x, y, amplitude, 300);
                    long elapsed = SystemClock.uptimeMillis() - start;
                    instrumentation.waitForIdleSync();
                    SystemClock.sleep(250);
                    String name = "map-bench-" + (relativeZoom < 2 ? "overview" : "zoom") + "-" + repeat;
                    String raw = shell(instrumentation, "dumpsys gfxinfo " + activity.getPackageName() + " framestats");
                    write(activity, name + "-gfxinfo.txt", raw);
                    StringBuilder csv = new StringBuilder("total_ns,draw_ns,issue_ns,swap_ns\n");
                    synchronized (frames) {
                        if (frames.size() < 30) throw new AssertionError("Too few frames: " + frames.size());
                        for (long[] frame : frames) csv.append(frame[0]).append(',').append(frame[1])
                                .append(',').append(frame[2]).append(',').append(frame[3]).append('\n');
                        report.append(String.format(Locale.ROOT,
                                "%s: n=%d elapsed=%dms dropped_callbacks=%d total_p50=%.2fms total_p90=%.2fms draw_p50=%.2fms draw_p90=%.2fms issue_p50=%.2fms swap_p50=%.2fms\n",
                                name, frames.size(), elapsed, dropped[0], percentile(frames, 0, .5),
                                percentile(frames, 0, .9), percentile(frames, 1, .5), percentile(frames, 1, .9),
                                percentile(frames, 2, .5), percentile(frames, 3, .5)));
                    }
                    write(activity, name + ".csv", csv.toString());
                }
            }
            write(activity, "map-bench-summary.txt", report.toString());
            return report.toString();
        } finally {
            instrumentation.runOnMainSync(() -> activity.getWindow()
                    .removeOnFrameMetricsAvailableListener(listener));
            collector.quitSafely();
        }
    }

    private static double percentile(List<long[]> frames, int column, double quantile) {
        List<Long> values = new ArrayList<>();
        for (long[] frame : frames) if (frame[column] >= 0) values.add(frame[column]);
        if (values.isEmpty()) return Double.NaN;
        Collections.sort(values);
        return values.get((int) Math.ceil((values.size() - 1) * quantile)) / 1_000_000d;
    }

    private static ConferenceMapView findMap(View view) {
        if (view instanceof ConferenceMapView) return (ConferenceMapView) view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                ConferenceMapView result = findMap(group.getChildAt(i));
                if (result != null) return result;
            }
        }
        return null;
    }

    private static void drag(Instrumentation instrumentation, float x, float y, float amplitude, int moves) {
        long down = SystemClock.uptimeMillis();
        pointer(instrumentation, down, MotionEvent.ACTION_DOWN, x, y);
        for (int i = 1; i <= moves; i++) {
            SystemClock.sleep(16);
            double phase = i * Math.PI / 45;
            pointer(instrumentation, down, MotionEvent.ACTION_MOVE,
                    x + amplitude * (float) Math.sin(phase), y + amplitude * .5f * (float) Math.sin(phase * 2));
        }
        pointer(instrumentation, down, MotionEvent.ACTION_UP, x, y);
        instrumentation.waitForIdleSync();
    }

    private static void pointer(Instrumentation instrumentation, long down, int action, float x, float y) {
        MotionEvent event = MotionEvent.obtain(down, SystemClock.uptimeMillis(), action, x, y, 0);
        event.setSource(InputDevice.SOURCE_TOUCHSCREEN);
        try { instrumentation.sendPointerSync(event); } finally { event.recycle(); }
    }

    private static String shell(Instrumentation instrumentation, String command) throws Exception {
        try (FileInputStream input = new ParcelFileDescriptor.AutoCloseInputStream(
                instrumentation.getUiAutomation().executeShellCommand(command))) {
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int count;
            while ((count = input.read(buffer)) != -1) output.write(buffer, 0, count);
            return new String(output.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    private static void write(Activity activity, String name, String value) throws Exception {
        try (FileOutputStream output = new FileOutputStream(new File(activity.getExternalFilesDir(null), name))) {
            output.write(value.getBytes(StandardCharsets.UTF_8));
        }
    }
}
