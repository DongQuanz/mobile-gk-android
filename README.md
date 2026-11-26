# Interactive Spatial Map

Bài giữa kỳ học phần Phát triển phần mềm cho thiết bị di động, sử dụng Android native và Java. Dự án hiện có màn hình khởi động để kiểm tra môi trường; chưa chọn đề tài cụ thể và chưa triển khai sơ đồ tương tác.

## Thông tin bài nộp

| Mục | Thông tin |
| --- | --- |
| Sinh viên, MSSV, lớp | Chưa điền |
| Đề tài cụ thể | Chưa chọn |
| Hạn nộp | Chưa xác nhận |
| Công nghệ | Android native, Java 17; Custom View/Canvas dự kiến |
| Dữ liệu | Mock data; chưa triển khai |
| GitHub | [DongQuanz/mobile-gk-android](https://github.com/DongQuanz/mobile-gk-android), private |
| Video minh họa | Chưa có; yêu cầu dài 01–05 phút |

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

Bảng dưới đây tóm tắt các nhiệm vụ đã ghi nhận trong giai đoạn thiết lập.

| Ngày | AI Agent | Nhiệm vụ và phần thay đổi | Hạn chế, kiểm tra và điều chỉnh |
| --- | --- | --- | --- |
| 25/11/2026 | OpenAI Codex | AI-001: thiết lập môi trường và bộ khung Android Java; tạo Gradle Wrapper, script, task VS Code và README. | Sửa qualifier API 27 và escape đường dẫn SDK. Build/lint/install và mở trên API 36 thành công; còn 4 cảnh báo lint, chưa có bản đồ. Sinh viên chọn Java, sau đó rà soát tài liệu và yêu cầu bổ sung AI log cùng hồ sơ môn học. |
| 25/11/2026 | OpenAI Codex | AI-002: bổ sung AI_LOG.md, hồ sơ yêu cầu, kiểm thử, quy trình Git; tạo repo private, cấu hình origin/main và chuẩn bị commit khởi tạo theo yêu cầu push. | Chưa xác nhận thông tin sinh viên, đề tài, hạn nộp và video. Đã xác minh repo private và remote truy cập được. Sinh viên chỉ ra hồ sơ thiếu, yêu cầu bổ sung rồi duyệt bằng yêu cầu push; ghi nhận phần rà soát và điều chỉnh này theo AGENTS.md. |
