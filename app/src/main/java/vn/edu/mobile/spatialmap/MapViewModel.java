package vn.edu.mobile.spatialmap;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModel;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import vn.edu.mobile.spatialmap.model.ConferenceData;
import vn.edu.mobile.spatialmap.state.ConferenceState;
import vn.edu.mobile.spatialmap.state.MapFilter;

/**
 * Owns the single {@link ConferenceState}. Every mutation goes through this
 * class, is written to {@link SavedStateHandle} (rotation and process death)
 * and is published once so the Canvas and the panels render the same value.
 */
public final class MapViewModel extends ViewModel {
    private static final String SELECTED = "selected", INTERESTS = "interests";
    private static final String REG_SESSIONS = "registeredSessions", REG_VIA = "registeredVia";
    private static final String QUERY = "query", INTEREST_ONLY = "interestOnly", PENDING = "pending";
    private static final String EXPANDED = "sheetExpanded", TAB = "sheetTab", GROUP = "openGroup";
    private static final String CAMERA = "camera", FILTER_PREFIX = "filter.";

    private final SavedStateHandle saved;
    private final ConferenceState state = new ConferenceState(ConferenceData.createDemo());
    private final MutableLiveData<ConferenceState> live = new MutableLiveData<>(state);

    public MapViewModel(SavedStateHandle saved) {
        this.saved = saved;
        Map<MapFilter.Group, List<String>> options = new EnumMap<>(MapFilter.Group.class);
        for (MapFilter.Group group : MapFilter.Group.values()) {
            List<String> values = saved.get(FILTER_PREFIX + group.name());
            if (values != null) options.put(group, values);
        }
        Boolean interestOnly = saved.get(INTEREST_ONLY);
        Boolean expanded = saved.get(EXPANDED);
        state.restore(saved.get(SELECTED), saved.get(INTERESTS), saved.get(REG_SESSIONS), saved.get(REG_VIA),
                MapFilter.of(saved.get(QUERY), options, interestOnly != null && interestOnly),
                expanded != null && expanded, enumValue(ConferenceState.Tab.class, saved.get(TAB)),
                saved.get(PENDING), enumValue(MapFilter.Group.class, saved.get(GROUP)));
    }

    public LiveData<ConferenceState> state() { return live; }
    public ConferenceState current() { return state; }

    public float[] camera() { return saved.get(CAMERA); }
    public void saveCamera(float[] camera) { if (camera != null) saved.set(CAMERA, camera); }

    public void select(String objectId) {
        state.select(objectId);
        // Picking on the map always shows details, keeping the sheet height.
        state.setTab(ConferenceState.Tab.DETAILS);
        publish();
    }

    /** Selection from a list keeps the list visible. */
    public void selectFromList(String objectId) { state.select(objectId); publish(); }

    public void setTab(ConferenceState.Tab tab) {
        if (state.tab() == tab) return;
        state.setTab(tab);
        publish();
    }

    public void setSheetExpanded(boolean expanded) {
        if (state.sheetExpanded() == expanded) return;
        state.setSheetExpanded(expanded);
        persist(); // Sheet position is drawn by its behavior; no re-render needed.
    }

    public boolean toggleInterest(String objectId) {
        boolean added = state.toggleInterest(objectId);
        publish();
        return added;
    }

    public int removeInterest(String objectId) { int index = state.removeInterest(objectId); publish(); return index; }
    public void restoreInterest(String objectId, int index) { state.restoreInterest(objectId, index); publish(); }

    public void requestRegistration() { if (state.requestRegistration()) publish(); }
    public void cancelRegistration() { state.cancelRegistration(); publish(); }
    public String confirmRegistration() { String id = state.confirmRegistration(); publish(); return id; }
    public String unregister(String sessionId) { String via = state.unregister(sessionId); publish(); return via; }
    public void restoreRegistration(String sessionId, String via) { state.restoreRegistration(sessionId, via); publish(); }

    public void setQuery(String query) {
        if (state.filter().query.equals(query)) return;
        state.setFilter(state.filter().withQuery(query));
        publish();
    }

    public void toggleOption(MapFilter.Group group, String value) {
        state.setFilter(state.filter().toggle(group, value));
        publish();
    }

    public void setInterestOnly(boolean value) {
        state.setFilter(state.filter().withInterestOnly(value));
        publish();
    }

    public void openFilterGroup(MapFilter.Group group) { state.setOpenFilterGroup(group); publish(); }
    public void clearFilter() { state.clearFilter(); publish(); }

    private void publish() {
        persist();
        live.setValue(state);
    }

    private void persist() {
        saved.set(SELECTED, state.selectedId());
        saved.set(INTERESTS, new ArrayList<>(state.interests()));
        saved.set(REG_SESSIONS, new ArrayList<>(state.registrations().keySet()));
        saved.set(REG_VIA, new ArrayList<>(state.registrations().values()));
        MapFilter filter = state.filter();
        saved.set(QUERY, filter.query);
        saved.set(INTEREST_ONLY, filter.interestOnly);
        for (MapFilter.Group group : MapFilter.Group.values()) {
            saved.set(FILTER_PREFIX + group.name(), new ArrayList<>(filter.selectedList(group)));
        }
        saved.set(EXPANDED, state.sheetExpanded());
        saved.set(TAB, state.tab().name());
        saved.set(PENDING, state.pendingSessionId());
        saved.set(GROUP, state.openFilterGroup() == null ? null : state.openFilterGroup().name());
    }

    private static <E extends Enum<E>> E enumValue(Class<E> type, String name) {
        if (name == null) return null;
        try { return Enum.valueOf(type, name); } catch (IllegalArgumentException ignored) { return null; }
    }
}
