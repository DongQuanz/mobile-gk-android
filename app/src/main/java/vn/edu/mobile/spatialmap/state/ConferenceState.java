package vn.edu.mobile.spatialmap.state;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import vn.edu.mobile.spatialmap.model.ConferenceData;
import vn.edu.mobile.spatialmap.model.MapObject;
import vn.edu.mobile.spatialmap.model.Session;

/**
 * Single source of interaction state shared by the Canvas, the filter bar and
 * the Bottom Sheet. It has no Android dependency, so its rules run on a JVM.
 */
public final class ConferenceState {
    public enum Availability { OPEN, FULL, CLOSED, NONE }
    public enum Eligibility { AVAILABLE, REGISTERED, FULL, CLOSED, NO_SESSION }
    public enum Tab { DETAILS, INTERESTS, RESULTS }

    public final ConferenceData data;
    private final SearchIndex index;
    private String selectedId;
    private final List<String> interests = new ArrayList<>();
    /** Registered session ID → object from which the user registered. */
    private final Map<String, String> registrations = new LinkedHashMap<>();
    private MapFilter filter = MapFilter.EMPTY;
    private final Set<String> matches = new HashSet<>();
    private boolean sheetExpanded;
    private Tab tab = Tab.DETAILS;
    private String pendingSessionId;
    private MapFilter.Group openFilterGroup;

    public ConferenceState(ConferenceData data) {
        this.data = data;
        this.index = new SearchIndex(data);
        recomputeMatches();
    }

    // ---- Reading -------------------------------------------------------------------------

    public String selectedId() { return selectedId; }
    public MapObject selected() { return data.object(selectedId); }
    public List<String> interests() { return Collections.unmodifiableList(interests); }
    public boolean isInterest(String objectId) { return interests.contains(objectId); }
    public Map<String, String> registrations() { return Collections.unmodifiableMap(registrations); }
    public boolean isRegistered(String sessionId) { return sessionId != null && registrations.containsKey(sessionId); }
    public String registeredVia(String sessionId) { return registrations.get(sessionId); }
    public MapFilter filter() { return filter; }
    public boolean sheetExpanded() { return sheetExpanded; }
    public Tab tab() { return tab; }
    public String pendingSessionId() { return pendingSessionId; }
    public MapFilter.Group openFilterGroup() { return openFilterGroup; }

    /** Whether the object passes the current filter; always true without a filter. */
    public boolean matches(String objectId) { return matches.contains(objectId); }
    public int matchCount() { return matches.size(); }

    public int interestsOutsideFilter() {
        int count = 0;
        for (String id : interests) if (!matches.contains(id)) count++;
        return count;
    }

    /** Base attendance plus the demo user's own seat. */
    public int attendees(Session session) {
        return session.attendees + (isRegistered(session.id) ? 1 : 0);
    }

    public Availability availability(String sessionId) {
        Session session = data.session(sessionId);
        if (session == null) return Availability.NONE;
        if (session.status == Session.Status.CLOSED) return Availability.CLOSED;
        if (session.status == Session.Status.FULL || attendees(session) >= session.capacity) {
            return Availability.FULL;
        }
        return Availability.OPEN;
    }

    public Eligibility eligibility(String sessionId) {
        if (data.session(sessionId) == null) return Eligibility.NO_SESSION;
        if (isRegistered(sessionId)) return Eligibility.REGISTERED;
        switch (availability(sessionId)) {
            case FULL: return Eligibility.FULL;
            case CLOSED: return Eligibility.CLOSED;
            default: return Eligibility.AVAILABLE;
        }
    }

    public int openSessionCount() {
        int count = 0;
        for (Session session : data.sessions) {
            if (availability(session.id) == Availability.OPEN) count++;
        }
        return count;
    }

    // ---- Selection and sheet -------------------------------------------------------------

    /** Selecting another object discards an unconfirmed registration. Null clears selection. */
    public void select(String objectId) {
        String next = data.object(objectId) == null ? null : objectId;
        if (next == null || !next.equals(selectedId)) pendingSessionId = null;
        selectedId = next;
    }

    public void setSheetExpanded(boolean expanded) { sheetExpanded = expanded; }
    public void setTab(Tab value) {
        tab = value == null || (value == Tab.RESULTS && !filter.isActive()) ? Tab.DETAILS : value;
    }

    // ---- Interests -----------------------------------------------------------------------

    /** Adds or removes the object; returns true when it is now in the list. */
    public boolean toggleInterest(String objectId) {
        if (data.object(objectId) == null) return false;
        if (interests.remove(objectId)) {
            recomputeMatches();
            return false;
        }
        interests.add(objectId);
        recomputeMatches();
        return true;
    }

    /** Removes only the bookmark; selection and registrations are untouched. Returns the old index or -1. */
    public int removeInterest(String objectId) {
        int position = interests.indexOf(objectId);
        if (position >= 0) {
            interests.remove(position);
            recomputeMatches();
        }
        return position;
    }

    /** Undo for {@link #removeInterest}; keeps insertion order and never duplicates. */
    public void restoreInterest(String objectId, int position) {
        if (data.object(objectId) == null || interests.contains(objectId)) return;
        interests.add(Math.max(0, Math.min(position, interests.size())), objectId);
        recomputeMatches();
    }

    // ---- Mock registration ---------------------------------------------------------------

    /** Opens the in-sheet confirmation for the selected object's session when it is eligible. */
    public boolean requestRegistration() {
        MapObject object = selected();
        if (object == null || eligibility(object.sessionId) != Eligibility.AVAILABLE) return false;
        pendingSessionId = object.sessionId;
        return true;
    }

    public void cancelRegistration() { pendingSessionId = null; }

    /** Confirms the pending session; returns its ID or null when nothing was registered. */
    public String confirmRegistration() {
        String sessionId = pendingSessionId;
        pendingSessionId = null;
        if (sessionId == null || eligibility(sessionId) != Eligibility.AVAILABLE) return null;
        registrations.put(sessionId, selectedId);
        recomputeMatches();
        return sessionId;
    }

    /** Cancels a registration immediately; returns the originating object for undo, or null. */
    public String unregister(String sessionId) {
        String via = registrations.remove(sessionId);
        if (via != null) recomputeMatches();
        return via;
    }

    public void restoreRegistration(String sessionId, String viaObjectId) {
        if (data.session(sessionId) == null || isRegistered(sessionId)) return;
        if (availability(sessionId) != Availability.OPEN) return;
        registrations.put(sessionId, viaObjectId);
        recomputeMatches();
    }

    // ---- Filter --------------------------------------------------------------------------

    /** Filters change visibility only: selection, interests and registrations are kept. */
    public void setFilter(MapFilter value) {
        filter = value == null ? MapFilter.EMPTY : value;
        recomputeMatches();
    }

    public void clearFilter() {
        filter = MapFilter.EMPTY;
        openFilterGroup = null;
        recomputeMatches();
    }

    public void setOpenFilterGroup(MapFilter.Group group) {
        openFilterGroup = group == openFilterGroup ? null : group;
    }

    private void recomputeMatches() {
        // The results tab exists only while a filter is active, including an empty result.
        if (!filter.isActive() && tab == Tab.RESULTS) tab = Tab.DETAILS;
        matches.clear();
        String query = filter.normalizedQuery();
        for (MapObject object : data.objects) {
            Session session = data.session(object.sessionId);
            if (filter.accepts(MapFilter.Group.TYPE, object.type.name())
                    && filter.accepts(MapFilter.Group.ZONE, object.zoneId)
                    && filter.accepts(MapFilter.Group.TOPIC, session == null ? null : session.topic)
                    && filter.accepts(MapFilter.Group.STATUS, availability(object.sessionId).name())
                    && (!filter.interestOnly || interests.contains(object.id))
                    && index.matches(object.id, query)) {
                matches.add(object.id);
            }
        }
    }

    // ---- Restoring -----------------------------------------------------------------------

    /** Rebuilds state from saved primitive values, dropping IDs that no longer exist. */
    public void restore(String selected, List<String> savedInterests, List<String> sessionIds,
            List<String> viaIds, MapFilter savedFilter, boolean expanded, Tab savedTab,
            String pending, MapFilter.Group group) {
        interests.clear();
        if (savedInterests != null) {
            for (String id : savedInterests) {
                if (data.object(id) != null && !interests.contains(id)) interests.add(id);
            }
        }
        registrations.clear();
        if (sessionIds != null && viaIds != null) {
            for (int i = 0; i < Math.min(sessionIds.size(), viaIds.size()); i++) {
                if (data.session(sessionIds.get(i)) != null) registrations.put(sessionIds.get(i), viaIds.get(i));
            }
        }
        filter = savedFilter == null ? MapFilter.EMPTY : savedFilter;
        selectedId = data.object(selected) == null ? null : selected;
        sheetExpanded = expanded;
        tab = savedTab == null ? Tab.DETAILS : savedTab;
        openFilterGroup = group;
        recomputeMatches();
        MapObject object = selected();
        pendingSessionId = object != null && pending != null && pending.equals(object.sessionId)
                && eligibility(pending) == Eligibility.AVAILABLE ? pending : null;
    }
}
