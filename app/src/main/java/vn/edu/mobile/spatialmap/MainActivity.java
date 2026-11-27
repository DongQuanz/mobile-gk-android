package vn.edu.mobile.spatialmap;

import android.app.Activity;
import android.content.res.Configuration;
import android.graphics.Insets;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Gravity;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.PopupWindow;

import vn.edu.mobile.spatialmap.map.ConferenceMapView;
import vn.edu.mobile.spatialmap.model.ConferenceData;
import vn.edu.mobile.spatialmap.model.MapObject;
import vn.edu.mobile.spatialmap.model.PosterPresentation;
import vn.edu.mobile.spatialmap.model.Session;

/** Hosts map interaction; selection is owned here rather than by the renderer. */
public class MainActivity extends Activity {
    private static final int INK = 0xff10293b;
    private static final int MUTED = 0xff5b6b78;
    private final ConferenceData data = ConferenceData.createDemo();
    private ConferenceMapView map;
    private LinearLayout details;
    private ScrollView detailScroll;
    private String selectedId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        View root = findViewById(R.id.root);
        root.setOnApplyWindowInsetsListener((view, windowInsets) -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                Insets insets = windowInsets.getInsets(
                        WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                view.setPadding(insets.left, insets.top, insets.right, insets.bottom);
            } else {
                view.setPadding(windowInsets.getSystemWindowInsetLeft(), windowInsets.getSystemWindowInsetTop(),
                        windowInsets.getSystemWindowInsetRight(), windowInsets.getSystemWindowInsetBottom());
            }
            return windowInsets;
        });
        root.requestApplyInsets();
        if (savedInstanceState != null) selectedId = savedInstanceState.getString("selectedObjectId");
        if (data.object(selectedId) == null) selectedId = null;
        LinearLayout content = findViewById(R.id.content_area);
        boolean landscape = getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
        content.setOrientation(landscape ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
        LinearLayout mapArea = new LinearLayout(this);
        mapArea.setOrientation(LinearLayout.VERTICAL);
        content.addView(mapArea, landscape
                ? new LinearLayout.LayoutParams(0, -1, 1) : new LinearLayout.LayoutParams(-1, 0, 1));
        map = new ConferenceMapView(this, data);
        mapArea.addView(map, new LinearLayout.LayoutParams(-1, 0, 1));
        map.setListener(this::selectObject);
        map.setSelectedId(selectedId);
        if (savedInstanceState != null) map.restoreCamera(savedInstanceState.getFloatArray("camera"));

        LinearLayout tools = new LinearLayout(this);
        tools.setGravity(Gravity.CENTER_VERTICAL);
        tools.setPadding(dp(8), 0, dp(8), 0);
        tools.setBackgroundColor(0xffffffff);
        mapArea.addView(tools, new LinearLayout.LayoutParams(-1, dp(52)));
        tools.addView(button(getString(R.string.reset_view), map::resetView),
                new LinearLayout.LayoutParams(0, dp(48), 1));
        Button minus = button("−", () -> map.zoomBy(1 / 1.4f));
        minus.setContentDescription(getString(R.string.zoom_out));
        tools.addView(minus, new LinearLayout.LayoutParams(dp(48), dp(48)));
        Button plus = button("+", () -> map.zoomBy(1.4f));
        plus.setContentDescription(getString(R.string.zoom_in));
        tools.addView(plus, new LinearLayout.LayoutParams(dp(48), dp(48)));
        Button legend = button(getString(R.string.legend), () -> { });
        legend.setOnClickListener(this::showLegend);
        tools.addView(legend, new LinearLayout.LayoutParams(0, dp(48), 1));

        detailScroll = new ScrollView(this);
        detailScroll.setFillViewport(true);
        detailScroll.setBackgroundColor(0xffffffff);
        int panelWidth = Math.min(dp(340), (int) (getResources().getDisplayMetrics().widthPixels * .42f));
        int usableHeight = getResources().getDisplayMetrics().heightPixels - dp(124);
        int panelHeight = Math.max(dp(88), Math.min(dp(174), usableHeight - dp(212)));
        content.addView(detailScroll, new LinearLayout.LayoutParams(landscape ? panelWidth : -1,
                landscape ? -1 : panelHeight));
        details = new LinearLayout(this);
        details.setOrientation(LinearLayout.VERTICAL);
        details.setPadding(dp(20), dp(16), dp(20), dp(20));
        detailScroll.addView(details);
        renderDetails();
    }

    private void selectObject(String id) {
        selectedId = id;
        map.setSelectedId(id);
        renderDetails();
    }

    private void renderDetails() {
        details.removeAllViews();
        MapObject object = data.object(selectedId);
        if (object == null) {
            addText(getString(R.string.explore_title), 20, INK, true);
            addText(getString(R.string.explore_hint), 14, MUTED, false);
            addText(getString(R.string.open_sessions), 12, 0xff0f8f84, false);
        } else {
            addText(getString(R.string.object_heading, object.code, object.name), 18, INK, true);
            Session session = data.session(object.sessionId);
            PosterPresentation poster = data.poster(object.posterId);
            if (session == null) {
                addText(getString(R.string.no_session), 14, MUTED, false);
            } else {
                addText(getString(session.status == Session.Status.OPEN ? R.string.session_open
                        : session.status == Session.Status.FULL ? R.string.session_full : R.string.session_closed),
                        13, session.status == Session.Status.OPEN ? 0xff0f8f84 : MUTED, true);
                addText(poster == null ? session.title : poster.title, 16, INK, true);
                addText(getString(R.string.session_info, session.id, session.startTime, session.endTime,
                        session.attendees, session.capacity), 12, MUTED, false);
                if (poster != null) {
                    addText(getString(R.string.poster_byline, poster.authors, poster.affiliation), 14, MUTED, false);
                    addText(poster.abstractText, 14, INK, false);
                } else {
                    addText(session.speaker, 14, MUTED, false);
                    addText(session.topic, 14, MUTED, false);
                }
            }
            details.addView(button(getString(R.string.focus_object), () -> map.focusObject(object)));
            details.addView(button(getString(R.string.clear_selection), () -> selectObject(null)));
        }
        detailScroll.scrollTo(0, 0);
    }

    private void addText(String value, int size, int color, boolean bold) {
        TextView label = new TextView(this);
        label.setText(value);
        label.setTextSize(size);
        label.setTextColor(color);
        label.setPadding(0, 0, 0, dp(8));
        if (bold) label.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL));
        details.addView(label);
    }

    private Button button(String title, Runnable action) {
        Button result = new Button(this);
        result.setText(title);
        result.setTextSize(12);
        result.setAllCaps(false);
        result.setTextColor(0xff0f8f84);
        result.setPadding(dp(4), 0, dp(4), 0);
        result.setMinWidth(0);
        result.setMinimumWidth(0);
        result.setMinHeight(dp(48));
        result.setMinimumHeight(dp(48));
        GradientDrawable background = new GradientDrawable();
        background.setColor(0xfff0f7f6);
        background.setCornerRadius(dp(10));
        result.setBackground(new android.graphics.drawable.RippleDrawable(
                android.content.res.ColorStateList.valueOf(0x250f8f84), background, null));
        result.setOnClickListener(view -> action.run());
        return result;
    }

    private int dp(float value) { return Math.round(value * getResources().getDisplayMetrics().density); }

    private void showLegend(View anchor) {
        TextView legend = new TextView(this);
        legend.setText(R.string.legend_details);
        legend.setTextSize(13);
        legend.setTextColor(INK);
        legend.setPadding(dp(16), dp(12), dp(16), dp(12));
        legend.setBackgroundColor(0xffffffff);
        PopupWindow popup = new PopupWindow(legend, Math.min(dp(260), map.getWidth()), -2, true);
        popup.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(0xffffffff));
        popup.setElevation(dp(8));
        popup.setOutsideTouchable(true);
        popup.showAsDropDown(anchor, 0, 0, Gravity.END);
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putString("selectedObjectId", selectedId);
        state.putFloatArray("camera", map.saveCamera());
    }
}
