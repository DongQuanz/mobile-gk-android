package vn.edu.mobile.spatialmap.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Deterministic, offline mock conference; no Android or rendering dependencies. */
public final class ConferenceData {
    public static final float WORLD_WIDTH = 2000f;
    public static final float WORLD_HEIGHT = 1360f;

    public final List<MapObject> objects;
    public final List<PosterZone> zones;
    public final List<Session> sessions;
    public final List<PosterPresentation> posters;
    private final Map<String, MapObject> objectsById;
    private final Map<String, PosterZone> zonesById;
    private final Map<String, Session> sessionsById;
    private final Map<String, PosterPresentation> postersById;

    private ConferenceData(List<MapObject> objects, List<PosterZone> zones,
            List<Session> sessions, List<PosterPresentation> posters) {
        this.objects = Collections.unmodifiableList(new ArrayList<>(objects));
        this.zones = Collections.unmodifiableList(new ArrayList<>(zones));
        this.sessions = Collections.unmodifiableList(new ArrayList<>(sessions));
        this.posters = Collections.unmodifiableList(new ArrayList<>(posters));
        Map<String, MapObject> objectIndex = new LinkedHashMap<>();
        Map<String, PosterZone> zoneIndex = new LinkedHashMap<>();
        Map<String, Session> sessionIndex = new LinkedHashMap<>();
        Map<String, PosterPresentation> posterIndex = new LinkedHashMap<>();
        for (MapObject value : objects) objectIndex.put(value.id, value);
        for (PosterZone value : zones) zoneIndex.put(value.id, value);
        for (Session value : sessions) sessionIndex.put(value.id, value);
        for (PosterPresentation value : posters) posterIndex.put(value.id, value);
        objectsById = Collections.unmodifiableMap(objectIndex);
        zonesById = Collections.unmodifiableMap(zoneIndex);
        sessionsById = Collections.unmodifiableMap(sessionIndex);
        postersById = Collections.unmodifiableMap(posterIndex);
    }

    public MapObject object(String id) { return objectsById.get(id); }
    public PosterZone zone(String id) { return zonesById.get(id); }
    public Session session(String id) { return sessionsById.get(id); }
    public PosterPresentation poster(String id) { return postersById.get(id); }

    public static ConferenceData createDemo() {
        List<MapObject> objects = new ArrayList<>();
        List<PosterZone> zones = new ArrayList<>();
        List<Session> sessions = new ArrayList<>();
        List<PosterPresentation> posters = new ArrayList<>();
        String[] topics = {"Trí tuệ nhân tạo và dữ liệu", "Y sinh và sức khỏe",
                "Môi trường và năng lượng", "Vật liệu và kỹ thuật"};
        float[] zoneX = {60f, 520f, 1060f, 1520f};
        String[] hallTitles = {"Học máy có trách nhiệm trong nghiên cứu",
                "Y học chính xác và dữ liệu sức khỏe", "Chuyển dịch năng lượng bền vững",
                "Vật liệu mới cho hạ tầng thông minh"};
        String[] chairs = {"TS. Nguyễn Minh An", "TS. Trần Thu Hà",
                "TS. Lê Hoàng Nam", "TS. Phạm Ngọc Linh"};
        Session.Status[] fourStatuses = {Session.Status.OPEN, Session.Status.FULL,
                Session.Status.OPEN, Session.Status.CLOSED};

        for (int z = 0; z < 4; z++) {
            String zoneId = String.valueOf((char) ('A' + z));
            String hallId = "H" + (z + 1);
            String sessionId = "S-" + hallId;
            sessions.add(session(sessionId, hallTitles[z], topics[z], chairs[z],
                    240, z == 1 ? 240 : 120 + z * 15, fourStatuses[z]));
            objects.add(new MapObject(hallId, hallId, "Hội trường " + (z + 1),
                    MapObject.Type.HALL, zoneId,
                    rectangle(zoneX[z], 40f, 420f, 320f), sessionId, null));
        }

        float[] roomX = {60f, 285f, 510f, 735f, 1060f, 1285f, 1510f, 1735f};
        String[] roomTitles = {"Xử lý ngôn ngữ tiếng Việt", "Dữ liệu mở trong y sinh",
                "Cảm biến và giám sát chất lượng không khí", "Thiết kế kết cấu nhẹ",
                "Học máy trên thiết bị biên", "", "Mô phỏng lưới điện tái tạo", ""};
        for (int i = 0; i < 8; i++) {
            String roomId = "R" + (i + 1);
            int topicIndex = i % 4;
            String sessionId = null;
            if (i != 5 && i != 7) {
                sessionId = "S-" + roomId;
                Session.Status status = i == 1 ? Session.Status.FULL
                        : i == 3 ? Session.Status.CLOSED : Session.Status.OPEN;
                sessions.add(session(sessionId, roomTitles[i], topics[topicIndex],
                        chairs[topicIndex], 40, i == 1 ? 40 : 18 + i, status));
            }
            objects.add(new MapObject(roomId, roomId, "Phòng họp " + (i + 1),
                    MapObject.Type.MEETING_ROOM, String.valueOf((char) ('A' + i / 2)),
                    rectangle(roomX[i], 920f, 205f, 240f), sessionId, null));
        }

        Session.Status[] posterStatuses = {Session.Status.OPEN, Session.Status.OPEN,
                Session.Status.FULL, Session.Status.CLOSED};
        int[] posterAttendees = {52, 64, 80, 38};
        for (int z = 0; z < 4; z++) {
            String zoneId = String.valueOf((char) ('A' + z));
            String sessionId = "P-" + zoneId;
            zones.add(new PosterZone(zoneId, "Khu " + zoneId, topics[z],
                    rectangle(zoneX[z], 440f, 420f, 400f), sessionId));
            sessions.add(session(sessionId, "Poster " + zoneId + " · " + topics[z],
                    topics[z], chairs[z], 80, posterAttendees[z], posterStatuses[z]));
            for (int n = 1; n <= 42; n++) {
                String boardId = zoneId + "-" + String.format(Locale.ROOT, "%02d", n);
                int i = n - 1;
                float x = zoneX[z] + 17f + (i % 7) * 56f;
                float y = 440f + 56f + (i / 14) * 116f + ((i % 14) / 7) * 26f;
                boolean occupied = z != 3 || n < 39;
                String posterId = occupied ? "POSTER-" + boardId : null;
                objects.add(new MapObject(boardId, boardId, "Bảng poster " + boardId,
                        MapObject.Type.POSTER_BOARD, zoneId, rectangle(x, y, 50f, 24f),
                        occupied ? sessionId : null, posterId));
                if (occupied) {
                    posters.add(presentation(posterId, boardId, sessionId, z, n));
                }
            }
        }
        return new ConferenceData(objects, zones, sessions, posters);
    }

    private static Bounds rectangle(float x, float y, float width, float height) {
        return new Bounds(x, y, x + width, y + height);
    }

    private static Session session(String id, String title, String topic, String speaker,
            int capacity, int attendees, Session.Status status) {
        return new Session(id, title, topic, speaker, "09:00", "10:30",
                capacity, attendees, status);
    }

    private static PosterPresentation presentation(String id, String boardId,
            String sessionId, int zone, int number) {
        String[][] subjects = {
                {"Nhận dạng văn bản tiếng Việt", "Phân tích dữ liệu giao thông",
                        "Tóm tắt tài liệu khoa học", "Phát hiện bất thường trong chuỗi thời gian",
                        "Học liên kết bảo vệ dữ liệu", "Truy xuất tri thức cho trợ lý học tập",
                        "Dự báo nhu cầu sử dụng năng lượng"},
                {"Phân đoạn ảnh siêu âm", "Phân tích tín hiệu điện tim",
                        "Sàng lọc bệnh qua ảnh y khoa", "Theo dõi giấc ngủ bằng cảm biến",
                        "Phát hiện sớm tổn thương võng mạc", "Bảo vệ dữ liệu hồ sơ sức khỏe",
                        "Hỗ trợ phục hồi vận động"},
                {"Đánh giá chất lượng nước", "Dự báo công suất điện mặt trời",
                        "Quan trắc bụi mịn đô thị", "Tái chế phụ phẩm nông nghiệp",
                        "Tối ưu lưu trữ năng lượng", "Giám sát đa dạng sinh học",
                        "Ước lượng phát thải trong giao thông"},
                {"Vật liệu composite sinh học", "Giám sát rung động công trình",
                        "Robot hỗ trợ kiểm tra thiết bị", "Tối ưu cấu trúc in 3D",
                        "Mô phỏng truyền nhiệt", "Lớp phủ chống ăn mòn",
                        "Cảm biến mềm cho thiết bị đeo"}
        };
        String[] approaches = {"mô hình kết hợp", "phân tích dữ liệu đa nguồn",
                "thử nghiệm trong phòng lab", "đánh giá độ tin cậy", "tối ưu tài nguyên",
                "so sánh phương pháp"};
        String[] authorNames = {"Nguyễn Minh An", "Trần Thu Hà", "Lê Hoàng Nam",
                "Phạm Ngọc Linh", "Võ Thanh Bình", "Đặng Hải Yến", "Bùi Gia Huy"};
        String[] affiliations = {"Nhóm nghiên cứu Khoa học dữ liệu",
                "Nhóm nghiên cứu Công nghệ y sinh", "Nhóm nghiên cứu Môi trường bền vững",
                "Nhóm nghiên cứu Vật liệu và tự động hóa"};
        String subject = zone == 1 && number == 17
                ? "Phát hiện sớm tổn thương võng mạc" : subjects[zone][(number - 1) % 7];
        String approach = approaches[(number - 1) / 7];
        String title = subject + ": " + approach;
        String authors = authorNames[(number - 1) % 7] + ", "
                + authorNames[(number + 2) % 7];
        String abstractText = "Nghiên cứu khảo sát " + subject.toLowerCase(Locale.ROOT)
                + " bằng " + approach + ". Nhóm tác giả xây dựng quy trình thu thập, "
                + "tiền xử lý và đánh giá trên bộ dữ liệu giả lập; đối chiếu kết quả với "
                + "phương pháp cơ sở và thảo luận các trường hợp sai lệch. Poster trình bày "
                + "thiết kế thí nghiệm, giới hạn dữ liệu và hướng kiểm chứng tiếp theo. "
                + "Đây là nội dung minh họa cho ứng dụng, không phải kết quả nghiên cứu thực tế.";
        return new PosterPresentation(id, boardId, sessionId, title, authors,
                affiliations[zone], abstractText);
    }
}
