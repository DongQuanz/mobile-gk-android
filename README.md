# ExpoFlow — Sơ đồ hội nghị khoa học

Bài giữa kỳ học phần Phát triển phần mềm cho thiết bị di động, sử dụng Android native và Java. Đề tài: **Sơ đồ hội nghị khoa học**, thuộc phương án phòng hội nghị/triển lãm. Ứng dụng vẽ 180 địa điểm trên một Canvas, hỗ trợ Pan có biên, Pinch-to-Zoom, chạm chọn, tìm kiếm và lọc, danh sách quan tâm, đăng ký mẫu theo phiên trong Bottom Sheet hai nấc và Reset View có chuyển động.

## Thông tin bài nộp

| Mục | Thông tin |
| --- | --- |
| Sinh viên, MSSV, lớp | Chưa điền |
| Đề tài cụ thể | Sơ đồ hội nghị khoa học: hội trường, phòng họp và khu poster |
| Hạn nộp | Chưa xác nhận |
| Công nghệ | Android native, Java 17; Custom View/Canvas; AndroidX AppCompat, Material Components, Lifecycle (ViewModel, SavedStateHandle) |
| Dữ liệu | Mock data cục bộ, không cần mạng khi chạy |
| GitHub | [DongQuanz/mobile-gk-android](https://github.com/DongQuanz/mobile-gk-android), private |
| Video minh họa | Chưa có; yêu cầu dài 01–05 phút |

## Chức năng hiện tại và phần còn lại

Ứng dụng cho người tham dự khám phá hội nghị khoa học: các hội trường tổ chức keynote/phiên toàn thể, phòng họp tổ chức phiên chuyên đề hoặc workshop, sảnh và hành lang ngoài phòng dành cho poster session. Người dùng xem phiên báo cáo hoặc nghiên cứu, lưu mục quan tâm và đăng ký tham dự mẫu. Hội nghị "SciConf 2026", phòng, lịch, chủ tọa, sức chứa và đăng ký là mô phỏng; 164 bài poster là bài thật của ACL 2024 (xem mục Dữ liệu và ghi nguồn).

Đã triển khai:

- **Sơ đồ:** 4 hội trường, 8 phòng họp và 168 bảng poster theo bố cục phân khu, vẽ kiểu sa bàn 2.5D: mỗi khối có mặt bên phải và dưới, phòng có bóng đổ, sàn tòa nhà là tấm dày đặt trên nền lưới chấm. Bốn tình trạng phiên (còn nhận, đủ chỗ, đã đóng, không có phiên) phân biệt bằng màu kèm ký hiệu; nhãn khu là viên thuốc theo màu chủ đề; tường, biển Lối vào, quầy Thông tin và Sảnh đón là mốc định hướng chỉ để vẽ. Legend rút gọn ở góc bản đồ, chạm để mở chú thích đầy đủ.
- **Tương tác:** Pan có biên, zoom quanh tâm hai ngón, nút +/−; chạm chọn, chạm lại hoặc chạm khoảng trống để bỏ chọn; chạm nền khu poster ở toàn cảnh để zoom vào khu; Reset View có chuyển động, giữ lựa chọn và bộ lọc.
- **Tìm kiếm và lọc:** tìm theo mã, tên địa điểm, tiêu đề phiên/bài, chủ tọa và tác giả, không phân biệt hoa thường hay dấu tiếng Việt. Chip lọc theo loại, khu, chủ đề, tình trạng và "Chỉ mục quan tâm". Dải kết quả hiển thị điều kiện, số kết quả và số mục quan tâm nằm ngoài bộ lọc; có nút xóa lọc và kiểu cảnh báo khi không có kết quả. Mục không khớp được làm mờ nhưng vẫn chạm xem được.
- **Bottom Sheet hai nấc:** phần đầu luôn hiển thị thẻ màu ghi tên phiên, mã, tên, tình trạng và hai nút Quan tâm/Đăng ký. Tab Chi tiết hiển thị phiên hoặc bài poster, thanh sức chứa và nút định vị; tab Quan tâm liệt kê mục đã lưu và các phiên đã đăng ký, chạm để định vị, nút ✕ để xóa, Snackbar có Hoàn tác.
- **Đăng ký mẫu:** thẻ xác nhận nằm ngay trong sheet; mỗi phiên chỉ đăng ký một lần, kể cả khi mở từ bảng poster khác cùng phiên. Phiên đủ chỗ, đã đóng hoặc trống thì không đăng ký được, kèm lý do. Hủy đăng ký thực hiện ngay và có Hoàn tác.
- **Giữ trạng thái:** lựa chọn, danh sách quan tâm, đăng ký, bộ lọc, nhóm chip đang mở, tab, nấc sheet, thẻ xác nhận đang chờ và camera đều được giữ khi xoay màn hình và khi hệ thống dừng tiến trình nền rồi mở lại.

Chưa triển khai: tab Kết quả khi lọc (Q5, ưu tiên thấp), minimap, lưu đăng ký lâu dài ngoài vòng đời ứng dụng và video minh họa.

## Thiết kế trải nghiệm

Xem [đặc tả trải nghiệm](design/UX_DESIGN.md) và [bản phác thảo dọc/ngang](design/ux-sketch.html); mở file HTML bằng trình duyệt sau khi tải hoặc clone repository. Sinh viên đã duyệt cả năm quyết định Q1–Q5 theo phương án đề xuất: dùng Material và Lifecycle; neo sheet ở góc phải khi xoay ngang; ở toàn cảnh, chạm trúng bảng thì chọn, chạm nền khu thì zoom; xác nhận đăng ký ngay trong sheet; tab Kết quả để ưu tiên thấp. Các điểm mã thực tế khác bản phác thảo được ghi ở từng mục dưới đây.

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

## Cấu trúc và kiến trúc hiện tại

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
    res/drawable/ (icon vector, huy hiệu, chevron, nền sheet, thẻ track và lớp phủ)
  src/test/java/vn/edu/mobile/spatialmap/CoreChecks.java
  src/androidTest/java/vn/edu/mobile/spatialmap/MapSmokeInstrumentation.java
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

**Ghi nguồn dữ liệu poster.** 164 bài poster (tiêu đề, tác giả, đơn vị, tóm tắt) lấy từ siêu dữ liệu [ACL Anthology](https://aclanthology.org/) của *Proceedings of the 62nd Annual Meeting of the Association for Computational Linguistics (Volume 1: Long Papers)*, ACL 2024, tệp [`data/xml/2024.acl.xml`](https://github.com/acl-org/acl-anthology/blob/master/data/xml/2024.acl.xml), theo giấy phép [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/) ([chính sách bản quyền ACL Anthology](https://aclanthology.org/faq/copyright)). Thay đổi: danh sách tác giả rút còn 5 người kèm "et al.", tối đa 2 đơn vị, chuẩn hóa khoảng trắng; bài được chọn theo từ khóa trong tiêu đề thành 4 khu (hỏi đáp & truy xuất, đa ngôn ngữ & dịch máy, an toàn & độ tin cậy LLM, đa phương thức & hội thoại). Mã Anthology của từng bài hiển thị trong Bottom Sheet. Việc xếp bài vào phiên, bảng, phòng và giờ là mô phỏng, không phải chương trình của ACL 2024 và không phản ánh lịch trình của tác giả. Dữ liệu sinh sẵn trong `model/AclPapers.java`.

Trạng thái tương tác nằm trong `ConferenceState`, tách khỏi dữ liệu gốc:

| Trường | Ý nghĩa |
| --- | --- |
| `selectedId` | Đối tượng đang xem, có thể rỗng. |
| `interests` | Danh sách ID quan tâm, giữ thứ tự thêm, không trùng. |
| `registrations` | Phiên đã đăng ký mẫu → bảng/địa điểm đã dùng để đăng ký. |
| `filter` (`MapFilter`) | Từ khóa, tập giá trị theo nhóm loại/khu/chủ đề/tình trạng, cờ chỉ mục quan tâm. Cùng nhóm là OR, khác nhóm và với từ khóa là AND. |
| `pendingSessionId` | Phiên đang chờ xác nhận; tự hủy khi chọn đối tượng khác. |
| `sheetExpanded`, `tab`, `openFilterGroup` | Nấc sheet, tab đang xem, nhóm chip đang mở. |

Các quy tắc chính: bộ lọc chỉ đổi hiển thị, không bỏ chọn và không xóa quan tâm hay đăng ký; Reset View không xóa bộ lọc. Bỏ quan tâm không hủy đăng ký. Sức chứa hiển thị cộng thêm một chỗ của người dùng khi đã đăng ký (P-B 64/80 → 65/80), nên phiên vừa được lấp chỗ cuối sẽ chuyển sang tình trạng đủ chỗ. Tập mục khớp lọc được tính lại khi bộ lọc, danh sách quan tâm hoặc đăng ký thay đổi, không tính trong `onDraw()`. `SearchIndex` chuẩn hóa văn bản một lần khi khởi tạo: tách dấu bằng `Normalizer` NFD, bỏ dấu, đổi `đ` thành `d`, chuyển chữ thường.

Mỗi thay đổi được ghi vào `SavedStateHandle` dưới dạng chuỗi và danh sách chuỗi để hỗ trợ khôi phục trạng thái. Đã kiểm tra trên API 36: xoay màn hình, và một lần hệ thống dừng tiến trình nền (`am kill` khi ứng dụng ở nền) rồi mở lại vẫn khôi phục lọc, nhóm chip đang mở, lựa chọn, quan tâm, tab, nấc sheet và camera. Khi khôi phục, danh sách quan tâm loại ID không tồn tại hoặc trùng; đăng ký loại mã phiên không tồn tại. Camera lưu tâm world của vùng nhìn `V` và tỷ lệ tương đối `scale / fitScale`; khi tạo lại giao diện, ứng dụng tính fit theo `V` mới rồi giới hạn camera.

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

Danh sách trong sheet được dựng lại từ trạng thái mỗi lần thay đổi; với tối đa 180 mục quan tâm cách này vẫn đủ nhẹ nên chưa dùng RecyclerView. AndroidX/Material và dữ liệu 164 bài ACL làm APK debug khoảng 6,9 MB.

Đo bằng `dumpsys gfxinfo framestats` khi kéo liên tục trên máy ảo API 36 (28/11/2026, trước khi thêm khối 2.5D): với GPU giả lập phần mềm `swiftshader`, bản release có thời gian ghi lệnh vẽ trung vị 3,0–4,6 ms, nhưng toàn bộ khung bị GPU giả lập chặn (Settings trên cùng máy cũng giật 98,7% khung). Với GPU host, bản debug có trung vị khung 48 ms, ghi lệnh 7,4–10,7 ms, so với Settings 28 ms. Sơ đồ phải ghi lại toàn bộ lệnh vẽ mỗi khi camera đổi; chưa đo trên máy thật, bản release với GPU host, sau khi thêm khối 2.5D hoặc với 250 đối tượng.

## Kiểm tra

Kết quả đã ghi nhận ngày 25/11/2026 cho bộ khung: `assembleDebug`, `lintDebug`, `installDebug` thành công; màn hình khởi động hiển thị trên máy ảo API 36. Lint có 0 lỗi, 4 cảnh báo về phiên bản công cụ và cấu hình backup. Chưa kiểm thử chức năng bản đồ, thiết bị thật hoặc API 26.

Ngày 27/11/2026, chạy lại `assembleDebug lintDebug` trên bản xuất sạch từ các tệp chuẩn bị commit, không có `local.properties`: thành công, tạo được APK. Lint có 0 lỗi, 3 cảnh báo (`OldTargetApi`, `GradleDependency`, `DataExtractionRules`). JDK và SDK được cung cấp qua biến môi trường. Lần kiểm tra này chưa cài hoặc mở lại ứng dụng trên thiết bị.

Sau khi triển khai sơ đồ ngày 27/11/2026: build APK chính và APK kiểm thử thành công; lint 0 lỗi, 4 cảnh báo cấu hình/công cụ (`OldTargetApi`, `AndroidGradlePluginVersion`, `GradleDependency`, `DataExtractionRules`). `checkMapCore` đạt 7 nhóm, 18.813 phép kiểm tra: dữ liệu/tham chiếu, vị trí/phân khu, không chồng lấn, tọa độ, tiêu điểm zoom, giới hạn Pan, resize và hit-testing/biên. Sai số kiểm tra tọa độ là 0.002 đơn vị.

`MapSmokeInstrumentation` đạt 20 kiểm tra trên máy ảo `MSSV24120505_API36` (1080 × 2400, mật độ override 280): chọn/bỏ chọn, pinch bằng MotionEvent hai ngón, giữ tiêu điểm, kéo không phát sinh tap, chọn B-17 sau Pan/Zoom, Reset giữ lựa chọn, xoay dọc/ngang/dọc giữ lựa chọn và tỷ lệ zoom, xem phòng trống/phiên đủ chỗ/đóng. Đã xem ảnh dọc/ngang và kiểm tra thủ công chú thích, zoom vào nền khu A, mở bài A-01. Máy ảo có System UI ANR lúc khởi động nguội; chọn chờ rồi chạy tiếp, không thấy lỗi AndroidRuntime của ứng dụng trong lần kiểm tra. Chưa kiểm tra API 26/thiết bị thật, pinch ở mọi góc, chuyển pinch → kéo trong cùng gesture hoặc đo FPS. Kết quả này chưa thay cho kiểm thử do sinh viên thực hiện.

Sau khi tích hợp tìm/lọc, quan tâm, đăng ký và Bottom Sheet ngày 28/11/2026: `checkMapCore assembleDebug assembleDebugAndroidTest lintDebug` thành công. `checkMapCore` đạt 10 nhóm, 18.859 phép kiểm tra; ba nhóm mới kiểm tra vùng nhìn `V` (fit, tâm, xoay, giới hạn Pan, chặn inset), tìm/lọc (bỏ dấu, `đ`, OR trong nhóm, AND giữa nhóm, kết quả rỗng, lọc không làm mất lựa chọn/quan tâm) và quan tâm/đăng ký (thứ tự, hoàn tác, chỉ một đăng ký mỗi phiên, phiên đủ chỗ/đóng/trống, khôi phục loại ID lạ). Lint 0 lỗi, 13 cảnh báo: 9 cảnh báo phiên bản công cụ/thư viện và `targetSdk` (`OldTargetApi`, `AndroidGradlePluginVersion`, 6 `GradleDependency`), cùng `DataExtractionRules`, 3 `MergeRootFrame` và 1 `Overdraw` cho bố cục.

`MapSmokeInstrumentation` đạt 41 kiểm tra trên cùng máy ảo. Ngoài các ca cũ (đã chuyển sang vùng nhìn `V`), bộ thử kiểm tra phần đầu sheet thu gọn nằm trọn trên màn hình ở cả hai hướng; tìm "VONG MAC" ra 7 kết quả; đối tượng ngoài bộ lọc vẫn xem được; xóa lọc; lọc Khu B (45 kết quả), tổ hợp rỗng; Reset giữ bộ lọc; lưu quan tâm; thẻ xác nhận đăng ký còn sau khi xoay; xác nhận tăng sức chứa 64 → 65/80; bảng B-03 hiển thị "Đã đăng ký P-B (từ B-17)"; hủy đăng ký và hoàn tác; tab Quan tâm mở sheet; chạm mục để định vị; tab và nấc sheet còn sau khi xoay; xóa mục quan tâm không hủy đăng ký và hoàn tác được; phiên đủ chỗ/đóng có nút đăng ký bị vô hiệu. Kiểm tra theo chữ không phát hiện lỗi sheet bị đẩy ra ngoài màn hình (do đặt `layout_gravity=bottom` cùng `BottomSheetBehavior`); lỗi này được phát hiện khi xem ảnh chụp, đã sửa và bổ sung kiểm tra vị trí. Khi khởi động nguội, máy ảo hiện hộp thoại ANR của launcher che ứng dụng; đóng hộp thoại rồi chạy lại.

Sau khi sửa Toàn cảnh khi sheet mở rộng ngày 28/11/2026: build APK chính/kiểm thử và lint thành công (0 lỗi/13 cảnh báo); `checkMapCore` đạt 10 nhóm/18.866 phép kiểm tra. Smoke API 36 đạt 46 kiểm tra, thêm đo biên toàn bộ bản đồ sau Reset trong khoảng giữa dải lọc và sheet mở rộng, giữ lựa chọn/lọc/quan tâm/đăng ký/tab, kéo sheet lên/xuống bằng MotionEvent và đo định vị B-17 cả hai trục. Đã xem ảnh xác nhận toàn cảnh không bị sheet che khi có và không có bộ lọc. Lượt chạy này không gặp ANR; nguyên nhân ANR đã ghi ở AI-009 vẫn chưa xác định. Chưa kiểm tra cuộn danh sách dài, process death, cỡ chữ lớn, API 26/máy thật hoặc FPS.

Hoàn thiện ngày 28/11/2026: process death đạt (mục Dữ liệu và trạng thái). Ở cỡ chữ 2,0 phát hiện nhãn Canvas chồng nhau, nhãn bị cắt giữa chữ, legend che nút Thu nhỏ, dòng gợi ý trong sheet bị cắt; ở màn ngang legend đè hàng cuối sơ đồ. Đã sửa, xem lại ảnh ở cỡ 1,0/1,3/2,0 và hai hướng, thêm kiểm tra "landscape V ends above the legend". Smoke API 36 đạt 47 kiểm tra. Máy ảo `swiftshader` gặp hai lần ANR (chờ FocusEvent quá 5 giây) khi kéo liên tục ngay sau khi mở; suốt phiên chạy với GPU host không gặp ANR nào. Nguyên nhân vẫn chưa được xác định chắc chắn.

Sau khi thiết kế lại giao diện và thay dữ liệu ACL ngày 29/11/2026: `checkMapCore assembleDebug assembleDebugAndroidTest lintDebug` thành công. `checkMapCore` đạt 10 nhóm/19.033 phép kiểm tra, thêm kiểm tra mỗi bài có một mã Anthology riêng, B-17 là UniBridge, tìm "CROSS-LINGUAL" ra 5 kết quả và "DỊCH MÁY" (bỏ dấu, qua tên phiên poster) ra 42 kết quả. Lint 0 lỗi/13 cảnh báo như trên. Smoke API 36 (GPU host) đạt 47 kiểm tra; bộ thử đổi truy vấn "VONG MAC" thành "DICH MAY" và đổi nhãn chip thành "Khu"/"Tình trạng". Đã xem ảnh dọc/ngang ở toàn cảnh, khi chọn hội trường/bảng và khi phóng to Khu B. Chưa thử API 26/máy thật và cỡ chữ lớn với thẻ track.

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

Đọc dòng `PASS: 47 device checks` để xác nhận; nếu có `FAIL` thì bộ thử chưa đạt, kể cả khi lệnh adb trả mã 0. Runner lấy ngưỡng nhận pinch từ thiết bị, xoay màn hình qua UiAutomation và bỏ khóa xoay khi kết thúc; xuất bốn ảnh (xác nhận đăng ký, màn ngang, toàn cảnh khi sheet mở rộng, danh sách quan tâm) vào thư mục external files của ứng dụng. Nếu thao tác chạm báo lỗi "not directed at a window owned by", có một cửa sổ hệ thống (thường là hộp thoại ANR) đang che ứng dụng. Bộ thử sẽ mở phiên ứng dụng mới. APK kiểm thử không phải APK dùng để nộp/cài ứng dụng thông thường.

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
| 28/11/2026 | Claude Code (Claude Opus 5.5) | AI-008: tích hợp tìm kiếm/bộ lọc, danh sách quan tâm, đăng ký mẫu và Bottom Sheet hai nấc trên một nguồn trạng thái. Thêm `state/` (`ConferenceState`, `MapFilter`, `SearchIndex`), `MapViewModel` với `SavedStateHandle`, vùng nhìn `V` trong `MapCamera`; viết lại `ConferenceMapView`, `MainActivity`, layout dọc/ngang và tài nguyên Material; mở rộng `CoreChecks` và `MapSmokeInstrumentation`. | Sinh viên duyệt Q1–Q5 theo phương án đề xuất trước khi Agent viết mã. Agent sửa hai giả định sai trong bộ thử ("võng mạc" có 7 bài; Khu B có phòng R4 đã đóng). Khi xem ảnh chụp, Agent phát hiện sheet thu gọn bị đẩy ra ngoài màn hình dù kiểm tra theo chữ vẫn đạt; đã sửa gravity và thêm kiểm tra vị trí. Dải lọc che hội trường ở màn ngang nên được trừ khỏi `V`. Kết quả: 10 nhóm/18.859 kiểm tra lõi, 41 kiểm tra API 36, lint 0 lỗi/13 cảnh báo. Sinh viên rà soát qua AI-009, yêu cầu sửa Toàn cảnh rồi duyệt bằng yêu cầu push sau AI-010. Chưa có kết quả chạy thử trực tiếp do sinh viên cung cấp; chưa có tab Kết quả, chưa thử máy thật/API 26. |
| 28/11/2026 | OpenAI Codex | AI-009: rà soát độc lập mục 4 theo yêu cầu đánh giá; đọc mã và chạy lại kiểm thử, sửa README để phân biệt process death chưa kiểm chứng với xoay đã kiểm tra. Không sửa mã chức năng trong đợt rà soát. | JVM 10 nhóm/18.859 phép kiểm tra và build/lint đạt; smoke đạt 41 kiểm tra sau khi đóng hộp thoại ANR. Phát hiện Toàn cảnh bị sheet mở rộng che và một lần ANR khi mở sau cài (chưa xác định nguyên nhân). Sinh viên xem kết quả rồi yêu cầu sửa Toàn cảnh; thực hiện ở AI-010. Chưa có kết quả chạy thử trực tiếp của sinh viên; chưa commit/push. |
| 28/11/2026 | OpenAI Codex | AI-010: theo yêu cầu sửa của sinh viên, cập nhật vùng nhìn theo vị trí sheet, hỗ trợ inset quá nửa View, dùng chung vùng nhìn cho Reset/zoom/định vị và bỏ độ bù sheet riêng. Sửa Activity, Camera, Canvas; bổ sung hồi quy và cập nhật hồ sơ. | JVM 10 nhóm/18.866 phép kiểm tra; build/lint thành công, 0 lỗi/13 cảnh báo; smoke API 36 đạt 46 kiểm tra gồm kéo sheet lên/xuống, Reset vừa vùng nhìn và định vị hai trục. Đã xem ảnh có/không lọc; không gặp lại ANR trong lượt này, nguyên nhân cũ chưa xác định. Chưa thử cuộn danh sách dài, process death, API 26/máy thật/FPS. Sinh viên yêu cầu điều chỉnh sau rà soát rồi duyệt bản sửa bằng yêu cầu push. Chưa có kết quả chạy thử trực tiếp do sinh viên cung cấp. |
| 28/11/2026 | Claude Code (Claude Opus 5.5) | AI-011: tiếp tục giai đoạn hoàn thiện sau mục 4 (mục 5 trong kế hoạch). Kiểm tra process death; giới hạn cỡ chữ trên Canvas ở 1,3 lần, nhãn vẽ trọn hoặc bỏ, trạng thái lùi về ký hiệu; legend chừa cột nút nổi, đáy `V` ở màn ngang trừ legend; phần đầu sheet cao theo nội dung; vân chéo đổi sang shader. Đo khung hình bằng gfxinfo. | Process death đạt. Phát hiện và sửa nhãn chồng/cắt ở cỡ 2,0 và legend đè sơ đồ ở màn ngang (lỗi có từ trước). JVM 10 nhóm/18.866 phép, lint 0 lỗi/13 cảnh báo, smoke 47 kiểm tra. Bản release ghi lệnh vẽ 3,0–4,6 ms; máy ảo `swiftshader` chậm sẵn và gặp hai lần ANR, nguyên nhân chưa xác định. Khi máy ảo không khởi động được vì thiếu dung lượng đĩa, sinh viên chủ động giải phóng ổ đĩa để giữ lại snapshot và cho kiểm thử tiếp tục. Sinh viên xem báo cáo kết quả và chấp thuận đưa phần này vào commit. Chưa thử API 26/máy thật. |
| 28–29/11/2026 | Claude Code (Claude Opus 5.5) | AI-012: nâng thẩm mỹ theo hai đợt. Đợt 1: theme `surfaceContainer` trung tính (hết ám tím), header có huy hiệu, chip chevron, lưới chấm, tường và mốc sảnh, mã bảng kèm tên bài khi phóng to. Sau khi xem đợt 1, sinh viên nhận định giao diện chưa đạt kỳ vọng và đặt mục tiêu tạo ấn tượng mạnh hơn; Agent dựng trang so sánh ba hướng (đêm hội nghị, sa bàn 2.5D, nhận diện sự kiện) kèm đề xuất, sinh viên chọn sa bàn 2.5D. Đợt 2: khối đùn xiên có bóng đổ, sàn dày, vignette, nhãn khu và thẻ track trên sheet theo màu chủ đề. | Vùng chạm vẫn là mặt trên của khối. Lần đầu mặt bên chỉ là dải mỏng phía dưới, nhìn gần như phẳng; sau khi xem ảnh, đổi sang đùn xiên hai mặt. Xóa hai màu khai báo thừa. Smoke 47 kiểm tra, lint 0 lỗi/13 cảnh báo; GPU host không gặp ANR. Khung hình bản debug trước đợt 2: trung vị 48 ms so với Settings 28 ms; chưa đo lại sau đợt 2. Sinh viên trực tiếp đánh giá giao diện trên máy ảo, định hướng thẩm mỹ qua từng đợt và duyệt kết quả cuối. |
| 29/11/2026 | Claude Code (Claude Opus 5.5) | AI-013: sinh viên đặt vấn đề về tính chân thực của nội dung mẫu và đề nghị tham khảo các hội nghị lớn (CVPR, ACL) cùng một hội nghị quen thuộc trong nước (SOICT). Agent tìm hiểu cách các hội nghị này tổ chức phiên và poster, cùng quyền dùng nội dung. Theo lựa chọn của sinh viên, thay dữ liệu poster bằng 164 bài thật của ACL 2024 từ ACL Anthology (CC BY 4.0): sinh `AclPapers.java`, thêm `sourceId`, đổi chủ đề và tên phiên, ghi nguồn trong Bottom Sheet và README. | Agent đề xuất hội nghị hư cấu để tránh gắn bài thật với lịch giả; sinh viên chọn bài thật, nên README và app ghi rõ lịch, phòng, sức chứa là mô phỏng. Không đọc được điều khoản CVPR (bị chặn tự động). Chỉ một bài có đơn vị ở Việt Nam (UniBridge, đặt ở B-17). Sửa 3 chuỗi dữ liệu cũ làm smoke thất bại. JVM 10 nhóm/19.033 phép, smoke 47 kiểm tra, lint 0 lỗi/13 cảnh báo. Sinh viên cân nhắc giữa hai phương án, chọn dữ liệu thật có ghi nguồn và duyệt kết quả cuối. |
