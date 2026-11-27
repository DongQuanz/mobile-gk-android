package vn.edu.mobile.spatialmap.model;

/** A non-selectable background grouping of 42 individually selectable boards. */
public final class PosterZone {
    public final String id;
    public final String name;
    public final String topic;
    public final Bounds bounds;
    public final String sessionId;

    public PosterZone(String id, String name, String topic, Bounds bounds, String sessionId) {
        this.id = id;
        this.name = name;
        this.topic = topic;
        this.bounds = bounds;
        this.sessionId = sessionId;
    }
}
