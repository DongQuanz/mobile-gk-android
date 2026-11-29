package vn.edu.mobile.spatialmap;

import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Insets;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.style.ForegroundColorSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.content.ContextCompat;
import androidx.core.widget.NestedScrollView;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import vn.edu.mobile.spatialmap.map.ConferenceMapView;
import vn.edu.mobile.spatialmap.model.ConferenceData;
import vn.edu.mobile.spatialmap.model.MapObject;
import vn.edu.mobile.spatialmap.model.PosterPresentation;
import vn.edu.mobile.spatialmap.model.PosterZone;
import vn.edu.mobile.spatialmap.model.Session;
import vn.edu.mobile.spatialmap.state.ConferenceState;
import vn.edu.mobile.spatialmap.state.ConferenceState.Availability;
import vn.edu.mobile.spatialmap.state.MapFilter;

/**
 * Binds views to {@link MapViewModel}. Every user action is forwarded to the
 * ViewModel; every visible element is rendered from its single state.
 */
public class MainActivity extends AppCompatActivity {
    private MapViewModel model;
    private ConferenceState state;
    private ConferenceData data;
    private ConferenceMapView map;
    private BottomSheetBehavior<View> behavior;
    private boolean landscape, rendering, geometryPending;
    private int peek, sheetHeight, sheetWidth, topInset, legendBand;
    private String bodyKey;
    private MapFilter bodyFilter;

    private View coordinator, mapContainer, sheet, header, divider, fabs, fabZoomIn, fabZoomOut;
    private View filterStrip, optionsScroll, snackHost;
    private TextView legendChip, legendCard, stripText, headerTag, headerTitle, headerSubtitle, headerHint;
    private TextView search;
    private ChipGroup groupChips, optionChips;
    private TabLayout tabs;
    private View headerActions;
    private MaterialButton primary, secondary;
    private NestedScrollView bodyScroll;
    private LinearLayout body;
    private final List<Chip> groupChipViews = new ArrayList<>();
    private final OnBackPressedCallback back = new OnBackPressedCallback(false) {
        @Override public void handleOnBackPressed() { onBack(); }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        landscape = getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
        model = new ViewModelProvider(this).get(MapViewModel.class);
        state = model.current();
        data = state.data;
        bindViews();
        applySystemInsets(findViewById(R.id.root));

        map = new ConferenceMapView(this, state);
        ((FrameLayout) mapContainer).addView(map, 0, new FrameLayout.LayoutParams(-1, -1));
        map.setListener(model::select);

        findViewById(R.id.fab_reset).setOnClickListener(v -> map.resetView());
        fabZoomIn.setOnClickListener(v -> map.zoomBy(1.4f));
        fabZoomOut.setOnClickListener(v -> map.zoomBy(1 / 1.4f));
        legendChip.setText(compactLegend());
        legendChip.setOnClickListener(v -> toggleLegend());
        legendCard.setOnClickListener(v -> toggleLegend());
        findViewById(R.id.filter_clear).setOnClickListener(v -> model.clearFilter());

        setUpSearch();
        setUpFilterGroups();
        setUpTabs();
        setUpSheet();
        getOnBackPressedDispatcher().addCallback(this, back);

        coordinator.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, orr, ob) -> updateGeometry());
        model.state().observe(this, value -> render());
        restoreCameraAfterLayout(model.camera());
    }

    /** Restore against the final viewport, before drawing the recreated screen. */
    private void restoreCameraAfterLayout(float[] saved) {
        if (saved == null || saved.length != 3) return;
        coordinator.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            @Override public boolean onPreDraw() {
                // Geometry updates are posted from layout and can request another pass when
                // the sheet or filter strip wraps. An intermediate fit may clamp away zoom.
                if (geometryPending || coordinator.isLayoutRequested()
                        || map.getWidth() == 0 || map.getHeight() == 0) return false;
                coordinator.getViewTreeObserver().removeOnPreDrawListener(this);
                map.restoreCamera(saved);
                return true;
            }
        });
    }

    private void bindViews() {
        coordinator = findViewById(R.id.coordinator);
        mapContainer = findViewById(R.id.map_container);
        sheet = findViewById(R.id.sheet);
        header = findViewById(R.id.sheet_header);
        divider = findViewById(R.id.sheet_divider);
        fabs = findViewById(R.id.map_fabs);
        fabZoomIn = findViewById(R.id.fab_zoom_in);
        fabZoomOut = findViewById(R.id.fab_zoom_out);
        filterStrip = findViewById(R.id.filter_strip);
        optionsScroll = findViewById(R.id.filter_options_scroll);
        snackHost = findViewById(R.id.snack_host);
        legendChip = findViewById(R.id.legend_chip);
        legendCard = findViewById(R.id.legend_card);
        stripText = findViewById(R.id.filter_strip_text);
        headerTag = findViewById(R.id.header_tag);
        headerTitle = findViewById(R.id.header_title);
        headerSubtitle = findViewById(R.id.header_subtitle);
        headerHint = findViewById(R.id.header_hint);
        headerActions = findViewById(R.id.header_actions);
        search = findViewById(R.id.search);
        groupChips = findViewById(R.id.filter_groups);
        optionChips = findViewById(R.id.filter_options);
        tabs = findViewById(R.id.sheet_tabs);
        primary = findViewById(R.id.btn_primary);
        secondary = findViewById(R.id.btn_secondary);
        bodyScroll = findViewById(R.id.sheet_body);
        body = findViewById(R.id.sheet_body_content);
    }

    private void applySystemInsets(View root) {
        root.setOnApplyWindowInsetsListener((view, windowInsets) -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                Insets insets = windowInsets.getInsets(WindowInsets.Type.systemBars()
                        | WindowInsets.Type.displayCutout() | WindowInsets.Type.ime());
                view.setPadding(insets.left, insets.top, insets.right, insets.bottom);
                return WindowInsets.CONSUMED;
            }
            view.setPadding(windowInsets.getSystemWindowInsetLeft(), windowInsets.getSystemWindowInsetTop(),
                    windowInsets.getSystemWindowInsetRight(), windowInsets.getSystemWindowInsetBottom());
            return windowInsets.consumeSystemWindowInsets();
        });
        root.requestApplyInsets();
    }

    // ---- Setup ---------------------------------------------------------------------------

    private void setUpSearch() {
        search.setText(state.filter().query);
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
            @Override public void afterTextChanged(Editable s) {
                if (!rendering) model.setQuery(s.toString());
            }
        });
        search.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId != EditorInfo.IME_ACTION_SEARCH) return false;
            hideKeyboard();
            return true;
        });
    }

    private void setUpFilterGroups() {
        int[] labels = {R.string.group_type, R.string.group_zone, R.string.group_topic, R.string.group_status};
        for (MapFilter.Group group : MapFilter.Group.values()) {
            Chip chip = chip(getString(labels[group.ordinal()]), false);
            chip.setOnClickListener(v -> model.openFilterGroup(group));
            // The end chevron shows whether the group's options are open; it acts like the chip.
            chip.setCloseIconVisible(true);
            chip.setCloseIconSize(dp(18));
            chip.setCloseIconContentDescription(getString(labels[group.ordinal()]));
            chip.setOnCloseIconClickListener(v -> model.openFilterGroup(group));
            groupChips.addView(chip);
            groupChipViews.add(chip);
        }
        Chip interest = chip(getString(R.string.interest_only), true);
        interest.setChipIconResource(R.drawable.ic_bookmark);
        interest.setChipIconVisible(true);
        interest.setChipIconTint(ColorStateList.valueOf(color(R.color.interest)));
        interest.setOnClickListener(v -> model.setInterestOnly(!state.filter().interestOnly));
        groupChips.addView(interest);
        groupChipViews.add(interest);
    }

    private void setUpTabs() {
        addSheetTab(R.string.tab_details);
        addSheetTab(R.string.tab_interests);
        // Dynamic labels are measured after selection/restoration. Keep the selected tab
        // in view once the final widths are known, especially in the narrow landscape sheet.
        tabs.getViewTreeObserver().addOnGlobalLayoutListener(() -> {
            int selected = tabs.getSelectedTabPosition();
            if (selected >= 0) tabs.setScrollPosition(selected, 0, true);
        });
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab tab) {
                if (rendering) return;
                model.setTab(ConferenceState.Tab.values()[tab.getPosition()]);
                hideKeyboard();
                expandSheet();
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) { }
            @Override public void onTabReselected(TabLayout.Tab tab) {
                if (!rendering) { hideKeyboard(); expandSheet(); }
            }
        });
    }

    private void addSheetTab(int label) {
        // Own labels: TabLayout shrinks text that changes after the first measure.
        int[][] states = {{android.R.attr.state_selected}, {}};
        ColorStateList colors = new ColorStateList(states, new int[]{color(R.color.brand), color(R.color.muted)});
        TextView text = new TextView(this);
        text.setText(label);
        text.setGravity(Gravity.CENTER);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        text.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        text.setTextColor(colors);
        text.setMaxLines(1);
        tabs.addTab(tabs.newTab().setCustomView(text));
    }

    private void setUpSheet() {
        CoordinatorLayout.LayoutParams params = (CoordinatorLayout.LayoutParams) sheet.getLayoutParams();
        // Horizontal gravity only: the behavior offsets the sheet from the top edge itself,
        // so a BOTTOM gravity would push it below the screen by its own height.
        params.gravity = landscape ? Gravity.TOP | Gravity.END : Gravity.TOP;
        behavior = new BottomSheetBehavior<>();
        behavior.setHideable(false);
        behavior.setFitToContents(true);
        behavior.setPeekHeight(dp(160));
        params.setBehavior(behavior);
        sheet.setLayoutParams(params);
        behavior.setState(state.sheetExpanded() ? BottomSheetBehavior.STATE_EXPANDED
                : BottomSheetBehavior.STATE_COLLAPSED);
        behavior.addBottomSheetCallback(new BottomSheetBehavior.BottomSheetCallback() {
            @Override public void onStateChanged(@NonNull View view, int newState) {
                if (newState == BottomSheetBehavior.STATE_EXPANDED) model.setSheetExpanded(true);
                if (newState == BottomSheetBehavior.STATE_COLLAPSED) model.setSheetExpanded(false);
                if (newState == BottomSheetBehavior.STATE_EXPANDED || newState == BottomSheetBehavior.STATE_COLLAPSED) {
                    followSheet(newState == BottomSheetBehavior.STATE_EXPANDED ? 1 : 0);
                    updateBack();
                }
            }
            @Override public void onSlide(@NonNull View view, float offset) { followSheet(offset); }
        });
    }

    // ---- Geometry: effective viewport V and the sheet size per orientation ----------------

    private void updateGeometry() {
        int width = coordinator.getWidth(), height = coordinator.getHeight();
        int newPeek = divider.getBottom();
        if (width == 0 || height == 0 || newPeek <= 0) return;
        int mapTop = mapContainer.getTop() + ((View) mapContainer.getParent()).getTop();
        int newWidth = landscape ? Math.min(dp(360), width / 2) : width;
        int newHeight = landscape ? height - mapTop
                : (int) Math.min(height * .6f, height - mapTop - dp(160));
        newHeight = Math.max(newHeight, newPeek);
        // The filter strip is an overlay too: keep it out of V so fit never hides objects under it.
        int newTop = filterStrip.getVisibility() == View.VISIBLE && filterStrip.getHeight() > 0
                ? filterStrip.getBottom() : 0;
        // In landscape nothing else covers the bottom edge, so V also stops above the legend.
        int newLegend = landscape ? legendChip.getHeight() + dp(16) : 0;
        if (newPeek == peek && newWidth == sheetWidth && newHeight == sheetHeight && newTop == topInset
                && newLegend == legendBand) return;
        peek = newPeek;
        sheetWidth = newWidth;
        sheetHeight = newHeight;
        topInset = newTop;
        legendBand = newLegend;
        // Changing layout params inside a layout pass must be deferred.
        if (!geometryPending) {
            geometryPending = true;
            coordinator.post(() -> {
                geometryPending = false;
                applyGeometry();
            });
        }
    }

    private void applyGeometry() {
        ViewGroup.LayoutParams params = sheet.getLayoutParams();
        params.width = landscape ? sheetWidth : ViewGroup.LayoutParams.MATCH_PARENT;
        params.height = sheetHeight;
        sheet.setLayoutParams(params);
        behavior.setPeekHeight(peek);
        int right = landscape ? sheetWidth : 0, bottom = landscape ? 0 : peek;
        if (landscape) map.setViewportInsets(0, topInset, right, legendBand);
        margins(fabs, 0, dp(12) + right, dp(12) + bottom);
        // Legend wraps before reaching the floating buttons, even with large system text.
        int legendEnd = dp(12) + right + Math.max(fabs.getWidth(), dp(48)) + dp(8);
        margins(legendChip, dp(12), legendEnd, dp(12) + bottom);
        margins(legendCard, dp(12), legendEnd, dp(12) + bottom);
        margins(filterStrip, dp(8), dp(8) + right, -1);
        margins(snackHost, 0, right, bottom);
        followSheet(behavior.getState() == BottomSheetBehavior.STATE_EXPANDED ? 1 : 0);
    }

    private static void margins(View view, int start, int end, int bottom) {
        ViewGroup.MarginLayoutParams p = (ViewGroup.MarginLayoutParams) view.getLayoutParams();
        p.setMarginStart(start);
        p.setMarginEnd(end);
        if (bottom >= 0) p.bottomMargin = bottom;
        view.setLayoutParams(p);
    }

    /** In portrait, floating controls ride on the sheet edge; zoom and legend hide when it is open. */
    private void followSheet(float offset) {
        if (landscape) return;
        float fraction = Math.max(0, Math.min(1, offset));
        float covered = fraction * (sheetHeight - peek);
        map.setViewportInsets(0, topInset, 0, peek + covered);
        fabs.setTranslationY(-covered);
        float alpha = Math.max(0, 1 - offset * 2.5f);
        for (View view : new View[]{fabZoomIn, fabZoomOut, legendChip}) {
            view.setAlpha(alpha);
            view.setVisibility(alpha <= 0 ? View.INVISIBLE : View.VISIBLE);
        }
        if (offset > .3f) legendCard.setVisibility(View.GONE);
    }

    private void expandSheet() {
        if (behavior.getState() == BottomSheetBehavior.STATE_COLLAPSED) {
            behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
        }
    }

    // ---- Rendering -----------------------------------------------------------------------

    private void render() {
        rendering = true;
        try {
            map.refresh();
            renderFilters();
            renderStrip();
            renderTabs();
            renderHeader();
            renderBody();
            updateBack();
        } finally {
            rendering = false;
        }
    }

    private void renderFilters() {
        MapFilter filter = state.filter();
        if (!search.getText().toString().equals(filter.query)) search.setText(filter.query);
        MapFilter.Group open = state.openFilterGroup();
        for (MapFilter.Group group : MapFilter.Group.values()) {
            Chip chip = groupChipViews.get(group.ordinal());
            int count = filter.selected(group).size();
            String label = getString(new int[]{R.string.group_type, R.string.group_zone,
                    R.string.group_topic, R.string.group_status}[group.ordinal()]);
            chip.setText(count > 0 ? getString(R.string.group_count, label, count) : label);
            chip.setChecked(count > 0);
            chip.setCloseIconResource(group == open ? R.drawable.ic_expand_less : R.drawable.ic_expand_more);
            chip.setChipStrokeColor(group == open ? ColorStateList.valueOf(color(R.color.brand)) : chipStroke());
        }
        groupChipViews.get(groupChipViews.size() - 1).setChecked(filter.interestOnly);

        optionsScroll.setVisibility(open == null ? View.GONE : View.VISIBLE);
        optionChips.removeAllViews();
        if (open == null) return;
        for (String[] option : options(open)) {
            Chip chip = chip(option[1], true);
            chip.setChecked(filter.selected(open).contains(option[0]));
            chip.setOnClickListener(v -> model.toggleOption(open, option[0]));
            optionChips.addView(chip);
        }
    }

    /** Value / label pairs for each filter group. */
    private List<String[]> options(MapFilter.Group group) {
        List<String[]> result = new ArrayList<>();
        switch (group) {
            case TYPE:
                result.add(new String[]{MapObject.Type.HALL.name(), getString(R.string.type_hall)});
                result.add(new String[]{MapObject.Type.MEETING_ROOM.name(), getString(R.string.type_room)});
                result.add(new String[]{MapObject.Type.POSTER_BOARD.name(), getString(R.string.type_poster)});
                break;
            case ZONE:
                for (PosterZone zone : data.zones) result.add(new String[]{zone.id, getString(R.string.zone_option, zone.id)});
                break;
            case TOPIC:
                for (PosterZone zone : data.zones) result.add(new String[]{zone.topic, zone.topic});
                break;
            default:
                result.add(new String[]{Availability.OPEN.name(), getString(R.string.status_open)});
                result.add(new String[]{Availability.FULL.name(), getString(R.string.status_full)});
                result.add(new String[]{Availability.CLOSED.name(), getString(R.string.status_closed)});
                result.add(new String[]{Availability.NONE.name(), getString(R.string.status_none)});
        }
        return result;
    }

    private void renderStrip() {
        MapFilter filter = state.filter();
        filterStrip.setVisibility(filter.isActive() ? View.VISIBLE : View.GONE);
        if (!filter.isActive()) return;
        String description = describe(filter);
        int count = state.matchCount();
        if (count == 0) {
            filterStrip.setBackgroundResource(R.drawable.bg_overlay_warning);
            stripText.setTextColor(color(R.color.warning_ink));
            stripText.setText(getString(R.string.filter_empty, description));
        } else {
            filterStrip.setBackgroundResource(R.drawable.bg_overlay);
            stripText.setTextColor(color(R.color.ink));
            String text = getString(R.string.filter_active, description, count);
            int outside = state.interestsOutsideFilter();
            stripText.setText(outside > 0 ? getString(R.string.filter_outside, text, outside) : text);
        }
    }

    private String describe(MapFilter filter) {
        List<String> parts = new ArrayList<>();
        for (MapFilter.Group group : MapFilter.Group.values()) {
            List<String> labels = new ArrayList<>();
            for (String[] option : options(group)) {
                if (filter.selected(group).contains(option[0])) labels.add(option[1]);
            }
            if (!labels.isEmpty()) parts.add(TextUtils.join("/", labels));
        }
        if (filter.interestOnly) parts.add(getString(R.string.interest_only));
        if (!filter.normalizedQuery().isEmpty()) parts.add(getString(R.string.query_quoted, filter.query.trim()));
        return TextUtils.join(" · ", parts);
    }

    private void renderTabs() {
        int count = state.interests().size();
        TabLayout.Tab interests = tabs.getTabAt(1);
        if (interests != null && interests.getCustomView() instanceof TextView) {
            ((TextView) interests.getCustomView()).setText(count > 0
                    ? getString(R.string.tab_interests_count, count) : getString(R.string.tab_interests));
        }
        if (state.filter().isActive()) {
            if (tabs.getTabCount() == 2) addSheetTab(R.string.tab_results_count);
            TabLayout.Tab results = tabs.getTabAt(2);
            if (results != null && results.getCustomView() instanceof TextView) {
                ((TextView) results.getCustomView()).setText(getString(R.string.tab_results_count, state.matchCount()));
            }
        } else if (tabs.getTabCount() == 3) {
            tabs.removeTabAt(2);
        }
        int index = state.tab().ordinal();
        if (tabs.getSelectedTabPosition() != index) tabs.selectTab(tabs.getTabAt(index));
    }

    private void renderHeader() {
        MapObject object = state.selected();
        String pending = state.pendingSessionId();
        header.setBackgroundColor(pending != null ? color(R.color.brand_soft) : 0);
        renderTag(object == null ? null : data.session(object.sessionId));
        if (object == null) {
            headerTitle.setText(R.string.explore_title);
            headerSubtitle.setTextColor(color(R.color.muted));
            headerSubtitle.setText(getString(R.string.explore_summary, state.openSessionCount(),
                    state.interests().size(), state.registrations().size()));
            headerActions.setVisibility(View.GONE);
            headerHint.setVisibility(View.VISIBLE);
            headerHint.setText(R.string.header_hint);
            return;
        }
        headerActions.setVisibility(View.VISIBLE);
        headerHint.setVisibility(View.GONE);
        Session session = data.session(object.sessionId);
        if (pending != null && session != null) {
            headerTitle.setText(getString(R.string.confirm_title, session.id));
            headerSubtitle.setTextColor(color(R.color.ink));
            headerSubtitle.setText(getString(R.string.confirm_detail, session.startTime, session.endTime, place(object)));
            setButton(secondary, getString(R.string.cancel), 0, true, v -> model.cancelRegistration());
            setButton(primary, getString(R.string.confirm), R.drawable.ic_check, true, v -> confirmRegistration());
            stylePrimary(true);
            return;
        }
        PosterPresentation poster = data.poster(object.posterId);
        headerTitle.setText(getString(R.string.object_heading, object.code, poster != null ? poster.title : object.name));
        headerSubtitle.setText(statusLine(object));
        headerSubtitle.setTextColor(statusColor(object));
        boolean saved = state.isInterest(object.id);
        setButton(secondary, getString(saved ? R.string.btn_interest_saved : R.string.btn_interest_add),
                saved ? R.drawable.ic_bookmark : R.drawable.ic_bookmark_border, true,
                v -> model.toggleInterest(object.id));
        secondary.setIconTint(ColorStateList.valueOf(color(R.color.interest)));
        primary.setVisibility(session == null ? View.GONE : View.VISIBLE);
        if (session == null) return;
        switch (state.eligibility(session.id)) {
            case AVAILABLE:
                // The selected session is already named above. A short action stays readable
                // at large font sizes; accessibility still identifies the poster action.
                setButton(primary, getString(R.string.btn_register),
                        0, true, v -> model.requestRegistration());
                primary.setContentDescription(getString(poster != null
                        ? R.string.btn_register_poster : R.string.btn_register));
                stylePrimary(true);
                break;
            case REGISTERED:
                setButton(primary, getString(R.string.btn_unregister), 0, true, v -> unregister(session.id));
                stylePrimary(false);
                break;
            case FULL:
                setButton(primary, getString(R.string.btn_full, state.attendees(session), session.capacity), 0, false, null);
                stylePrimary(true);
                break;
            default:
                setButton(primary, getString(R.string.btn_closed), 0, false, null);
                stylePrimary(true);
        }
    }

    /** Coloured track tag, like the session codes printed in a conference programme. */
    private void renderTag(Session session) {
        int track = session == null ? -1 : trackOf(session.topic);
        headerTag.setVisibility(track < 0 ? View.GONE : View.VISIBLE);
        if (track < 0) return;
        headerTag.setText(session.title);
        headerTag.setBackgroundTintList(ColorStateList.valueOf(ConferenceMapView.TRACK[track]));
    }

    private int trackOf(String topic) {
        for (int i = 0; i < data.zones.size(); i++) if (data.zones.get(i).topic.equals(topic)) return i;
        return -1;
    }

    private String place(MapObject object) {
        return object.type == MapObject.Type.POSTER_BOARD ? data.zone(object.zoneId).name : object.name;
    }

    private String statusLine(MapObject object) {
        Session session = data.session(object.sessionId);
        String line;
        if (session == null) {
            line = getString(R.string.no_session);
        } else if (state.isRegistered(session.id)) {
            line = getString(R.string.subtitle_registered, session.id, state.attendees(session), session.capacity);
        } else {
            switch (state.availability(session.id)) {
                case OPEN:
                    line = getString(R.string.subtitle_open, session.id, state.attendees(session), session.capacity);
                    break;
                case FULL:
                    line = getString(R.string.subtitle_full, session.id, state.attendees(session), session.capacity);
                    break;
                default:
                    line = getString(R.string.subtitle_closed, session.id);
            }
        }
        return state.matches(object.id) ? line : getString(R.string.suffix_outside, line);
    }

    private int statusColor(MapObject object) {
        if (state.isRegistered(object.sessionId)) return color(R.color.ink);
        switch (state.availability(object.sessionId)) {
            case OPEN: return color(R.color.brand);
            case FULL: return color(R.color.full);
            default: return color(R.color.muted);
        }
    }

    private void renderBody() {
        String key = state.tab().name();
        if (state.tab() == ConferenceState.Tab.DETAILS) key += "/" + state.selectedId();
        int scrollY = bodyScroll.getScrollY();
        boolean resetScroll = !key.equals(bodyKey)
                || (state.tab() == ConferenceState.Tab.RESULTS && state.filter() != bodyFilter);
        body.removeAllViews();
        switch (state.tab()) {
            case DETAILS: renderDetails(); break;
            case INTERESTS: renderInterests(); break;
            case RESULTS: renderResults(); break;
        }
        // Rebuilding list children must not jump back to the top when a row is selected.
        bodyScroll.scrollTo(0, resetScroll ? 0 : scrollY);
        bodyKey = key;
        bodyFilter = state.filter();
    }

    private void renderDetails() {
        MapObject object = state.selected();
        if (object == null) {
            addText(body, getString(R.string.explore_hint), 14, R.color.muted, false);
            addText(body, getString(R.string.legend), 14, R.color.ink, true).setPadding(0, dp(8), 0, dp(4));
            addText(body, getString(R.string.legend_details), 13, R.color.ink, false);
            addText(body, getString(R.string.data_note), 12, R.color.muted, false).setPadding(0, dp(8), 0, 0);
            return;
        }
        if (!state.matches(object.id)) {
            LinearLayout note = new LinearLayout(this);
            note.setGravity(Gravity.CENTER_VERTICAL);
            note.setBackgroundResource(R.drawable.bg_overlay_warning);
            note.setPadding(dp(12), 0, 0, 0);
            TextView text = addText(note, getString(R.string.outside_note), 13, R.color.warning_ink, false);
            text.setPadding(0, 0, 0, 0);
            text.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1));
            note.addView(textButton(getString(R.string.clear_filter), v -> model.clearFilter()));
            body.addView(note, spaced(-1, -2, 12));
        }
        Session session = data.session(object.sessionId);
        PosterPresentation poster = data.poster(object.posterId);
        if (poster != null) {
            addText(body, poster.title, 17, R.color.ink, true);
            addText(body, getString(R.string.poster_byline, poster.authors, poster.affiliation), 14, R.color.muted, false);
            addText(body, getString(R.string.poster_location, object.zoneId, object.code), 13, R.color.brand, true);
            addText(body, poster.abstractText, 14, R.color.ink, false);
            addText(body, getString(R.string.poster_source, poster.sourceId), 12, R.color.muted, false);
            View rule = new View(this);
            rule.setBackgroundColor(color(R.color.divider));
            body.addView(rule, spaced(-1, dp(1), 12));
        }
        if (session == null) {
            addText(body, getString(R.string.no_session), 14, R.color.muted, false);
        } else {
            addText(body, session.title, poster == null ? 17 : 15, R.color.ink, true);
            addText(body, getString(R.string.session_time, session.id, session.startTime, session.endTime), 13, R.color.muted, false);
            addText(body, getString(R.string.topic, session.topic), 13, R.color.muted, false);
            addText(body, getString(R.string.chair, session.speaker), 13, R.color.muted, false);
            int attendees = state.attendees(session);
            Availability availability = state.availability(session.id);
            LinearProgressIndicator bar = new LinearProgressIndicator(this);
            bar.setMax(session.capacity);
            bar.setProgressCompat(attendees, false);
            bar.setTrackCornerRadius(dp(3));
            bar.setTrackThickness(dp(6));
            bar.setIndicatorColor(color(availability == Availability.OPEN ? R.color.open
                    : availability == Availability.FULL ? R.color.full : R.color.closed));
            bar.setTrackColor(color(R.color.corridor));
            body.addView(bar, spaced(-1, -2, 4));
            String status = getString(availability == Availability.OPEN ? R.string.session_open
                    : availability == Availability.FULL ? R.string.session_full : R.string.session_closed);
            addText(body, getString(R.string.capacity_status, attendees, session.capacity, status),
                    13, R.color.ink, false);
            if (state.isRegistered(session.id)) {
                String via = state.registeredVia(session.id);
                MapObject source = data.object(via);
                addText(body, source != null && !source.id.equals(object.id)
                        ? getString(R.string.registered_via, session.id, source.code)
                        : getString(R.string.registered_here, session.id), 14, R.color.ink, true);
            }
        }
        LinearLayout actions = new LinearLayout(this);
        MaterialButton locate = new MaterialButton(this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle);
        setButton(locate, getString(R.string.focus_object), R.drawable.ic_locate, true,
                v -> map.focusObject(object));
        locate.setMinHeight(dp(48));
        actions.addView(locate, new LinearLayout.LayoutParams(0, -2, 1));
        actions.addView(textButton(getString(R.string.clear_selection), v -> model.select(null)));
        body.addView(actions, spaced(-1, -2, 8));
    }

    private void renderInterests() {
        List<String> ids = state.interests();
        if (ids.isEmpty()) {
            addText(body, getString(R.string.interests_empty), 14, R.color.muted, false);
        } else {
            addText(body, getString(R.string.interests_summary, ids.size(), state.interestsOutsideFilter()),
                    12, R.color.muted, false);
            for (String id : ids) interestRow(data.object(id));
        }
        addText(body, getString(R.string.registered_group), 14, R.color.ink, true).setPadding(0, dp(16), 0, dp(4));
        if (state.registrations().isEmpty()) {
            addText(body, getString(R.string.registered_none), 13, R.color.muted, false);
            return;
        }
        for (Map.Entry<String, String> entry : state.registrations().entrySet()) {
            registeredRow(data.session(entry.getKey()), data.object(entry.getValue()));
        }
    }

    private void renderResults() {
        if (state.matchCount() == 0) {
            addText(body, getString(R.string.results_empty), 14, R.color.muted, false);
            body.addView(textButton(getString(R.string.clear_filter), v -> model.clearFilter()));
            return;
        }
        addText(body, getString(R.string.results_summary, state.matchCount()), 12, R.color.muted, false);
        // Stable map order, using exactly the same cached matches as the Canvas and strip.
        for (MapObject object : data.objects) {
            if (state.matches(object.id)) objectRow(object);
        }
    }

    private void interestRow(MapObject object) {
        LinearLayout row = objectRow(object);
        ImageButton remove = new ImageButton(this);
        remove.setImageResource(R.drawable.ic_close);
        remove.setImageTintList(ColorStateList.valueOf(color(R.color.muted)));
        remove.setBackgroundResource(selectableBackground(true));
        remove.setContentDescription(getString(R.string.remove_interest, object.code));
        remove.setOnClickListener(v -> removeInterest(object));
        row.addView(remove, new LinearLayout.LayoutParams(dp(48), dp(48)));
    }

    private LinearLayout objectRow(MapObject object) {
        PosterPresentation poster = data.poster(object.posterId);
        List<String> badges = new ArrayList<>();
        badges.add(statusLabel(object));
        if (state.isInterest(object.id)) badges.add(getString(R.string.btn_interest_saved));
        if (state.isRegistered(object.sessionId)) badges.add(getString(R.string.label_registered));
        if (!state.matches(object.id)) badges.add(getString(R.string.label_outside));
        LinearLayout row = listRow(getString(R.string.object_heading, object.code,
                poster != null ? poster.title : object.name), TextUtils.join(" · ", badges),
                statusColor(object), object.id.equals(state.selectedId()));
        row.setOnClickListener(v -> locate(object));
        return row;
    }

    private void registeredRow(Session session, MapObject via) {
        MapObject target = via != null ? via : firstObjectOf(session.id);
        String from = target == null ? "" : target.code;
        LinearLayout row = listRow(getString(R.string.object_heading, session.id, session.title),
                getString(R.string.registered_row, session.startTime, session.endTime, from),
                color(R.color.ink), false);
        if (target != null) row.setOnClickListener(v -> locate(target));
        row.addView(textButton(getString(R.string.cancel), v -> unregister(session.id)));
    }

    private MapObject firstObjectOf(String sessionId) {
        for (MapObject object : data.objects) if (sessionId.equals(object.sessionId)) return object;
        return null;
    }

    private String statusLabel(MapObject object) {
        switch (state.availability(object.sessionId)) {
            case OPEN: return getString(R.string.status_open);
            case FULL: return getString(R.string.status_full);
            case CLOSED: return getString(R.string.status_closed);
            default: return getString(R.string.status_none);
        }
    }

    private LinearLayout listRow(String title, String subtitle, int dotColor, boolean selected) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(56));
        row.setPadding(dp(10), dp(6), 0, dp(6));
        if (selected) {
            GradientDrawable highlight = new GradientDrawable();
            highlight.setColor(color(R.color.brand_soft));
            highlight.setCornerRadius(dp(12));
            row.setBackground(highlight);
        } else {
            row.setBackgroundResource(selectableBackground(false));
        }
        View dot = new View(this);
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(dotColor);
        dot.setBackground(circle);
        LinearLayout.LayoutParams dotParams = new LinearLayout.LayoutParams(dp(10), dp(10));
        dotParams.setMarginEnd(dp(12));
        row.addView(dot, dotParams);
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView first = addText(texts, title, 14, R.color.ink, true);
        first.setSingleLine(true);
        first.setEllipsize(TextUtils.TruncateAt.END);
        first.setPadding(0, 0, 0, dp(2));
        TextView second = addText(texts, subtitle, 12, R.color.muted, false);
        second.setPadding(0, 0, 0, 0);
        row.addView(texts, new LinearLayout.LayoutParams(0, -2, 1));
        body.addView(row, spaced(-1, -2, 4));
        return row;
    }

    // ---- Actions -------------------------------------------------------------------------

    private void locate(MapObject object) {
        model.selectFromList(object.id);
        map.focusObject(object);
    }

    private void removeInterest(MapObject object) {
        int index = model.removeInterest(object.id);
        if (index >= 0) {
            snack(getString(R.string.snack_interest_removed, object.code), getString(R.string.undo),
                    () -> model.restoreInterest(object.id, index));
        }
    }

    private void confirmRegistration() {
        String sessionId = model.confirmRegistration();
        if (sessionId == null) return;
        snack(getString(R.string.snack_registered, sessionId), getString(R.string.snack_view), () -> {
            model.setTab(ConferenceState.Tab.INTERESTS);
            expandSheet();
        });
    }

    private void unregister(String sessionId) {
        String via = model.unregister(sessionId);
        snack(getString(R.string.snack_unregistered, sessionId), getString(R.string.undo),
                () -> model.restoreRegistration(sessionId, via));
    }

    private void snack(String text, String action, Runnable run) {
        Snackbar bar = Snackbar.make(snackHost, text, Snackbar.LENGTH_LONG);
        if (action != null) bar.setAction(action, v -> run.run());
        bar.show();
    }

    private void toggleLegend() {
        legendCard.setVisibility(legendCard.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE);
        updateBack();
    }

    private void onBack() {
        if (legendCard.getVisibility() == View.VISIBLE) {
            toggleLegend();
        } else if (state.pendingSessionId() != null) {
            model.cancelRegistration();
        } else if (behavior.getState() == BottomSheetBehavior.STATE_EXPANDED) {
            behavior.setState(BottomSheetBehavior.STATE_COLLAPSED);
        }
    }

    private void updateBack() {
        back.setEnabled(legendCard.getVisibility() == View.VISIBLE || state.pendingSessionId() != null
                || behavior.getState() == BottomSheetBehavior.STATE_EXPANDED);
    }

    private void hideKeyboard() {
        InputMethodManager manager = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (manager != null) manager.hideSoftInputFromWindow(search.getWindowToken(), 0);
        search.clearFocus();
    }

    @Override protected void onSaveInstanceState(@NonNull Bundle outState) {
        // The handle is written by the saved-state registry inside super, so update it first.
        model.saveCamera(map.saveCamera());
        super.onSaveInstanceState(outState);
    }

    // ---- View helpers --------------------------------------------------------------------

    private CharSequence compactLegend() {
        SpannableStringBuilder text = new SpannableStringBuilder();
        legendItem(text, "● ", R.color.open, getString(R.string.status_open));
        legendItem(text, "  ● ", R.color.full, getString(R.string.status_full));
        legendItem(text, "  ● ", R.color.closed, getString(R.string.status_closed));
        legendItem(text, "  ○ ", R.color.muted, getString(R.string.status_none));
        return text;
    }

    private void legendItem(SpannableStringBuilder text, String mark, int colorRes, String label) {
        int start = text.length();
        text.append(mark);
        text.setSpan(new ForegroundColorSpan(color(colorRes)), start, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        text.append(label);
    }

    private Chip chip(String text, boolean checkable) {
        Chip chip = new Chip(this, null, com.google.android.material.R.attr.chipStyle);
        chip.setText(text);
        chip.setCheckable(true);
        chip.setCheckedIconVisible(checkable);
        chip.setCheckedIconTint(ColorStateList.valueOf(color(R.color.brand)));
        chip.setEnsureMinTouchTargetSize(true);
        chip.setChipCornerRadius(dp(18));
        chip.setChipStrokeWidth(dp(1));
        chip.setChipStrokeColor(chipStroke());
        chip.setChipBackgroundColor(checkedColors(R.color.brand_soft, R.color.floor));
        chip.setTextColor(color(R.color.ink));
        chip.setRippleColor(ColorStateList.valueOf(color(R.color.brand_soft)));
        return chip;
    }

    /** Neutral outline; the brand colour marks a chip with an active choice. */
    private ColorStateList chipStroke() { return checkedColors(R.color.brand, R.color.chip_stroke); }

    private ColorStateList checkedColors(int checked, int normal) {
        return new ColorStateList(new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{color(checked), color(normal)});
    }

    private void setButton(MaterialButton button, String text, int icon, boolean enabled, View.OnClickListener click) {
        button.setText(text);
        button.setContentDescription(text);
        button.setAllCaps(false);
        button.setIconResource(icon);
        button.setIconTint(null);
        button.setEnabled(enabled);
        button.setOnClickListener(click);
        button.setVisibility(View.VISIBLE);
    }

    /** Filled for the main action; tonal for cancelling a registration. Disabled keeps a neutral look. */
    private void stylePrimary(boolean filled) {
        int[][] states = {{-android.R.attr.state_enabled}, {}};
        primary.setBackgroundTintList(new ColorStateList(states, new int[]{
                color(R.color.corridor), color(filled ? R.color.brand : R.color.brand_soft)}));
        primary.setTextColor(new ColorStateList(states, new int[]{
                color(R.color.muted), filled ? 0xffffffff : color(R.color.ink)}));
        primary.setIconTint(primary.getTextColors());
    }

    private MaterialButton textButton(String text, View.OnClickListener click) {
        MaterialButton button = new MaterialButton(this, null, androidx.appcompat.R.attr.borderlessButtonStyle);
        button.setText(text);
        button.setAllCaps(false);
        button.setMinHeight(dp(48));
        button.setOnClickListener(click);
        return button;
    }

    private TextView addText(ViewGroup parent, String value, int size, int colorRes, boolean bold) {
        TextView label = new TextView(this);
        label.setText(value);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, size);
        label.setTextColor(color(colorRes));
        label.setLineSpacing(dp(2), 1);
        label.setPadding(0, 0, 0, dp(8));
        if (bold) label.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        parent.addView(label);
        return label;
    }

    private LinearLayout.LayoutParams spaced(int width, int height, int bottomDp) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(width, height);
        params.bottomMargin = dp(bottomDp);
        return params;
    }

    private int selectableBackground(boolean borderless) {
        TypedValue value = new TypedValue();
        getTheme().resolveAttribute(borderless ? android.R.attr.selectableItemBackgroundBorderless
                : android.R.attr.selectableItemBackground, value, true);
        return value.resourceId;
    }

    private int color(int res) { return ContextCompat.getColor(this, res); }

    private int dp(float value) { return Math.round(value * getResources().getDisplayMetrics().density); }
}
