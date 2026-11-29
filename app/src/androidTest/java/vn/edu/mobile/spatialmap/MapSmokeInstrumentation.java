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
import androidx.lifecycle.ViewModelProvider;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.tabs.TabLayout;

import vn.edu.mobile.spatialmap.map.ConferenceMapView;
import vn.edu.mobile.spatialmap.map.MapCamera;
import vn.edu.mobile.spatialmap.model.ConferenceData;
import vn.edu.mobile.spatialmap.model.MapObject;
import vn.edu.mobile.spatialmap.state.ConferenceState;
import vn.edu.mobile.spatialmap.state.MapFilter;

/** Device smoke checks using real MotionEvents, without an external test framework. */
public final class MapSmokeInstrumentation extends Instrumentation {
    private final AtomicReference<Activity> current = new AtomicReference<>();
    private int checks;
    private String suite = "full";

    @Override public void onCreate(Bundle arguments) {
        super.onCreate(arguments);
        if (arguments != null) suite = arguments.getString("suite", "full");
        start();
    }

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

            if ("perf".equals(suite)) {
                result.putString("stream", MapPerformanceChecks.run(this, current.get()));
                resultCode = Activity.RESULT_OK;
            } else if ("edge".equals(suite)) {
                runEdgeChecks(data);
            } else if ("font".equals(suite)) {
                runLongListChecks(data);
            } else if ("restore".equals(suite)) {
                runCameraRestoreChecks(data);
            } else if ("demo".equals(suite)) {
                runDemo(data);
            } else {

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
            clickDescription("Đăng ký phiên poster");
            check(hasText("Xác nhận đăng ký P-B?"), "registration asks for confirmation in sheet");
            capture("map-smoke-confirm.png");
            rotate(Configuration.ORIENTATION_LANDSCAPE);
            check(hasText("Xác nhận đăng ký P-B?"), "confirmation survives rotation");
            check(hasTextStarting("Đang lọc: Khu B — 45 kết quả") && hasText("Quan tâm · 1"),
                    "filter and interests survive rotation");
            float[] landscape = frame();
            // Cutouts and navigation bars can consume more than 10% of a physical screen.
            // Compare against the inset application content, as the sheet layout does.
            int usableWidth = viewWidth(R.id.coordinator);
            check(landscape[2] >= usableWidth / 2f - 1,
                    "landscape V keeps at least half the usable app width (V="
                            + landscape[2] + ", app=" + usableWidth + ")");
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

            }
            if (!"perf".equals(suite)) result.putString("stream", "PASS: " + checks
                    + " device checks (tap, pan, pinch, reset, filters, interests, registration, sheet, "
                    + "results, scrolling, rotation; suite=" + suite + ")\n");
            resultCode = Activity.RESULT_OK;
        } catch (Throwable failure) {
            result.putString("stream", "FAIL after " + checks + " checks: " + failure + "\n"
                    + android.util.Log.getStackTraceString(failure));
            try {
                capture("map-smoke-failure.png");
            } catch (Throwable screenshotFailure) {
                result.putString("stream", result.getString("stream")
                        + "Failure screenshot unavailable: " + screenshotFailure + "\n");
            }
        } finally {
            if (application != null) application.unregisterActivityLifecycleCallbacks(callbacks);
            getUiAutomation().setRotation(android.app.UiAutomation.ROTATION_UNFREEZE);
        }
        finish(resultCode, result);
    }

    /** Separate suites keep the original smoke sequence usable on the minimum API as well. */
    private MapViewModel model() {
        return new ViewModelProvider((MainActivity) current.get()).get(MapViewModel.class);
    }

    /** A large normalized zoom must survive the temporary full-view fit during recreation. */
    private void runCameraRestoreChecks(ConferenceData data) throws java.io.IOException {
        runOnMainSync(() -> {
            MapViewModel vm = model();
            vm.select("B-01");
            vm.setQuery("DICH MAY");
            vm.toggleOption(MapFilter.Group.ZONE, "B");
            vm.openFilterGroup(MapFilter.Group.ZONE);
            vm.toggleInterest("B-01");
            vm.requestRegistration();
            vm.confirmRegistration();
            vm.setTab(ConferenceState.Tab.RESULTS);
            BottomSheetBehavior.from(current.get().findViewById(R.id.sheet))
                    .setState(BottomSheetBehavior.STATE_EXPANDED);
        });
        await(() -> sheetStateOnMain() == BottomSheetBehavior.STATE_EXPANDED);
        awaitStableSheetGeometry();
        runOnMainSync(() -> map().focusObject(data.object("B-01")));
        SystemClock.sleep(1100);
        waitForIdleSync();
        float[] initial = camera();
        AtomicReference<Float> fullFit = new AtomicReference<>();
        runOnMainSync(() -> {
            float density = current.get().getResources().getDisplayMetrics().density;
            fullFit.set(Math.min(map().getWidth() / density / 2080f, map().getHeight() / density / 1440f));
        });
        check(initial[2] * fullFit.get() > MapCamera.MAX_SCALE,
                "saved zoom would be clamped if restored before viewport overlays");
        for (boolean expanded : new boolean[]{true, false}) {
            if (!expanded) {
                runOnMainSync(() -> BottomSheetBehavior.from(current.get().findViewById(R.id.sheet))
                        .setState(BottomSheetBehavior.STATE_COLLAPSED));
                await(() -> sheetStateOnMain() == BottomSheetBehavior.STATE_COLLAPSED);
                awaitStableSheetGeometry();
            }
            float[] before = camera();
            Activity previous = current.get();
            runOnMainSync(previous::recreate);
            await(() -> current.get() != previous && map() != null && map().getWidth() > 0);
            awaitStableSheetGeometry();
            float[] after = camera();
            check(Math.abs(before[0] - after[0]) < .01f && Math.abs(before[1] - after[1]) < .01f,
                    "recreation preserves world centre with expanded=" + expanded);
            check(Math.abs(before[2] - after[2]) < .001f,
                    "recreation preserves normalized zoom with expanded=" + expanded
                            + " (before=" + before[2] + ", after=" + after[2] + ")");
            check(selectedTab() == 2 && hasTextStarting("B-01 · ") && resultRows() == 42
                            && hasText("Quan tâm · 1") && hasText("✓ Đã đăng ký P-B · 65/80"),
                    "recreation preserves selection, filters, tab, interests and registration");
            check((sheetState() == BottomSheetBehavior.STATE_EXPANDED) == expanded,
                    "recreation preserves sheet level");
            capture("map-restore-" + (expanded ? "expanded" : "collapsed") + ".png");
        }
    }

    private void runEdgeChecks(ConferenceData data) throws java.io.IOException {
        rotate(Configuration.ORIENTATION_LANDSCAPE);
        clickDescription("Toàn cảnh");
        await(() -> Math.abs(map().saveCamera()[2] - 1) < .005f);
        runOnMainSync(() -> map().zoomBy(3));
        waitForIdleSync();
        SystemClock.sleep(450);
        float[] f = frame();
        float x = f[0] + f[2] * .70f, y = f[1] + f[3] * .15f;
        float minSpan = android.os.Build.VERSION.SDK_INT >= 29
                ? android.view.ViewConfiguration.get(getTargetContext()).getScaledMinimumScalingSpan()
                : Math.min(f[2], f[3]) * .4f;
        float startSpread = Math.max(minSpan * .6f, f[2] * .16f);
        float endSpread = Math.min(startSpread * 1.3f, f[2] * .28f);
        check(endSpread > startSpread * 1.08f, "corner pinch has enough visible span on this device");
        float[] before = camera(), world = worldAt(x, y);
        long down = SystemClock.uptimeMillis();
        pointer(down, down, MotionEvent.ACTION_DOWN, new float[]{x - startSpread}, new float[]{y});
        pointer(down, SystemClock.uptimeMillis(), MotionEvent.ACTION_POINTER_DOWN
                | (1 << MotionEvent.ACTION_POINTER_INDEX_SHIFT),
                new float[]{x - startSpread, x + startSpread}, new float[]{y, y});
        for (int i = 1; i <= 20; i++) {
            SystemClock.sleep(16);
            float spread = startSpread + (endSpread - startSpread) * i / 20;
            pointer(down, SystemClock.uptimeMillis(), MotionEvent.ACTION_MOVE,
                    new float[]{x - spread, x + spread}, new float[]{y, y});
        }
        float[] pinched = camera(), afterWorld = worldAt(x, y);
        check(pinched[2] > before[2] * 1.05f, "pinch near upper-right corner zooms in");
        check(Math.abs(world[0] - afterWorld[0]) < 2 && Math.abs(world[1] - afterWorld[1]) < 2,
                "corner pinch preserves its world focus away from constrained edges");
        // Keep pointer 0 down: the first move at the same position must not jump.
        pointer(down, SystemClock.uptimeMillis(), MotionEvent.ACTION_POINTER_UP
                | (1 << MotionEvent.ACTION_POINTER_INDEX_SHIFT),
                new float[]{x - endSpread, x + endSpread}, new float[]{y, y});
        pointer(down, SystemClock.uptimeMillis(), MotionEvent.ACTION_MOVE,
                new float[]{x - endSpread}, new float[]{y});
        float[] noJump = camera();
        check(Math.abs(noJump[0] - pinched[0]) < .5f && Math.abs(noJump[1] - pinched[1]) < .5f,
                "lifting second finger keeps camera stable before the remaining finger moves");
        float density = current.get().getResources().getDisplayMetrics().density;
        float scalePixels = pinched[2] * Math.min(f[2] / 2080, f[3] / 1440);
        float dx = 50 * density, dy = 12 * density;
        for (int i = 1; i <= 12; i++) {
            SystemClock.sleep(16);
            pointer(down, SystemClock.uptimeMillis(), MotionEvent.ACTION_MOVE,
                    new float[]{x - endSpread + dx * i / 12}, new float[]{y + dy * i / 12});
        }
        pointer(down, SystemClock.uptimeMillis(), MotionEvent.ACTION_UP,
                new float[]{x - endSpread + dx}, new float[]{y + dy});
        waitForIdleSync();
        float[] panned = camera();
        check(Math.abs(panned[0] - (pinched[0] - dx / scalePixels)) < 2
                        && Math.abs(panned[1] - (pinched[1] - dy / scalePixels)) < 2,
                "remaining finger pans continuously after pinch in the same gesture");
        check(hasText("Khám phá hội nghị"), "pinch-to-pan release never creates a tap selection");
        capture("map-edge-corner-transition.png");

        rotate(Configuration.ORIENTATION_PORTRAIT);
        clickText("Quan tâm");
        await(() -> sheetStateOnMain() == BottomSheetBehavior.STATE_EXPANDED);
        clickDescription("Toàn cảnh");
        await(() -> Math.abs(map().saveCamera()[2] - 1) < .005f);
        f = frame();
        check(f[3] >= 160 * density - 2, "expanded sheet leaves at least 160 dp interactive map");
        float[] expandedFit = camera();
        pinch();
        check(camera()[2] > expandedFit[2] * 1.15f, "pinch still zooms while portrait sheet is expanded");
        float[] beforeDrag = camera();
        f = frame();
        drag(f[0] + f[2] * .4f, f[1] + f[3] * .4f,
                f[0] + f[2] * .4f, f[1] + f[3] * .65f);
        check(Math.abs(camera()[1] - beforeDrag[1]) > 5,
                "one-finger pan remains available above expanded sheet");
        clickDescription("Toàn cảnh");
        await(() -> Math.abs(map().saveCamera()[2] - 1) < .005f);
        tapObject(data.object("H1"));
        check(hasText("H1 · Hội trường 1") && sheetState() == BottomSheetBehavior.STATE_EXPANDED,
                "real Canvas tap updates details without collapsing expanded sheet");
        tapObject(data.object("H1"));
        check(hasText("Khám phá hội nghị"), "expanded-sheet Canvas tap can deselect again");
        capture("map-edge-expanded-interaction.png");
        runLongListChecks(data);
    }

    /** Exercise actual 180-row lists and visible row taps at the system's current font scale. */
    private void runLongListChecks(ConferenceData data) throws java.io.IOException {
        runOnMainSync(() -> {
            MapViewModel vm = model();
            vm.clearFilter();
            vm.select(null);
            for (MapObject.Type type : MapObject.Type.values()) vm.toggleOption(MapFilter.Group.TYPE, type.name());
        });
        waitForIdleSync();
        clickText("Kết quả · 180");
        await(() -> sheetStateOnMain() == BottomSheetBehavior.STATE_EXPANDED);
        check(resultRows() == 180 && selectedTab() == 2, "all three OR-ed object types produce exactly 180 results");
        check(headerFullyVisible() && selectedTabFullyVisible(),
                "180-result tab and sheet header are visible at current portrait font scale");
        check(bodyHasRoom(), "expanded results leave enough height for a usable list row");
        checkListScrollAndTap("D-42 · ", data.object("D-42"));
        check(hasTextStarting("D-42 · ") && selectedTab() == 2, "last of 180 results is selectable and stays in results");
        capture("map-font-results-portrait.png");
        rotate(Configuration.ORIENTATION_LANDSCAPE);
        check(resultRows() == 180 && selectedTab() == 2 && headerFullyVisible() && selectedTabFullyVisible(),
                "180 results, selection and readable selected tab survive landscape rotation");
        check(bodyHasRoom(), "landscape results leave a usable scrollable row at current font scale");
        checkListScrollAndTap("B-17 · ", data.object("B-17"));
        capture("map-font-results-landscape.png");
        rotate(Configuration.ORIENTATION_PORTRAIT);
        runOnMainSync(() -> {
            MapViewModel vm = model();
            vm.clearFilter();
            // Populate through the same ViewModel command as the bookmark button. Rendering
            // the interests tab starts only after setup, avoiding artificial 80x list rebuilds.
            for (int i = 0; i < 80; i++) {
                String id = data.objects.get(i).id;
                if (!vm.current().isInterest(id)) vm.toggleInterest(id);
            }
        });
        waitForIdleSync();
        clickText("Quan tâm · 80");
        await(() -> sheetStateOnMain() == BottomSheetBehavior.STATE_EXPANDED);
        check(resultRows() == 80 && headerFullyVisible(), "80 saved objects have unique rows in expanded interest list");
        MapObject last = data.objects.get(79);
        checkListScrollAndTap(last.code + " · ", last);
        check(hasTextStarting(last.code + " · ") && selectedTab() == 1,
                "late interest item locates on Canvas without leaving interest list");
        capture("map-font-interests-portrait.png");
        rotate(Configuration.ORIENTATION_LANDSCAPE);
        check(resultRows() == 80 && selectedTab() == 1 && selectedTabFullyVisible() && headerFullyVisible(),
                "long interest list, current tab and selection survive landscape rotation");
        check(bodyHasRoom(), "landscape interest list keeps room for a row");
        capture("map-font-interests-landscape.png");
        for (String hall : new String[]{"H2", "H4"}) {
            runOnMainSync(() -> model().select(hall));
            awaitStableSheetGeometry();
            AtomicReference<String> buttonIssue = new AtomicReference<>();
            runOnMainSync(() -> buttonIssue.set(headerButtonTextIssue()));
            check(headerFullyVisible() && buttonIssue.get() == null
                            && viewHeight(R.id.sheet_body) >= 48 * current.get().getResources().getDisplayMetrics().density,
                    "disabled " + hall + " action is fully readable with usable landscape details: " + buttonIssue.get());
        }
        capture("map-font-disabled-actions-landscape.png");
        rotate(Configuration.ORIENTATION_PORTRAIT);
    }

    private boolean bodyHasRoom() {
        AtomicReference<Boolean> result = new AtomicReference<>(false);
        runOnMainSync(() -> {
            ViewGroup content = current.get().findViewById(R.id.sheet_body_content);
            View row = null;
            for (int i = 0; i < content.getChildCount(); i++) {
                if (content.getChildAt(i).isClickable()) { row = content.getChildAt(i); break; }
            }
            result.set(row != null && current.get().findViewById(R.id.sheet_body).getHeight() >= row.getHeight());
        });
        return result.get();
    }

    private void checkListScrollAndTap(String prefix, MapObject object) {
        runOnMainSync(() -> ((NestedScrollView) current.get().findViewById(R.id.sheet_body)).scrollTo(0, 0));
        waitForIdleSync();
        float left = viewEdge(R.id.sheet, 0), top = viewEdge(R.id.sheet_body, 1);
        float bottom = viewEdge(R.id.sheet, 1) + viewHeight(R.id.sheet) - 24;
        float x = left + current.get().findViewById(R.id.sheet).getWidth() * .4f;
        int beforeDrag = scrollY();
        drag(x, bottom - 12, x, top + 12);
        check(scrollY() > beforeDrag, "long list scrolls in response to a real finger drag");
        // IdleSync does not wait for kinetic scrolling. Capture row coordinates only
        // after the physical gesture's fling has stopped, including on fast devices.
        awaitStableListScroll();
        runOnMainSync(() -> {
            View row = resultRow(prefix);
            ((NestedScrollView) current.get().findViewById(R.id.sheet_body)).scrollTo(0, row.getTop());
        });
        waitForIdleSync();
        awaitStableListScroll();
        AtomicReference<float[]> point = new AtomicReference<>();
        runOnMainSync(() -> {
            android.graphics.Rect seen = new android.graphics.Rect();
            View row = resultRow(prefix);
            if (!row.getGlobalVisibleRect(seen) || seen.height() < row.getHeight()) {
                throw new AssertionError("List target is not fully visible: " + prefix);
            }
            // Avoid the trailing remove icon in the interest tab.
            point.set(new float[]{seen.left + seen.width() * .35f, seen.exactCenterY()});
        });
        int oldScroll = scrollY();
        tap(point.get()[0], point.get()[1]);
        // Near the outer map edges the camera is correctly constrained, so an item
        // need only be visible, rather than exactly at the viewport centre.
        await(() -> {
            float[] v = map().viewport(), c = map().saveCamera();
            float width = v[2] - v[0], height = v[3] - v[1];
            float scale = c[2] * Math.min(width / 2080, height / 1440);
            float px = v[0] + width / 2 + (object.bounds.centerX() - c[0]) * scale;
            float py = v[1] + height / 2 + (object.bounds.centerY() - c[1]) * scale;
            return object.id.equals(model().current().selectedId())
                    && px >= v[0] && px <= v[2] && py >= v[1] && py <= v[3];
        });
        awaitStableSheetGeometry();
        AtomicReference<String> issue = new AtomicReference<>();
        runOnMainSync(() -> {
            NestedScrollView scroll = current.get().findViewById(R.id.sheet_body);
            View content = scroll.getChildAt(0);
            ViewGroup.MarginLayoutParams margins = (ViewGroup.MarginLayoutParams) content.getLayoutParams();
            int maxScroll = Math.max(0, content.getHeight() + margins.topMargin + margins.bottomMargin
                    - (scroll.getHeight() - scroll.getPaddingTop() - scroll.getPaddingBottom()));
            int expected = Math.min(oldScroll, maxScroll), actual = scroll.getScrollY();
            View row = resultRow(prefix);
            android.graphics.Rect seen = new android.graphics.Rect();
            boolean rowVisible = row.getGlobalVisibleRect(seen)
                    && seen.height() >= row.getHeight() && seen.width() >= row.getWidth();
            String buttonIssue = headerButtonTextIssue();
            if (Math.abs(actual - expected) >= 3 || !rowVisible || buttonIssue != null) {
                issue.set("row=" + prefix + " oldScroll=" + oldScroll + " maxAfter=" + maxScroll
                        + " expected=" + expected + " actual=" + actual + " rowFullyVisible=" + rowVisible
                        + (buttonIssue == null ? "" : " button=" + buttonIssue));
            }
        });
        check(issue.get() == null, "real list-row selection preserves valid scroll, visible row and complete actions: "
                + issue.get());
    }

    /** Visible bounds alone miss TextView clipping a second line or an unwrapped last word. */
    private String headerButtonTextIssue() {
        for (int id : new int[]{R.id.btn_secondary, R.id.btn_primary}) {
            TextView button = current.get().findViewById(id);
            if (!button.isShown()) continue;
            android.text.Layout layout = button.getLayout();
            android.graphics.Rect visible = new android.graphics.Rect();
            boolean onScreen = button.getGlobalVisibleRect(visible);
            if (!onScreen || visible.width() + 1 < button.getWidth()
                    || visible.height() + 1 < button.getHeight()) {
                int[] location = new int[2];
                button.getLocationOnScreen(location);
                return button.getText() + " is partly off screen: visible=" + visible.toShortString()
                        + " visibleSize=" + visible.width() + "x" + visible.height()
                        + " buttonSize=" + button.getWidth() + "x" + button.getHeight()
                        + " location=" + java.util.Arrays.toString(location)
                        + " translation=" + button.getTranslationX() + "," + button.getTranslationY()
                        + " sheetState=" + sheetStateOnMain()
                        + " layoutRequested=" + button.isLayoutRequested();
            }
            int availableHeight = button.getHeight() - button.getCompoundPaddingTop() - button.getCompoundPaddingBottom();
            if (layout == null || layout.getLineCount() == 0) return button.getText() + " has no text layout";
            int lines = layout.getLineCount();
            if (lines > button.getMaxLines() || layout.getHeight() > availableHeight + 1
                    || layout.getLineEnd(lines - 1) < layout.getText().length()) {
                return button.getText() + " has clipped lines: actual=" + lines + " max=" + button.getMaxLines()
                        + " layoutHeight=" + layout.getHeight() + " available=" + availableHeight;
            }
            for (int line = 0; line < lines; line++) {
                if (layout.getEllipsisCount(line) > 0 || layout.getLineLeft(line) < -1
                        || layout.getLineRight(line) > layout.getWidth() + 1) {
                    return button.getText() + " is ellipsized or clipped on line " + line;
                }
            }
        }
        return null;
    }

    /** Waits for kinetic scrolling before using a row's on-screen coordinates. */
    private void awaitStableListScroll() {
        long deadline = SystemClock.uptimeMillis() + 6000;
        int previous = Integer.MIN_VALUE, unchanged = 0;
        while (SystemClock.uptimeMillis() < deadline) {
            waitForIdleSync();
            int currentScroll = scrollY();
            unchanged = currentScroll == previous ? unchanged + 1 : 0;
            if (unchanged >= 3) return;
            previous = currentScroll;
            SystemClock.sleep(70);
        }
        throw new AssertionError("List did not stop scrolling before the row tap");
    }

    /** Selection can add a session tag/action and schedule another sheet layout after rendering. */
    private void awaitStableSheetGeometry() {
        long deadline = SystemClock.uptimeMillis() + 3000;
        String previous = null;
        int unchanged = 0;
        while (SystemClock.uptimeMillis() < deadline) {
            waitForIdleSync();
            AtomicReference<String> geometry = new AtomicReference<>();
            runOnMainSync(() -> {
                StringBuilder value = new StringBuilder();
                for (int id : new int[]{R.id.sheet, R.id.sheet_header, R.id.sheet_body,
                        R.id.sheet_body_content, R.id.btn_secondary, R.id.btn_primary}) {
                    View view = current.get().findViewById(id);
                    if (view.getVisibility() == View.GONE) {
                        value.append(id).append(":gone;");
                        continue;
                    }
                    if (view.isLayoutRequested()) return;
                    int[] at = new int[2];
                    view.getLocationOnScreen(at);
                    value.append(id).append(':').append(at[0]).append(',').append(at[1])
                            .append(',').append(view.getWidth()).append(',').append(view.getHeight()).append(';');
                }
                if (sheetStateOnMain() == BottomSheetBehavior.STATE_EXPANDED
                        || sheetStateOnMain() == BottomSheetBehavior.STATE_COLLAPSED) geometry.set(value.toString());
            });
            String now = geometry.get();
            unchanged = now != null && now.equals(previous) ? unchanged + 1 : 0;
            if (unchanged >= 2) return;
            previous = now;
            SystemClock.sleep(60);
        }
        throw new AssertionError("Sheet geometry did not settle after selection; last=" + previous);
    }

    private float[] worldAt(float x, float y) {
        float[] f = frame(), c = camera();
        float scale = c[2] * Math.min(f[2] / 2080, f[3] / 1440);
        return new float[]{c[0] + (x - f[0] - f[2] / 2) / scale,
                c[1] + (y - f[1] - f[3] / 2) / scale};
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
        if (overlay != null) mark("rot_start");
        // Rotate the device display, as a user would; do not request an Activity orientation lock.
        getUiAutomation().setRotation(expected == Configuration.ORIENTATION_PORTRAIT
                ? android.app.UiAutomation.ROTATION_FREEZE_0 : android.app.UiAutomation.ROTATION_FREEZE_90);
        await(() -> current.get().getResources().getConfiguration().orientation == expected
                && (oldOrientation == expected || current.get() != previous)
                && map() != null && map().getWidth() > 0);
        SystemClock.sleep(400);
        waitForIdleSync();
        if (overlay != null) {
            attachOverlay();
            mark(expected == Configuration.ORIENTATION_PORTRAIT ? "rot_end_portrait" : "rot_end_landscape");
        }
    }

    // ---- suite=demo: the scripted walkthrough recorded for the demo video ----
    // Gestures are paced like a person's and fingers are drawn by DemoTouchOverlay.
    // Scene marks (uptime ms) are written to demo-marks.txt for the editing script.

    private DemoTouchOverlay overlay;
    private final StringBuilder marks = new StringBuilder();

    private void runDemo(ConferenceData data) throws java.io.IOException {
        overlay = new DemoTouchOverlay(current.get().getResources().getDisplayMetrics().density);
        attachOverlay();
        pause(1200);
        // A short black frame lets the editor align these marks with the recording.
        overlay.setFlash(true);
        pause(80);
        mark("sync");
        SystemClock.sleep(700);
        overlay.setFlash(false);
        pause(2500);

        mark("pinch_pan");
        pause(1200);
        float[] f = frame(), b = screenOf(data.object("B-17"));
        pinchAt(b[0], b[1], f[2] * .24f, f[2] * .46f, 1500);
        pause(1300);
        f = frame();
        float cx = f[0] + f[2] / 2, cy = f[1] + f[3] / 2;
        glide(cx + f[2] * .22f, cy + f[3] * .05f, cx - f[2] * .20f, cy - f[3] * .08f, 1200);
        pause(900);
        glide(cx - f[2] * .22f, cy - f[3] * .05f, cx + f[2] * .24f, cy + f[3] * .12f, 1200);
        pause(900);
        pinchAt(cx, cy, f[2] * .24f, f[2] * .46f, 1400);
        pause(2400);
        pinchAt(cx, cy, f[2] * .46f, f[2] * .26f, 1300);
        pause(1000);
        tapId(R.id.fab_zoom_in);
        pause(1100);
        tapId(R.id.fab_zoom_out);
        pause(1100);
        tapDescription("Toàn cảnh");
        awaitFit();
        pause(1500);

        mark("select");
        pause(1000);
        tapMapObject(data.object("H1"));
        awaitText("H1 · Hội trường 1");
        pause(2600);
        tapMapObject(data.object("H1"));
        awaitText("Khám phá hội nghị");
        pause(1500);
        f = frame();
        b = screenOf(data.object("B-17"));
        pinchAt(b[0], b[1], f[2] * .24f, f[2] * .46f, 1300);
        pause(1200);
        tapMapObject(data.object("B-17"));
        awaitStarting("B-17 · UniBridge");
        pause(2800);
        tapMapObject(data.object("B-17"));
        awaitText("Khám phá hội nghị");
        pause(1300);
        tapMapObject(data.object("B-22"));
        awaitStarting("B-22 · ");
        pause(2500);

        mark("search_filter");
        pause(800);
        tapId(R.id.search);
        pause(700);
        typeSearch("dich may");
        awaitStarting("Đang lọc: “dich may” — 42 kết quả");
        hideKeyboard();
        pause(1400);
        tapDescription("Toàn cảnh");
        awaitFit();
        pause(3000);
        tapId(R.id.filter_clear);
        pause(1400);
        tapText("Khu");
        pause(1000);
        tapText("Khu B");
        awaitStarting("Đang lọc: Khu B — 45 kết quả");
        pause(2400);
        tapText("Tình trạng");
        pause(1000);
        tapText("Không có phiên");
        awaitStarting("Không có kết quả cho Khu B · Không có phiên");
        pause(2600);
        tapText("Không có phiên");
        awaitStarting("Đang lọc: Khu B — 45 kết quả");
        pause(1600);

        mark("sheet");
        pause(800);
        float handleX = viewEdge(R.id.sheet, 0) + viewWidth(R.id.sheet) / 2f, top = sheetTop();
        glide(handleX, top + 18, handleX, top - f[3] * .55f, 900);
        await(() -> sheetStateOnMain() == BottomSheetBehavior.STATE_EXPANDED);
        pause(1500);
        tapText("Kết quả · 45");
        await(() -> selectedTabOnMain() == 2);
        pause(1800);
        float listTop = viewEdge(R.id.sheet_body, 1) + 60;
        float listBottom = viewEdge(R.id.sheet, 1) + viewHeight(R.id.sheet) - 80;
        glide(handleX, listBottom, handleX, listTop, 1000);
        pause(1300);
        runOnMainSync(() -> ((NestedScrollView) current.get().findViewById(R.id.sheet_body))
                .smoothScrollTo(0, resultRow("B-17 · ").getTop()));
        pause(1300);
        tapRow("B-17 · ");
        awaitStarting("B-17 · UniBridge");
        pause(2600);

        mark("sync_state");
        pause(600);
        tapId(R.id.btn_secondary);
        awaitText("Quan tâm · 1");
        pause(2000);
        tapId(R.id.btn_primary);
        awaitText("Xác nhận đăng ký P-B?");
        pause(2200);
        tapText("Xác nhận");
        awaitText("✓ Đã đăng ký P-B · 65/80");
        pause(2400);
        tapText("Quan tâm · 1");
        await(() -> selectedTabOnMain() == 1);
        pause(2600);
        tapRow("B-17 · UniBridge");
        pause(2000);
        top = sheetTop();
        glide(handleX, top + 18, handleX, top + f[3] * .55f, 900);
        await(() -> sheetStateOnMain() == BottomSheetBehavior.STATE_COLLAPSED);
        pause(1200);
        tapMapObject(firstVisible(data, "B-18", "B-16", "B-10", "B-24", "B-11", "B-03"));
        awaitText("✓ Đã đăng ký P-B (từ B-17)");
        pause(2800);

        mark("reset");
        pause(600);
        f = frame();
        cx = f[0] + f[2] / 2;
        cy = f[1] + f[3] / 2;
        pinchAt(cx, cy, f[2] * .24f, f[2] * .42f, 1100);
        pause(500);
        glide(cx - f[2] * .25f, cy - f[3] * .10f, cx + f[2] * .20f, cy + f[3] * .15f, 1000);
        pause(1200);
        tapDescription("Toàn cảnh");
        awaitFit();
        pause(3200);

        mark("rotate");
        pause(1000);
        rotate(Configuration.ORIENTATION_LANDSCAPE);
        pause(3500);
        f = frame();
        b = screenOf(data.object("B-22"));
        pinchAt(b[0], b[1], f[2] * .20f, f[2] * .36f, 1300);
        pause(1000);
        tapMapObject(data.object("B-22"));
        awaitStarting("B-22 · ");
        pause(2600);
        rotate(Configuration.ORIENTATION_PORTRAIT);
        pause(3500);
        mark("end");
        pause(1500);

        java.io.File file = new java.io.File(getTargetContext().getExternalFilesDir(null), "demo-marks.txt");
        try (java.io.FileWriter writer = new java.io.FileWriter(file)) { writer.write(marks.toString()); }
        overlay = null;
    }

    private void mark(String name) { marks.append(name).append(' ').append(SystemClock.uptimeMillis()).append('\n'); }

    private void pause(long ms) { waitForIdleSync(); SystemClock.sleep(ms); }

    private void attachOverlay() {
        runOnMainSync(() -> overlay.attach(root()));
        waitForIdleSync();
    }

    private int selectedTabOnMain() {
        return ((TabLayout) current.get().findViewById(R.id.sheet_tabs)).getSelectedTabPosition();
    }

    private void awaitFit() { await(() -> Math.abs(map().saveCamera()[2] - 1) < .005f); }
    private void awaitText(String value) { await(() -> findText(value::equals) != null); }
    private void awaitStarting(String value) { await(() -> findText(text -> text.startsWith(value)) != null); }

    private int viewWidth(int id) {
        AtomicReference<Integer> result = new AtomicReference<>();
        runOnMainSync(() -> result.set(current.get().findViewById(id).getWidth()));
        return result.get();
    }

    /** Same world → screen mapping as tapObject, returned instead of tapped. */
    private float[] screenOf(MapObject object) {
        float[] f = frame(), c = camera();
        float scale = c[2] * Math.min(f[2] / 2080, f[3] / 1440);
        return new float[]{f[0] + f[2] / 2 + (object.bounds.centerX() - c[0]) * scale,
                f[1] + f[3] / 2 + (object.bounds.centerY() - c[1]) * scale};
    }

    /** Another board of the same poster session that is inside the visible viewport. */
    private MapObject firstVisible(ConferenceData data, String... ids) {
        float[] f = frame();
        for (String id : ids) {
            float[] p = screenOf(data.object(id));
            if (p[0] > f[0] + 30 && p[0] < f[0] + f[2] - 30 && p[1] > f[1] + 30 && p[1] < f[1] + f[3] - 30) {
                return data.object(id);
            }
        }
        throw new AssertionError("No same-session board visible");
    }

    private void tapMapObject(MapObject object) {
        float[] f = frame(), p = screenOf(object);
        if (p[0] < f[0] || p[0] > f[0] + f[2] || p[1] < f[1] || p[1] > f[1] + f[3]) {
            throw new AssertionError("Demo target outside viewport: " + object.id);
        }
        tapAt(p[0], p[1]);
    }

    private void tapAt(float x, float y) {
        long now = SystemClock.uptimeMillis();
        pointer(now, now, MotionEvent.ACTION_DOWN, new float[]{x}, new float[]{y});
        SystemClock.sleep(110);
        pointer(now, SystemClock.uptimeMillis(), MotionEvent.ACTION_UP, new float[]{x}, new float[]{y});
        pause(250);
    }

    /** Taps the on-screen centre of the first visible view that passes the test. */
    private void tapWhere(ViewTest test, String label) {
        AtomicReference<float[]> point = new AtomicReference<>();
        runOnMainSync(() -> {
            View view = find(root(), test);
            android.graphics.Rect seen = new android.graphics.Rect();
            if (view == null || !view.getGlobalVisibleRect(seen)) throw new AssertionError("Demo target missing: " + label);
            point.set(new float[]{seen.exactCenterX(), seen.exactCenterY()});
        });
        tapAt(point.get()[0], point.get()[1]);
    }

    private void tapId(int id) { tapWhere(view -> view.getId() == id, "id " + id); }

    private void tapText(String value) {
        tapWhere(view -> view instanceof TextView && value.equals(((TextView) view).getText().toString()), value);
    }

    private void tapDescription(String value) {
        tapWhere(view -> value.contentEquals(view.getContentDescription() == null ? "" : view.getContentDescription()), value);
    }

    /** List rows: tap left of centre to stay clear of the trailing remove icon. */
    private void tapRow(String prefix) {
        AtomicReference<float[]> point = new AtomicReference<>();
        runOnMainSync(() -> {
            android.graphics.Rect seen = new android.graphics.Rect();
            if (!resultRow(prefix).getGlobalVisibleRect(seen)) throw new AssertionError("Row off screen: " + prefix);
            point.set(new float[]{seen.left + seen.width() * .35f, seen.exactCenterY()});
        });
        tapAt(point.get()[0], point.get()[1]);
    }

    private void typeSearch(String value) {
        for (int i = 1; i <= value.length(); i++) {
            String prefix = value.substring(0, i);
            runOnMainSync(() -> {
                android.widget.EditText search = current.get().findViewById(R.id.search);
                search.setText(prefix);
                search.setSelection(prefix.length());
            });
            SystemClock.sleep(150);
        }
        waitForIdleSync();
    }

    private void hideKeyboard() {
        runOnMainSync(() -> {
            View search = current.get().findViewById(R.id.search);
            ((android.view.inputmethod.InputMethodManager) current.get()
                    .getSystemService(android.content.Context.INPUT_METHOD_SERVICE))
                    .hideSoftInputFromWindow(search.getWindowToken(), 0);
            search.clearFocus();
        });
        waitForIdleSync();
    }

    private static float ease(float t) { return t * t * (3 - 2 * t); }

    /** One finger, eased so the recording reads like a deliberate swipe rather than a fling. */
    private void glide(float sx, float sy, float ex, float ey, long ms) {
        mark("g+" + (ms + 180));
        long down = SystemClock.uptimeMillis();
        pointer(down, down, MotionEvent.ACTION_DOWN, new float[]{sx}, new float[]{sy});
        SystemClock.sleep(90);
        int steps = Math.max(8, (int) (ms / 16));
        for (int i = 1; i <= steps; i++) {
            SystemClock.sleep(16);
            float t = ease(i / (float) steps);
            pointer(down, SystemClock.uptimeMillis(), MotionEvent.ACTION_MOVE,
                    new float[]{sx + (ex - sx) * t}, new float[]{sy + (ey - sy) * t});
        }
        SystemClock.sleep(90);
        pointer(down, SystemClock.uptimeMillis(), MotionEvent.ACTION_UP, new float[]{ex}, new float[]{ey});
        waitForIdleSync();
        mark("g-");
    }

    /** Two fingers on a diagonal around (x, y); the centre is clamped so both stay on the map.
     *  Spreads are half the finger distance and must exceed half the system minimum scaling span. */
    private void pinchAt(float x, float y, float fromSpread, float toSpread, long ms) {
        float[] f = frame();
        float reach = Math.max(fromSpread, toSpread);
        float dx = .87f, dy = .5f, margin = 24;
        x = Math.max(f[0] + reach * dx + margin, Math.min(f[0] + f[2] - reach * dx - margin, x));
        y = Math.max(f[1] + reach * dy + margin, Math.min(f[1] + f[3] - reach * dy - margin, y));
        mark("g+" + (ms + 190));
        long down = SystemClock.uptimeMillis();
        pointer(down, down, MotionEvent.ACTION_DOWN, new float[]{x - fromSpread * dx}, new float[]{y + fromSpread * dy});
        SystemClock.sleep(60);
        pointer(down, SystemClock.uptimeMillis(), MotionEvent.ACTION_POINTER_DOWN | (1 << MotionEvent.ACTION_POINTER_INDEX_SHIFT),
                new float[]{x - fromSpread * dx, x + fromSpread * dx}, new float[]{y + fromSpread * dy, y - fromSpread * dy});
        int steps = Math.max(8, (int) (ms / 16));
        float s = fromSpread;
        for (int i = 1; i <= steps; i++) {
            SystemClock.sleep(16);
            s = fromSpread + (toSpread - fromSpread) * ease(i / (float) steps);
            pointer(down, SystemClock.uptimeMillis(), MotionEvent.ACTION_MOVE,
                    new float[]{x - s * dx, x + s * dx}, new float[]{y + s * dy, y - s * dy});
        }
        SystemClock.sleep(90);
        pointer(down, SystemClock.uptimeMillis(), MotionEvent.ACTION_POINTER_UP | (1 << MotionEvent.ACTION_POINTER_INDEX_SHIFT),
                new float[]{x - s * dx, x + s * dx}, new float[]{y + s * dy, y - s * dy});
        SystemClock.sleep(40);
        pointer(down, SystemClock.uptimeMillis(), MotionEvent.ACTION_UP, new float[]{x - s * dx}, new float[]{y + s * dy});
        waitForIdleSync();
        mark("g-");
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
        // Snackbar replacements are queued; fast devices can reach Undo before it is attached.
        await(() -> findText(match) != null);
        AtomicReference<Boolean> clicked = new AtomicReference<>(false);
        runOnMainSync(() -> {
            View view = findText(match);
            if (view == null) return;
            while (!view.isClickable() && view.getParent() instanceof View) view = (View) view.getParent();
            clicked.set(view.performClick());
        });
        if (!clicked.get()) throw new AssertionError("Text is no longer clickable: " + label);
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
        if (overlay != null) overlay.onPointer(action, xs, ys);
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
