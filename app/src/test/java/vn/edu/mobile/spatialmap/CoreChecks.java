package vn.edu.mobile.spatialmap;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import vn.edu.mobile.spatialmap.map.HitTester;
import vn.edu.mobile.spatialmap.map.MapCamera;
import vn.edu.mobile.spatialmap.model.Bounds;
import vn.edu.mobile.spatialmap.model.ConferenceData;
import vn.edu.mobile.spatialmap.model.MapObject;
import vn.edu.mobile.spatialmap.model.PosterPresentation;
import vn.edu.mobile.spatialmap.model.PosterZone;
import vn.edu.mobile.spatialmap.model.Session;

/** JVM checks, runnable without Android, JUnit, or the Java -ea flag. */
public final class CoreChecks {
    private static int groups;
    private static int checks;

    public static void main(String[] args) {
        ConferenceData data = ConferenceData.createDemo();
        dataIntegrity(data);
        layout(data);
        bounds();
        coordinateRoundTrips();
        zoomFocusAndLimits();
        resize();
        hitTesting(data);
        System.out.println("PASS: " + groups + " groups, " + checks + " checks");
    }

    private static void dataIntegrity(ConferenceData data) {
        check(data.objects.size() == 180, "180 physical objects");
        check(data.zones.size() == 4, "4 poster zones");
        check(data.sessions.size() == 14, "14 sessions");
        check(data.posters.size() == 164, "164 presentations");
        Set<String> objectIds = new HashSet<>();
        Set<String> sessionIds = new HashSet<>();
        Set<String> posterIds = new HashSet<>();
        Set<String> zoneIds = new HashSet<>();
        int[] types = new int[MapObject.Type.values().length];
        int[] statuses = new int[Session.Status.values().length];
        int unscheduled = 0;
        for (Session session : data.sessions) {
            check(sessionIds.add(session.id), "unique session ID " + session.id);
            check(data.session(session.id) == session, "session lookup " + session.id);
            check(session.attendees <= session.capacity && session.attendees >= 0,
                    "valid capacity " + session.id);
            check(session.startTime.equals("09:00") && session.endTime.equals("10:30"),
                    "common demo slot " + session.id);
            statuses[session.status.ordinal()]++;
        }
        check(statuses[Session.Status.OPEN.ordinal()] == 8, "8 open sessions");
        check(statuses[Session.Status.FULL.ordinal()] == 3, "3 full sessions");
        check(statuses[Session.Status.CLOSED.ordinal()] == 3, "3 closed sessions");
        for (PosterZone zone : data.zones) {
            check(zoneIds.add(zone.id), "unique zone ID " + zone.id);
            check(data.zone(zone.id) == zone, "zone lookup " + zone.id);
            check(data.session(zone.sessionId) != null, "zone session exists " + zone.id);
            int boards = 0;
            for (MapObject object : data.objects) {
                if (object.type == MapObject.Type.POSTER_BOARD && object.zoneId.equals(zone.id)) {
                    boards++;
                    check(inside(object.bounds, zone.bounds), "board inside zone " + object.id);
                }
            }
            check(boards == 42, "42 boards in " + zone.id);
        }
        for (MapObject object : data.objects) {
            check(objectIds.add(object.id), "unique object ID " + object.id);
            check(data.object(object.id) == object, "object lookup " + object.id);
            check(data.zone(object.zoneId) != null, "object zone exists " + object.id);
            Bounds zoneBounds = data.zone(object.zoneId).bounds;
            check(object.bounds.centerX() >= zoneBounds.left && object.bounds.centerX() <= zoneBounds.right,
                    "physical zone matches object's column " + object.id);
            types[object.type.ordinal()]++;
            if (object.sessionId == null) {
                unscheduled++;
                check(object.posterId == null, "unscheduled object has no poster " + object.id);
            } else {
                check(data.session(object.sessionId) != null, "object session exists " + object.id);
            }
            if (object.posterId != null) {
                PosterPresentation poster = data.poster(object.posterId);
                check(poster != null && poster.boardId.equals(object.id),
                        "board points back to presentation " + object.id);
            }
        }
        check(types[MapObject.Type.HALL.ordinal()] == 4, "4 halls");
        check(types[MapObject.Type.MEETING_ROOM.ordinal()] == 8, "8 meeting rooms");
        check(types[MapObject.Type.POSTER_BOARD.ordinal()] == 168, "168 boards");
        check(unscheduled == 6, "6 unscheduled locations");
        for (String id : List.of("R6", "R8", "D-39", "D-40", "D-41", "D-42")) {
            check(data.object(id).sessionId == null, "unscheduled " + id);
        }
        for (PosterPresentation poster : data.posters) {
            check(posterIds.add(poster.id), "unique presentation ID " + poster.id);
            check(data.poster(poster.id) == poster, "presentation lookup " + poster.id);
            MapObject board = data.object(poster.boardId);
            check(board != null && board.type == MapObject.Type.POSTER_BOARD,
                    "presentation board exists " + poster.id);
            check(poster.id.equals(board.posterId) && poster.sessionId.equals(board.sessionId),
                    "presentation references agree " + poster.id);
            check(poster.sessionId.equals(data.zone(board.zoneId).sessionId),
                    "presentation belongs to zone session " + poster.id);
            check(!poster.authors.isBlank() && !poster.affiliation.isBlank()
                    && !poster.abstractText.isBlank(), "presentation metadata " + poster.id);
        }
        check(data.poster(data.object("B-17").posterId).title.contains("võng mạc"),
                "B-17 retinal research");
        check(data.object("missing") == null && data.session(null) == null
                && data.poster("missing") == null && data.zone("missing") == null,
                "unknown references return null");
        boolean immutable = false;
        try {
            data.objects.clear();
        } catch (UnsupportedOperationException expected) {
            immutable = true;
        }
        check(immutable && data.objects.size() == 180, "object list is immutable");
        passed("mock data and relationship integrity");
    }

    private static void layout(ConferenceData data) {
        Bounds world = new Bounds(0, 0, 2000, 1360);
        for (int i = 0; i < data.objects.size(); i++) {
            MapObject object = data.objects.get(i);
            check(inside(object.bounds, world), "object inside world " + object.id);
            for (int j = i + 1; j < data.objects.size(); j++) {
                Bounds a = object.bounds;
                Bounds b = data.objects.get(j).bounds;
                boolean overlaps = a.left < b.right && a.right > b.left
                        && a.top < b.bottom && a.bottom > b.top;
                check(!overlaps, "no overlap: " + object.id + " / " + data.objects.get(j).id);
            }
        }
        near(data.object("A-01").bounds.left, 77, "A-01 column position");
        near(data.object("A-08").bounds.top, 522, "back-to-back board row");
        near(data.object("A-15").bounds.top, 612, "aisle between row pairs");
        near(data.object("D-42").bounds.right, 1923, "last board column");
        passed("geometry, aisles and nonoverlap");
    }

    private static void bounds() {
        Bounds rect = new Bounds(10, 20, 30, 50);
        check(rect.contains(10, 20) && rect.contains(30, 50), "inclusive rectangle corners");
        check(!rect.contains(9.99f, 20) && !rect.contains(30, 50.01f), "outside rectangle");
        near(rect.distanceSquared(20, 30), 0, "interior distance");
        near(rect.distanceSquared(7, 16), 25, "corner uses Euclidean distance");
        near(rect.distanceSquared(34, 35), 16, "edge distance");
        passed("rectangle boundaries and distances");
    }

    private static void coordinateRoundTrips() {
        float[][] viewports = {{360, 640}, {780, 312}, {1080, 1920}, {200, 160}};
        float[][] points = {{0, 0}, {2000, 1360}, {1000, 680}, {77, 496}, {-100, 1600}};
        for (float[] viewport : viewports) {
            MapCamera camera = new MapCamera();
            camera.resize(viewport[0], viewport[1]);
            near(camera.width(), viewport[0], "viewport width");
            near(camera.height(), viewport[1], "viewport height");
            for (float scale : new float[] {camera.fitScale(), .6f, 1.2f, 2.5f}) {
                camera.setCenter(1120, 730, scale);
                camera.pan(31, -19);
                for (float[] point : points) {
                    near(camera.worldX(camera.screenX(point[0])), point[0], "world X round trip");
                    near(camera.worldY(camera.screenY(point[1])), point[1], "world Y round trip");
                }
            }
        }
        passed("coordinate round trips across viewports and zoom levels");
    }

    private static void zoomFocusAndLimits() {
        MapCamera camera = new MapCamera();
        camera.resize(360, 640);
        camera.setCenter(1000, 680, 1);
        float focusX = 97, focusY = 240;
        float worldX = camera.worldX(focusX), worldY = camera.worldY(focusY);
        camera.zoom(1.7f, focusX, focusY);
        near(camera.worldX(focusX), worldX, "zoom preserves off-center focal world X");
        near(camera.worldY(focusY), worldY, "zoom preserves off-center focal world Y");
        camera.zoom(1 / 1.7f, focusX, focusY);
        near(camera.worldX(focusX), worldX, "reverse zoom focal X");
        near(camera.worldY(focusY), worldY, "reverse zoom focal Y");
        camera.zoom(1e6f, focusX, focusY);
        near(camera.scale(), MapCamera.MAX_SCALE, "maximum zoom clamp");
        for (float[] delta : new float[][] {{1e7f, 1e7f}, {-1e7f, -1e7f},
                {1e7f, -1e7f}, {-1e7f, 1e7f}}) {
            camera.pan(delta[0], delta[1]);
            check(camera.screenX(0) <= 48 && camera.screenX(2000) >= camera.width() - 48,
                    "horizontal map remains visible after extreme pan");
            check(camera.screenY(0) <= 48 && camera.screenY(1360) >= camera.height() - 48,
                    "vertical map remains visible after extreme pan");
        }
        camera.zoom(1e-9f, focusX, focusY);
        near(camera.scale(), camera.fitScale(), "minimum zoom clamp");
        check(camera.screenX(0) >= 0 && camera.screenX(2000) <= camera.width(),
                "fit shows entire world width");
        check(camera.screenY(0) >= 0 && camera.screenY(1360) <= camera.height(),
                "fit shows entire world height");
        float oldX = camera.x(), oldY = camera.y();
        camera.pan(1e7f, -1e7f);
        near(camera.x(), oldX, "small content stays horizontally centered");
        near(camera.y(), oldY, "small content stays vertically centered");
        passed("focal zoom, scale limits and bounded pan");
    }

    private static void resize() {
        MapCamera camera = new MapCamera();
        camera.resize(360, 640);
        camera.setCenter(1060, 730, 1);
        float centerX = camera.worldX(camera.width() / 2);
        float centerY = camera.worldY(camera.height() / 2);
        float relativeScale = camera.scale() / camera.fitScale();
        camera.resize(780, 360);
        near(camera.worldX(camera.width() / 2), centerX, "resize preserves world center X");
        near(camera.worldY(camera.height() / 2), centerY, "resize preserves world center Y");
        near(camera.scale() / camera.fitScale(), relativeScale, "resize preserves relative zoom");
        camera.resize(360, 640);
        near(camera.worldX(camera.width() / 2), centerX, "return orientation center X");
        near(camera.worldY(camera.height() / 2), centerY, "return orientation center Y");
        near(camera.scale(), 1, "return orientation scale");
        passed("camera preservation across orientation changes");
    }

    private static void hitTesting(ConferenceData data) {
        MapObject board = data.object("A-01");
        check(hit(data, 77, 496, .2f) == board, "exact poster corner at overview");
        check(hit(data, 127, 520, .2f) == board, "inclusive opposite corner");
        check(hit(data, 130, 508, .2f) == null, "overview aisle does not select nearest board");
        check(hit(data, 69, 508, 1) == board, "8dp tolerance includes boundary");
        check(hit(data, 68.5f, 508, 1) == null, "beyond 8dp tolerance misses");
        check(hit(data, 69, 508, 2) == null, "tolerance scales with zoom");
        check(hit(data, 69, 488, 1) == null, "diagonal corner distance exceeds tolerance");
        check(hit(data, 133, 508, 1) == data.object("A-02"), "exact hit beats nearby board");
        check(hit(data, 485, 200, 1) == data.object("H1"), "hall edge tolerance");
        check(hit(data, 1000, 880, 1) == null, "main corridor remains empty");
        check(hit(data, -100, -100, 1) == null, "outside canvas misses");
        MapObject large = new MapObject("large", "large", "large", MapObject.Type.HALL,
                "A", new Bounds(0, 0, 20, 20), null, null);
        MapObject small = new MapObject("small", "small", "small", MapObject.Type.POSTER_BOARD,
                "A", new Bounds(0, 0, 10, 10), null, null);
        check(HitTester.hit(List.of(large, small), -2, 5, 1) == small,
                "equal distances prefer smaller object");
        check(HitTester.hit(List.of(small, large), -2, 5, 1) == small,
                "tie preference independent of list order");
        MapCamera camera = new MapCamera();
        camera.resize(360, 640);
        camera.setCenter(board.bounds.centerX(), board.bounds.centerY(), 1.2f);
        camera.pan(37, -23);
        float screenX = camera.screenX(board.bounds.centerX());
        float screenY = camera.screenY(board.bounds.centerY());
        check(hit(data, camera.worldX(screenX), camera.worldY(screenY), camera.scale()) == board,
                "same board selected after camera transforms");
        passed("exact hits, borders, gaps, tolerance and transformed coordinates");
    }

    private static MapObject hit(ConferenceData data, float x, float y, float scale) {
        return HitTester.hit(data.objects, x, y, scale);
    }

    private static boolean inside(Bounds inner, Bounds outer) {
        return inner.left >= outer.left && inner.top >= outer.top
                && inner.right <= outer.right && inner.bottom <= outer.bottom;
    }

    private static void near(float actual, float expected, String message) {
        check(Float.isFinite(actual) && Math.abs(actual - expected) <= .002f,
                message + ": expected " + expected + ", actual " + actual);
    }

    private static void check(boolean condition, String message) {
        checks++;
        if (!condition) throw new AssertionError(message);
    }

    private static void passed(String message) {
        groups++;
        System.out.println("PASS " + groups + ": " + message);
    }
}
