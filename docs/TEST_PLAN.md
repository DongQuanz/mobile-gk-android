# Kế hoạch và kết quả kiểm thử

Tài liệu ghi môi trường, kết quả kiểm thử qua từng giai đoạn và trạng thái 28 ca kiểm thử đối chiếu với yêu cầu của đề. Cách chạy bộ kiểm thử có trong [README tiếng Anh](../README.md#validation) và [README tiếng Việt](../README.vi.md#kiểm-tra).

## Xác minh máy thật và sửa camera — 29/11/2026

- OPPO Reno14 F 5G, Android 16/API 36; 1080 × 2372, mật độ 480, cỡ chữ 1,0. Suite chính đạt 62 và suite biên đạt 29 kiểm tra trước bản sửa camera.
- Sửa bộ thử: so chiều rộng bản đồ với vùng ứng dụng sau inset, chờ Snackbar trước khi bấm Hoàn tác và chờ danh sách hết quán tính trước khi lấy tọa độ chạm. Các lượt thất bại trước sửa không được tính là đạt.
- Lỗi camera được tái hiện trên APK cũ: zoom tương đối 16,615385 giảm còn 14,444445 sau tái tạo màn hình. Bản sửa chờ geometry cuối trong pre-draw; suite `restore` đạt 9 kiểm tra ở sheet mở và thu gọn, giữ tâm world/zoom và dữ liệu. Chạy bằng `adb shell am instrument -w -e suite restore vn.edu.mobile.spatialmap.test/vn.edu.mobile.spatialmap.MapSmokeInstrumentation`.
- Bản cuối đã thử process death thật: đưa về nền, xác nhận PID cũ chấm dứt bởi `am kill`, mở lại task với PID mới; giữ lựa chọn, lọc, quan tâm, đăng ký, tab/nấc sheet. So ảnh vùng bản đồ trước/sau để xác minh camera. Kết quả tại [JSON khôi phục](measurements/2026-11-29-oppo/lifecycle-result.json).
- Build/JVM/lint sau sửa thành công: 11 nhóm/19.041 phép, 0 lỗi/13 cảnh báo. Không chạy lại toàn bộ suite chính/biên sau sửa camera; lượt cuối tập trung hồi quy camera và process death.
- Release trước bản sửa camera: input tự động có 1.196 mẫu, total p50 20,83–21,01 ms, p90 21,95–23,19 ms. Khi thao tác bằng tay, sinh viên xác nhận mượt; gfxinfo ghi 533 khung, 15 khung trễ (2,81%), p50 17 ms, p90 19 ms. Cách cấp input khác nhau; không lấy nghịch đảo thời gian để tuyên bố FPS. Lớp vẽ không đổi trong bản sửa camera.
- [Kết quả thiết bị và số đo](measurements/2026-11-29-oppo/). Chưa thử 250 đối tượng; nguyên nhân ANR cũ trên máy ảo chưa được xác định.

## Môi trường

- Windows, JDK 21, Android SDK 36.
- Máy ảo Android API 36, x86_64, 1080 × 2400, mật độ override 280. Có các lượt GPU host từ ngày 28/11/2026; lượt kiểm tra trước khi nộp ngày 29/11 dùng GPU phần mềm `swiftshader` vì host OpenGL không khởi tạo được.
- Máy ảo Android API 26, Google APIs x86_64, 1080 × 1920, mật độ 280, SwiftShader; dùng cho kiểm tra tương thích chức năng, không dùng làm mốc hiệu năng.
- Hai bộ kiểm thử không cần thư viện ngoài:
  - `CoreChecks` (JVM, chạy bằng `checkMapCore`): dữ liệu, tọa độ, camera, hit-testing, lọc và quy tắc trạng thái.
  - `MapSmokeInstrumentation` (trên thiết bị): thao tác chạm, kéo, pinch bằng `MotionEvent`, xoay màn hình qua UiAutomation, Bottom Sheet và các luồng chính; xuất ảnh chụp để đối chiếu trực quan.

## Kết quả hiện tại — 29/11/2026

| Kiểm tra | Kết quả |
| --- | --- |
| Build | `checkMapCore assembleDebug assembleDebugAndroidTest lintDebug` thành công |
| JVM | 11 nhóm, 19.041 phép kiểm tra đạt; sai số tọa độ cho phép 0,002 đơn vị |
| Lint | 0 lỗi; bản project có 13 cảnh báo, clone sạch cuối có 12 (không hiện cảnh báo phiên bản Gradle trực tuyến). Các nhóm: công cụ/thư viện, `targetSdk`, `DataExtractionRules`, `MergeRootFrame`, `Overdraw`. |
| Thiết bị | API 36: suite chính 62, suite `edge` 29 ở chữ 1,3, suite `font` 18 ở chữ 2,0; API 26: suite chính 62 và suite `edge` 29 ở chữ 1,0 |
| Process death | Đạt ở phiên bản trước bản sửa giao diện cuối: khôi phục lọc, nhóm chip đang mở, lựa chọn, quan tâm, tab, nấc sheet và camera; chưa chạy lại riêng trên snapshot cuối |
| Cỡ chữ hệ thống | Đã kiểm tra lại 1,3 và 2,0 ở cả hai hướng; suite `edge` 29 kiểm tra và suite `font` 18 kiểm tra; đã xem ảnh sau sửa |

## Kết quả qua từng giai đoạn

**Lượt rà soát hồ sơ cuối ngày 29/11/2026:** chạy lại `checkMapCore assembleDebug assembleDebugAndroidTest lintDebug --offline --max-workers=1 --console=plain` trên JDK 21 thành công trong 1 phút, 74 tác vụ (7 thực thi, 67 đã cập nhật); JVM 11 nhóm/19.041 phép, lint 0 lỗi/13 cảnh báo. Đây là build tăng dần, không thay thế bằng chứng clean build đã ghi bên dưới. Không có thiết bị adb kết nối trong lượt này; không chạy lại các suite thiết bị. Kiểm tra GitHub xác nhận repo public và lịch sử local có 6 commit có ý nghĩa. Chưa xác minh phát video từ phiên đăng xuất.

Kiểm tra hồ sơ: 89 liên kết/tài nguyên nội bộ, 37 liên kết mục Markdown hợp lệ; 16 mã AI ở hai README khớp log chi tiết, `git diff --check` đạt. Đã xem bản render cục bộ tiếng Anh/Việt tại viewport 1120 px, không thiếu ảnh hoặc tràn ngang; liên kết ngôn ngữ trỏ đúng tệp.

**Xác minh sau push:** commit `8d0010a` có trên GitHub, hash local và `origin/main` trùng nhau, working tree sạch tại mốc xác minh. Mở cả README Anh/Việt khi chưa đăng nhập GitHub: HTTP 200, đúng tiêu đề, banner và 5 ảnh tải đủ ở mỗi bản, liên kết ngôn ngữ đúng; đã xem ảnh trang thực tế. Trang tiếng Việt có một lượt HTTP 503 từ GitHub; thử lại thành công. Video YouTube có đúng tiêu đề/nhãn Unlisted, nhưng trình duyệt tự động bị yêu cầu đăng nhập xác minh bot; chưa phát được. Đây là giới hạn của lượt kiểm tra, không kết luận mọi trình duyệt thường đều bị chặn. Đang chờ sinh viên thử phát trong cửa sổ ẩn danh và kết nối/chọn thiết bị Android cho process death, độ mượt. Không chạy lại build hay suite thiết bị vì sau mốc đã kiểm thử chỉ cập nhật tài liệu.

| Ngày | Phạm vi | JVM | Thiết bị | Ghi chú |
| --- | --- | --- | --- | --- |
| 25/11 | Bộ khung | — | Cài và mở được | Lint 0 lỗi/4 cảnh báo |
| 27/11 | Canvas, Pan/Zoom, hit-testing | 7 nhóm/18.813 | 20 | Bản xuất sạch build thành công |
| 28/11 | Tìm/lọc, quan tâm, đăng ký, Bottom Sheet | 10 nhóm/18.859 | 41 | Rà soát độc lập chạy lại đạt 41 |
| 28/11 | Vùng nhìn theo Bottom Sheet | 10 nhóm/18.866 | 46 | Thêm kiểm tra kéo sheet, Reset khi sheet mở rộng |
| 28/11 | Process death, cỡ chữ, legend màn ngang | 10 nhóm/18.866 | 47 | Đo khung hình |
| 29/11 | Sa bàn 2.5D, dữ liệu ACL 2024 | 10 nhóm/19.033 | 47 | Kiểm tra mã Anthology, tìm kiếm bỏ dấu |
| 29/11 | Tab Kết quả | 11 nhóm/19.041 | 62 | Cuộn danh sách, chạm hàng, xoay khi rỗng |
| 29/11 | Kiểm tra trước nộp: chữ lớn, danh sách dài, cử chỉ và API 26 | 11 nhóm/19.041 | API 36: 62 + 29 + 18; API 26: 62 + 29 | Sửa hàng nút và bàn phím sau xoay; đo release 2.5D |

## Lỗi phát hiện nhờ kiểm thử

| Lỗi | Phát hiện qua | Cách xử lý |
| --- | --- | --- |
| Sheet thu gọn bị đẩy ra ngoài màn hình (`layout_gravity=bottom` cộng độ lệch của `BottomSheetBehavior`) | Ảnh chụp, dù kiểm tra theo chữ vẫn đạt | Sửa layout, thêm kiểm tra vị trí phần đầu sheet |
| Dải lọc che hàng hội trường ở màn ngang | Ảnh chụp | Trừ dải lọc khỏi vùng nhìn `V` |
| Toàn cảnh bị sheet mở rộng che | Rà soát độc lập | `V` bám theo mép sheet; thêm kiểm tra biên toàn bản đồ sau Reset |
| Nhãn Canvas chồng và bị cắt ở cỡ chữ 2,0; legend che nút Thu nhỏ | Kiểm tra cỡ chữ lớn | Giới hạn cỡ chữ 1,3 lần, nhãn vẽ trọn hoặc bỏ, ký hiệu thay chữ |
| Legend đè hàng cuối sơ đồ ở màn ngang | Ảnh chụp | Trừ dải legend khỏi `V`; thêm kiểm tra |
| Tab Kết quả nằm ngoài vùng nhìn sau khi xoay ngang | Ảnh chụp, khi bộ thử đạt 60 kiểm tra | Tự cuộn thanh tab sau layout; thêm kiểm tra nhãn hiện trọn |
| Bộ thử pinch mở 500 px, dưới ngưỡng 529 px của máy ảo | Bộ thử thất bại | Lấy ngưỡng từ cấu hình thiết bị |

## Khung hình

Đo bằng `dumpsys gfxinfo framestats` khi kéo liên tục, ngày 28/11/2026, trước khi thêm khối 2.5D.

| Cấu hình | Ghi lệnh vẽ (trung vị) | Khung (trung vị) | Mốc so sánh |
| --- | --- | --- | --- |
| `swiftshader`, bản debug | 15,5 ms → 11,7 ms sau khi đổi vân chéo sang shader | bị GPU giả lập chặn | Settings giật 98,7% khung |
| `swiftshader`, bản release | 3,0 ms toàn cảnh, 4,6 ms khi phóng to | bị GPU giả lập chặn | — |
| GPU host, bản debug | 7,4–10,7 ms | 48 ms | Settings 28 ms |

### Bản release 2.5D — 29/11/2026

API 36 x86_64, 1080 × 2400, mật độ 280, cỡ chữ 1,0, GPU phần mềm Google SwiftShader (OpenGL ES 3.0). Bản release được ký cục bộ để cài thử, không bật debug. Dừng Gradle trước khi đo; không chạy build hay máy ảo thứ hai đồng thời.

`suite=perf` gửi cử chỉ một ngón thực qua Instrumentation. Mỗi cảnh khởi động trước 40 lần di chuyển, rồi thu 300 lần di chuyển theo đường sin ở nhịp yêu cầu 16 ms; việc tiêm input có chờ hệ thống nên đây không phải nguồn input 60 Hz được bảo đảm. Hai mức tỷ lệ tương đối so với Fit: 1,4 và 6, mỗi mức lặp hai lần. Thu bằng `Window.FrameMetrics`, bỏ khung đầu tiên; mỗi cảnh có 300–301 mẫu, không mất callback đo.

| Cảnh | Ghi lệnh vẽ p50 / p90 (ms) | Hoàn thành khung p50 / p90 (ms) |
| --- | --- | --- |
| Toàn cảnh, lượt 1 | 2,11 / 3,31 | 334,00 / 467,31 |
| Toàn cảnh, lượt 2 | 1,76 / 3,13 | 310,39 / 402,81 |
| Phóng to, lượt 1 | 3,36 / 6,29 | 312,84 / 386,06 |
| Phóng to, lượt 2 | 3,81 / 6,79 | 385,60 / 602,01 |

Số liệu gốc: [tổng hợp](measurements/2026-11-29-api36-release/map-bench-summary.txt), [CSV và gfxinfo từng cảnh](measurements/2026-11-29-api36-release/). `TOTAL_DURATION` là thời gian hoàn thành khung, không phải khoảng cách trình chiếu giữa hai khung; không lấy nghịch đảo để suy ra FPS. `dropped_callbacks` là callback đo bị bỏ, không phải số khung giật.

Đối chiếu môi trường: Settings trên cùng máy ảo, sau hai lượt khởi động trước và 12 lần vuốt lên/xuống bằng `adb input swipe`, có 124/127 khung giật (97,64%), p50 150 ms và p90 200 ms theo [gfxinfo](measurements/2026-11-29-api36-release/settings-gfxinfo.txt). Đây là ứng dụng và cách cấp input khác, chỉ là mốc cho thấy môi trường cũng chậm, không phải phép so sánh tốc độ tương đương. ExpoFlow vẫn chậm hơn mốc này. Ghi lệnh vẽ nhỏ trong khi chờ hoàn thành khung lớn gợi ý phần renderer/giả lập ảnh hưởng đáng kể; chưa đủ để kết luận toàn bộ độ trễ do môi trường.

**Kết luận:** đã đo lại sau thiết kế 2.5D, nhưng chưa xác nhận yêu cầu mượt trên cấu hình này. Không dùng số đo ghi lệnh vẽ để tuyên bố đạt 60 FPS. Chưa đo bản 2.5D bằng GPU host hay máy thật; lượt này chỉ kiểm thử bằng máy ảo.

## Xác minh bản clone sạch — 29/11/2026

Clone trực tiếp repository GitHub tại commit `02f93731cc561e783a438ce35bb6bd424c21381f` vào thư mục mới. Trước khi chạy không có `local.properties`, `.gradle` hoặc `app/build`; không sao chép công cụ hỗ trợ của máy vào clone. Cấu hình JDK 21 và Android SDK qua biến môi trường theo README, rồi dùng Gradle Wrapper của chính clone:

```powershell
.\gradlew.bat checkMapCore assembleDebug assembleDebugAndroidTest lintDebug --no-build-cache
```

- Thành công trong 2 phút 21 giây; 74/74 tác vụ thực thi, 11 nhóm/19.041 phép kiểm tra lõi đạt.
- Lint: 0 lỗi/12 cảnh báo. So với báo cáo 13 cảnh báo trước đây, lần này không hiện cảnh báo phiên bản Gradle trực tuyến; không có sửa mã để giảm cảnh báo.
- Sau build vẫn không có `local.properties`, Git của bản clone sạch.
- Cài cả APK chính và APK kiểm thử tạo từ clone lên API 36; runner đạt `PASS: 62 device checks`.
- Giới hạn: vẫn dùng cache thư viện và bản phân phối Gradle chung trên máy; chưa mô phỏng máy hoàn toàn mới phải tải mọi dependency.
- Lượt chạy thiết bị đầu bị hộp thoại System UI không phản hồi che ứng dụng nên dừng sau 3 kiểm tra. Chọn Wait trên hộp thoại rồi chạy lại đạt 62; `lastanr` không ghi nhận ANR của ứng dụng trong lượt đạt.

**Kiểm tra lại sau các bản sửa cuối:** giữ clone gốc `02f9373`, đồng bộ bảy tệp nguồn thay đổi cục bộ (Activity, manifest, layout sheet, chuỗi và ba lớp Android test). Đây là bản nguồn chưa có commit mới, không gán SHA mới cho snapshot. Chạy lại `clean checkMapCore assembleDebug assembleDebugAndroidTest lintDebug --no-build-cache --max-workers=1 --no-daemon` với heap Gradle 768 MB để phù hợp bộ nhớ máy thử: thành công trong **4 phút 36 giây, 75/75 tác vụ thực thi**, JVM **11 nhóm/19.041 phép**, lint **0 lỗi/12 cảnh báo**. Không có `local.properties` trước/sau; hash cả bảy tệp khớp project. APK từ clone gốc đã được cài thử như trên; APK của snapshot cuối chưa cài riêng, nhưng nguồn khớp bản đã chạy suite chính và biên trên API 26. [Biên bản build](measurements/clean-build-2026-11-29.txt).

## Giới hạn trước lượt máy thật

- Chưa thử máy thật. API 26 đã đạt 62 kiểm tra chính và 29 kiểm tra biên sau sửa cấu hình bàn phím; chưa thử chữ lớn trên API 26.
- Đã đo bản release 2.5D trên SwiftShader, chưa xác nhận độ mượt; chưa thử 250 đối tượng.
- Máy ảo dùng `swiftshader` gặp ANR ba lần (chờ FocusEvent quá 5 giây) khi kéo ngay sau khi mở; với GPU host không gặp lại. Nguyên nhân chưa xác định.

## Kiểm thử bổ sung và sửa giao diện — 29/11/2026

- Suite `edge` đạt 29 kiểm tra trên API 36, cỡ chữ 1,3: pinch gần góc trên phải ở màn ngang giữ tiêu điểm khi chưa chạm giới hạn; nhấc một ngón rồi kéo tiếp trong cùng gesture không nhảy camera, không sinh tap; bản đồ vẫn nhận Pan/Zoom/chọn/bỏ chọn khi sheet mở rộng và giữ tối thiểu 160 dp vùng tương tác ở màn dọc.
- Danh sách 180 kết quả và 80 mục quan tâm được kiểm tra bằng kéo và chạm hàng qua tọa độ thực, định vị trên Canvas, giữ tab và xoay dọc/ngang. Chuẩn bị danh sách quan tâm dùng lệnh ViewModel, không được tính là phép đo tốc độ thao tác người dùng.
- Chữ lớn làm lộ hai lỗi: nút bị cắt vì chỉ cho một dòng; sau khi cho xuống hai dòng, cơ chế căn baseline của hàng nút theo trọng số vẫn đo thiếu 9 px ở cỡ chữ 1,3. Sửa nhãn chính thành “Đăng ký”, giữ nhãn trợ năng rõ phiên poster, cho hai dòng và tắt căn baseline của hàng nút. Kiểm tra cả vùng nhìn thấy và phần chữ thực sự được vẽ, gồm nút đủ chỗ/đóng đăng ký.
- Bộ thử cuộn được sửa để xét `min(vị trí cũ, giới hạn cuộn mới)` khi chọn mục làm chiều cao header thay đổi; hàng đang chọn phải còn nhìn thấy trọn. Đây là thay đổi tiêu chí kiểm thử, không phải sửa dữ liệu để ép kết quả đạt.
- Bản debug sau sửa đã chạy lại suite chính đạt 62 kiểm tra API 36. Kết quả khôi phục process death trước đây thuộc bản trước đợt sửa giao diện này.
- Suite `font` trên bản sửa cuối đạt 18 kiểm tra ở cỡ chữ 2,0; kiểm tra cả hai hướng màn hình, danh sách dài và nhãn nút. Bộ thử `edge` ở cỡ chữ 1,3 bao gồm toàn bộ các ca này cùng ca cử chỉ (29 kiểm tra). Ảnh minh họa [Kết quả](images/06-results-font200-landscape.png) và [nút bị vô hiệu](images/07-disabled-font200-landscape.png).
- Lượt API 26 đầu dừng sau 31 kiểm tra: sau khi xoay, hệ thống tự mở bàn phím cho ô tìm kiếm, làm cử chỉ rơi vào bàn phím thay vì Canvas. Sửa cấu hình Activity thành `stateAlwaysHidden|adjustResize` để mở lại màn hình với bàn phím ẩn; người dùng vẫn có thể chạm ô tìm kiếm để nhập. Số đo release 2.5D ở trên được lấy trước thay đổi cấu hình bàn phím này; lớp vẽ và cử chỉ không đổi.
- Sau sửa, API 26 đạt `PASS: 62 device checks` với cỡ chữ 1,0. Đã xem [ảnh màn ngang](images/08-api26-landscape.png), xác nhận bàn phím không che bản đồ và sheet. Bộ thử xác minh được Pan/Pinch, chọn sau biến đổi, tìm/lọc, đăng ký, sheet, Reset và xoay giữ trạng thái trên API thấp nhất hỗ trợ.
- API 26 cũng đạt suite `edge` 29 kiểm tra ở chữ 1,0. Lần chạy nối ngay sau suite chính báo `Process crashed` mà không có Java stack trong log crash; chạy lại từ tiến trình mới đạt 29, không ghi nhận ANR. Chưa xác định nguyên nhân lần gián đoạn này, không tính lần đó là đạt. Các dòng kết quả đạt được lưu trong [bằng chứng kiểm thử](measurements/device-checks-2026-11-29.txt).

## Ca kiểm thử và mức bao phủ hiện tại

| ID | Tình huống | Kết quả mong đợi | Trạng thái |
| --- | --- | --- | --- |
| TC-01 | Đếm đối tượng, xem toàn cảnh ở góc nhìn mặc định. | 150–250 đối tượng trên một Canvas; phân khu, lối đi và nhãn dễ nhận biết. | Đạt với 180 đối tượng (JVM/API 36) |
| TC-02 | Quan sát ít nhất 03 trạng thái, chọn rồi bỏ chọn đối tượng. | Phân biệt rõ trạng thái; bỏ chọn khôi phục trạng thái gốc; mục khác không đổi ngoài ý muốn. | Đạt cơ bản: xem bốn trạng thái, chọn/bỏ chọn H1 (API 36) |
| TC-03 | Kéo một ngón theo bốn hướng, kéo tiếp khi tới biên. | Pan mượt, không thể kéo toàn bộ sơ đồ ra khỏi màn hình. | Một phần: biên qua JVM, kéo ngang trên API 36 |
| TC-04 | Pinch ở giữa và gần góc màn hình, tăng/giảm đến giới hạn. | Điểm bản đồ dưới tâm hai ngón được giữ khi không bị giới hạn biên; tỷ lệ liên tục trong min/max; nếu chạm biên vẫn giữ sơ đồ trong phạm vi cho phép. | Đạt trong phạm vi đã thử: pinch giữa và gần góc trên phải trên API 36; kiểm tra giữ tiêu điểm khi không clamp, giới hạn tỷ lệ/biên qua JVM. Chưa thử mọi góc trên thiết bị. |
| TC-05 | Kiểm tra round-trip world → screen → world và zoom tại tiêu điểm với nhiều tỷ lệ/độ dịch. | Sai số trong ngưỡng số thực được xác định; công thức khớp phép biến đổi dùng để vẽ. | Đạt (JVM, sai số ≤ 0.002) |
| TC-06 | Chạm giữa, sát cạnh, sát góc và ngay ngoài đối tượng, trước/sau Pan/Zoom. | Chọn đúng đối tượng theo hình học và quy tắc biên; khoảng trống không chọn nhầm. | Một phần: điểm biên qua JVM, B-17 sau Pan/Zoom trên API 36 |
| TC-07 | Chuyển từ pinch sang kéo; kéo nhanh rồi nhấc tay. | Không phát sinh tap/chọn ngoài ý muốn; góc nhìn không nhảy đột ngột. | Đạt API 36: nhấc một ngón sau pinch rồi kéo tiếp trong cùng gesture, không nhảy camera và không sinh tap; kéo rồi nhấc tay không chọn nhầm. |
| TC-08 | Mở legend trong trạng thái có lựa chọn và lọc. | Giải thích đầy đủ màu/ký hiệu và không che phần lớn bản đồ. | Một phần: legend rút gọn mở/đóng thẻ đầy đủ, có ký hiệu quan tâm/đăng ký/mờ; chưa kiểm tra trên thiết bị khi đang lọc |
| TC-09 | Lọc theo tiêu chí; xem điều kiện đang áp dụng; xóa lọc. | Mục không phù hợp mờ/ẩn; có chỉ báo và cách xóa; sau xóa hiển thị lại đầy đủ. | Đạt (API 36): tìm, lọc khu, dải điều kiện/số kết quả, làm mờ, xóa lọc |
| TC-10 | Lọc không có kết quả và lọc khi đã chọn mục không khớp. | Thông báo rỗng rõ ràng; lựa chọn được xử lý nhất quán theo quy tắc công bố, Bottom Sheet không bị sai lệch. | Đạt (API 36/JVM): tổ hợp rỗng có thông báo; H3 ngoài lọc vẫn chọn và xem được, có ghi chú |
| TC-11 | Chọn nhiều mục; thu gọn, mở rộng và cuộn Bottom Sheet. | Tóm tắt và chi tiết khớp nhau; cuộn được; phần bản đồ chính vẫn còn vùng tương tác. | Đạt API 36: mở/thu sheet qua tab và cử chỉ; cuộn 180 kết quả và 80 mục quan tâm, chạm hàng thật, không mất vị trí cuộn hợp lệ khi header đổi chiều cao. |
| TC-12 | Chọn/bỏ chọn trên Canvas; chọn mục trong sheet để định vị; xóa từng mục. | Hai chiều cập nhật ngay; không trùng mục hoặc còn thông tin cũ. | Đạt cơ bản (API 36): chọn trên Canvas cập nhật sheet; chạm mục định vị; xóa và hoàn tác |
| TC-13 | Reset View sau Pan/Zoom trong khi có lọc và lựa chọn. | Animation mượt về góc nhìn mặc định; giữ điều kiện lọc và các mục đã chọn. | Đạt (API 36): Reset giữ lựa chọn/lọc; thêm sheet mở rộng dọc với kiểm tra biên toàn bản đồ và giữ quan tâm/đăng ký/tab |
| TC-14 | Chọn nhiều mục, đặt lọc, mở sheet; xoay dọc/ngang và xoay lại. | Giữ danh sách chọn, xử lý lọc nhất quán; không trùng/mất mục; bố cục cả hai hướng dùng được. | Đạt trong phạm vi đã thử API 36: bộ lọc, đăng ký, lựa chọn, camera, tab/nấc sheet; danh sách 80 mục quan tâm và 180 kết quả giữ đủ qua xoay dọc/ngang. |
| TC-15 | Xoay khi đang zoom, sheet dài hoặc lọc không có kết quả. | Góc nhìn phù hợp kích thước mới, nội dung không bị cắt hoặc che hoàn toàn bản đồ; trạng thái đúng. | Đạt các tổ hợp đã thử API 36: zoom, sheet mở rộng, 180 kết quả, 80 mục quan tâm, kết quả rỗng; kiểm tra bố cục ở cỡ chữ 1,3 và 2,0. Chưa vét cạn mọi tổ hợp. |
| TC-16 | Tương tác liên tục với 250 đối tượng và kiểm tra lớp vẽ. | Phản hồi mượt; không tạo Paint/Path nặng lặp lại trong onDraw; không vẽ lại khi không có thay đổi. | Một phần: đã đo lại release 2.5D với 180 đối tượng, 1.202 mẫu trên API 36 SwiftShader. Ghi lệnh vẽ p50 1,76–3,81 ms, hoàn thành khung p50 310,39–385,60 ms; chưa xác nhận độ mượt, chưa thử 250 đối tượng/GPU host sau 2.5D. |
| TC-17 | Clone vào thư mục mới, dùng hướng dẫn README để build và chạy. | Không phụ thuộc local.properties/cache đã bị bỏ khỏi Git; hướng dẫn đủ để chạy. | Đạt: clone GitHub `02f9373` build và APK đạt 62 kiểm tra API 36; snapshot đồng bộ bảy tệp sửa cuối clean build 75/75 tác vụ, JVM 19.041, lint 0 lỗi/12 cảnh báo, không có local.properties. Nguồn snapshot khớp bản chạy API 26; cache dependency/distribution dùng chung. |
| TC-18 | Soát README, AI log, video, lịch sử commit và quyền truy cập. | Đủ nội dung theo đề; video 01–05 phút; 5–7 commit có ý nghĩa; giảng viên truy cập được repo/video. | Đã rà hồ sơ ngày 29/11: README Anh/Việt có đủ mục bắt buộc, bảng AI-001–AI-016 khớp log chi tiết, 7 commit có ý nghĩa tính cả bản hoàn thiện cuối, repo public được xác minh qua GitHub. Video có liên kết và thời lượng 2:34 theo bản dựng; chưa xác minh phát từ phiên đăng xuất. Sinh viên đã rà soát, duyệt AI log và yêu cầu commit/push bản cuối. |
| TC-19 | Mở hội trường, phòng họp và bảng poster từ sơ đồ. | Hội trường/phòng hiển thị đúng phiên; bảng poster hiển thị đúng mã bài, tiêu đề, tác giả, đơn vị, tóm tắt và poster session. Bài thuộc đúng bảng/khu của phiên trong khung giờ demo. | Một phần: H1/H2/H4, R6, B-17/A-01 và tham chiếu JVM; chưa mở phòng có phiên |
| TC-20 | Đăng ký poster session qua hai bảng khác nhau cùng phiên; xem phiên khác. | Cùng một phiên chỉ có một đăng ký, trạng thái được phản ánh trên mọi bảng liên quan; phiên khác không bị thay đổi ngoài ý muốn. | Đạt (API 36/JVM): đăng ký từ B-17, B-03 hiển thị nguồn, không tạo đăng ký thứ hai |
| TC-21 | Đăng ký phiên còn chỗ, đủ chỗ và đóng đăng ký. | Chỉ phiên còn chỗ và chưa đăng ký được xác nhận; các trường hợp khác vẫn xem được thông tin, có lý do và không tạo đăng ký mới. | Đạt (API 36/JVM): P-B xác nhận được; H2 đủ chỗ, H4 đóng có nút vô hiệu; R6 không có nút |
| TC-22 | Quan tâm một bảng, đăng ký phiên của bảng rồi bỏ quan tâm; áp dụng lọc không khớp bảng. | Bỏ quan tâm không hủy đăng ký. Bộ lọc chỉ thay đổi hiển thị, có chỉ báo mục ngoài bộ lọc; mục mờ vẫn mở được thông tin và mục trong danh sách vẫn định vị được. | Đạt (API 36/JVM): bỏ quan tâm giữ đăng ký; mục ngoài lọc xem được và được đếm |
| TC-23 | Tìm theo mã địa điểm, tiêu đề hoặc tác giả; lọc loại địa điểm, chủ đề và khu vực; xóa điều kiện. | Kết quả và thông tin Bottom Sheet khớp dữ liệu mẫu; không có kết quả được thông báo rõ; xóa điều kiện trả lại toàn bộ đối tượng và không tự xóa quan tâm/đăng ký. | Một phần: tìm theo tiêu đề và lọc khu trên API 36; tác giả, loại, chủ đề qua JVM. Mã phiên và mã ACL không nằm trong chỉ mục tìm kiếm. |
| TC-24 | Mở rộng Bottom Sheet ở màn dọc và ngang. | Dọc: bản đồ còn ít nhất 160 dp và vẫn Pan/Zoom/chạm được. Ngang: sheet neo bên phải, phần bản đồ bên trái tương tác bình thường. | Đạt API 36: đo ít nhất 160 dp vùng bản đồ ở màn dọc khi sheet mở rộng, gửi Pan/Zoom/chạm chọn/bỏ chọn thật; màn ngang giới hạn V ở bên trái sheet. |
| TC-25 | Ở toàn cảnh, chạm nền khu poster và chạm đúng một bảng. | Chạm nền khu: zoom mượt vào khu, không chọn bảng. Chạm trúng bảng: chọn đúng bảng đó. | Một phần: nền khu A → zoom → A-01 trên API 36; hit chính xác ở toàn cảnh qua JVM |
| TC-26 | Xoay màn hình khi đang ở thẻ xác nhận đăng ký và khi đang zoom vào một khu. | Thẻ xác nhận còn nguyên, không tạo đăng ký; tâm bản đồ và tỷ lệ tương đối được giữ rồi giới hạn lại theo kích thước mới. | Một phần: thẻ xác nhận còn sau khi xoay, không tạo đăng ký; chưa xoay khi đang zoom vào khu |
| TC-27 | Chọn mục trong tab Quan tâm khi sheet đang mở rộng. | Đối tượng được đưa vào phần bản đồ không bị sheet che và có viền chọn. | Đạt với B-17 trên API 36: đo cả tâm x/y trong vùng nhìn không bị sheet che |
| TC-28 | Tìm/lọc, mở tab Kết quả, cuộn và chạm hàng; thay đổi quan tâm; xoay; đổi sang kết quả rỗng rồi xóa lọc. | Danh sách khớp Canvas, định vị/chọn hai chiều, giữ vị trí cuộn khi chọn, tab đang chọn nhìn thấy được, rỗng có cách khôi phục; xóa lọc giữ dữ liệu. | Đạt API 36: 42 và 180 kết quả; kéo/chạm hàng qua tọa độ, định vị, giữ cuộn hợp lệ và tab khi chọn/xoay; kết quả rỗng, xóa lọc giữ dữ liệu; chữ 1,3 và 2,0, kiểm tra nút không bị cắt. |
