# Kế hoạch và kết quả kiểm thử

Tài liệu ghi môi trường, kết quả kiểm thử qua từng giai đoạn và trạng thái 28 ca kiểm thử đối chiếu với yêu cầu của đề. Cách chạy bộ kiểm thử có trong [README](../README.md#kiểm-tra).

## Môi trường

- Windows, JDK 21, Android SDK 36.
- Máy ảo Android API 36, x86_64, 1080 × 2400, mật độ override 280. Từ ngày 28/11/2026 chạy với GPU host; trước đó dùng GPU phần mềm `swiftshader`.
- Hai bộ kiểm thử không cần thư viện ngoài:
  - `CoreChecks` (JVM, chạy bằng `checkMapCore`): dữ liệu, tọa độ, camera, hit-testing, lọc và quy tắc trạng thái.
  - `MapSmokeInstrumentation` (trên thiết bị): thao tác chạm, kéo, pinch bằng `MotionEvent`, xoay màn hình qua UiAutomation, Bottom Sheet và các luồng chính; xuất ảnh chụp để đối chiếu trực quan.

## Kết quả hiện tại — 29/11/2026

| Kiểm tra | Kết quả |
| --- | --- |
| Build | `checkMapCore assembleDebug assembleDebugAndroidTest lintDebug` thành công |
| JVM | 11 nhóm, 19.041 phép kiểm tra đạt; sai số tọa độ cho phép 0,002 đơn vị |
| Lint | 0 lỗi, 13 cảnh báo (phiên bản công cụ/thư viện, `targetSdk`, `DataExtractionRules`, `MergeRootFrame`, `Overdraw`) |
| Thiết bị | `PASS: 62 device checks` |
| Process death | Đạt: khôi phục lọc, nhóm chip đang mở, lựa chọn, quan tâm, tab, nấc sheet và camera |
| Cỡ chữ hệ thống | Đã xem ở 1,0 / 1,3 / 2,0, hai hướng màn hình |

## Kết quả qua từng giai đoạn

| Ngày | Phạm vi | JVM | Thiết bị | Ghi chú |
| --- | --- | --- | --- | --- |
| 25/11 | Bộ khung | — | Cài và mở được | Lint 0 lỗi/4 cảnh báo |
| 27/11 | Canvas, Pan/Zoom, hit-testing | 7 nhóm/18.813 | 20 | Bản xuất sạch build thành công |
| 28/11 | Tìm/lọc, quan tâm, đăng ký, Bottom Sheet | 10 nhóm/18.859 | 41 | Rà soát độc lập chạy lại đạt 41 |
| 28/11 | Vùng nhìn theo Bottom Sheet | 10 nhóm/18.866 | 46 | Thêm kiểm tra kéo sheet, Reset khi sheet mở rộng |
| 28/11 | Process death, cỡ chữ, legend màn ngang | 10 nhóm/18.866 | 47 | Đo khung hình |
| 29/11 | Sa bàn 2.5D, dữ liệu ACL 2024 | 10 nhóm/19.033 | 47 | Kiểm tra mã Anthology, tìm kiếm bỏ dấu |
| 29/11 | Tab Kết quả | 11 nhóm/19.041 | 62 | Cuộn danh sách, chạm hàng, xoay khi rỗng |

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

## Giới hạn hiện tại

- Chưa thử máy thật và API 26.
- Chưa đo lại khung hình sau thiết kế 2.5D; chưa thử 250 đối tượng.
- Chưa build lại từ bản clone sạch của phiên bản hoàn thiện (TC-17).
- Tab Kết quả chưa thử với cỡ chữ lớn.
- Máy ảo dùng `swiftshader` gặp ANR ba lần (chờ FocusEvent quá 5 giây) khi kéo ngay sau khi mở; với GPU host không gặp lại. Nguyên nhân chưa xác định.

## Ca kiểm thử và mức bao phủ hiện tại

| ID | Tình huống | Kết quả mong đợi | Trạng thái |
| --- | --- | --- | --- |
| TC-01 | Đếm đối tượng, xem toàn cảnh ở góc nhìn mặc định. | 150–250 đối tượng trên một Canvas; phân khu, lối đi và nhãn dễ nhận biết. | Đạt với 180 đối tượng (JVM/API 36) |
| TC-02 | Quan sát ít nhất 03 trạng thái, chọn rồi bỏ chọn đối tượng. | Phân biệt rõ trạng thái; bỏ chọn khôi phục trạng thái gốc; mục khác không đổi ngoài ý muốn. | Đạt cơ bản: xem bốn trạng thái, chọn/bỏ chọn H1 (API 36) |
| TC-03 | Kéo một ngón theo bốn hướng, kéo tiếp khi tới biên. | Pan mượt, không thể kéo toàn bộ sơ đồ ra khỏi màn hình. | Một phần: biên qua JVM, kéo ngang trên API 36 |
| TC-04 | Pinch ở giữa và gần góc màn hình, tăng/giảm đến giới hạn. | Điểm bản đồ dưới tâm hai ngón được giữ khi không bị giới hạn biên; tỷ lệ liên tục trong min/max; nếu chạm biên vẫn giữ sơ đồ trong phạm vi cho phép. | Một phần: pinch giữa trên API 36, giới hạn/tiêu điểm qua JVM |
| TC-05 | Kiểm tra round-trip world → screen → world và zoom tại tiêu điểm với nhiều tỷ lệ/độ dịch. | Sai số trong ngưỡng số thực được xác định; công thức khớp phép biến đổi dùng để vẽ. | Đạt (JVM, sai số ≤ 0.002) |
| TC-06 | Chạm giữa, sát cạnh, sát góc và ngay ngoài đối tượng, trước/sau Pan/Zoom. | Chọn đúng đối tượng theo hình học và quy tắc biên; khoảng trống không chọn nhầm. | Một phần: điểm biên qua JVM, B-17 sau Pan/Zoom trên API 36 |
| TC-07 | Chuyển từ pinch sang kéo; kéo nhanh rồi nhấc tay. | Không phát sinh tap/chọn ngoài ý muốn; góc nhìn không nhảy đột ngột. | Một phần: không sinh tap sau pinch/kéo; chưa chuyển cùng gesture |
| TC-08 | Mở legend trong trạng thái có lựa chọn và lọc. | Giải thích đầy đủ màu/ký hiệu và không che phần lớn bản đồ. | Một phần: legend rút gọn mở/đóng thẻ đầy đủ, có ký hiệu quan tâm/đăng ký/mờ; chưa kiểm tra trên thiết bị khi đang lọc |
| TC-09 | Lọc theo tiêu chí; xem điều kiện đang áp dụng; xóa lọc. | Mục không phù hợp mờ/ẩn; có chỉ báo và cách xóa; sau xóa hiển thị lại đầy đủ. | Đạt (API 36): tìm, lọc khu, dải điều kiện/số kết quả, làm mờ, xóa lọc |
| TC-10 | Lọc không có kết quả và lọc khi đã chọn mục không khớp. | Thông báo rỗng rõ ràng; lựa chọn được xử lý nhất quán theo quy tắc công bố, Bottom Sheet không bị sai lệch. | Đạt (API 36/JVM): tổ hợp rỗng có thông báo; H3 ngoài lọc vẫn chọn và xem được, có ghi chú |
| TC-11 | Chọn nhiều mục; thu gọn, mở rộng và cuộn Bottom Sheet. | Tóm tắt và chi tiết khớp nhau; cuộn được; phần bản đồ chính vẫn còn vùng tương tác. | Một phần: mở rộng/thu gọn qua tab và cử chỉ kéo MotionEvent trên API 36; AI-014 đã cuộn danh sách 42 kết quả và chạm hàng đang hiển thị; chưa thử danh sách quan tâm dài |
| TC-12 | Chọn/bỏ chọn trên Canvas; chọn mục trong sheet để định vị; xóa từng mục. | Hai chiều cập nhật ngay; không trùng mục hoặc còn thông tin cũ. | Đạt cơ bản (API 36): chọn trên Canvas cập nhật sheet; chạm mục định vị; xóa và hoàn tác |
| TC-13 | Reset View sau Pan/Zoom trong khi có lọc và lựa chọn. | Animation mượt về góc nhìn mặc định; giữ điều kiện lọc và các mục đã chọn. | Đạt (API 36): Reset giữ lựa chọn/lọc; thêm sheet mở rộng dọc với kiểm tra biên toàn bản đồ và giữ quan tâm/đăng ký/tab |
| TC-14 | Chọn nhiều mục, đặt lọc, mở sheet; xoay dọc/ngang và xoay lại. | Giữ danh sách chọn, xử lý lọc nhất quán; không trùng/mất mục; bố cục cả hai hướng dùng được. | Một phần: lựa chọn, 1 mục quan tâm, đăng ký, lọc, tab, nấc sheet và camera qua dọc/ngang/dọc (API 36); nhiều mục qua JVM |
| TC-15 | Xoay khi đang zoom, sheet dài hoặc lọc không có kết quả. | Góc nhìn phù hợp kích thước mới, nội dung không bị cắt hoặc che hoàn toàn bản đồ; trạng thái đúng. | Một phần: xoay khi zoom, sheet mở rộng và tab Kết quả có 42 mục hoặc rỗng (API 36, AI-014); chưa thử mọi tổ hợp với danh sách quan tâm dài |
| TC-16 | Tương tác liên tục với 250 đối tượng và kiểm tra lớp vẽ. | Phản hồi mượt; không tạo Paint/Path nặng lặp lại trong onDraw; không vẽ lại khi không có thay đổi. | Một phần (180 đối tượng, API 36 `swiftshader`): ghi lệnh vẽ release 3,0–4,6 ms; khung hình bị GPU giả lập chặn; chưa đo GPU thật/250 đối tượng |
| TC-17 | Clone vào thư mục mới, dùng hướng dẫn README để build và chạy. | Không phụ thuộc local.properties/cache đã bị bỏ khỏi Git; hướng dẫn đủ để chạy. | Chưa chạy |
| TC-18 | Soát README, AI log, video, lịch sử commit và quyền truy cập. | Đủ nội dung theo đề; video 01–05 phút; 5–7 commit có ý nghĩa; giảng viên truy cập được repo/video. | Chưa chạy |
| TC-19 | Mở hội trường, phòng họp và bảng poster từ sơ đồ. | Hội trường/phòng hiển thị đúng phiên; bảng poster hiển thị đúng mã bài, tiêu đề, tác giả, đơn vị, tóm tắt và poster session. Bài thuộc đúng bảng/khu của phiên trong khung giờ demo. | Một phần: H1/H2/H4, R6, B-17/A-01 và tham chiếu JVM; chưa mở phòng có phiên |
| TC-20 | Đăng ký poster session qua hai bảng khác nhau cùng phiên; xem phiên khác. | Cùng một phiên chỉ có một đăng ký, trạng thái được phản ánh trên mọi bảng liên quan; phiên khác không bị thay đổi ngoài ý muốn. | Đạt (API 36/JVM): đăng ký từ B-17, B-03 hiển thị nguồn, không tạo đăng ký thứ hai |
| TC-21 | Đăng ký phiên còn chỗ, đủ chỗ và đóng đăng ký. | Chỉ phiên còn chỗ và chưa đăng ký được xác nhận; các trường hợp khác vẫn xem được thông tin, có lý do và không tạo đăng ký mới. | Đạt (API 36/JVM): P-B xác nhận được; H2 đủ chỗ, H4 đóng có nút vô hiệu; R6 không có nút |
| TC-22 | Quan tâm một bảng, đăng ký phiên của bảng rồi bỏ quan tâm; áp dụng lọc không khớp bảng. | Bỏ quan tâm không hủy đăng ký. Bộ lọc chỉ thay đổi hiển thị, có chỉ báo mục ngoài bộ lọc; mục mờ vẫn mở được thông tin và mục trong danh sách vẫn định vị được. | Đạt (API 36/JVM): bỏ quan tâm giữ đăng ký; mục ngoài lọc xem được và được đếm |
| TC-23 | Tìm theo mã bài, tiêu đề hoặc tác giả; lọc loại địa điểm, chủ đề và khu vực; xóa điều kiện. | Kết quả và thông tin Bottom Sheet khớp dữ liệu mẫu; không có kết quả được thông báo rõ; xóa điều kiện trả lại toàn bộ đối tượng và không tự xóa quan tâm/đăng ký. | Một phần: tìm theo tiêu đề và lọc khu trên API 36; tác giả, loại, chủ đề qua JVM |
| TC-24 | Mở rộng Bottom Sheet ở màn dọc và ngang. | Dọc: bản đồ còn ít nhất 160 dp và vẫn Pan/Zoom/chạm được. Ngang: sheet neo bên phải, phần bản đồ bên trái tương tác bình thường. | Một phần: ngang neo phải, `V` kết thúc ở cột sheet; dọc có chặn 160 dp trong mã, chưa đo thao tác khi mở rộng |
| TC-25 | Ở toàn cảnh, chạm nền khu poster và chạm đúng một bảng. | Chạm nền khu: zoom mượt vào khu, không chọn bảng. Chạm trúng bảng: chọn đúng bảng đó. | Một phần: nền khu A → zoom → A-01 trên API 36; hit chính xác ở toàn cảnh qua JVM |
| TC-26 | Xoay màn hình khi đang ở thẻ xác nhận đăng ký và khi đang zoom vào một khu. | Thẻ xác nhận còn nguyên, không tạo đăng ký; tâm bản đồ và tỷ lệ tương đối được giữ rồi giới hạn lại theo kích thước mới. | Một phần: thẻ xác nhận còn sau khi xoay, không tạo đăng ký; chưa xoay khi đang zoom vào khu |
| TC-27 | Chọn mục trong tab Quan tâm khi sheet đang mở rộng. | Đối tượng được đưa vào phần bản đồ không bị sheet che và có viền chọn. | Đạt với B-17 trên API 36: đo cả tâm x/y trong vùng nhìn không bị sheet che |
| TC-28 | Tìm/lọc, mở tab Kết quả, cuộn và chạm hàng; thay đổi quan tâm; xoay; đổi sang kết quả rỗng rồi xóa lọc. | Danh sách khớp Canvas, định vị/chọn hai chiều, giữ vị trí cuộn khi chọn, tab đang chọn nhìn thấy được, rỗng có cách khôi phục; xóa lọc giữ dữ liệu. | Đạt trên API 36 (AI-014), 42 kết quả; chưa thử cỡ chữ lớn/danh sách đủ 180 mục |
