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

import androidx.core.widget.NestedScrollView;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.tabs.TabLayout;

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
            await(() -> map() != null && map().getWidth() > 0 && map().viewport()[3] < map().getHeight());
            ConferenceData data = ConferenceData.createDemo();

            // Selection, pinch, pan and hit-testing in the effective viewport V.
            check(hasText("Khám phá hội nghị"), "initial empty selection");
            float[] v = frame();
            check(Math.abs(v[1] + v[3] - sheetTop()) <= 2, "V ends exactly at the collapsed sheet");
            check(headerFullyVisible(), "collapsed sheet header is fully on screen");
            tapObject(data.object("H1"));
            check(hasText("H1 · Hội trường 1"), "hall selection updates sheet header");
            check(hasText("Oral 1A · Retrieval-Augmented Generation"), "correct hall session");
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
            v = frame();
            drag(v[0] + v[2] / 2, v[1] + v[3] / 2, v[0] + v[2] / 2 + 110, v[1] + v[3] / 2);
            check(Math.abs(camera()[0] - zoomed[0]) > 10, "one-finger drag pans zoomed map");
            check(hasText("Khám phá hội nghị"), "drag release does not select");
            tapObject(data.object("B-17"));
            check(hasTextStarting("B-17 · UniBridge"), "hit after pan and pinch selects B-17");
            check(hasText("+ Còn nhận · P-B 64/80"), "poster uses shared session");
            clickDescription("Toàn cảnh");
            await(() -> Math.abs(map().saveCamera()[2] - 1) < .005f);
            check(hasTextStarting("B-17 · "), "reset preserves selection");

            // Search and filters change visibility only.
            runOnMainSync(() -> ((TextView) current.get().findViewById(R.id.search)).setText("DICH MAY"));
            waitForIdleSync();
            check(hasTextStarting("Đang lọc: “DICH MAY” — 42 kết quả"), "accent-insensitive search with result count");
            check(hasTextStarting("B-17 · "), "search keeps selection");
            tapObject(data.object("H3"));
            check(hasTextEnding("· Ngoài bộ lọc"), "object outside filter stays inspectable");
            clickText("Xóa lọc");
            check(!visible(R.id.filter_strip) && textOf(R.id.search).isEmpty(), "clear removes query and strip");
            clickText("Khu");
            check(visible(R.id.filter_options_scroll), "group chip opens its options");
            clickText("Khu B");
            check(hasTextStarting("Đang lọc: Khu B — 45 kết quả"), "zone option filters 45 objects");
            clickText("Tình trạng");
            clickText("Không có phiên");
            check(hasTextStarting("Không có kết quả cho Khu B · Không có phiên"), "AND across groups can be empty");
            clickText("Không có phiên");
            clickDescription("Toàn cảnh");
            await(() -> Math.abs(map().saveCamera()[2] - 1) < .005f);
            check(hasTextStarting("Đang lọc: Khu B — 45 kết quả"), "reset keeps filter");

            // Interest and mock registration.
            tapObject(data.object("B-17"));
            clickId(R.id.btn_secondary); // The tab has the same label while the list is empty.
            check(hasText("Đã lưu") && hasText("Quan tâm · 1"), "bookmark updates button and tab count");
            clickText("Đăng ký phiên poster");
            check(hasText("Xác nhận đăng ký P-B?"), "registration asks for confirmation in sheet");
            capture("map-smoke-confirm.png");
            rotate(Configuration.ORIENTATION_LANDSCAPE);
            check(hasText("Xác nhận đăng ký P-B?"), "confirmation survives rotation");
            check(hasTextStarting("Đang lọc: Khu B — 45 kết quả") && hasText("Quan tâm · 1"),
                    "filter and interests survive rotation");
            float[] landscape = frame();
            check(landscape[2] >= current.get().getResources().getDisplayMetrics().widthPixels * .45f,
                    "landscape V keeps about half the width for the map");
            check(landscape[0] + landscape[2] <= sheetLeft() + 1, "landscape V ends at the sheet column");
            check(landscape[1] + landscape[3] <= viewEdge(R.id.legend_chip, 1) + 1, "landscape V ends above the legend");
            check(headerFullyVisible(), "landscape collapsed sheet header is fully on screen");
            clickText("Xác nhận");
            check(hasText("✓ Đã đăng ký P-B · 65/80") && hasText("Hủy đăng ký"), "registration counts own seat");
            capture("map-smoke-landscape.png");
            tapObject(data.object("B-03"));
            check(hasText("✓ Đã đăng ký P-B (từ B-17)"), "other board of same session shows registration source");
            clickText("Hủy đăng ký");
            check(hasText("+ Còn nhận · P-B 64/80"), "cancel restores capacity");
            clickText("Hoàn tác");
            check(hasText("✓ Đã đăng ký P-B · 65/80"), "undo restores registration");
            rotate(Configuration.ORIENTATION_PORTRAIT);

            // Bottom Sheet list: locate, remove, undo and two-way sync.
            float collapsedTop = sheetTop();
            clickText("Quan tâm · 1");
            await(() -> sheetStateOnMain() == BottomSheetBehavior.STATE_EXPANDED);
            check(hasTextStarting("B-17 · ") && hasText("Phiên đã đăng ký"), "interest tab lists saved board and registration");
            v = frame();
            check(Math.abs(v[1] + v[3] - sheetTop()) <= 2,
                    "expanded portrait viewport ends at the actual sheet edge");
            clickDescription("Toàn cảnh");
            await(() -> Math.abs(map().saveCamera()[2] - 1) < .005f);
            float[] fitted = camera();
            v = frame();
            float fit = Math.min(v[2] / 2080, v[3] / 1440);
            float scale = fitted[2] * fit;
            float worldTop = v[1] + v[3] / 2 - fitted[1] * scale;
            float worldBottom = worldTop + 1360 * scale;
            float worldLeft = v[0] + v[2] / 2 - fitted[0] * scale;
            check(worldTop >= v[1] - 1 && worldBottom <= sheetTop() + 1
                    && worldLeft >= v[0] - 1 && worldLeft + 2000 * scale <= v[0] + v[2] + 1,
                    "reset fits all map objects above the expanded sheet and below the filter strip");
            check(hasTextStarting("Đang lọc: Khu B — 45 kết quả") && hasText("Quan tâm · 1")
                    && hasTextStarting("P-B · Poster B") && hasTextStarting("B-03 · "),
                    "expanded reset keeps filter, selection, interests, registration and tab");
            capture("map-smoke-expanded-reset.png");
            float expandedTop = sheetTop(), handleX = v[0] + v[2] / 2;
            drag(handleX, expandedTop + 16, handleX, collapsedTop + 16);
            await(() -> sheetStateOnMain() == BottomSheetBehavior.STATE_COLLAPSED);
            v = frame();
            check(Math.abs(v[1] + v[3] - sheetTop()) <= 2, "dragging down restores collapsed viewport");
            drag(handleX, sheetTop() + 16, handleX, expandedTop + 16);
            await(() -> sheetStateOnMain() == BottomSheetBehavior.STATE_EXPANDED);
            v = frame();
            check(Math.abs(v[1] + v[3] - sheetTop()) <= 2, "dragging up restores expanded viewport");
            capture("map-smoke-portrait.png");
            clickTextStarting("B-17 · UniBridge");
            await(() -> Math.abs(map().saveCamera()[0] - data.object("B-17").bounds.centerX()) < 1
                    && Math.abs(map().saveCamera()[1] - data.object("B-17").bounds.centerY()) < 1);
            check(true, "list item centres its board on both axes in the visible viewport");
            rotate(Configuration.ORIENTATION_LANDSCAPE);
            check(sheetState() == BottomSheetBehavior.STATE_EXPANDED && hasText("Phiên đã đăng ký"),
                    "tab and expanded sheet survive rotation");
            rotate(Configuration.ORIENTATION_PORTRAIT);
            clickDescription("Xóa B-17 khỏi quan tâm");
            check(hasText("Quan tâm") && hasTextStarting("P-B · Poster B"), "remove keeps registration");
            clickText("Hoàn tác");
            check(hasText("Quan tâm · 1"), "undo restores interest");
            runOnMainSync(() -> BottomSheetBehavior.from(current.get().findViewById(R.id.sheet))
                    .setState(BottomSheetBehavior.STATE_COLLAPSED));
            await(() -> sheetStateOnMain() == BottomSheetBehavior.STATE_COLLAPSED);

            // Status branches remain inspectable.
            clickText("Xóa lọc");
            clickDescription("Toàn cảnh");
            await(() -> Math.abs(map().saveCamera()[2] - 1) < .005f);
            tapObject(data.object("R6"));
            check(hasText("Chưa có phiên trong khung giờ này."), "empty room shows reason");
            tapObject(data.object("H2"));
            check(hasText("Đủ chỗ · 240/240") && !enabled("Đủ chỗ · 240/240"), "full session cannot register");
            tapObject(data.object("H4"));
            check(hasText("Đã đóng đăng ký") && !enabled("Đã đóng đăng ký"), "closed session cannot register");

            // Filter results list: same matches as the Canvas, real scrolling and stable selection.
            check(tabCount() == 2, "results tab is absent without a filter");
            runOnMainSync(() -> ((TextView) current.get().findViewById(R.id.search)).setText("DICH MAY"));
            waitForIdleSync();
            clickText("Kết quả · 42");
            await(() -> sheetStateOnMain() == BottomSheetBehavior.STATE_EXPANDED);
            check(selectedTab() == 2 && resultRows() == 42, "results list has exactly the Canvas match count");
            check(selectedTabFullyVisible(), "selected results tab is fully visible in portrait");
            check(!hasTextStarting("A-01 · ") && hasTextStarting("B-42 · "), "results contain only matching boards");
            capture("map-smoke-results.png");
            float scrollX = current.get().getResources().getDisplayMetrics().widthPixels / 2f;
            float scrollTop = viewEdge(R.id.sheet_body, 1);
            float scrollBottom = viewEdge(R.id.sheet, 1) + viewHeight(R.id.sheet) - 24;
            drag(scrollX, scrollBottom - 24, scrollX, scrollTop + 24);
            await(() -> current.get().findViewById(R.id.sheet_body).getScrollY() > 0);
            check(scrollY() > 0, "long results list scrolls with a finger drag");
            // Bring a middle row into view, then tap it through its on-screen coordinates.
            runOnMainSync(() -> {
                View row = resultRow("B-17 · ");
                ((NestedScrollView) current.get().findViewById(R.id.sheet_body)).scrollTo(0, row.getTop());
            });
            waitForIdleSync();
            int oldScroll = scrollY();
            AtomicReference<float[]> rowPoint = new AtomicReference<>();
            runOnMainSync(() -> {
                android.graphics.Rect rect = new android.graphics.Rect();
                View row = resultRow("B-17 · ");
                if (!row.getGlobalVisibleRect(rect)) throw new AssertionError("result row is off screen");
                rowPoint.set(new float[]{rect.exactCenterX(), rect.exactCenterY()});
            });
            tap(rowPoint.get()[0], rowPoint.get()[1]);
            await(() -> Math.abs(map().saveCamera()[0] - data.object("B-17").bounds.centerX()) < 1
                    && Math.abs(map().saveCamera()[1] - data.object("B-17").bounds.centerY()) < 1);
            check(selectedTab() == 2 && hasTextStarting("B-17 · UniBridge"), "result tap selects and locates without leaving list");
            check(Math.abs(scrollY() - oldScroll) < 3, "selecting a result preserves list scroll position");
            clickId(R.id.btn_secondary);
            check(hasText("Quan tâm") && resultRows() == 42
                    && hasTextEnding(getTargetContext().getString(R.string.label_registered)),
                    "bookmark changes update results and keep registration");
            clickId(R.id.btn_secondary); // Restore the existing bookmark.
            rotate(Configuration.ORIENTATION_LANDSCAPE);
            check(selectedTab() == 2 && resultRows() == 42 && hasTextStarting("B-17 · UniBridge"),
                    "results tab, filter and selection survive landscape rotation");
            check(headerFullyVisible(), "three-tab header fits in landscape");
            check(selectedTabFullyVisible(), "selected results tab scrolls into view after rotation");
            capture("map-smoke-results-landscape.png");
            rotate(Configuration.ORIENTATION_PORTRAIT);
            runOnMainSync(() -> ((TextView) current.get().findViewById(R.id.search)).setText("zz-no-such-paper"));
            waitForIdleSync();
            check(selectedTab() == 2 && resultRows() == 0 && hasTextStarting("Không có địa điểm phù hợp."),
                    "empty results keep their tab and show recovery instructions");
            check(scrollY() == 0, "changing filter resets results to the top");
            rotate(Configuration.ORIENTATION_LANDSCAPE);
            check(selectedTab() == 2 && hasText("Kết quả · 0"), "empty results survive rotation");
            clickId(R.id.filter_clear);
            check(tabCount() == 2 && selectedTab() == 0 && hasTextStarting("B-17 · UniBridge")
                    && hasText("Quan tâm · 1") && hasText("✓ Đã đăng ký P-B · 65/80"),
                    "clearing results restores details and preserves all user data");
            rotate(Configuration.ORIENTATION_PORTRAIT);

            result.putString("stream", "PASS: " + checks + " device checks (tap, pan, pinch, reset, filters, "
                    + "interests, registration, sheet, results, scrolling, rotation)\n");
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
    private interface Match { boolean test(String text); }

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
        SystemClock.sleep(400);
        waitForIdleSync();
    }

    private View root() { return current.get().getWindow().getDecorView(); }

    private ConferenceMapView map() { return (ConferenceMapView) find(root(), view -> view instanceof ConferenceMapView); }

    private interface ViewTest { boolean test(View view); }

    private View find(View view, ViewTest test) {
        if (view.isShown() && test.test(view)) return view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = find(group.getChildAt(i), test);
                if (found != null) return found;
            }
        }
        return null;
    }

    private View findText(Match match) {
        return find(root(), view -> view instanceof TextView && match.test(((TextView) view).getText().toString()));
    }

    private boolean has(Match match) {
        AtomicReference<Boolean> found = new AtomicReference<>(false);
        runOnMainSync(() -> found.set(findText(match) != null));
        return found.get();
    }

    private boolean hasText(String value) { return has(value::equals); }
    private boolean hasTextStarting(String value) { return has(text -> text.startsWith(value)); }
    private boolean hasTextEnding(String value) { return has(text -> text.endsWith(value)); }

    private boolean enabled(String value) {
        AtomicReference<Boolean> result = new AtomicReference<>(false);
        runOnMainSync(() -> result.set(findText(value::equals).isEnabled()));
        return result.get();
    }

    private boolean visible(int id) {
        AtomicReference<Boolean> result = new AtomicReference<>(false);
        runOnMainSync(() -> result.set(current.get().findViewById(id).isShown()));
        return result.get();
    }

    private int tabCount() {
        AtomicReference<Integer> result = new AtomicReference<>();
        runOnMainSync(() -> result.set(((TabLayout) current.get().findViewById(R.id.sheet_tabs)).getTabCount()));
        return result.get();
    }

    private int selectedTab() {
        AtomicReference<Integer> result = new AtomicReference<>();
        runOnMainSync(() -> result.set(((TabLayout) current.get().findViewById(R.id.sheet_tabs)).getSelectedTabPosition()));
        return result.get();
    }

    private boolean selectedTabFullyVisible() {
        AtomicReference<Boolean> result = new AtomicReference<>(false);
        runOnMainSync(() -> {
            TabLayout tabs = current.get().findViewById(R.id.sheet_tabs);
            View label = tabs.getTabAt(tabs.getSelectedTabPosition()).getCustomView();
            android.graphics.Rect seen = new android.graphics.Rect();
            result.set(label != null && label.getGlobalVisibleRect(seen)
                    && seen.width() >= label.getWidth() && seen.height() >= label.getHeight());
        });
        return result.get();
    }

    private int resultRows() {
        AtomicReference<Integer> result = new AtomicReference<>(0);
        runOnMainSync(() -> {
            ViewGroup content = current.get().findViewById(R.id.sheet_body_content);
            for (int i = 0; i < content.getChildCount(); i++) {
                View child = content.getChildAt(i);
                if (child instanceof ViewGroup && child.isClickable()) result.set(result.get() + 1);
            }
        });
        return result.get();
    }

    private View resultRow(String prefix) {
        View view = find(current.get().findViewById(R.id.sheet_body_content), candidate -> candidate instanceof TextView
                && ((TextView) candidate).getText().toString().startsWith(prefix));
        if (view == null) throw new AssertionError("Missing result: " + prefix);
        while (!view.isClickable() && view.getParent() instanceof View) view = (View) view.getParent();
        return view;
    }

    private int scrollY() {
        AtomicReference<Integer> result = new AtomicReference<>();
        runOnMainSync(() -> result.set(current.get().findViewById(R.id.sheet_body).getScrollY()));
        return result.get();
    }

    private int viewHeight(int id) {
        AtomicReference<Integer> result = new AtomicReference<>();
        runOnMainSync(() -> result.set(current.get().findViewById(id).getHeight()));
        return result.get();
    }

    private String textOf(int id) {
        AtomicReference<String> result = new AtomicReference<>();
        runOnMainSync(() -> result.set(((TextView) current.get().findViewById(id)).getText().toString()));
        return result.get();
    }

    private void clickText(String value) { click(value::equals, value); }
    private void clickTextStarting(String value) { click(text -> text.startsWith(value), value); }

    /** Clicks the matching text, or its nearest clickable ancestor (tabs, list rows). */
    private void click(Match match, String label) {
        runOnMainSync(() -> {
            View view = findText(match);
            if (view == null) throw new AssertionError("Missing text: " + label);
            while (!view.isClickable() && view.getParent() instanceof View) view = (View) view.getParent();
            view.performClick();
        });
        waitForIdleSync();
        SystemClock.sleep(150);
        waitForIdleSync();
    }

    private void clickId(int id) {
        runOnMainSync(() -> current.get().findViewById(id).performClick());
        waitForIdleSync();
    }

    private void clickDescription(String value) {
        runOnMainSync(() -> {
            View view = find(root(), candidate -> value.contentEquals(
                    candidate.getContentDescription() == null ? "" : candidate.getContentDescription()));
            if (view == null) throw new AssertionError("Missing control: " + value);
            view.performClick();
        });
        waitForIdleSync();
    }

    /** For conditions that already run on the main thread. */
    private int sheetStateOnMain() {
        return BottomSheetBehavior.from(current.get().findViewById(R.id.sheet)).getState();
    }

    private int sheetState() {
        AtomicReference<Integer> state = new AtomicReference<>();
        runOnMainSync(() -> state.set(BottomSheetBehavior.from(current.get().findViewById(R.id.sheet)).getState()));
        return state.get();
    }

    /** The handle, tabs, title, status and actions above the divider are all visible. */
    private boolean headerFullyVisible() {
        AtomicReference<Boolean> result = new AtomicReference<>(false);
        runOnMainSync(() -> {
            View divider = current.get().findViewById(R.id.sheet_divider);
            android.graphics.Rect seen = new android.graphics.Rect();
            int[] sheetAt = new int[2], dividerAt = new int[2];
            current.get().findViewById(R.id.sheet).getLocationOnScreen(sheetAt);
            divider.getLocationOnScreen(dividerAt);
            int screen = current.get().getWindow().getDecorView().getHeight();
            result.set(divider.getGlobalVisibleRect(seen) && sheetAt[1] >= 0
                    && dividerAt[1] + divider.getHeight() <= screen);
        });
        return result.get();
    }

    private float sheetTop() { return viewEdge(R.id.sheet, 1); }
    private float sheetLeft() { return viewEdge(R.id.sheet, 0); }

    private float viewEdge(int id, int axis) {
        AtomicReference<Float> edge = new AtomicReference<>();
        runOnMainSync(() -> {
            int[] at = new int[2];
            current.get().findViewById(id).getLocationOnScreen(at);
            edge.set((float) at[axis]);
        });
        return edge.get();
    }

    private float[] camera() {
        AtomicReference<float[]> result = new AtomicReference<>();
        runOnMainSync(() -> result.set(map().saveCamera()));
        return result.get();
    }

    /** Effective viewport V on screen: left, top, width, height. */
    private float[] frame() {
        float[] result = new float[4];
        runOnMainSync(() -> {
            int[] location = new int[2];
            map().getLocationOnScreen(location);
            float[] v = map().viewport();
            result[0] = location[0] + v[0]; result[1] = location[1] + v[1];
            result[2] = v[2] - v[0]; result[3] = v[3] - v[1];
        });
        return result;
    }

    /** Independent world → screen mapping from V and the saved camera, then a real tap. */
    private void tapObject(MapObject object) {
        float[] f = frame(), c = camera();
        float fit = Math.min(f[2] / 2080, f[3] / 1440);
        float scale = c[2] * fit;
        float x = f[0] + f[2] / 2 + (object.bounds.centerX() - c[0]) * scale;
        float y = f[1] + f[3] / 2 + (object.bounds.centerY() - c[1]) * scale;
        if (x < f[0] || x > f[0] + f[2] || y < f[1] || y > f[1] + f[3]) {
            throw new AssertionError("Test target outside viewport: " + object.id);
        }
        tap(x, y);
    }

    private void tap(float x, float y) {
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
        SystemClock.sleep(350);
        android.graphics.Bitmap bitmap = getUiAutomation().takeScreenshot();
        if (bitmap == null) throw new AssertionError("Screenshot unavailable");
        java.io.File file = new java.io.File(getTargetContext().getExternalFilesDir(null), name);
        try (java.io.FileOutputStream output = new java.io.FileOutputStream(file)) {
            bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, output);
        } finally { bitmap.recycle(); }
    }
}
