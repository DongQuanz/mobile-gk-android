package vn.edu.mobile.spatialmap.model;

/** A physical location, independent of drawing and registration state. */
public final class MapObject {
    public enum Type { HALL, MEETING_ROOM, POSTER_BOARD }

    public final String id;
    public final String code;
    public final String name;
    public final Type type;
    public final String zoneId;
    public final Bounds bounds;
    /** Null when no activity is scheduled in the demo time slot. */
    public final String sessionId;
    /** Null for rooms, halls, and unused poster boards. */
    public final String posterId;

    public MapObject(String id, String code, String name, Type type, String zoneId,
            Bounds bounds, String sessionId, String posterId) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.type = type;
        this.zoneId = zoneId;
        this.bounds = bounds;
        this.sessionId = sessionId;
        this.posterId = posterId;
    }
}
