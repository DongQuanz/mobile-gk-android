package vn.edu.mobile.spatialmap.model;

/** Immutable activity data. Registrations are stored separately by session ID. */
public final class Session {
    public enum Status { OPEN, FULL, CLOSED }

    public final String id;
    public final String title;
    public final String topic;
    public final String speaker;
    public final String startTime;
    public final String endTime;
    public final int capacity;
    public final int attendees;
    public final Status status;

    public Session(String id, String title, String topic, String speaker, String startTime,
            String endTime, int capacity, int attendees, Status status) {
        if (capacity <= 0 || attendees < 0 || attendees > capacity
                || (status == Status.FULL && attendees != capacity)
                || (status == Status.OPEN && attendees >= capacity)) {
            throw new IllegalArgumentException("Inconsistent session capacity or status");
        }
        this.id = id;
        this.title = title;
        this.topic = topic;
        this.speaker = speaker;
        this.startTime = startTime;
        this.endTime = endTime;
        this.capacity = capacity;
        this.attendees = attendees;
        this.status = status;
    }
}
