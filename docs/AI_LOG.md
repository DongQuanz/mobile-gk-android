# Nhật ký sử dụng AI Agent

Nhật ký chi tiết phục vụ mục 4 và 5.5 của đề. [README tiếng Anh](../README.md#ai-agent-usage-log) và [README tiếng Việt](../README.vi.md#nhật-ký-sử-dụng-ai-agent) có bảng tóm tắt; tài liệu này ghi theo từng nhóm nhiệm vụ, không chép toàn bộ hội thoại.

**Agent đã sử dụng:** OpenAI Codex và Claude Code (Claude Opus 5.5). Trong một số nhiệm vụ, Agent chính giao việc đọc trang web cho subagent; các trường hợp này được ghi trong mục tương ứng.

**Cách ghi:**

- Mỗi mục gồm: yêu cầu của sinh viên, phần mã hoặc tài liệu được sinh/chỉnh sửa, lỗi và hạn chế phát hiện được, kết quả kiểm tra của Agent, phần sinh viên tham gia, rà soát và điều chỉnh.
- Các yêu cầu tương tự được gộp thành một mục. Các trao đổi hỏi đáp đơn giản hoặc không thay đổi dự án không được ghi.
- Kết quả kiểm tra của Agent được ghi tách khỏi phần của sinh viên.
- Khi sinh viên duyệt, hoặc chỉ ra lỗi và yêu cầu sửa, nhật ký ghi nhận đó là phần sinh viên đã rà soát và điều chỉnh.
- Ảnh minh họa và bằng chứng kiểm thử được chọn lọc nằm trong `images/` và `measurements/`; log/UI dump phục vụ gỡ lỗi đầy đủ được giữ trên máy thực hiện. Kết quả chi tiết theo từng đợt nằm trong [TEST_PLAN.md](TEST_PLAN.md).

## AI-001 — Thiết lập môi trường Android Java

- **Ngày:** 25/11/2026.
- **Agent:** OpenAI Codex.
- **Yêu cầu đã gộp:** đọc hướng dẫn và đề, kiểm tra lại công cụ sau khi reload VS Code, thiết lập môi trường. Sinh viên chọn Android native với Java.
- **Phần được sinh/chỉnh sửa:** cấu hình Gradle gốc và module `app`; Gradle Wrapper; `MainActivity.java`; manifest, layout, theme, chuỗi và icon; `.gitignore`, `.gitattributes`; README. Ngoài repository: script PowerShell chọn JDK/SDK cho máy và task VS Code. `local.properties` được tạo riêng cho máy và không đưa vào Git.
- **Lỗi/hạn chế phát hiện:** công cụ chạy lệnh ban đầu thiếu executable nên chưa thao tác được, sau đó hoạt động lại. Terminal dùng Java 11 và chưa nhận Android SDK qua PATH. Lint phát hiện thuộc tính theme yêu cầu API 27 trong khi minSdk là 26, cùng đường dẫn Windows chưa escape trong properties. Bộ khung chưa có chức năng bản đồ.
- **Cách xử lý và kiểm tra của Agent:** dùng JDK 21 và SDK có sẵn qua script theo tiến trình; chuyển thuộc tính theme sang `values-v27`; escape đường dẫn SDK. Chạy `assembleDebug`, `lintDebug`, `installDebug` thành công. Mở ứng dụng trên máy ảo API 36, kiểm tra giao diện qua UI dump và ảnh chụp. Lint còn 4 cảnh báo. Máy ảo có hộp thoại System UI không phản hồi lúc khởi động nguội; sau khi chọn chờ, ứng dụng hiển thị đúng. Chưa kiểm tra thiết bị thật hoặc API 26.
- **Sinh viên kiểm tra, điều chỉnh:** chọn Java thay cho đề xuất Kotlin; rà soát tài liệu, chỉ ra thiếu AI log cùng các thông tin cần làm trong môn học và yêu cầu bổ sung ở AI-002.

## AI-002 — Hoàn thiện hồ sơ môn học và chuẩn bị GitHub

- **Ngày:** 25/11/2026.
- **Agent:** OpenAI Codex.
- **Yêu cầu:** bổ sung AI log, thông tin cần làm trong môn học và chuẩn bị commit/push khi sinh viên yêu cầu; tạo sẵn repo private. Sau khi nhận kết quả, sinh viên yêu cầu push bộ khung và tài liệu lên GitHub.
- **Phần được sinh/chỉnh sửa:** README, nhật ký AI chi tiết, hồ sơ theo dõi tiến độ, kế hoạch kiểm thử và quy trình Git. Không thay đổi chức năng ứng dụng.
- **Thiết lập GitHub:** tạo repository private đầu tiên, cấu hình `origin` và nhánh `main`.
- **Lỗi/hạn chế:** README cũ có bảng AI log tóm tắt nhưng thiếu hồ sơ theo dõi đầy đủ. Chưa có thông tin sinh viên, đề tài cụ thể, hạn nộp, video, chức năng bản đồ hay lịch sử commit. Kiến trúc và công thức tọa độ trong README lúc này là phương án dự kiến, chưa phải phần đã triển khai.
- **Cách kiểm tra của Agent:** đối chiếu tài liệu với đề; kiểm tra liên kết Markdown nội bộ; xác minh remote, quyền truy cập và trạng thái private; kiểm tra các tệp build/cache/cấu hình máy nằm ngoài danh sách Git. Không chạy lại build vì chỉ đổi hồ sơ và Git metadata.
- **Sinh viên kiểm tra, điều chỉnh:** sinh viên chỉ ra hồ sơ còn thiếu và yêu cầu bổ sung, sau đó duyệt bằng yêu cầu push lên GitHub.
- **Tạo lại repository ngày 27/11/2026:** trước khi triển khai mã bản đồ, dự án Android được tách vào thư mục riêng và đẩy lên repository mới `mobile-gk-android` này, để repository nộp bài chỉ chứa mã nguồn và tài liệu dự án. Lịch sử của repository đầu tiên không được nhập lại. Vì vậy commit đầu tiên `a89743a` mang ngày 27/11/2026, dù bộ khung được tạo ngày 25/11/2026 (AI-001). Bản xuất sạch của repository mới được build lại để xác minh (xem [TEST_PLAN.md](TEST_PLAN.md)).

## AI-003 — Mô hình hóa ý tưởng hội nghị khoa học

- **Ngày:** 27/11/2026.
- **Agent:** OpenAI Codex.
- **Ý tưởng và yêu cầu của sinh viên:** xây dựng ứng dụng theo mô hình hội nghị khoa học, có nhiều hội trường, phòng họp và các poster session ở khu vực bên ngoài phòng. Sinh viên giao Agent tự đề xuất số lượng đối tượng, đồng ý các hướng thiết kế còn lại và yêu cầu mô hình hóa ý tưởng thành thiết kế ứng dụng.
- **Kết quả Agent đề xuất:** mô hình một tầng có 4 hội trường, 8 phòng họp và 168 bảng poster trong 4 khu ở sảnh/hành lang, tổng 180 đối tượng tương tác. Tách địa điểm vật lý, phiên hoạt động, khu poster và bài trình bày; bài poster có tiêu đề, tác giả, đơn vị, tóm tắt và liên kết tới phiên. Đăng ký theo phiên, mỗi phiên chỉ ghi nhận một lần; danh sách quan tâm độc lập với đăng ký. Bản đầu dùng một ngày hội nghị và một khung giờ demo chung.
- **Phần được sinh/chỉnh sửa:** hồ sơ tiến độ (mô hình, bố cục và quy tắc tương tác); README (mô tả đề tài, mô hình dự kiến và bảng tóm tắt AI); kế hoạch kiểm thử (ca TC-19…TC-23 cho hội nghị khoa học); nhật ký AI. Không sinh hoặc chỉnh sửa mã chức năng ứng dụng.
- **Hạn chế và điều chỉnh thiết kế:** mô tả gian hàng triển lãm chưa thể hiện đúng nghiệp vụ nghiên cứu khoa học. Chuyển thành bảng poster gắn với bài nghiên cứu và poster session; không coi mỗi bảng là một phiên đăng ký độc lập hoặc có sức chứa riêng. Số lượng 180 là đề xuất có thể điều chỉnh sau khi kiểm tra bố cục; mô hình và giao diện chưa được triển khai.
- **Kiểm tra của Agent:** đối chiếu mô hình với ý tưởng sinh viên và yêu cầu hội trường/phòng họp/khu trưng bày của đề; kiểm tra tổng số đối tượng, tính nhất quán mô tả giữa các tài liệu, liên kết Markdown và diff README. Chỉ kiểm tra tài liệu; không chạy lại build. TC-19…TC-23 lúc này mới là ca dự kiến.
- **Sinh viên rà soát, điều chỉnh:** sinh viên xác định ngữ cảnh hội nghị khoa học, yêu cầu poster session ở ngoài các phòng; đồng ý hướng thiết kế còn lại. Đây là phản hồi đối với ý tưởng sản phẩm.

## AI-004 — Thiết kế trải nghiệm: bố cục, màn hình dọc/ngang và luồng đăng ký

- **Ngày:** 27/11/2026.
- **Agent:** Claude Code (Claude Opus 5.5).
- **Yêu cầu của sinh viên:** đọc repo và thực hiện hạng mục thiết kế trải nghiệm: bản phác thảo màn hình dọc/ngang, bố cục sơ đồ và luồng từ khám phá đến đăng ký theo nội dung được sinh viên đề xuất và kiểm thử.
- **Phần được sinh/chỉnh sửa:** [design/UX_DESIGN.md](../design/UX_DESIGN.md) (bảng tọa độ 180 đối tượng và công thức vị trí bảng poster, mức chi tiết theo tỷ lệ, ký hiệu trạng thái, bố cục dọc/ngang, quy tắc Pan/Zoom/hit-testing, Bottom Sheet, luồng S0–S7 và nhánh rẽ, trạng thái cần lưu, bảng màu, đối chiếu yêu cầu, 5 quyết định cần duyệt); [design/ux-sketch.html](../design/ux-sketch.html) (phác thảo trực quan, sơ đồ trong mọi khung máy được sinh bằng JS từ cùng bảng tọa độ); ca TC-24…TC-27 trong kế hoạch kiểm thử; mục "Thiết kế trải nghiệm (dự kiến)" và dòng AI-004 trong README. Không sinh hoặc sửa mã Android.
- **Lỗi/hạn chế phát hiện:** phương án Bottom Sheet ba nấc ban đầu (mở rộng 70% chiều cao) chỉ để lại khoảng 56 dp bản đồ ở màn dọc, trái với yêu cầu không che hết vùng tương tác; Agent đổi sang hai nấc, chừa tối thiểu 160 dp cho bản đồ. Bản render đầu tiên có nhãn chủ đề khu đè lên chữ sức chứa, nhãn hành lang bị cắt trong hình phóng to và biến `l` trong công thức dễ đọc nhầm thành số 1. Dự án chưa có AndroidX/Material nên phần Bottom Sheet và ViewModel phụ thuộc quyết định Q1. Kích thước dp và ngưỡng mức chi tiết là ước tính trên màn tham chiếu 360 × 780 dp, cần kiểm lại trên thiết bị khi triển khai.
- **Cách kiểm tra của Agent:** tính lại `fitScale` cho màn dọc (≈ 0,17) và ngang (≈ 0,20), số phiên theo từng tình trạng và tổng đối tượng; kiểm tra cú pháp script bằng `node --check`; chụp bản render bằng Chrome headless, sửa các lỗi chồng nhãn nêu trên; đổi biến `l` thành `r` trong cả hai tài liệu. Chưa kiểm tra giao diện thật vì chưa có mã.
- **Sinh viên rà soát, điều chỉnh:** ngày 28/11/2026, sinh viên chọn phương án cho cả năm quyết định Q1–Q5. Mục 12 của `UX_DESIGN.md` đã cập nhật theo lựa chọn này.

## AI-005 — Xây dựng dữ liệu hội nghị

- **Ngày:** 27/11/2026.
- **Agent:** OpenAI Codex.
- **Nhiệm vụ:** triển khai mô hình và dữ liệu mẫu theo thiết kế ExpoFlow.
- **Phần được sinh/chỉnh sửa:** các lớp trong `app/src/main/java/vn/edu/mobile/spatialmap/model/`, gồm `Bounds`, `MapObject`, `PosterZone`, `Session`, `PosterPresentation` và `ConferenceData`. Tạo 180 đối tượng, 14 phiên và 164 bài poster; các bảng trong cùng poster session tham chiếu chung một phiên.
- **Điều chỉnh và kiểm tra của Agent:** sửa khu vật lý của phòng họp theo vị trí trên sơ đồ; kiểm tra số lượng, ID, tham chiếu bảng–bài–phiên, sức chứa, phân khu và các đối tượng không có phiên bằng bộ kiểm tra lõi ở AI-007.
- **Hạn chế:** dữ liệu giả lập trong một khung giờ; chưa có đăng ký hoặc lưu dữ liệu lâu dài.
- **Sinh viên tham gia, rà soát và điều chỉnh:** sinh viên đề xuất ý tưởng hội nghị khoa học, xác định các thành phần gồm hội trường, phòng họp và poster session ở sảnh ngoài phòng. Trong quá trình brainstorm, sinh viên làm rõ ngữ cảnh sử dụng, giao Agent đề xuất số lượng đối tượng và mô hình hóa quan hệ địa điểm–phiên–bài trình bày. Sinh viên thống nhất hướng sản phẩm làm cơ sở triển khai dữ liệu mẫu, sau đó duyệt nội dung nhật ký.

## AI-006 — Triển khai Canvas và tương tác bản đồ

- **Ngày:** 27/11/2026.
- **Agent:** OpenAI Codex.
- **Nhiệm vụ:** chuyển bố cục thiết kế thành sơ đồ tương tác trên Android.
- **Phần được sinh/chỉnh sửa:** `MapCamera`, `HitTester`, `ConferenceMapView` trong `app/src/main/java/vn/edu/mobile/spatialmap/map/`; `MainActivity` và tài nguyên giao diện. Bổ sung Pan có biên, pinch quanh tiêu điểm, chọn/bỏ chọn, xem chi tiết, định vị, Reset View có animation và lưu lựa chọn/camera qua Bundle khi xoay màn hình.
- **Kiểm tra của Agent:** thử chọn sau Pan/Zoom, phân biệt trạng thái phiên, Reset giữ lựa chọn và xoay dọc/ngang trên máy ảo API 36; xem ảnh dọc/ngang, chú thích, zoom vào nền khu A và mở bài A-01. Kết quả kiểm thử tự động được tổng hợp ở AI-007.
- **Hạn chế:** khung thông tin lúc này chưa phải Expandable Bottom Sheet; tìm/lọc, danh sách quan tâm và đăng ký mẫu chưa triển khai. Chưa đo FPS hoặc thử mọi biến thể gesture.
- **Sinh viên tham gia, rà soát và điều chỉnh:** sinh viên định hướng giao diện và thứ tự ưu tiên, thống nhất tập trung vào sơ đồ và các tương tác bắt buộc trước. Sinh viên điều phối tiến độ qua yêu cầu kiểm tra tình trạng dự án và tiếp tục triển khai từ thiết kế đã có. Agent thực hiện phần nền tảng và báo cáo kết quả để sinh viên xem xét trước khi chuyển sang tìm/lọc, Bottom Sheet và đăng ký mẫu. Sinh viên duyệt nội dung nhật ký.

## AI-007 — Kiểm thử và cập nhật tài liệu

- **Ngày:** 27/11/2026.
- **Agent:** OpenAI Codex.
- **Nhiệm vụ:** xác minh phần nền tảng và cập nhật tài liệu theo mã thực tế.
- **Phần được sinh/chỉnh sửa:** `CoreChecks` trong `app/src/test/`, `MapSmokeInstrumentation` trong `app/src/androidTest/`, tác vụ Gradle `checkMapCore`; cập nhật README, hồ sơ tiến độ và kế hoạch kiểm thử.
- **Lỗi và xử lý:** sửa hằng số font để qua lint. Bộ thử pinch ban đầu mở hai ngón tới 500 px, thấp hơn ngưỡng 529 px của máy ảo; đổi bộ thử theo ngưỡng thiết bị. Kiểm tra xoay dùng xoay màn hình qua UiAutomation thay cho yêu cầu hướng Activity. Máy ảo có System UI ANR khi khởi động nguội; chọn chờ rồi tiếp tục kiểm tra.
- **Kết quả kiểm tra của Agent:** build APK chính và APK kiểm thử thành công; lint 0 lỗi, 4 cảnh báo cấu hình/công cụ. `checkMapCore` đạt 7 nhóm, 18.813 phép kiểm tra. Smoke test đạt 20 kiểm tra trên máy ảo `MSSV24120505_API36`, gồm chọn/bỏ chọn, pinch hai ngón, kéo, hit-testing sau Pan/Zoom, Reset giữ lựa chọn và xoay dọc/ngang/dọc giữ lựa chọn cùng tỷ lệ zoom. Đã xem ảnh dọc/ngang; log AndroidRuntime trong lần thử không ghi lỗi ứng dụng.
- **Hạn chế:** chưa thử thiết bị thật/API 26, đo FPS, kiểm tra đầy đủ biến thể gesture hoặc build lại bản hoàn thiện từ clone sạch. Các ca tìm/lọc, quan tâm, đăng ký và Expandable Bottom Sheet chưa chạy vì chưa có mã.
- **Sinh viên tham gia, rà soát và điều chỉnh:** sinh viên yêu cầu duy trì hồ sơ tiến độ, kiểm thử và nhật ký AI phục vụ bài nộp. Khi rà soát bản nháp nhật ký, sinh viên duyệt và yêu cầu ghi vào hồ sơ.

## AI-008 — Tích hợp tìm/lọc, quan tâm, đăng ký và Bottom Sheet

- **Ngày:** 28/11/2026.
- **Agent:** Claude Code (Claude Opus 5.5).
- **Nhiệm vụ:** sinh viên yêu cầu tiếp tục triển khai phần tìm/lọc, quan tâm, đăng ký và Bottom Sheet. Trước khi viết mã, Agent trình bày năm quyết định Q1–Q5 còn mở kèm đề xuất; sinh viên chọn phương án đề xuất cho cả năm.
- **Phần được sinh/chỉnh sửa:** thêm gói `state/` (`ConferenceState`, `MapFilter`, `SearchIndex`) và `MapViewModel` dùng `SavedStateHandle`; thêm vùng nhìn hiệu dụng `V` vào `MapCamera`; viết lại `ConferenceMapView` (chỉ đọc trạng thái, làm mờ mục ngoài lọc, huy hiệu quan tâm/đăng ký, viền nháy sau định vị) và `MainActivity` (AppCompat, Bottom Sheet hai nấc, chip lọc, dải kết quả, Snackbar hoàn tác, xử lý Back). Thêm layout dọc/ngang, icon vector, màu, theme Material3 và chuỗi giao diện; thêm dependency AppCompat, Material, Lifecycle. Mở rộng `CoreChecks` thêm 3 nhóm và viết lại `MapSmokeInstrumentation` cho luồng mới. Cập nhật README, `UX_DESIGN.md`, hồ sơ tiến độ và kế hoạch kiểm thử.
- **Lỗi/hạn chế phát hiện:** bộ thử ban đầu giả định sai dữ liệu ("võng mạc" có 7 bài; Khu B có R4 đã đóng) và gọi `runOnMainSync` từ main thread; đã sửa bộ thử, không sửa dữ liệu. Ảnh chụp cho thấy sheet thu gọn bị đẩy ra ngoài màn hình do `layout_gravity=bottom` cộng với độ lệch của `BottomSheetBehavior`, trong khi kiểm tra theo chữ vẫn đạt; đã sửa và thêm kiểm tra vị trí phần đầu sheet. Dải lọc che hội trường ở màn ngang nên được trừ khỏi `V`; nhãn tab bị TabLayout thu nhỏ nên chuyển sang nhãn tự quản lý. Chưa có tab Kết quả; chưa thử process death, kéo sheet bằng tay, cuộn nội dung dài, máy thật/API 26 hoặc đo FPS. APK debug tăng lên khoảng 6,8 MB do thư viện.
- **Kết quả kiểm tra của Agent:** `checkMapCore assembleDebug assembleDebugAndroidTest lintDebug` thành công; 10 nhóm/18.859 phép kiểm tra lõi đạt; lint 0 lỗi, 13 cảnh báo cấu hình/phiên bản/bố cục; `MapSmokeInstrumentation` đạt 41 kiểm tra trên `MSSV24120505_API36`. Đã xem ba ảnh chụp dọc/ngang. Máy ảo hiện ANR của launcher khi khởi động nguội; đóng hộp thoại rồi chạy lại.
- **Sinh viên tham gia, rà soát và điều chỉnh:** sinh viên điều phối bằng yêu cầu tiếp tục và quyết định Q1–Q5 trước khi Agent viết mã. Sau rà soát độc lập AI-009, sinh viên yêu cầu sửa Toàn cảnh (AI-010), xem báo cáo bản sửa rồi chấp thuận commit và đẩy lên repository.

## AI-009 — Rà soát độc lập phần tìm/lọc và Bottom Sheet

- **Ngày:** 28/11/2026.
- **Agent:** OpenAI Codex.
- **Yêu cầu:** sinh viên gửi báo cáo hoàn thành phần tìm/lọc và Bottom Sheet (AI-008) và yêu cầu đánh giá độc lập trước khi chốt.
- **Phạm vi:** đọc thay đổi trong trạng thái, ViewModel, Activity, Canvas, camera, layout và bộ thử; không sửa mã chức năng, không commit/push. Sửa mô tả khôi phục trong README để phân biệt xoay đã kiểm tra với process death chưa kiểm chứng; bổ sung nhật ký và kế hoạch kiểm thử.
- **Kiểm tra của Agent:** chạy lại `checkMapCore assembleDebug lintDebug`, đạt 10 nhóm/18.859 phép kiểm tra, build thành công, lint 0 lỗi/13 cảnh báo. Build APK kiểm thử, cài lại cả hai APK và chạy smoke API 36: đạt 41 kiểm tra sau khi đóng hộp thoại ANR còn che ứng dụng. `git diff --check` đạt trước khi cập nhật hồ sơ.
- **Phát hiện:** ở màn dọc, mở tab Quan tâm để mở rộng sheet rồi bấm Toàn cảnh thì khu poster và hàng phòng họp vẫn bị sheet che. Nguyên nhân: `MainActivity.applyGeometry()` luôn dùng `peek` làm inset dưới, `followSheet()` chỉ dịch nút, Reset dùng vùng nhìn của sheet thu gọn; định vị có bù phần che riêng. Đã chụp ảnh tái hiện. Chưa sửa lỗi này trong đợt rà soát.
- **Ổn định/giới hạn:** gặp một lần ANR của chính ứng dụng khi mở APK vừa cài; log báo chờ FocusEvent quá 5 giây. Trace cho thấy main thread chờ HardwareRenderer, RenderThread nằm trong EGL giả lập; chưa kết luận nguyên nhân thuộc mã ứng dụng hay môi trường. Hộp thoại còn tồn tại làm lần smoke tiếp theo thất bại sau 3 kiểm tra do cửa sổ che; đóng ứng dụng trong hộp thoại rồi chạy lại đạt 41 kiểm tra. Lần mở nguội sau đó thành công (2.743 ms). Log `lastanr`, logcat và trace lưu trên máy thực hiện.
- **Sinh viên rà soát, điều chỉnh:** sinh viên xem kết quả rà soát và quyết định sửa ngay lỗi Toàn cảnh.

## AI-010 — Sửa vùng nhìn khi Bottom Sheet mở rộng

- **Ngày:** 28/11/2026.
- **Agent:** OpenAI Codex.
- **Yêu cầu đã gộp:** sửa lỗi Toàn cảnh phát hiện trong AI-009 và xác minh lại trên máy ảo.
- **Phần được sinh/chỉnh sửa:** `MainActivity` cập nhật inset dưới theo độ mở sheet trong callback kéo và ở hai nấc; `MapCamera` cho phép sheet che quá nửa View, chặn inset để mỗi trục còn ít nhất 1 dp; `ConferenceMapView` dùng chung vùng nhìn này cho Reset/zoom/định vị, bỏ độ bù sheet riêng và dừng animation camera khi inset thay đổi. Bổ sung hồi quy trong `CoreChecks` và `MapSmokeInstrumentation`; cập nhật README, `UX_DESIGN.md`, hồ sơ tiến độ, kế hoạch kiểm thử và nhật ký.
- **Kiểm tra của Agent:** `checkMapCore assembleDebug assembleDebugAndroidTest lintDebug` thành công; 10 nhóm/18.866 phép kiểm tra JVM, lint 0 lỗi/13 cảnh báo. Smoke API 36 đạt 46 kiểm tra: thêm biên vùng nhìn khi sheet mở rộng, toàn bộ bản đồ nằm trên sheet và dưới dải lọc sau Reset, giữ trạng thái, kéo thật bằng MotionEvent lên/xuống; định vị B-17 được đo cả tâm x/y. Đã xem ảnh dọc/ngang, kiểm tra bằng chạm tọa độ và ảnh ở trạng thái không lọc. `git diff --check` đạt.
- **Giới hạn:** lượt chạy này không gặp lại ANR; chưa xác định hoặc sửa nguyên nhân ANR ở AI-009. Chưa kiểm tra cuộn danh sách dài, process death, cỡ chữ lớn, API 26/máy thật hoặc FPS.
- **Sinh viên rà soát, điều chỉnh:** sinh viên dựa trên báo cáo rà soát để yêu cầu sửa lỗi Toàn cảnh. Sau khi xem báo cáo kết quả 18.866 phép kiểm tra JVM và 46 kiểm tra API 36, sinh viên duyệt bản sửa và cho phép commit/push.
- **Git sau khi duyệt:** commit 36 tệp của phần tìm/lọc, Bottom Sheet và bản sửa Toàn cảnh với thông điệp `feat: add filters, interests and registration sheet`; push lên `origin/main` thành công. Commit `8ce9aca` trùng hash remote; working tree sạch, repository có 4 commit/56 tệp. Không chạy lại bộ thử khi push vì mã chức năng không đổi sau lượt kiểm tra ở trên; `git diff --cached --check` đạt trước commit.

## AI-011 — Hoàn thiện trường hợp biên: process death, cỡ chữ lớn và khung hình

- **Ngày:** 28/11/2026.
- **Agent:** Claude Code (Claude Opus 5.5).
- **Nhiệm vụ:** sinh viên giao tiếp tục công việc sau khi phần tìm/lọc và Bottom Sheet đã được push. Agent đối chiếu tiến độ và kế hoạch kiểm thử, chọn xử lý trường hợp biên và kiểm thử các ca còn thiếu; để tab Kết quả lại sau vì ưu tiên thấp.
- **Phần được sinh/chỉnh sửa:**
  - `ConferenceMapView`: chữ trên Canvas theo cỡ chữ hệ thống, tối đa 1,3 lần; khoảng dòng nhân cùng hệ số. Nhãn chỉ vẽ khi vừa trọn, tên phòng bị bỏ khi không vừa, trạng thái lùi về ký hiệu `+ = × —`. Nhãn khu tạo sẵn ngoài `onDraw()`. Vân chéo của mục đủ chỗ đổi từ clip cộng nhiều `drawLine` sang một `LinearGradient` lặp, neo theo gốc world.
  - `MainActivity`: legend chừa chỗ cho cột nút nổi; ở màn ngang, đáy vùng nhìn `V` trừ dải legend; nút định vị cao tối thiểu 48 dp.
  - `sheet.xml`, `map_area.xml`: phần đầu sheet, nút và legend cao theo nội dung.
  - Smoke test: thêm kiểm tra `V` ngang kết thúc phía trên legend.
  - Kế hoạch kiểm thử: số đo khung hình, kết quả process death và cỡ chữ.
- **Lỗi/hạn chế phát hiện:**
  - Ở cỡ chữ 2,0: nhãn Canvas chồng nhau, tên và trạng thái phòng bị cắt giữa chữ (ở cỡ 1,0 cũng cắt), legend che nút Thu nhỏ, dòng gợi ý trong sheet bị cắt.
  - Ở màn ngang, legend đè hàng cuối sơ đồ. Lỗi này có từ trước, chỉ lộ ra khi xem ảnh.
  - Máy ảo dùng GPU phần mềm `swiftshader` gặp hai lần ANR (chờ FocusEvent quá 5 giây) khi kéo liên tục ngay sau khi mở ứng dụng; nguyên nhân chưa xác định.
  - Script build của máy dừng khi Gradle ghi cảnh báo ra stderr; các lần build sau gọi Gradle trực tiếp.
  - Agent build tạm một bản release ký khóa debug để đo, rồi khôi phục `build.gradle` ngay.
  - Máy ảo không khởi động lại được vì ổ C: chỉ còn 1,7 GB, do snapshot 2,6 GB được lưu khi tắt máy ảo.
- **Kết quả kiểm tra của Agent:**
  - Process death: ứng dụng ở nền bị dừng tiến trình (PID đổi) rồi mở lại vẫn khôi phục lọc, nhóm chip đang mở, lựa chọn, quan tâm, tab, nấc sheet và camera.
  - Đã xem ảnh dọc ở cỡ 1,0/1,3/2,0 và ngang ở 1,3/2,0.
  - `checkMapCore assembleDebug assembleDebugAndroidTest lintDebug` thành công: 10 nhóm/18.866 phép kiểm tra JVM, lint 0 lỗi/13 cảnh báo. Smoke API 36 đạt 47 kiểm tra.
  - Đo `gfxinfo framestats` trên `swiftshader`: thời gian ghi lệnh vẽ bản debug giảm từ 15,5 xuống 11,7 ms sau khi đổi vân chéo; bản release 3,0–4,6 ms. Ứng dụng Settings trên cùng máy cũng giật 98,7% khung, nên phần chậm chủ yếu do GPU giả lập.
- **Sinh viên tham gia, rà soát và điều chỉnh:** sinh viên quyết định tiếp tục sang giai đoạn hoàn thiện. Khi Agent báo máy ảo thiếu dung lượng và đề xuất xóa snapshot, sinh viên chọn tự giải phóng ổ đĩa để giữ snapshot và cho kiểm thử tiếp tục. Sinh viên xem báo cáo kết quả và chấp thuận đưa phần này vào commit.

## AI-012 — Nâng thẩm mỹ và thiết kế lại theo hướng sa bàn 2.5D

- **Ngày:** 28–29/11/2026.
- **Agent:** Claude Code (Claude Opus 5.5).
- **Nhiệm vụ đã gộp:** hai đợt nâng thẩm mỹ. Đợt 1 theo yêu cầu cải thiện giao diện hiện có. Đợt 2 sau khi sinh viên đánh giá kết quả đợt 1 chưa đạt kỳ vọng và muốn giao diện tạo ấn tượng mạnh hơn.
- **Phần được sinh/chỉnh sửa:**
  - Đợt 1: theme đặt nhóm màu `surfaceContainer` trung tính ngả xanh ngọc, bỏ màu tím mặc định của Material3 ở nút nổi, chip và tab. Header có huy hiệu, tên và dòng phụ; biểu tượng ứng dụng đổi sang xanh ngọc. Chip nhóm lọc dùng icon chevron thay ký tự ▾/▴. Canvas có lưới chấm nền (một `BitmapShader`), bóng sàn, tường bao theo màu trong UX_DESIGN, biển Lối vào trên tường, quầy Thông tin và nhãn Sảnh đón. Mã và nhãn khu chữ đậm; khi phóng to, bảng poster hiện mã kèm đầu tên bài, cắt bằng dấu "…" mà không tạo chuỗi mới khi vẽ.
  - Giữa hai đợt: Agent dựng trang HTML so sánh ba hướng (đêm hội nghị, sa bàn 2.5D, nhận diện sự kiện) bằng mockup dùng đúng hình học sơ đồ của ứng dụng, kèm đề xuất. Trang này là tài liệu làm việc, không đưa vào repository.
  - Đợt 2: khối đùn xiên về góc dưới phải cho hội trường, phòng và bảng (một hình sáu cạnh dùng chung Path); phòng có bóng đổ; sàn tòa nhà dạng tấm dày; vignette nền; nhãn khu dạng viên thuốc theo màu chủ đề; thẻ màu ghi tên phiên trên đầu sheet; header ghi tên sự kiện.
  - Bộ thử đổi nhãn chip thành "Khu"/"Tình trạng". Xóa hai màu khai báo thừa sau khi lint báo `UnusedResources`.
- **Lỗi/hạn chế phát hiện:**
  - Bản đùn đầu tiên chỉ có dải mỏng phía dưới, nhìn gần như phẳng. Khi xem ảnh, Agent đổi sang đùn xiên có hai mặt bên.
  - Nhãn Lối vào ban đầu lơ lửng, không thẳng hàng với các mốc sảnh; đã đặt lên tường đúng vị trí cửa.
  - Khung hình bản debug trên GPU host trước đợt 2 có trung vị 48 ms, so với 28 ms của Settings, do sơ đồ ghi lại toàn bộ lệnh vẽ mỗi khung. Chưa đo lại sau đợt 2; chưa thử cỡ chữ lớn với thẻ màu.
- **Kết quả kiểm tra của Agent:**
  - Máy ảo chạy với `-gpu host -no-snapshot-save`, không sửa cấu hình AVD.
  - Smoke API 36 đạt 47 kiểm tra ở cả hai đợt; lint 0 lỗi/13 cảnh báo.
  - Suốt các phiên GPU host không gặp ANR.
  - Đã xem ảnh dọc/ngang ở toàn cảnh, khi chọn hội trường/bảng và khi phóng to Khu B; ba ảnh tiêu biểu nằm trong [images/](images/) (01–03).
- **Sinh viên tham gia, rà soát và điều chỉnh:** sinh viên trực tiếp đánh giá giao diện sau đợt 1 và đặt mục tiêu ấn tượng hơn. Sinh viên phân tích, so sánh ba hướng thiết kế trên trang mockup và chọn sa bàn 2.5D, sau đó xem kết quả cuối và duyệt.

## AI-013 — Nghiên cứu nội dung hội nghị và dữ liệu poster ACL 2024

- **Ngày:** 29/11/2026.
- **Agent:** Claude Code (Claude Opus 5.5).
- **Nhiệm vụ:** sinh viên đặt vấn đề về tính chân thực của nội dung mẫu: tìm hiểu cách các hội nghị lớn (CVPR, ACL) và một hội nghị quen thuộc với người Việt (SOICT) tổ chức nội dung, và kiểm tra các license xem liệu có thể dùng nội dung của họ làm mẫu hay không.
- **Phần được sinh/chỉnh sửa:**
  - Nghiên cứu: tìm kiếm web và đọc trang chương trình CVPR 2025, ACL 2025, SOICT 2025 cùng chính sách bản quyền ACL Anthology. Hai subagent đọc trang hộ.
  - Script phân tích XML và chọn bài, nay lưu ở [tools/acl/](../tools/acl/): tải `data/xml/2024.acl.xml` từ repository ACL Anthology, chọn 164 bài dài theo từ khóa tiêu đề vào bốn khu, không trùng.
  - `model/AclPapers.java` (sinh tự động bằng script trên); `PosterPresentation` thêm `sourceId`; `ConferenceData` đổi chủ đề khu và tên phiên theo kiểu chương trình hội nghị.
  - `MainActivity` và chuỗi giao diện: dòng nguồn Anthology dưới tóm tắt bài, ghi chú dữ liệu ở màn khám phá.
  - README: mục ghi nguồn CC BY 4.0, nêu các thay đổi và nói rõ phần mô phỏng.
  - `CoreChecks` và smoke test cập nhật theo dữ liệu mới.
- **Kết quả nghiên cứu chính:**
  - CVPR 2025: 3 phiên báo cáo song song; 6 phiên poster 2 giờ trong một sảnh; bảng đánh số tới hàng trăm.
  - ACL 2025: poster ở hai sảnh triển lãm, khổ A0 dọc, có phiên Findings riêng.
  - SOICT 2025: 4 phòng song song; phiên poster chạy cùng lúc với báo cáo, 16–48 poster mỗi phiên.
  - Bài ACL từ 2016 theo CC BY 4.0 nên được dùng nếu ghi nguồn. Không đọc được điều khoản trang open access của CVPR vì bị chặn truy cập tự động.
- **Lỗi/hạn chế phát hiện:**
  - Agent đề xuất hội nghị hư cấu để tránh gắn bài và tác giả thật với lịch giả. Sinh viên chọn dữ liệu thật, nên ứng dụng và README ghi rõ hội nghị SciConf, phòng, lịch, chủ tọa và sức chứa là mô phỏng, không phải chương trình của ACL.
  - ACL 2024 (bài dài) chỉ có một bài có đơn vị ở Việt Nam (UniBridge, ĐH Bách khoa TP.HCM); bài này được đặt ở bảng B-17.
  - Ba chuỗi dữ liệu cũ trong smoke test (tên phiên H1, tên bài B-17, truy vấn tìm kiếm) làm bộ thử thất bại; đã sửa.
  - APK debug tăng lên khoảng 6,9 MB.
- **Kết quả kiểm tra của Agent:** JVM 10 nhóm/19.033 phép, thêm kiểm tra mỗi bài có một mã Anthology riêng, B-17 là UniBridge, tìm "CROSS-LINGUAL" ra 5 kết quả và "DỊCH MÁY" ra 42 kết quả. Lint 0 lỗi/13 cảnh báo; smoke API 36 đạt 47 kiểm tra; không gặp ANR.
- **Sinh viên tham gia, rà soát và điều chỉnh:** sinh viên khởi xướng việc đối chiếu nội dung với hội nghị thật và chọn phạm vi tham khảo. Sinh viên cân nhắc hai phương án nội dung, chọn dữ liệu thật có ghi nguồn thay vì hội nghị hư cấu theo đề xuất của Agent, rồi duyệt kết quả. Khi rà soát bản nháp bảng nhật ký, sinh viên yêu cầu diễn giải lại các đoạn đang chép nguyên văn prompt; Agent sửa ở cả README và các mục cũ trong nhật ký trước khi commit.
- **Git sau khi duyệt:** sau khi sinh viên duyệt nhật ký và yêu cầu commit/push, commit 20 tệp của AI-011–AI-013 với thông điệp `feat: harden map and redesign it as a 2.5D model with ACL 2024 posters` và push lên `origin/main`. Commit `08bc666` trùng hash remote; working tree sạch, repository có 5 commit/61 tệp. Mã không đổi kể từ lượt kiểm thử cuối (JVM 19.033 phép, smoke 47 kiểm tra, lint 0 lỗi), chỉ README được cập nhật; `git diff --cached --check` đạt trước commit.

## AI-014 — Danh sách kết quả tìm kiếm và lọc

- **Ngày:** 29/11/2026.
- **Agent:** OpenAI Codex.
- **Nhiệm vụ:** kiểm tra tiến độ và tiếp tục phần chưa hoàn thành; triển khai tab Kết quả (Q5 đã được thống nhất trong thiết kế).
- **Phần được sinh/chỉnh sửa:** `ConferenceState` thêm tab `RESULTS`, chỉ cho mở khi có điều kiện lọc và chuyển về Chi tiết khi xóa hết điều kiện; dùng cơ chế lưu tab hiện có của `MapViewModel`. `MainActivity` thêm tab có số lượng, danh sách cùng tập kết quả với Canvas theo thứ tự sơ đồ, trạng thái rỗng có xóa lọc, chọn/định vị và chỉ báo quan tâm/đăng ký; dùng chung hàng danh sách với Quan tâm. Giữ vị trí cuộn khi chọn hàng, về đầu khi đổi điều kiện. Layout cho thanh tab cuộn ngang và tự đưa tab đang chọn vào vùng nhìn sau khi đo kích thước. Bổ sung kiểm tra JVM/Android, cập nhật README, `UX_DESIGN.md`, hồ sơ tiến độ và kế hoạch kiểm thử.
- **Lỗi/hạn chế phát hiện:** bộ thử đầu dùng nhầm nhãn "Phiên đã đăng ký" thay vì "Đã đăng ký"; đã sửa theo tài nguyên ứng dụng. Sau khi smoke đạt 60 kiểm tra, ảnh màn ngang cho thấy tab Kết quả đang chọn nằm ngoài mép thanh tab; đã sửa và thêm hai kiểm tra vị trí nhãn ở dọc/ngang. Lần gọi Gradle đầu bị PowerShell ngắt thu đầu ra vì cảnh báo API cũ trên stderr; gọi lại với xử lý stderr phù hợp và kiểm tra mã thoát thành công.
- **Kết quả kiểm tra của Agent:** build APK chính/kiểm thử thành công; JVM **11 nhóm/19.041 phép kiểm tra**; lint **0 lỗi/13 cảnh báo**. Smoke API 36 (GPU host, 1080 × 2400, mật độ 280, cỡ chữ 1,0) đạt **62 kiểm tra**, gồm cuộn danh sách bằng cử chỉ, chạm hàng qua tọa độ thực, định vị hai trục và giữ vị trí cuộn, cập nhật quan tâm/đăng ký, xoay khi có kết quả và kết quả rỗng, xóa lọc giữ dữ liệu. Đã xem ảnh dọc/ngang sau khi sửa ([04](images/04-results-portrait.png), [05](images/05-results-landscape.png)); `lastanr` không ghi nhận ANR kể từ khi máy ảo khởi động.
- **Giới hạn:** chưa kiểm tra tab mới với cỡ chữ lớn, process death, API 26/máy thật, danh sách đủ 180 mục hoặc đo khung hình sau thiết kế 2.5D.
- **Sinh viên tham gia, rà soát và điều chỉnh:** sinh viên yêu cầu báo cáo tiến độ và tiếp tục triển khai.

## AI-015 — Video minh họa

- **Ngày:** 29/11/2026.
- **Agent:** Claude Code (Claude Opus 5.5).
- **Nhiệm vụ:** sinh viên muốn dựng video bằng AI ở mức tối đa và tự lồng tiếng, yêu cầu thẩm mỹ cao, tiết kiệm quota; sau đó yêu cầu thêm nhạc nền không bản quyền.
- **Phần được sinh/chỉnh sửa:** trong repository, thêm bộ thử `demo` vào `MapSmokeInstrumentation` (kịch bản bảy phần, cử chỉ một/hai ngón có gia tốc, mốc thời gian từng phần và từng cử chỉ, khung đen ngắn để đồng bộ khi dựng) và `DemoTouchOverlay` vẽ điểm chạm. Các bộ thử `full`, `edge`, `font`, `perf` không đổi hành vi. Ngoài repository là các script dựng video (Python, ffmpeg, Playwright): quay màn hình máy ảo, khung thiết bị và bảng chú thích từng phần, phần mở đầu/tổng kết, ghép giọng theo mốc, nhạc nền tổng hợp và tự giảm khi có lời.
- **Lỗi/hạn chế phát hiện:** máy ảo kết xuất bằng GPU phần mềm nên cử chỉ chậm khoảng mười lần; xử lý bằng cách hạ độ phân giải hiển thị khi quay (giữ nguyên bố cục dp) và tăng tốc riêng các đoạn cử chỉ khi dựng. Lượt pinch đầu gần như không phóng to vì khoảng cách hai ngón nhỏ hơn `minScalingSpan` của hệ thống; đã tăng khoảng cách như bộ thử chính. Mốc đồng bộ ban đầu bắt nhầm màn hình đen lúc ứng dụng khởi động, làm lệch các điểm cắt khoảng 7 giây; đã chọn đúng khung đen theo độ dài. Hoạt ảnh xoay của hệ thống kéo dài vài giây làm sai điểm cắt màn ngang; đã tắt hoạt ảnh cửa sổ khi quay và khôi phục sau đó. Một số lệnh adb ban đầu không chỉ định thiết bị khi có máy ảo thứ hai đang chạy.
- **Kết quả kiểm tra của Agent:** bộ thử `demo` đạt trên API 36; đã xem khung hình của từng phần (bảng chú thích khớp nội dung, màn ngang đúng chiều, trạng thái giữ sau khi xoay); video dài 2 phút 34 giây, âm lượng chuẩn hóa khoảng −16 LUFS, lời thuyết minh nằm trong thời lượng từng phần. Agent không nghe thử bằng tai.
- **Giới hạn:** cử chỉ trong video đã được tăng tốc khi dựng nên không phản ánh độ mượt thực tế; video quay trên máy ảo, chưa quay trên máy thật.
- **Sinh viên tham gia, rà soát và điều chỉnh:** sinh viên chọn phương án tự lồng tiếng, viết lại thuyết minh cho tự nhiên, thu âm và yêu cầu thêm nhạc nền. Sau khi rà soát hồ sơ, sinh viên duyệt và yêu cầu commit/push cùng bản hoàn thiện cuối.

## AI-016 — Rà soát trước nộp và README song ngữ

- **Ngày:** 29/11/2026.
- **Agent:** OpenAI Codex; một subagent Codex rà soát mã độc lập, chỉ đọc.
- **Nhiệm vụ đã gộp:** kiểm tra repository theo đề, xác định phần còn thiếu, hoàn thiện README chuyên nghiệp bằng tiếng Anh mặc định và có liên kết chuyển sang tiếng Việt; chuẩn bị nhật ký để sinh viên duyệt trước khi commit.
- **Thay đổi sẵn có được rà soát:** các bản sửa nút ở cỡ chữ lớn (nhãn ngắn, hai dòng, tắt căn baseline và giữ nhãn trợ năng), cấu hình bàn phím ẩn sau xoay trên API 26, bộ thử `edge`/`font`/`perf`, ảnh và số liệu kiểm thử cuối. Đây là thay đổi đã có trong working tree khi bắt đầu lượt rà soát. Bằng chứng từng lần đạt/thất bại nằm trong [TEST_PLAN.md](TEST_PLAN.md) và `measurements/`; không ghi các lần chạy đó thành kết quả mới của lượt này.
- **Phần được sinh/chỉnh sửa trong lượt này:** `README.md` tiếng Anh, `README.vi.md` tiếng Việt, banner SVG tại `docs/images/readme-banner.svg`, bảng đối chiếu yêu cầu và bảng AI log ở cả hai ngôn ngữ. Cập nhật liên kết trong nhật ký, kế hoạch kiểm thử và tài liệu tạo dữ liệu; sửa trạng thái thiết kế Q1/Q5 đã lỗi thời. Thống nhất hồ sơ kiểm thử và nhật ký chi tiết tại `docs/`. Không sửa thêm mã chức năng Android, không commit/push.
- **Lỗi/hạn chế phát hiện:** README cũ ghi repository private trong khi GitHub hiện trả trạng thái public; đã sửa. `SearchIndex` không tìm theo mã phiên hoặc mã ACL nên sửa TC-23 thành mã địa điểm. Phần đầu đặc tả vẫn ghi chờ duyệt dù Q1–Q5 đã được duyệt/triển khai; đã cập nhật. Hiệu năng 2.5D trên SwiftShader chưa đạt bằng chứng mượt; các ANR cũ chưa rõ nguyên nhân. Process death chưa chạy lại sau bản sửa giao diện cuối; chưa thử máy thật/250 đối tượng. Công cụ web đầu tiên không tải được trang video; công cụ đọc trang dự phòng trả đúng tiêu đề ExpoFlow, ảnh đại diện và mã video, nhưng chưa phát thử khi đăng xuất.
- **Kết quả mới của Agent:** rà soát độc lập mô hình, trạng thái, vòng đời, Canvas, tọa độ và hit-testing chưa phát hiện lỗi chức năng mới đủ căn cứ cần sửa trước nộp. Chạy lại `checkMapCore assembleDebug assembleDebugAndroidTest lintDebug --offline --max-workers=1 --console=plain` bằng JDK 21: thành công trong 1 phút, 74 tác vụ (7 thực thi/67 đã cập nhật), **11 nhóm/19.041 phép kiểm tra đạt**, lint **0 lỗi/13 cảnh báo**. Lượt trong sandbox bị chặn truy cập Gradle; chạy lại ngoài sandbox thành công. Không có thiết bị adb đang kết nối nên không chạy lại suite thiết bị; kết quả API 26/36 giữ đúng mốc ở TEST_PLAN. Git có 6 commit có ý nghĩa từ 27–29/11, repository public được xác minh qua GitHub.
- **Sinh viên tham gia, rà soát và điều chỉnh:** sinh viên yêu cầu rà toàn bộ repo và chỉ định cách trình bày README song ngữ. Sau khi nhận kết quả rà soát và các giới hạn còn lại, sinh viên đã đọc, rà soát phần mã/tài liệu được bàn giao, duyệt nhật ký và yêu cầu commit/push; đồng thời yêu cầu tiếp tục xác minh những điểm còn chưa kiểm chứng. Việc duyệt không được ghi thay cho kết quả thử trực tiếp của sinh viên trên thiết bị.
- **Kiểm tra hồ sơ:** 89 liên kết/tài nguyên nội bộ và 37 liên kết đến mục Markdown hợp lệ; 16 mã AI khớp ở hai README và log chi tiết; `git diff --check` đạt. Bản render cục bộ của hai README ở viewport 1120 px tải đủ ảnh, không tràn ngang; đã xem ảnh và kiểm tra liên kết chuyển đúng tệp ngôn ngữ. Tệp build, cache, cấu hình máy và khóa ký không nằm trong danh sách tệp được Git theo dõi hoặc tệp mới chuẩn bị nộp. Bản render cục bộ không thay thế việc xem lại giao diện trên GitHub sau push.
- **Git và xác minh sau khi sinh viên duyệt:** commit `8d0010a6c53a243da58d2ab0457f7b83675a833c` đã push lên `origin/main`; local/remote cùng hash, working tree sạch, có 7 commit tại mốc này. Chỉ chuẩn hóa khoảng trắng cuối dòng và dòng trống cuối trong bản ghi gfxinfo trước commit, không đổi số liệu. Đã mở cả README tiếng Anh và tiếng Việt bằng trình duyệt mới, chưa đăng nhập GitHub: HTTP 200, tiêu đề đúng, mỗi bản tải đủ banner và 5 ảnh, liên kết ngôn ngữ trỏ đúng tệp; đã xem ảnh render thực tế. Trang tiếng Việt từng trả HTTP 503 của GitHub, thử lại với chế độ Preview đã thành công; API cũng trả đúng nội dung tệp trên main.
- **Video và thiết bị sau push:** trình duyệt kiểm tra YouTube thấy đúng tiêu đề và nhãn Unlisted nhưng bị yêu cầu đăng nhập để xác minh bot; chưa phát được nên không suy rộng kết quả này thành lỗi quyền riêng tư hay việc mọi người xem đều bị chặn. Sinh viên được đề nghị thử bằng cửa sổ ẩn danh. Không có thiết bị adb kết nối; máy có khoảng 0,9 GB RAM trống tại lúc kiểm tra, chưa khởi chạy thêm máy ảo. Kiểm tra process death trên bản cuối và độ mượt trên điện thoại đang chờ thiết bị/phản hồi của sinh viên. Các kết quả mới này do Agent thực hiện theo yêu cầu xác minh tiếp; không ghi thay thành kết quả sinh viên tự thử.
