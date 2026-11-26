# Interactive Spatial Map

Bài giữa kỳ học phần Phát triển phần mềm cho thiết bị di động, sử dụng Android native và Java. Đề tài đã chọn: **Sơ đồ hội nghị khoa học**, thuộc phương án phòng hội nghị/triển lãm. Dự án hiện có màn hình khởi động để kiểm tra môi trường; sơ đồ tương tác chưa được triển khai.

## Thông tin bài nộp

| Mục | Thông tin |
| --- | --- |
| Sinh viên, MSSV, lớp | Chưa điền |
| Đề tài cụ thể | Sơ đồ hội nghị khoa học: hội trường, phòng họp và khu poster |
| Hạn nộp | Chưa xác nhận |
| Công nghệ | Android native, Java 17; Custom View/Canvas dự kiến |
| Dữ liệu | Mock data; chưa triển khai |
| GitHub | [DongQuanz/mobile-gk-android](https://github.com/DongQuanz/mobile-gk-android), private |
| Video minh họa | Chưa có; yêu cầu dài 01–05 phút |

## Phạm vi dự kiến

Ứng dụng cho người tham dự khám phá hội nghị khoa học: các hội trường tổ chức keynote/phiên toàn thể, phòng họp tổ chức phiên chuyên đề hoặc workshop, sảnh và hành lang ngoài phòng dành cho poster session. Người dùng xem phiên báo cáo hoặc nghiên cứu, lưu mục quan tâm và đăng ký tham dự mẫu. Toàn bộ dữ liệu sự kiện và đăng ký là dữ liệu giả lập.

Các phần dự kiến gồm sơ đồ phân khu trên một Canvas với 150–250 đối tượng; Pan/Zoom và chạm chọn; chú thích, tìm kiếm và bộ lọc; Bottom Sheet xem chi tiết, quản lý lựa chọn và định vị đối tượng; đăng ký mẫu; Reset View và giữ trạng thái khi xoay màn hình. Đây là phạm vi thiết kế, chưa phải chức năng đã có.

Bố cục ban đầu đề xuất 180 đối tượng: 4 hội trường, 8 phòng họp, 168 bảng poster trong 4 khu. Mỗi bảng poster là một đối tượng có thể chạm; poster session là phiên hoạt động nhóm nhiều bài trình bày tại một khu. Khi mở bảng, người dùng xem mã bài, tiêu đề, tác giả, đơn vị và tóm tắt, rồi đăng ký phiên poster chứa bài đó. Số lượng có thể điều chỉnh theo bố cục thực tế trong phạm vi đề.

## Thiết kế trải nghiệm (dự kiến)

Bản thiết kế ngày 27/11/2026 đang chờ duyệt; chưa có mã giao diện tương ứng.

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

Sau đó mở **Interactive Spatial Map** trên thiết bị.

## Cấu trúc và kiến trúc hiện tại

```text
app/
  build.gradle
  src/main/
    AndroidManifest.xml
    java/vn/edu/mobile/spatialmap/MainActivity.java
    res/layout/activity_main.xml
    res/values/
    res/values-v27/
    res/drawable/
gradle/wrapper/
build.gradle
settings.gradle
gradle.properties
gradlew
gradlew.bat
```

`MainActivity` nạp giao diện khởi động và xử lý khoảng trống của thanh hệ thống. Chưa có lớp vẽ Canvas, mô hình dữ liệu bản đồ hoặc nguồn trạng thái dùng chung.

## Dữ liệu và trạng thái

Chưa triển khai mock data, bộ lọc hoặc danh sách lựa chọn. Phương án dự kiến tách dữ liệu đối tượng, trạng thái tương tác và lớp vẽ; Canvas và Bottom Sheet dùng cùng nguồn trạng thái. Cơ chế giữ lựa chọn khi xoay màn hình chưa được triển khai hoặc kiểm thử.

Mô hình dự kiến tách đối tượng vật lý (`MapObject`), khu poster (`PosterZone`), phiên (`Session`) và bài poster (`PosterPresentation`). Phiên báo cáo gắn với hội trường/phòng; poster session gắn với khu poster, mỗi bài gắn với một bảng trong khu. Bản đầu dùng một ngày hội nghị và một khung giờ demo chung. Danh sách quan tâm lưu ID đối tượng, đăng ký mẫu lưu ID phiên; bỏ quan tâm không hủy đăng ký và mở nhiều poster không tạo đăng ký trùng cho cùng phiên.

## Tọa độ và hit-testing

Chưa có mã chuyển đổi tọa độ hoặc hit-testing. Phương án dự kiến dùng tỷ lệ `s > 0` và độ dịch chuyển `(tx, ty)`:

```text
screenX = worldX * s + tx
screenY = worldY * s + ty
worldX  = (screenX - tx) / s
worldY  = (screenY - ty) / s
```

Hit-testing dự kiến đổi điểm chạm về tọa độ bản đồ rồi kiểm tra hình học đối tượng. Khi zoom, giữ điểm bản đồ dưới tâm hai ngón tay bằng cách tính lại độ dịch chuyển theo tỷ lệ mới. Quy tắc biên và giới hạn Pan/Zoom sẽ được mô tả theo mã thực tế khi triển khai.

## Hiệu năng

Chưa có mã Canvas hoặc kết quả đo hiệu năng. Khi triển khai, dự kiến tái sử dụng Paint, Path và hình học ngoài `onDraw()`, chỉ yêu cầu vẽ lại khi trạng thái hiển thị thay đổi. Mục tiêu bố cục là 150–250 đối tượng trên một Canvas theo tiêu chí chấm điểm.

## Kiểm tra

Kết quả đã ghi nhận ngày 25/11/2026 cho bộ khung: `assembleDebug`, `lintDebug`, `installDebug` thành công; màn hình khởi động hiển thị trên máy ảo API 36. Lint có 0 lỗi, 4 cảnh báo về phiên bản công cụ và cấu hình backup. Chưa kiểm thử chức năng bản đồ, thiết bị thật hoặc API 26.

Ngày 27/11/2026, chạy lại `assembleDebug lintDebug` trên bản xuất sạch từ các tệp chuẩn bị commit, không có `local.properties`: thành công, tạo được APK. Lint có 0 lỗi, 3 cảnh báo (`OldTargetApi`, `GradleDependency`, `DataExtractionRules`). JDK và SDK được cung cấp qua biến môi trường. Lần kiểm tra này chưa cài hoặc mở lại ứng dụng trên thiết bị.

## Nhật ký sử dụng AI Agent

Bảng dưới đây tóm tắt các nhiệm vụ đã ghi nhận trong giai đoạn thiết lập và thiết kế.

| Ngày | AI Agent | Nhiệm vụ và phần thay đổi | Hạn chế, kiểm tra và điều chỉnh |
| --- | --- | --- | --- |
| 25/11/2026 | OpenAI Codex | AI-001: thiết lập môi trường và bộ khung Android Java; tạo Gradle Wrapper, script, task VS Code và README. | Sửa qualifier API 27 và escape đường dẫn SDK. Build/lint/install và mở trên API 36 thành công; còn 4 cảnh báo lint, chưa có bản đồ. Sinh viên chọn Java, sau đó rà soát tài liệu và yêu cầu bổ sung AI log cùng hồ sơ môn học. |
| 25/11/2026 | OpenAI Codex | AI-002: bổ sung AI_LOG.md, hồ sơ yêu cầu, kiểm thử, quy trình Git; tạo repo private, cấu hình origin/main và chuẩn bị commit khởi tạo theo yêu cầu push. | Chưa xác nhận thông tin sinh viên, đề tài, hạn nộp và video. Đã xác minh repo private và remote truy cập được. Sinh viên chỉ ra hồ sơ thiếu, yêu cầu bổ sung rồi duyệt bằng yêu cầu push; ghi nhận phần rà soát và điều chỉnh này theo AGENTS.md. |
| 27/11/2026 | OpenAI Codex | AI-003: sinh viên trình bày ý tưởng hội nghị khoa học với nhiều hội trường, phòng họp và poster session ở sảnh ngoài phòng; yêu cầu Agent mô hình hóa, tự đề xuất số đối tượng. Cập nhật mô tả đề tài và mô hình địa điểm–phiên–bài poster. | Sinh viên điều chỉnh ngữ cảnh triển lãm thành hội nghị khoa học và đồng ý hướng thiết kế còn lại. Đề xuất 180 đối tượng, tách quan tâm khỏi đăng ký theo phiên; mới là thiết kế, chưa sinh mã chức năng hoặc có kiểm thử ứng dụng mới. |
| 27/11/2026 | Claude Code (Claude Opus 5.5) | AI-004: thiết kế trải nghiệm gồm bảng tọa độ bố cục 180 đối tượng, phác thảo màn hình dọc/ngang, luồng từ khám phá đến đăng ký và quy tắc hiển thị trạng thái. | Agent tự loại phương án Bottom Sheet ba nấc vì chỉ còn khoảng 56 dp bản đồ; sửa nhãn đè nhau sau khi xem bản render. Năm quyết định (thư viện, sheet ngang, chạm ở toàn cảnh, xác nhận, tab kết quả) chờ sinh viên duyệt; chưa có mã giao diện. |
