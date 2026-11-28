package vn.edu.mobile.spatialmap.state;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Immutable filter value. Options in one group are OR-ed; groups, the
 * interest flag and the query are AND-ed.
 */
public final class MapFilter {
    public enum Group { TYPE, ZONE, TOPIC, STATUS }

    public static final MapFilter EMPTY = new MapFilter("", new EnumMap<>(Group.class), false);

    public final String query;
    public final boolean interestOnly;
    private final Map<Group, Set<String>> options;
    private final String normalizedQuery;

    private MapFilter(String query, Map<Group, Set<String>> options, boolean interestOnly) {
        this.query = query == null ? "" : query;
        this.interestOnly = interestOnly;
        EnumMap<Group, Set<String>> copy = new EnumMap<>(Group.class);
        for (Map.Entry<Group, Set<String>> entry : options.entrySet()) {
            if (!entry.getValue().isEmpty()) {
                copy.put(entry.getKey(), Collections.unmodifiableSet(new LinkedHashSet<>(entry.getValue())));
            }
        }
        this.options = copy;
        this.normalizedQuery = SearchIndex.normalize(this.query);
    }

    public static MapFilter of(String query, Map<Group, ? extends List<String>> options, boolean interestOnly) {
        EnumMap<Group, Set<String>> sets = new EnumMap<>(Group.class);
        for (Map.Entry<Group, ? extends List<String>> entry : options.entrySet()) {
            sets.put(entry.getKey(), new LinkedHashSet<>(entry.getValue()));
        }
        return new MapFilter(query, sets, interestOnly);
    }

    public Set<String> selected(Group group) {
        Set<String> values = options.get(group);
        return values == null ? Collections.emptySet() : values;
    }

    public List<String> selectedList(Group group) { return new ArrayList<>(selected(group)); }
    public String normalizedQuery() { return normalizedQuery; }

    public boolean isActive() {
        return !normalizedQuery.isEmpty() || interestOnly || !options.isEmpty();
    }

    public MapFilter withQuery(String value) { return new MapFilter(value, options, interestOnly); }
    public MapFilter withInterestOnly(boolean value) { return new MapFilter(query, options, value); }

    public MapFilter toggle(Group group, String value) {
        EnumMap<Group, Set<String>> next = new EnumMap<>(Group.class);
        for (Map.Entry<Group, Set<String>> entry : options.entrySet()) {
            next.put(entry.getKey(), new LinkedHashSet<>(entry.getValue()));
        }
        Set<String> values = next.computeIfAbsent(group, key -> new LinkedHashSet<>());
        if (!values.remove(value)) values.add(value);
        return new MapFilter(query, next, interestOnly);
    }

    /** True when {@code value} passes {@code group}; an empty group accepts everything. */
    boolean accepts(Group group, String value) {
        Set<String> values = options.get(group);
        return values == null || (value != null && values.contains(value));
    }
}
