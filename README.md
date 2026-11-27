# ExpoFlow — Sơ đồ hội nghị khoa học

Bài giữa kỳ học phần Phát triển phần mềm cho thiết bị di động, sử dụng Android native và Java. Đề tài: **Sơ đồ hội nghị khoa học**, thuộc phương án phòng hội nghị/triển lãm. Bản hiện tại vẽ 180 địa điểm trên một Canvas, hỗ trợ Pan có biên, Pinch-to-Zoom, chạm chọn, xem thông tin, định vị và Reset View có chuyển động.

## Thông tin bài nộp

| Mục | Thông tin |
| --- | --- |
| Sinh viên, MSSV, lớp | Chưa điền |
| Đề tài cụ thể | Sơ đồ hội nghị khoa học: hội trường, phòng họp và khu poster |
| Hạn nộp | Chưa xác nhận |
| Công nghệ | Android native, Java 17; Custom View/Canvas |
| Dữ liệu | Mock data cục bộ, không cần mạng khi chạy |
| GitHub | [DongQuanz/mobile-gk-android](https://github.com/DongQuanz/mobile-gk-android), private |
| Video minh họa | Chưa có; yêu cầu dài 01–05 phút |

## Chức năng hiện tại và phần còn lại

Ứng dụng cho người tham dự khám phá hội nghị khoa học: các hội trường tổ chức keynote/phiên toàn thể, phòng họp tổ chức phiên chuyên đề hoặc workshop, sảnh và hành lang ngoài phòng dành cho poster session. Người dùng xem phiên báo cáo hoặc nghiên cứu, lưu mục quan tâm và đăng ký tham dự mẫu. Toàn bộ dữ liệu sự kiện và đăng ký là dữ liệu giả lập.

Đã triển khai: 4 hội trường, 8 phòng họp và 168 bảng poster theo bố cục phân khu; bốn trạng thái phiên; Pan/Zoom có giới hạn, zoom quanh tâm hai ngón; chạm chọn/bỏ chọn; chạm nền khu ở toàn cảnh để zoom vào khu; nút +/−, Toàn cảnh, chú thích; khung thông tin cuộn được, nút định vị; lưu lựa chọn và camera qua `onSaveInstanceState`. Màn ngang đặt khung thông tin bên phải, dành ít nhất nửa chiều rộng cho bản đồ.

Chưa triển khai: tìm kiếm/bộ lọc, danh sách quan tâm, Expandable Bottom Sheet và luồng xác nhận/đăng ký mẫu. Khung thông tin hiện tại phục vụ kiểm tra Canvas, chưa phải Bottom Sheet hoàn chỉnh. Chưa có minimap, lưu đăng ký lâu dài hoặc video.

## Thiết kế trải nghiệm (dự kiến)

Bản thiết kế ngày 27/11/2026 là phương án tổng thể. Mã hiện tại đã triển khai nền tảng sơ đồ và camera; các chi tiết Bottom Sheet, thư viện và luồng đăng ký trong thiết kế vẫn là kế hoạch.

Xem [đặc tả trải nghiệm](design/UX_DESIGN.md) và [bản phác thảo dọc/ngang](design/ux-sketch.html). Tải hoặc clone repository rồi mở file HTML bằng trình duyệt để xem phác thảo; các quyết định Q1–Q5 trong đặc tả vẫn ở trạng thái đề xuất.

- **Bố cục sơ đồ:** bản đồ 2000 × 1360 đơn vị, chia ba dải ngang. Bốn hội trường ở trên, bốn khu poster ở sảnh giữa (mỗi khu 7 cột × 6 hàng bảng), tám phòng họp ở dưới; trục chính rộng 120 đơn vị nối lối vào với hành lang Bắc và Nam. Mỗi khu poster nằm dưới hội trường cùng chủ đề.
- **Màn hình dọc:** thanh tiêu đề, ô tìm kiếm và chip lọc ở trên; Canvas ở giữa với nút chú thích, Reset View, phóng to/thu nhỏ; Bottom Sheet hai nấc. Khi mở rộng, sheet dừng lại để bản đồ còn ít nhất 160 dp.
- **Màn hình ngang:** tiêu đề, tìm kiếm và chip lọc gộp thành một hàng; Bottom Sheet neo góc dưới phải, rộng 360 dp, bản đồ bên trái luôn tương tác được.
- **Mức chi tiết:** toàn cảnh hiện nhãn khu và mã địa điểm; zoom vào sẽ lần lượt hiện tên phiên rồi mã từng bảng. Nhãn giữ cỡ chữ trên màn hình, không phóng theo bản đồ.
- **Luồng chính:** toàn cảnh → tìm/lọc → chạm đối tượng → xem chi tiết → quan tâm → xác nhận đăng ký mẫu ngay trong Bottom Sheet → xem lại danh sách quan tâm và phiên đã đăng ký. Phiên đủ chỗ hoặc đóng đăng ký chỉ cho xem thông tin, kèm lý do.

## Build và chạy

Cần JDK 17 trở lên, Android SDK Platform 36, Build Tools 36.0.0 và thiết bị Android 8.0 (API 26) trở lên. Gradle Wrapper 9.6.0 và Android Gradle Plugin 9.4.1 đã được cấu hình trong dự án.

Clone repository rồi mở thư mục chứa `settings.gradle` bằng Android Studio. Chọn Gradle JDK phù hợp, cài SDK còn thiếu theo thông báo, đồng bộ Gradle và chạy module `app`. Android Studio tạo `local.properties` cho đường dẫn SDK của máy; tệp này không được đưa vào Git.

Hoặc cấu hình `JAVA_HOME` trỏ tới JDK, `ANDROID_HOME` trỏ tới Android SDK rồi chạy PowerShell tại thư mục repository:

```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat lintDebug
```

Trên macOS/Linux dùng `sh ./gradlew assembleDebug` và `sh ./gradlew lintDebug`. Lần đầu cần Internet để tải Gradle và dependency chưa có trong cache.

APK debug được tạo tại `app/build/outputs/apk/debug/app-debug.apk`. Khi thiết bị hoặc máy ảo đã kết nối, chạy:

```powershell
.\gradlew.bat installDebug
```

Sau đó mở **ExpoFlow** trên thiết bị.

## Cấu trúc và kiến trúc hiện tại

```text
app/
  build.gradle
  src/main/
    AndroidManifest.xml
    java/vn/edu/mobile/spatialmap/
      MainActivity.java
      model/ (Bounds, MapObject, PosterZone, Session,
              PosterPresentation, ConferenceData)
      map/ (MapCamera, HitTester, ConferenceMapView)
    res/layout/activity_main.xml
    res/values/
    res/values-v27/
    res/drawable/
  src/test/java/vn/edu/mobile/spatialmap/CoreChecks.java
  src/androidTest/java/vn/edu/mobile/spatialmap/MapSmokeInstrumentation.java
gradle/wrapper/
build.gradle
settings.gradle
gradle.properties
gradlew
gradlew.bat
```

`model/` là dữ liệu Java thuần, các trường bất biến và danh sách chỉ đọc. `MapCamera` xử lý toán học góc nhìn, `HitTester` nhận tọa độ world để tìm đối tượng, `ConferenceMapView` vẽ toàn bộ sơ đồ và nhận gesture. `MainActivity` sở hữu ID đang chọn, cập nhật đồng thời viền chọn trên Canvas và khung thông tin; lớp vẽ phát sự kiện, không tự sửa mô hình. Activity xử lý system insets và đổi bố cục theo hướng màn hình.

## Dữ liệu và trạng thái

`ConferenceData.createDemo()` tạo 180 địa điểm, 4 khu, 14 phiên và 164 bài poster trong khung giờ 09:00–10:30. Có 8 phiên còn nhận, 3 đủ chỗ, 3 đóng đăng ký; R6/R8 và D-39…D-42 không có phiên. Mỗi đối tượng có ID ổn định, vùng chữ nhật, khu vật lý và tham chiếu phiên/bài. Phiên poster dùng chung cho các bảng trong khu, không có sức chứa độc lập cho từng bảng. Nội dung nghiên cứu, tên tác giả và số chỗ đều là dữ liệu minh họa.

Lựa chọn tách khỏi trạng thái gốc của phiên: chạm lại hoặc chạm khoảng trống chỉ bỏ viền chọn. Bundle lưu `selectedObjectId` và camera gồm tâm world, tỷ lệ tương đối `scale / fitScale`; khi tạo lại giao diện, tính fit theo vùng Canvas mới rồi giới hạn camera. Chưa lưu danh sách quan tâm, bộ lọc hoặc đăng ký vì các chức năng đó chưa triển khai. ViewModel/SavedStateHandle vẫn là phương án cho giai đoạn tích hợp tiếp theo.

## Tọa độ và hit-testing

`MapCamera` dùng tọa độ màn hình theo dp, tỷ lệ `s > 0` và độ dịch `(tx, ty)`:

```text
screenX = worldX * s + tx
screenY = worldY * s + ty
worldX  = (screenX - tx) / s
worldY  = (screenY - ty) / s
```

View đổi pixel đầu vào thành dp bằng mật độ thiết bị; Canvas áp mật độ một lần, sau đó vẽ theo cùng phép biến đổi trên. Bản đồ rộng 2000 × 1360 đơn vị; `fitScale = min(viewWidth / 2080, viewHeight / 1440)`, `maxScale = 2.5`. Khi zoom, tính world dưới tiêu điểm theo tỷ lệ cũ, rồi đặt `tx = focusX − worldX * newScale` (tương tự trục y). Cuối cùng kẹp camera theo biên; khi chạm giới hạn Pan, ưu tiên giữ bản đồ trong vùng cho phép.

Theo mỗi trục, nếu bản đồ nhỏ hơn vùng nhìn thì căn giữa; nếu lớn hơn, giới hạn độ dịch trong `[viewport − worldSize * s − margin, margin]`, với `margin = min(48dp, viewport / 4)`. Reset nội suy tâm/tỷ lệ trong 300 ms, tôn trọng thiết lập tắt animation của hệ thống và giữ lựa chọn. Định vị dùng tâm của đối tượng, tỷ lệ 0.6 cho hội trường, 0.8 cho phòng và 1.2 cho bảng.

Hit-testing đổi điểm chạm về world và kiểm tra hình chữ nhật **gồm cả biên**; hình nhỏ nhất được ưu tiên nếu có chồng lấn. Khi không trúng hình, lấy mục gần nhất trong 8 dp tính theo khoảng cách Euclid đến hình chữ nhật; bằng khoảng cách thì ưu tiên hình nhỏ. Ở `s < 0.35`, bảng poster chỉ nhận chạm chính xác trong hình, không nới vùng; chạm nền khu sẽ zoom vào khu. Màu góc bo là phần trang trí, vùng hit vẫn là chữ nhật. Gesture vượt touch slop hoặc có từ hai ngón sẽ không tạo tap khi nhấc tay; khi nhấc một ngón sau pinch, cập nhật lại điểm kéo để tránh nhảy camera.

## Hiệu năng

180 đối tượng dùng chung một Custom View, không tạo 180 View/Button. Hai Paint, RectF và hiệu ứng nét đứt được tạo một lần; hình học và dữ liệu tạo ngoài `onDraw()`. Bỏ qua đối tượng ngoài vùng nhìn; chữ giữ cỡ màn hình và mã bảng chỉ hiện từ tỷ lệ 0.6. Trạng thái đủ chỗ có vân chéo, đóng có dấu gạch, trống có viền đứt, lựa chọn vẽ ở lớp cuối. Chỉ `invalidate()` khi gesture, lựa chọn hoặc animation thay đổi; không có vòng lặp vẽ lúc đứng yên. Chưa đo FPS hoặc kiểm tra liên tục trên thiết bị thật/250 đối tượng.

## Kiểm tra

Kết quả đã ghi nhận ngày 25/11/2026 cho bộ khung: `assembleDebug`, `lintDebug`, `installDebug` thành công; màn hình khởi động hiển thị trên máy ảo API 36. Lint có 0 lỗi, 4 cảnh báo về phiên bản công cụ và cấu hình backup. Chưa kiểm thử chức năng bản đồ, thiết bị thật hoặc API 26.

Ngày 27/11/2026, chạy lại `assembleDebug lintDebug` trên bản xuất sạch từ các tệp chuẩn bị commit, không có `local.properties`: thành công, tạo được APK. Lint có 0 lỗi, 3 cảnh báo (`OldTargetApi`, `GradleDependency`, `DataExtractionRules`). JDK và SDK được cung cấp qua biến môi trường. Lần kiểm tra này chưa cài hoặc mở lại ứng dụng trên thiết bị.

Sau khi triển khai sơ đồ ngày 27/11/2026: build APK chính và APK kiểm thử thành công; lint 0 lỗi, 4 cảnh báo cấu hình/công cụ (`OldTargetApi`, `AndroidGradlePluginVersion`, `GradleDependency`, `DataExtractionRules`). `checkMapCore` đạt 7 nhóm, 18.813 phép kiểm tra: dữ liệu/tham chiếu, vị trí/phân khu, không chồng lấn, tọa độ, tiêu điểm zoom, giới hạn Pan, resize và hit-testing/biên. Sai số kiểm tra tọa độ là 0.002 đơn vị.

`MapSmokeInstrumentation` đạt 20 kiểm tra trên máy ảo `MSSV24120505_API36` (1080 × 2400, mật độ override 280): chọn/bỏ chọn, pinch bằng MotionEvent hai ngón, giữ tiêu điểm, kéo không phát sinh tap, chọn B-17 sau Pan/Zoom, Reset giữ lựa chọn, xoay dọc/ngang/dọc giữ lựa chọn và tỷ lệ zoom, xem phòng trống/phiên đủ chỗ/đóng. Đã xem ảnh dọc/ngang và kiểm tra thủ công chú thích, zoom vào nền khu A, mở bài A-01. Máy ảo có System UI ANR lúc khởi động nguội; chọn chờ rồi chạy tiếp, không thấy lỗi AndroidRuntime của ứng dụng trong lần kiểm tra. Chưa kiểm tra API 26/thiết bị thật, pinch ở mọi góc, chuyển pinch → kéo trong cùng gesture hoặc đo FPS. Kết quả này chưa thay cho kiểm thử do sinh viên thực hiện.

Chạy kiểm tra lõi từ repository:

```powershell
.\gradlew.bat checkMapCore
```

Bộ kiểm tra Android dùng runner riêng, không cần JUnit/AndroidX Test. Kết nối một máy ảo/thiết bị đang mở khóa, có màn hình tự nhiên theo chiều dọc và cho phép xoay, rồi chạy:

```powershell
.\gradlew.bat assembleDebug assembleDebugAndroidTest
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell am instrument -w vn.edu.mobile.spatialmap.test/vn.edu.mobile.spatialmap.MapSmokeInstrumentation
```

Đọc dòng `PASS: 20 device checks` để xác nhận; nếu có `FAIL` thì bộ thử chưa đạt, kể cả khi lệnh adb trả mã 0. Runner lấy ngưỡng nhận pinch từ thiết bị, xoay màn hình qua UiAutomation và bỏ khóa xoay khi kết thúc; xuất hai ảnh vào thư mục external files của ứng dụng. Bộ thử sẽ mở phiên ứng dụng mới. APK kiểm thử không phải APK dùng để nộp/cài ứng dụng thông thường.

## Nhật ký sử dụng AI Agent

Bảng dưới đây tóm tắt các nhiệm vụ đã ghi nhận trong giai đoạn thiết lập, thiết kế và triển khai. AI-005–AI-007 là ba nhóm công việc của cùng đợt triển khai ngày 27/11/2026, được bổ sung theo nội dung sinh viên đã duyệt.

| Ngày | AI Agent | Nhiệm vụ và phần thay đổi | Hạn chế, kiểm tra và điều chỉnh |
| --- | --- | --- | --- |
| 25/11/2026 | OpenAI Codex | AI-001: thiết lập môi trường và bộ khung Android Java; tạo Gradle Wrapper, script, task VS Code và README. | Sửa qualifier API 27 và escape đường dẫn SDK. Build/lint/install và mở trên API 36 thành công; còn 4 cảnh báo lint, chưa có bản đồ. Sinh viên chọn Java, sau đó rà soát tài liệu và yêu cầu bổ sung AI log cùng hồ sơ môn học. |
| 25/11/2026 | OpenAI Codex | AI-002: bổ sung AI_LOG.md, hồ sơ yêu cầu, kiểm thử, quy trình Git; tạo repo private, cấu hình origin/main và chuẩn bị commit khởi tạo theo yêu cầu push. | Chưa xác nhận thông tin sinh viên, đề tài, hạn nộp và video. Đã xác minh repo private và remote truy cập được. Sinh viên chỉ ra hồ sơ thiếu, yêu cầu bổ sung rồi duyệt bằng yêu cầu push; ghi nhận phần rà soát và điều chỉnh này theo AGENTS.md. |
| 27/11/2026 | OpenAI Codex | AI-003: sinh viên trình bày ý tưởng hội nghị khoa học với nhiều hội trường, phòng họp và poster session ở sảnh ngoài phòng; yêu cầu Agent mô hình hóa, tự đề xuất số đối tượng. Cập nhật mô tả đề tài và mô hình địa điểm–phiên–bài poster. | Sinh viên điều chỉnh ngữ cảnh triển lãm thành hội nghị khoa học và đồng ý hướng thiết kế còn lại. Đề xuất 180 đối tượng, tách quan tâm khỏi đăng ký theo phiên; mới là thiết kế, chưa sinh mã chức năng hoặc có kiểm thử ứng dụng mới. |
| 27/11/2026 | Claude Code (Claude Opus 5.5) | AI-004: thiết kế trải nghiệm gồm bảng tọa độ bố cục 180 đối tượng, phác thảo màn hình dọc/ngang, luồng từ khám phá đến đăng ký và quy tắc hiển thị trạng thái. | Agent tự loại phương án Bottom Sheet ba nấc vì chỉ còn khoảng 56 dp bản đồ; sửa nhãn đè nhau sau khi xem bản render. Năm quyết định (thư viện, sheet ngang, chạm ở toàn cảnh, xác nhận, tab kết quả) chờ sinh viên duyệt; chưa có mã giao diện. |
| 27/11/2026 | OpenAI Codex | AI-005: triển khai các lớp dữ liệu trong `model/`, gồm 180 địa điểm, 14 phiên và 164 bài poster; tách địa điểm, phiên và bài trình bày. | Sửa khu vật lý của phòng theo vị trí sơ đồ; kiểm tra số lượng, ID, tham chiếu và sức chứa bằng bộ kiểm tra lõi. Sinh viên brainstorm ngữ cảnh hội nghị, xác định hội trường/phòng/poster ở sảnh, giao Agent đề xuất số lượng và mô hình hóa; thống nhất hướng sản phẩm và duyệt nhật ký. Dữ liệu chỉ là giả lập trong một khung giờ. |
| 27/11/2026 | OpenAI Codex | AI-006: triển khai `MapCamera`, `HitTester`, `ConferenceMapView`, Activity và tài nguyên; thêm Pan/Zoom, chọn/bỏ chọn, xem thông tin, định vị, Reset View và giữ lựa chọn/camera khi xoay. | Đã kiểm tra các tương tác nền tảng và ảnh dọc/ngang trên API 36. Sinh viên định hướng ưu tiên sơ đồ và tương tác bắt buộc, điều phối bằng yêu cầu kiểm tra tiến độ/tiếp tục triển khai, sau đó duyệt nhật ký. Khung thông tin chưa phải Expandable Bottom Sheet; tìm/lọc, quan tâm và đăng ký chưa có. |
| 27/11/2026 | OpenAI Codex | AI-007: tạo `CoreChecks`, `MapSmokeInstrumentation`, tác vụ Gradle; cập nhật README, hồ sơ tiến độ và kiểm thử. | Sửa hằng số font, điều chỉnh bộ thử pinch theo ngưỡng thiết bị và xoay màn hình qua UiAutomation. Build thành công; lint 0 lỗi/4 cảnh báo; 7 nhóm/18.813 phép kiểm tra lõi và 20 kiểm tra API 36 đạt. Sinh viên rà soát bản nháp, yêu cầu làm rõ vai trò brainstorm/điều phối/review rồi duyệt ghi nhận. Chưa có kết quả chạy thử trực tiếp của sinh viên; chưa thử máy thật/API 26 hoặc đo FPS. |
