<div align="center">

**[English](README.md) · Tiếng Việt**

<img src="docs/images/readme-banner.svg" width="100%" alt="ExpoFlow — Interactive Conference Map">

**180 địa điểm · Một Canvas · Android native**

[Xem video 2:34](https://youtu.be/lIN6iTr8boc) &nbsp; · &nbsp; [Chạy ứng dụng](#build-và-chạy) &nbsp; · &nbsp; [Kiểm thử](#kiểm-tra) &nbsp; · &nbsp; [Nhật ký AI](#nhật-ký-sử-dụng-ai-agent)

</div>

# Sơ đồ hội nghị khoa học

Bài giữa kỳ học phần Phát triển phần mềm cho thiết bị di động, sử dụng Android native và Java. Đề tài: **Sơ đồ hội nghị khoa học**, thuộc phương án phòng hội nghị/triển lãm. Ứng dụng vẽ 180 địa điểm trên một Canvas, hỗ trợ Pan có biên, Pinch-to-Zoom, chạm chọn, tìm kiếm và lọc, danh sách quan tâm, đăng ký mẫu theo phiên trong Bottom Sheet hai nấc và Reset View có chuyển động.

## Thông tin bài nộp

| Mục | Thông tin |
| --- | --- |
| Sinh viên, MSSV, lớp | Ngô Nguyễn Đông Quân — 24120505 — 24TN |
| Đề tài cụ thể | Sơ đồ hội nghị khoa học: hội trường, phòng họp và khu poster |
| Hạn nộp | 00:00 ngày 30/11/2026 (giờ Việt Nam, UTC+7) |
| Công nghệ | Android native, Java 17; Custom View/Canvas; AndroidX AppCompat, Material Components, Lifecycle (ViewModel, SavedStateHandle) |
| Dữ liệu | Mock data cục bộ, không cần mạng khi chạy |
| GitHub | [DongQuanz/mobile-gk-android](https://github.com/DongQuanz/mobile-gk-android), public (đã xác minh ngày 29/11/2026) |
| Video minh họa | [YouTube](https://youtu.be/lIN6iTr8boc) (2 phút 34 giây, không công khai) |
| Tài liệu kèm theo | [Nhật ký AI chi tiết](docs/AI_LOG.md), [kế hoạch và kết quả kiểm thử](docs/TEST_PLAN.md), [đặc tả trải nghiệm](design/UX_DESIGN.md), [script tạo dữ liệu ACL](tools/acl/) |

## Nội dung

[Trải nghiệm](#chức-năng) · [Thiết kế](#thiết-kế-trải-nghiệm) · [Hướng dẫn chạy](#build-và-chạy) · [Kiến trúc](#cấu-trúc-và-kiến-trúc) · [Dữ liệu](#dữ-liệu-và-trạng-thái) · [Tọa độ](#tọa-độ-và-hit-testing) · [Hiệu năng](#hiệu-năng) · [Đối chiếu đề](#đối-chiếu-yêu-cầu-đề-bài) · [AI log](#nhật-ký-sử-dụng-ai-agent)

## Ảnh minh họa

Ảnh chụp trên máy ảo Android API 36 (1080 × 2400) ngày 29/11/2026.

| Toàn cảnh, chọn hội trường H3 | Phóng to Khu B | Tìm "DICH MAY", tab Kết quả |
| --- | --- | --- |
| <img src="docs/images/01-overview-portrait.png" width="240" alt="Toàn cảnh sơ đồ ở màn dọc, hội trường H3 đang được chọn"> | <img src="docs/images/02-zone-b-zoomed.png" width="240" alt="Khu poster B khi phóng to, hiện mã bảng và đầu tên bài"> | <img src="docs/images/04-results-portrait.png" width="240" alt="Đang lọc theo từ khóa, các mục không khớp bị làm mờ, tab Kết quả có 42 mục"> |

| Màn ngang, chọn bảng B-22 | Màn ngang, tab Kết quả và B-17 đã đăng ký |
| --- | --- |
| <img src="docs/images/03-landscape-selected.png" width="400" alt="Màn ngang, Bottom Sheet neo bên phải, bảng B-22 đang được chọn"> | <img src="docs/images/05-results-landscape.png" width="400" alt="Màn ngang khi lọc, B-17 được chọn và đã đăng ký phiên P-B"> |

## Chức năng

Ứng dụng cho người tham dự khám phá hội nghị khoa học: các hội trường tổ chức keynote/phiên toàn thể, phòng họp tổ chức phiên chuyên đề hoặc workshop, sảnh và hành lang ngoài phòng dành cho poster session. Người dùng xem phiên báo cáo hoặc nghiên cứu, lưu mục quan tâm và đăng ký tham dự mẫu. Hội nghị "SciConf 2026", phòng, lịch, chủ tọa, sức chứa và đăng ký là mô phỏng; 164 bài poster là bài thật của ACL 2024 (xem mục Dữ liệu và ghi nguồn).

Đã triển khai:

- **Sơ đồ:** 4 hội trường, 8 phòng họp và 168 bảng poster theo bố cục phân khu, vẽ kiểu sa bàn 2.5D: mỗi khối có mặt bên phải và dưới, phòng có bóng đổ, sàn tòa nhà là tấm dày đặt trên nền lưới chấm. Bốn tình trạng phiên (còn nhận, đủ chỗ, đã đóng, không có phiên) phân biệt bằng màu kèm ký hiệu; nhãn khu là viên thuốc theo màu chủ đề; tường, biển Lối vào, quầy Thông tin và Sảnh đón là mốc định hướng chỉ để vẽ. Legend rút gọn ở góc bản đồ, chạm để mở chú thích đầy đủ.
- **Tương tác:** Pan có biên, zoom quanh tâm hai ngón, nút +/−; chạm chọn, chạm lại hoặc chạm khoảng trống để bỏ chọn; chạm nền khu poster ở toàn cảnh để zoom vào khu; Reset View có chuyển động, giữ lựa chọn và bộ lọc.
- **Tìm kiếm và lọc:** tìm theo mã, tên địa điểm, tiêu đề phiên/bài, chủ tọa và tác giả, không phân biệt hoa thường hay dấu tiếng Việt. Chip lọc theo loại, khu, chủ đề, tình trạng và "Chỉ mục quan tâm". Dải kết quả hiển thị điều kiện, số kết quả và số mục quan tâm nằm ngoài bộ lọc; có nút xóa lọc và kiểu cảnh báo khi không có kết quả. Mục không khớp được làm mờ nhưng vẫn chạm xem được.
- **Bottom Sheet hai nấc:** phần đầu luôn hiển thị thẻ màu ghi tên phiên, mã, tên, tình trạng và hai nút Quan tâm/Đăng ký. Tab Chi tiết hiển thị phiên hoặc bài poster, thanh sức chứa và nút định vị; tab Quan tâm liệt kê mục đã lưu và các phiên đã đăng ký, chạm để định vị, nút ✕ để xóa, Snackbar có Hoàn tác. Khi tìm/lọc, tab Kết quả xuất hiện kèm số lượng và danh sách khớp theo thứ tự sơ đồ; chạm một mục để chọn/định vị và giữ tab đang xem. Kết quả rỗng có hướng dẫn và nút xóa lọc. Xóa hết điều kiện khi đang ở tab Kết quả sẽ về Chi tiết, giữ lựa chọn, quan tâm và đăng ký. Thanh tab có thể cuộn ngang khi màn hình hoặc cỡ chữ không đủ chỗ.
- **Đăng ký mẫu:** thẻ xác nhận nằm ngay trong sheet; mỗi phiên chỉ đăng ký một lần, kể cả khi mở từ bảng poster khác cùng phiên. Phiên đủ chỗ, đã đóng hoặc trống thì không đăng ký được, kèm lý do. Hủy đăng ký thực hiện ngay và có Hoàn tác.
- **Giữ trạng thái:** lựa chọn, danh sách quan tâm, đăng ký, bộ lọc, nhóm chip đang mở, tab, nấc sheet, thẻ xác nhận đang chờ và camera đều được giữ khi xoay màn hình và khi hệ thống dừng tiến trình nền rồi mở lại.

Chưa triển khai: minimap và lưu đăng ký lâu dài ngoài vòng đời ứng dụng.

## Thiết kế trải nghiệm

Đặc tả đầy đủ ở [design/UX_DESIGN.md](design/UX_DESIGN.md), bản phác thảo dọc/ngang ở [design/ux-sketch.html](design/ux-sketch.html) (mở bằng trình duyệt). Bản phác thảo là thiết kế ban đầu; giao diện hiện tại theo các mô tả dưới đây.

- **Bố cục sơ đồ:** bản đồ 2000 × 1360 đơn vị, chia ba dải ngang. Bốn hội trường ở trên, bốn khu poster ở sảnh giữa (mỗi khu 7 cột × 6 hàng bảng), tám phòng họp ở dưới; trục chính rộng 120 đơn vị nối lối vào với hành lang Bắc và Nam. Mỗi khu poster nằm dưới hội trường cùng chủ đề.
- **Màn hình dọc:** thanh tiêu đề, ô tìm kiếm và chip lọc ở trên, hàng tùy chọn của nhóm chip đang mở nằm ngay bên dưới. Canvas ở giữa với nút Toàn cảnh và +/− ở mép phải, legend rút gọn ở góc trái. Bottom Sheet hai nấc: nấc thu gọn cao bằng phần đầu sheet (đo khi chạy, khoảng 170 dp trên máy thử); nấc mở rộng cao `min(60% chiều cao, chiều cao − thanh công cụ − 160 dp)`. Khi sheet mở, nút Toàn cảnh bám theo mép sheet, nút +/− và legend tạm ẩn.
- **Màn hình ngang:** tiêu đề, tìm kiếm và chip lọc gộp thành một hàng; Bottom Sheet neo góc dưới phải, rộng `min(360 dp, ½ chiều rộng)`, mở rộng đến sát thanh công cụ. Bản đồ phủ toàn bộ chiều ngang nhưng Fit/Reset căn theo phần bên trái cột sheet.
- **Mức chi tiết:** toàn cảnh hiện nhãn khu và mã địa điểm; zoom vào sẽ lần lượt hiện chủ đề khu, mã từng bảng, rồi mã kèm đầu tên bài khi bảng đủ lớn. Nhãn giữ cỡ chữ trên màn hình, theo cỡ chữ hệ thống tối đa 1,3 lần; nhãn chỉ vẽ khi vừa trọn, tên phòng bỏ khi không vừa và trạng thái lùi về ký hiệu `+ = × —`.
- **Luồng chính:** toàn cảnh → tìm/lọc → chạm đối tượng → xem chi tiết → quan tâm → xác nhận đăng ký mẫu ngay trong Bottom Sheet → xem lại danh sách quan tâm và phiên đã đăng ký. Phiên đủ chỗ hoặc đóng đăng ký chỉ cho xem thông tin, kèm lý do.

## Build và chạy

Cần JDK 17 trở lên, Android SDK Platform 36, Build Tools 36.0.0 và thiết bị Android 8.0 (API 26) trở lên. Gradle Wrapper 9.6.0 và Android Gradle Plugin 9.4.1 đã được cấu hình trong dự án.

Clone repository rồi mở thư mục chứa `settings.gradle` bằng Android Studio. Chọn Gradle JDK phù hợp, cài SDK còn thiếu theo thông báo, đồng bộ Gradle và chạy module `app`. Android Studio tạo `local.properties` cho đường dẫn SDK của máy; tệp này không được đưa vào Git.

Hoặc cấu hình `JAVA_HOME` trỏ tới JDK, `ANDROID_HOME` trỏ tới Android SDK rồi chạy PowerShell tại thư mục repository:

```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat lintDebug
```

Trên macOS/Linux dùng `sh ./gradlew assembleDebug` và `sh ./gradlew lintDebug`. Lần đầu cần Internet để tải Gradle và các thư viện AndroidX/Material (`appcompat 1.7.1`, `material 1.13.0`, `lifecycle 2.9.4`) từ Google Maven và Maven Central.

APK debug được tạo tại `app/build/outputs/apk/debug/app-debug.apk`. Khi thiết bị hoặc máy ảo đã kết nối, chạy:

```powershell
.\gradlew.bat installDebug
```

Sau đó mở **ExpoFlow** trên thiết bị.

## Cấu trúc và kiến trúc

```text
app/
  build.gradle
  src/main/
    AndroidManifest.xml
    java/vn/edu/mobile/spatialmap/
      MainActivity.java, MapViewModel.java
      model/ (Bounds, MapObject, PosterZone, Session,
              PosterPresentation, ConferenceData, AclPapers)
      state/ (ConferenceState, MapFilter, SearchIndex)
      map/ (MapCamera, HitTester, ConferenceMapView)
    res/layout/ (activity_main, sheet, map_area, search_field,
                 filter_groups, filter_options)
    res/layout-land/activity_main.xml
    res/values/ (strings, colors, styles)
    res/values-v27/
    res/drawable/ (icon vector, huy hiệu, chevron, nền sheet và thẻ track)
  src/test/java/vn/edu/mobile/spatialmap/CoreChecks.java
  src/androidTest/java/vn/edu/mobile/spatialmap/
    MapSmokeInstrumentation.java, MapPerformanceChecks.java, DemoTouchOverlay.java
design/          UX_DESIGN.md (đặc tả), ux-sketch.html (phác thảo)
docs/            AI_LOG.md, TEST_PLAN.md, images/, measurements/
tools/acl/       script sinh AclPapers.java từ ACL Anthology
gradle/wrapper/
build.gradle
settings.gradle
gradle.properties
gradlew
gradlew.bat
```

Ứng dụng chia thành bốn lớp, luồng dữ liệu một chiều:

| Lớp | Thành phần | Trách nhiệm |
| --- | --- | --- |
| Dữ liệu | `model/` | Java thuần, trường bất biến, danh sách chỉ đọc; không phụ thuộc Android. |
| Trạng thái | `state/`, `MapViewModel` | `ConferenceState` là nguồn trạng thái duy nhất và giữ mọi quy tắc nghiệp vụ (lọc, quan tâm, đăng ký). `MapViewModel` là điểm sửa duy nhất: gọi `ConferenceState`, ghi vào `SavedStateHandle` rồi phát `LiveData` một lần. |
| Vẽ và gesture | `map/` | `MapCamera` xử lý toán học góc nhìn, `HitTester` tìm đối tượng theo tọa độ world. `ConferenceMapView` chỉ đọc trạng thái để vẽ và báo sự kiện chạm, không tự sửa dữ liệu. |
| Giao diện | `MainActivity`, layout | Chuyển thao tác người dùng thành lệnh gửi ViewModel; khi nhận trạng thái mới thì render lại Canvas, chip lọc, dải kết quả, tab, phần đầu sheet và nội dung sheet từ cùng một giá trị. |

Nhờ vậy, chọn trên Canvas cập nhật sheet, còn chọn trong danh sách thì định vị và vẽ viền chọn trên Canvas: hai chiều đồng bộ qua một trạng thái chứ không qua callback chéo giữa các View. Activity xử lý system insets (thanh hệ thống, notch, bàn phím) ở View gốc; bố cục dọc/ngang dùng hai tệp `activity_main.xml` chung các phần `include`.

## Dữ liệu và trạng thái

`ConferenceData.createDemo()` tạo 180 địa điểm, 4 khu, 14 phiên và 164 bài poster trong khung giờ 09:00–10:30. Có 8 phiên còn nhận, 3 đủ chỗ, 3 đóng đăng ký; R6/R8 và D-39…D-42 không có phiên. Mỗi đối tượng có ID ổn định, vùng chữ nhật, khu vật lý và tham chiếu phiên/bài. Phiên poster dùng chung cho các bảng trong khu, không có sức chứa độc lập cho từng bảng. Tên phiên, chủ tọa và số chỗ là dữ liệu mô phỏng.

**Ghi nguồn dữ liệu poster.** 164 bài poster (tiêu đề, tác giả, đơn vị, tóm tắt) lấy từ siêu dữ liệu [ACL Anthology](https://aclanthology.org/) của *Proceedings of the 62nd Annual Meeting of the Association for Computational Linguistics (Volume 1: Long Papers)*, ACL 2024, tệp [`data/xml/2024.acl.xml`](https://github.com/acl-org/acl-anthology/blob/master/data/xml/2024.acl.xml), theo giấy phép [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/) ([chính sách bản quyền ACL Anthology](https://aclanthology.org/faq/copyright)). Thay đổi: danh sách tác giả rút còn 5 người kèm "et al.", tối đa 2 đơn vị, chuẩn hóa khoảng trắng; bài được chọn theo từ khóa trong tiêu đề thành 4 khu (hỏi đáp & truy xuất, đa ngôn ngữ & dịch máy, an toàn & độ tin cậy LLM, đa phương thức & hội thoại). Mã Anthology của từng bài hiển thị trong Bottom Sheet. Việc xếp bài vào phiên, bảng, phòng và giờ là mô phỏng, không phải chương trình của ACL 2024 và không phản ánh lịch trình của tác giả. Dữ liệu sinh sẵn trong `model/AclPapers.java` bằng script trong [tools/acl/](tools/acl/).

Trạng thái tương tác nằm trong `ConferenceState`, tách khỏi dữ liệu gốc:

| Trường | Ý nghĩa |
| --- | --- |
| `selectedId` | Đối tượng đang xem, có thể rỗng. |
| `interests` | Danh sách ID quan tâm, giữ thứ tự thêm, không trùng. |
| `registrations` | Phiên đã đăng ký mẫu → bảng/địa điểm đã dùng để đăng ký. |
| `filter` (`MapFilter`) | Từ khóa, tập giá trị theo nhóm loại/khu/chủ đề/tình trạng, cờ chỉ mục quan tâm. Cùng nhóm là OR, khác nhóm và với từ khóa là AND. |
| `pendingSessionId` | Phiên đang chờ xác nhận; tự hủy khi chọn đối tượng khác. |
| `sheetExpanded`, `tab`, `openFilterGroup` | Nấc sheet, tab Chi tiết/Quan tâm/Kết quả đang xem, nhóm chip đang mở. Tab Kết quả chỉ tồn tại khi bộ lọc hoạt động, kể cả khi không có kết quả. |

Các quy tắc chính: bộ lọc chỉ đổi hiển thị, không bỏ chọn và không xóa quan tâm hay đăng ký; Reset View không xóa bộ lọc. Bỏ quan tâm không hủy đăng ký. Sức chứa hiển thị cộng thêm một chỗ của người dùng khi đã đăng ký (P-B 64/80 → 65/80), nên phiên vừa được lấp chỗ cuối sẽ chuyển sang tình trạng đủ chỗ. Tập mục khớp lọc được tính lại khi bộ lọc, danh sách quan tâm hoặc đăng ký thay đổi, không tính trong `onDraw()`. `SearchIndex` chuẩn hóa văn bản một lần khi khởi tạo: tách dấu bằng `Normalizer` NFD, bỏ dấu, đổi `đ` thành `d`, chuyển chữ thường.

Mỗi thay đổi được ghi vào `SavedStateHandle` dưới dạng chuỗi và danh sách chuỗi để hỗ trợ khôi phục trạng thái. Đã kiểm tra trên API 36: xoay màn hình, và một lần hệ thống dừng tiến trình nền (`am kill` khi ứng dụng ở nền) rồi mở lại vẫn khôi phục lọc, nhóm chip đang mở, lựa chọn, quan tâm, tab, nấc sheet và camera. Khi khôi phục, danh sách quan tâm loại ID không tồn tại hoặc trùng; đăng ký loại mã phiên không tồn tại. Camera lưu tâm world của vùng nhìn `V` và tỷ lệ tương đối `scale / fitScale`; khi tạo lại giao diện, ứng dụng chờ sheet và các lớp phủ hoàn tất layout trước khi khôi phục camera theo `V` cuối, tránh kẹp mất zoom ở vùng nhìn tạm thời.

## Tọa độ và hit-testing

`MapCamera` dùng tọa độ màn hình theo dp, tỷ lệ `s > 0` và độ dịch `(tx, ty)`:

```text
screenX = worldX * s + tx
screenY = worldY * s + ty
worldX  = (screenX - tx) / s
worldY  = (screenY - ty) / s
```

View đổi pixel đầu vào thành dp bằng mật độ thiết bị; Canvas áp mật độ một lần, sau đó vẽ theo cùng phép biến đổi trên. Bản đồ rộng 2000 × 1360 đơn vị, `maxScale = 2.5`.

**Vùng nhìn hiệu dụng `V`.** Canvas phủ cả phần nằm dưới Bottom Sheet để không lộ khoảng trống ở góc bo của sheet, nhưng Fit, Reset, định vị và giới hạn Pan chỉ tính trên `V`: phần View trừ đi các lớp phủ. Ở màn dọc, mép dưới `V` theo vị trí sheet trong lúc kéo và ở cả hai nấc; ở màn ngang, bỏ cột sheet bên phải. Khi đang lọc, `V` còn bỏ dải kết quả ở trên. Sheet mở rộng có thể che quá nửa chiều cao View; camera chỉ chặn các inset bất hợp lệ để luôn còn ít nhất 1 dp trên mỗi trục.

```text
V = [insetLeft, insetTop, width − insetRight, height − insetBottom]
fitScale = min(V.width / 2080, V.height / 1440)
tâm V    = (V.left + V.width / 2, V.top + V.height / 2)
```

Khi zoom, tính world dưới tiêu điểm theo tỷ lệ cũ, rồi đặt `tx = focusX − worldX * newScale` (tương tự trục y). Cuối cùng kẹp camera theo biên. Theo mỗi trục, nếu bản đồ nhỏ hơn `V` thì căn giữa trong `V`; nếu lớn hơn, giới hạn độ dịch trong `[V.start + V.size − worldSize * s − margin, V.start + margin]`, với `margin = min(48dp, V.size / 4)`.

Khi `V` đổi do xoay màn hình, kéo sheet, sheet đổi kích thước hoặc dải lọc xuất hiện, camera giữ điểm world ở tâm `V` và tỷ lệ `s / fitScale`, rồi giới hạn lại. Animation camera đang chạy được dừng khi inset đổi để tránh tiếp tục về đích tính theo vùng nhìn cũ. Reset nội suy tâm/tỷ lệ trong 300 ms, tôn trọng thiết lập tắt animation của hệ thống, giữ lựa chọn và bộ lọc. Định vị đưa đối tượng vào tâm `V` với tỷ lệ tối thiểu 0,6 cho hội trường, 0,8 cho phòng, 1,2 cho bảng, không thu nhỏ nếu đang zoom sâu hơn; không cộng thêm độ bù sheet vì `V` đã loại phần bị che. Sau định vị, viền chọn nháy hai lần.

Hit-testing đổi điểm chạm về world và kiểm tra hình chữ nhật **gồm cả biên**; hình nhỏ nhất được ưu tiên nếu có chồng lấn. Khi không trúng hình, lấy mục gần nhất trong 8 dp tính theo khoảng cách Euclid đến hình chữ nhật; bằng khoảng cách thì ưu tiên hình nhỏ. Ở `s < 0.35`, bảng poster chỉ nhận chạm chính xác trong hình, không nới vùng; chạm nền khu sẽ zoom vào khu. Màu góc bo là phần trang trí, vùng hit vẫn là chữ nhật. Gesture vượt touch slop hoặc có từ hai ngón sẽ không tạo tap khi nhấc tay; khi nhấc một ngón sau pinch, cập nhật lại điểm kéo để tránh nhảy camera.

## Hiệu năng

180 đối tượng dùng chung một Custom View, không tạo 180 View/Button. Các Paint (hình, chữ thường, chữ đậm, chú thích, vân chéo, lưới, vignette), một RectF, một Path, hiệu ứng nét đứt và các shader được tạo một lần; shader vignette chỉ tạo lại khi kích thước View đổi. Hình học, dữ liệu, nhãn khu và chỉ mục tìm kiếm tạo ngoài `onDraw()`. Bỏ qua đối tượng ngoài vùng nhìn; mã bảng chỉ hiện từ tỷ lệ 0,6. Vân chéo của trạng thái đủ chỗ là một `LinearGradient` lặp, neo theo gốc world, nên mỗi đối tượng chỉ cần một lệnh vẽ thay vì clip và nhiều đường kẻ; lưới chấm nền là một `BitmapShader` vẽ bằng một lệnh `drawPaint`. Mặt bên 2.5D là một hình sáu cạnh dùng chung Path, độ dày theo tỷ lệ zoom trong giới hạn cố định. Đóng có dấu gạch, trống có viền đứt. Mục ngoài bộ lọc được làm mờ bằng cách nhân alpha vào màu của Paint, không dùng `saveLayer`. Dấu trang quan tâm và huy hiệu ✓ đã đăng ký giữ kích thước cố định trên màn hình; lựa chọn vẽ ở lớp cuối. `onDraw()` chỉ tra cứu tập ID khớp lọc đã tính sẵn (`HashSet`). Chỉ `invalidate()` khi gesture, trạng thái hoặc animation thay đổi; không có vòng lặp vẽ lúc đứng yên.

Danh sách Quan tâm và Kết quả trong sheet được dựng lại từ trạng thái mỗi lần thay đổi, dùng tập ID khớp đã tính sẵn thay vì chạy tìm kiếm riêng. Hiện chưa dùng RecyclerView hoặc đo khung hình khi cập nhật danh sách đủ 180 mục. Chọn một hàng giữ vị trí cuộn; đổi điều kiện lọc trong tab Kết quả đưa danh sách về đầu. AndroidX/Material và dữ liệu 164 bài ACL làm APK debug khoảng 6,9 MB.

Đã đo lại bản release 2.5D ngày 29/11/2026 trên API 36, 1080 × 2400, mật độ 280, GPU phần mềm SwiftShader: hai mức zoom, mỗi mức hai lượt, 300–301 mẫu mỗi lượt. Thời gian ghi lệnh vẽ p50 là 1,76–3,81 ms, nhưng thời gian hoàn thành khung p50 là 310,39–385,60 ms; máy ảo vẫn giật. Settings cùng môi trường cũng có 97,64% khung giật, nhưng cách cấp input khác nên chỉ dùng làm mốc môi trường. **Chưa xác nhận độ mượt**, không quy đổi thời gian ghi lệnh vẽ thành FPS và không kết luận toàn bộ độ trễ do máy ảo. Số liệu, cách đo và giới hạn ở [TEST_PLAN](docs/TEST_PLAN.md#bản-release-25d--29112026), dữ liệu gốc ở [docs/measurements/](docs/measurements/2026-11-29-api36-release/). Đã bổ sung lượt đo máy thật bên dưới; chưa đo GPU host sau 2.5D hoặc với 250 đối tượng.

**Máy thật:** OPPO Reno14 F 5G, Android 16/API 36, 1080 × 2372, mật độ 480. Sinh viên xác nhận thao tác bằng tay mượt; cửa sổ đo bản release có **533 khung, 15 khung trễ (2,81%), p50 17 ms, p90 19 ms**. Phép đo bằng input tự động có p50 20,83–21,01 ms trên 1.196 mẫu; không quy đổi thời gian thành FPS hay coi hai cách cấp input là tương đương. Số đo này lấy trước bản sửa khôi phục camera; lớp vẽ không đổi. [Bằng chứng máy thật](docs/measurements/2026-11-29-oppo/).

## Kiểm tra

Kết quả ngày 29/11/2026 trên máy ảo API 36 (1080 × 2400), API 26 (1080 × 1920) và bản nguồn kiểm tra từ clone:

| Kiểm tra | Kết quả |
| --- | --- |
| Build | `checkMapCore assembleDebug assembleDebugAndroidTest lintDebug` thành công |
| Kiểm tra Java thuần | `checkMapCore`: 11 nhóm, 19.041 phép kiểm tra đạt (dữ liệu, phân khu, tọa độ round-trip, zoom tại tiêu điểm, giới hạn Pan, vùng nhìn `V`, hit-testing gồm biên, lọc, quan tâm/đăng ký) |
| Lint | 0 lỗi; 13 cảnh báo ở project, 12 ở clone sạch (lần clone không hiện cảnh báo phiên bản Gradle trực tuyến) |
| Clone sạch | Clone GitHub build/chạy được; đồng bộ bảy tệp sửa cuối rồi clean build đạt 75/75 tác vụ, JVM 19.041 phép, không cần `local.properties`; cache dependency dùng chung |
| Kiểm tra trên thiết bị | Suite chính đạt 62 kiểm tra trên API 36 và API 26 (chọn/bỏ chọn, pinch, kéo, hit-testing sau Pan/Zoom, Reset, xoay, lọc và kết quả rỗng, Bottom Sheet, quan tâm/đăng ký, tab Kết quả); API 26 đạt thêm suite `edge` 29 kiểm tra |
| Trường hợp biên và chữ lớn | Suite `edge`: 29 kiểm tra ở cỡ chữ 1,3; suite `font`: 18 kiểm tra ở cỡ chữ 2,0, gồm 180 kết quả, 80 mục quan tâm, xoay dọc/ngang và chữ trên nút không bị cắt |
| OPPO máy thật | Suite chính 62 và biên 29 đạt trước bản sửa camera; bản cuối đạt **9 kiểm tra hồi quy camera** ở sheet mở/thu gọn |
| Process death | Bản cuối giữ lựa chọn, lọc, quan tâm, đăng ký, tab, nấc sheet và camera sau `am kill`; ảnh vùng bản đồ trước/sau khớp |

Kết quả từng giai đoạn, lỗi phát hiện nhờ kiểm thử, số đo khung hình và 28 ca kiểm thử: [docs/TEST_PLAN.md](docs/TEST_PLAN.md).

Lượt rà soát hồ sơ cuối đã chạy lại JVM/build/lint thành công: 74 tác vụ, 7 thực thi/67 đã cập nhật; 19.041 phép kiểm tra đạt, lint 0 lỗi/13 cảnh báo. Không có thiết bị adb kết nối trong lượt này nên kết quả thiết bị ở bảng trên thuộc các lần chạy đã ghi trước đó.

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

Kết quả đạt khi có dòng `PASS: 62 device checks`; dòng `FAIL` nghĩa là bộ thử chưa đạt, kể cả khi lệnh adb trả mã 0. Bộ thử tự xoay màn hình qua UiAutomation và xuất sáu ảnh chụp vào thư mục external files của ứng dụng. Nếu thao tác chạm báo lỗi "not directed at a window owned by", một cửa sổ hệ thống đang che ứng dụng; đóng cửa sổ đó rồi chạy lại.

Các bộ thử bổ sung dùng cùng runner:

```powershell
# Pinch gần góc, chuyển pinch sang kéo, sheet mở rộng và danh sách dài.
adb shell am instrument -w -e suite edge vn.edu.mobile.spatialmap.test/vn.edu.mobile.spatialmap.MapSmokeInstrumentation

# Danh sách 180 kết quả, 80 mục quan tâm, cuộn/chọn và xoay với chữ lớn.
adb shell settings put system font_scale 1.3
adb shell am instrument -w -e suite font vn.edu.mobile.spatialmap.test/vn.edu.mobile.spatialmap.MapSmokeInstrumentation
adb shell settings put system font_scale 2.0
adb shell am instrument -w -e suite font vn.edu.mobile.spatialmap.test/vn.edu.mobile.spatialmap.MapSmokeInstrumentation
adb shell settings put system font_scale 1.0
```

Suite `edge` có 29 kiểm tra; suite `font` có 18 kiểm tra mỗi lần chạy. Khôi phục cỡ chữ ban đầu của thiết bị sau kiểm thử. Bộ thử tạo dữ liệu quan tâm phục vụ kiểm tra trong phiên chạy; không dùng kết quả chuẩn bị dữ liệu làm bằng chứng về tốc độ thao tác của người dùng.

Suite `perf` đo bản đang cài bằng cùng runner, thu `FrameMetrics` và `gfxinfo` tại hai mức zoom, lặp hai lần. Nếu đo release, dùng APK release ký cục bộ bằng cùng chứng thư với APK kiểm thử để Android cho phép chạy Instrumentation; không thêm khóa ký vào repository. Lưu CSV và báo cáo trong thư mục external files của ứng dụng:

```powershell
adb shell am instrument -w -e suite perf vn.edu.mobile.spatialmap.test/vn.edu.mobile.spatialmap.MapSmokeInstrumentation
```

## Video minh họa

[Xem trên YouTube](https://youtu.be/lIN6iTr8boc). Video dài 2 phút 34 giây (2560 × 1440), thuyết minh bằng giọng của sinh viên. Bảy phần lần lượt thể hiện đủ các nội dung đề yêu cầu:

| Thời điểm | Nội dung |
| --- | --- |
| 0:05 | Pinch-to-Zoom quanh tâm hai ngón, Pan có biên, nút +/− |
| 0:29 | Chọn và bỏ chọn hội trường, bảng poster sau khi Pan/Zoom |
| 0:50 | Tìm kiếm không dấu, làm mờ mục không khớp, chip lọc, kết quả rỗng |
| 1:23 | Bottom Sheet hai nấc, tab Kết quả, chọn hàng để định vị |
| 1:39 | Đồng bộ trạng thái: quan tâm, đăng ký có xác nhận, bảng cùng phiên |
| 2:06 | Reset View giữ lựa chọn và bộ lọc |
| 2:15 | Xoay ngang rồi xoay dọc, trạng thái được giữ |

Cách thực hiện: thao tác trên ứng dụng chạy bằng bộ thử `-e suite demo` của `MapSmokeInstrumentation` trên máy ảo API 36. Bộ thử gửi `MotionEvent` thật (một và hai ngón) với nhịp như người dùng, còn `DemoTouchOverlay` vẽ vị trí ngón tay lên màn hình, vì sự kiện được tiêm không hiện qua tùy chọn "Hiển thị thao tác chạm" của hệ thống. Màn hình được quay bằng trình ghi của máy ảo. Do máy ảo kết xuất bằng GPU phần mềm, mỗi cử chỉ chạy chậm hơn dự kiến nhiều lần; khi dựng, riêng các đoạn cử chỉ được tăng tốc về thời lượng đã lập trình, các khoảng dừng và hoạt ảnh của ứng dụng giữ tốc độ thực. Vì vậy video minh họa chức năng, không dùng làm bằng chứng về độ mượt (xem mục Hiệu năng). Nhạc nền được tổng hợp bằng mã, không dùng âm thanh của bên thứ ba.

## Đối chiếu yêu cầu đề bài

| Hạng mục | Phần đã triển khai / bằng chứng | Đánh giá hiện tại |
| --- | --- | --- |
| Canvas, bố cục, trạng thái | 180 đối tượng trên một Canvas; 4 khu poster, lối đi, nhãn; 4 tình trạng phiên và viền chọn riêng | Đã triển khai; xem ảnh và TC-01/02 |
| Pan, Pinch-to-Zoom, hit-testing | Giới hạn biên/tỷ lệ, giữ tiêu điểm khi chưa bị chặn biên, đổi tọa độ và kiểm tra sát biên | JVM và bộ thử thiết bị đạt trong phạm vi công bố |
| Legend, tìm/lọc, Reset View | Có chỉ báo điều kiện, kết quả rỗng, xóa lọc; Reset giữ lựa chọn/bộ lọc | Đã triển khai; TC-08–10/13 |
| Expandable Bottom Sheet | Hai nấc, cuộn, chọn/định vị, xóa/Hoàn tác, đồng bộ Canvas | Đã triển khai; TC-11/12/24/27/28 |
| Kiến trúc, xoay màn hình | Dữ liệu–trạng thái–vẽ tách biệt; ViewModel/SavedStateHandle; bố cục dọc/ngang | Đã kiểm tra xoay trên API 26/36 |
| Hiệu năng và ổn định | Tái sử dụng tài nguyên đồ họa; số đo release và giới hạn được công bố | Sinh viên xác nhận mượt trên OPPO; ANR cũ trên máy ảo chưa rõ nguyên nhân |
| Build và hồ sơ | Gradle Wrapper, hướng dẫn chạy, kết quả kiểm thử, nguồn dữ liệu, AI log | Có đủ thành phần; kết quả mới nhất ở TEST_PLAN |
| Git và video | Ít nhất 7 commit có ý nghĩa từ 27–29/11; video 2:34 có đủ các thao tác bắt buộc | Bản nộp đã được sinh viên rà soát, duyệt và push; xem lịch sử repository |
| Quyền truy cập | Repo public và hai README đã mở được khi chưa đăng nhập GitHub | Video đúng nhãn Unlisted; trình duyệt tự động bị chặn xác minh bot nên chưa xác nhận phát khi đăng xuất |

**Giới hạn trước khi nộp:** chưa thử 250 đối tượng hoặc phủ hết các thiết bị; đã kiểm tra OPPO và process death trên bản cuối. Các giới hạn này không được tính là đã kiểm chứng. Video có tăng tốc cử chỉ khi dựng nên không dùng để kết luận hiệu năng.

## Nhật ký sử dụng AI Agent

Dự án sử dụng OpenAI Codex và Claude Code (Claude Opus 5.5). Bảng dưới tóm tắt nhiệm vụ đã giao cho Agent. Chi tiết từng mục, gồm phần mã được sinh hoặc chỉnh sửa, lỗi và hạn chế, cách kiểm tra và phần sinh viên rà soát, điều chỉnh, nằm trong [docs/AI_LOG.md](docs/AI_LOG.md).

| Mã | Ngày | Agent | Nhiệm vụ |
| --- | --- | --- | --- |
| AI-001 | 25/11 | OpenAI Codex | Thiết lập môi trường và bộ khung Android Java |
| AI-002 | 25/11 | OpenAI Codex | Hồ sơ môn học, nhật ký AI, kế hoạch kiểm thử; tạo repository GitHub |
| AI-003 | 27/11 | OpenAI Codex | Mô hình hóa ý tưởng hội nghị khoa học của sinh viên: 180 đối tượng, quan hệ địa điểm–phiên–bài |
| AI-004 | 27/11 | Claude Code | Thiết kế trải nghiệm: bố cục tọa độ, màn hình dọc/ngang, luồng đăng ký, các quyết định Q1–Q5 |
| AI-005 | 27/11 | OpenAI Codex | Lớp dữ liệu `model/`: 180 địa điểm, 14 phiên, 164 bài poster |
| AI-006 | 27/11 | OpenAI Codex | Canvas và tương tác: `MapCamera`, `HitTester`, `ConferenceMapView`; Pan, Zoom, chọn, Reset View |
| AI-007 | 27/11 | OpenAI Codex | Bộ kiểm thử `CoreChecks` và `MapSmokeInstrumentation` |
| AI-008 | 28/11 | Claude Code | Tìm/lọc, quan tâm, đăng ký mẫu, Bottom Sheet hai nấc trên một nguồn trạng thái |
| AI-009 | 28/11 | OpenAI Codex | Rà soát độc lập phần tìm/lọc và Bottom Sheet |
| AI-010 | 28/11 | OpenAI Codex | Sửa vùng nhìn khi Bottom Sheet mở rộng theo yêu cầu của sinh viên |
| AI-011 | 28/11 | Claude Code | Trường hợp biên: process death, cỡ chữ lớn, legend màn ngang, đo khung hình |
| AI-012 | 28–29/11 | Claude Code | Nâng thẩm mỹ; sinh viên chọn hướng sa bàn 2.5D |
| AI-013 | 29/11 | Claude Code | Khảo sát CVPR, ACL, SOICT theo đề nghị của sinh viên; dữ liệu 164 bài ACL 2024 (CC BY 4.0) |
| AI-014 | 29/11 | OpenAI Codex | Tab Kết quả khi tìm/lọc |
| AI-015 | 29/11 | Claude Code | Video minh họa: kịch bản demo tự động, dựng hình, ghép lời thuyết minh của sinh viên và nhạc nền |
| AI-016 | 29/11 | OpenAI Codex | Rà soát trước nộp, đối chiếu bằng chứng kiểm thử và các bản sửa giao diện cuối; README song ngữ, cập nhật hồ sơ và liên kết; sinh viên đã rà soát và duyệt |
