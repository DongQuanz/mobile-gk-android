# Thiết kế trải nghiệm ExpoFlow

Thiết kế ban đầu ngày 27/11/2026; sinh viên đã duyệt Q1–Q5 ngày 28/11/2026. Các luồng chính và tab Kết quả đã được triển khai. Bản phác thảo giữ vai trò tham khảo thiết kế; bố cục, màu sắc và số đo triển khai hiện tại được mô tả trong [README tiếng Anh](../README.md#interaction-design) và [README tiếng Việt](../README.vi.md#thiết-kế-trải-nghiệm), kèm ảnh ứng dụng thực tế.

Tài liệu đặc tả bố cục sơ đồ, bản phác thảo màn hình dọc/ngang và luồng từ khám phá đến đăng ký. Bản vẽ trực quan nằm ở [ux-sketch.html](ux-sketch.html) (mở bằng trình duyệt); số liệu trong bản vẽ được sinh từ cùng bảng tọa độ ở mục 2. Mô hình dữ liệu và phạm vi dự án được tóm tắt trong [README](../README.md). Đây là bản lưu thiết kế sản phẩm; sinh viên đã duyệt các quyết định Q1–Q5 ngày 28/11/2026 (mục 12).

## 1. Nguyên tắc thiết kế

1. **Sơ đồ là màn hình chính.** Thanh công cụ và Bottom Sheet chỉ chiếm phần cần thiết. Ở mọi trạng thái, vùng bản đồ không bị che và tương tác được còn tối thiểu 160 dp chiều cao (dọc) hoặc 50% chiều rộng (ngang).
2. **Một nguồn trạng thái.** Canvas, bộ lọc, chú thích và Bottom Sheet cùng đọc một `MapUiState`; không thành phần nào giữ bản sao riêng.
3. **Trạng thái gốc và lớp đánh dấu tách nhau.** Màu nền đối tượng chỉ thể hiện tình trạng đăng ký của phiên. Đang chọn, quan tâm, đã đăng ký và ngoài bộ lọc là lớp vẽ chồng lên, nên bỏ một dấu không làm sai màu gốc.
4. **Không chỉ dựa vào màu.** Mỗi tình trạng có thêm ký hiệu hoặc kiểu viền để người mù màu vẫn phân biệt được.
5. **Chữ giữ cỡ trên màn hình.** Nhãn được vẽ theo dp màn hình, không phóng theo tỷ lệ bản đồ; mức chi tiết tăng dần khi zoom (mục 2.4).

## 2. Bố cục sơ đồ

### 2.1. Hệ tọa độ bản đồ

Đơn vị bản đồ là `u`; ở tỷ lệ `s = 1`, 1 u bằng 1 dp. Bản đồ rộng `W = 2000 u`, cao `H = 1360 u`, gốc tọa độ ở góc trên trái, trục y hướng xuống. Tường bao tòa nhà là hình chữ nhật (20, 20)–(1980, 1340).

Bố cục chia thành ba dải ngang nối bằng một trục chính ở giữa:

```text
y   40 ┌────────┐ ┌────────┐  ║  ┌────────┐ ┌────────┐
       │   H1   │ │   H2   │  ║  │   H3   │ │   H4   │   Hội trường
  360  └───▽────┘ └───▽────┘  ║  └───▽────┘ └───▽────┘
       ═════════════ Hành lang Bắc (80 u) ════════════
  440  ┌ Khu A ─┐ ┌ Khu B ─┐  ║  ┌ Khu C ─┐ ┌ Khu D ─┐
       │ 42 bảng│ │ 42 bảng│ trục│ 42 bảng│ │ 42 bảng│   Poster
  840  └────────┘ └────────┘ chính└───────┘ └────────┘
       ═════════════ Hành lang Nam (80 u) ════════════
  920  [R1][R2][R3][R4]      ║     [R5][R6][R7][R8]      Phòng họp
 1160  ───────────── Sảnh đón · Quầy thông tin ───────
 1340                    ▲ Lối vào
```

### 2.2. Bảng tọa độ đối tượng

| Nhóm | Mã | Hình học (x, y, rộng × cao) | Ghi chú |
| --- | --- | --- | --- |
| Hội trường | H1, H2, H3, H4 | x = 60, 520, 1060, 1520; y = 40; 420 × 320 | Bo góc 16 u, có vạch sân khấu phía trên, cửa ở cạnh dưới. |
| Khu poster | A, B, C, D | x = 60, 520, 1060, 1520; y = 440; 420 × 400 | Vùng nền và nhãn khu, không phải đối tượng đếm. |
| Bảng poster | A-01 … D-42 | 50 × 24, bo góc 4 u | 7 cột × 6 hàng mỗi khu, công thức ở dưới. |
| Phòng họp | R1 … R4 | x = 60, 285, 510, 735; y = 920; 205 × 240 | Cửa ở cạnh trên, mở ra hành lang Nam. |
| Phòng họp | R5 … R8 | x = 1060, 1285, 1510, 1735; y = 920; 205 × 240 | Như trên. |
| Mốc định hướng | Lối vào, quầy thông tin, quầy check-in | Sảnh y 1160–1340, lối vào x 940–1060 | Chỉ vẽ, không tính là đối tượng và không nhận chạm. |

Tổng đối tượng tương tác: 4 + 8 + 168 = **180**.

Vị trí bảng thứ `n` (1…42) trong khu có góc trái trên `(zx, zy)`:

```text
i = n - 1
p = i / 14          // cặp hàng 0..2, hai hàng quay lưng vào nhau
r = (i % 14) / 7    // hàng trong cặp 0..1
c = i % 7           // cột 0..6
x = zx + 17 + c * 56
y = zy + 56 + p * 116 + r * 26
```

Khoảng hở giữa hai bảng cạnh nhau là 6 u; giữa hai cặp hàng có lối đứng xem 66 u; dải 56 u phía trên dành cho nhãn khu; lề 62 u phía dưới ghi mã poster session và sức chứa. Trục chính x 940–1060 (120 u) nối lối vào với hành lang Bắc; lối đi phụ 40 u ở x 480–520 và 1480–1520.

### 2.3. Phân khu và dữ liệu mẫu trong khung giờ demo 09:00–10:30

| Khu | Chủ đề | Poster session | Tình trạng mẫu |
| --- | --- | --- | --- |
| A | Trí tuệ nhân tạo và dữ liệu | P-A, 52/80 | Còn nhận |
| B | Y sinh và sức khỏe | P-B, 64/80 | Còn nhận |
| C | Môi trường và năng lượng | P-C, 80/80 | Đủ chỗ |
| D | Vật liệu và kỹ thuật | P-D | Đóng đăng ký; bảng D-39 đến D-42 để trống |

Hội trường và phòng họp phân bổ đủ bốn tình trạng: H2, R2 đủ chỗ; H4, R4 đóng đăng ký; R6, R8 không có phiên; các địa điểm còn lại còn nhận. Cách phân bổ này giúp bản demo thể hiện mọi trạng thái mà không cần thao tác chuẩn bị.

### 2.4. Mức chi tiết theo tỷ lệ

| Mức | Điều kiện | Nội dung vẽ |
| --- | --- | --- |
| L0 — toàn cảnh | `s < 0,35` | Nền khu, nhãn khu lớn, mã H1/R1, bảng poster là ô màu không chữ, dấu quan tâm/đăng ký thu thành chấm. |
| L1 — khu vực | `0,35 ≤ s < 0,9` | Tên địa điểm và tiêu đề phiên rút gọn; mã bảng khi bảng rộng từ 30 dp (`s ≥ 0,6`). |
| L2 — chi tiết | `s ≥ 0,9` | Mã bảng và dòng đầu tiêu đề poster; sức chứa trên hội trường/phòng. |

Giới hạn zoom: `minScale = fitScale = min(V.width / (W + 80), V.height / (H + 80))`, tức toàn bộ bản đồ cộng lề 40 u mỗi phía vừa vùng nhìn, `maxScale = 2,5` (bảng poster rộng khoảng 125 dp). Với màn hình 360 dp dọc, `fitScale ≈ 0,17`.

### 2.5. Ký hiệu trạng thái

| Lớp | Trạng thái | Biểu hiện |
| --- | --- | --- |
| Gốc | Còn nhận đăng ký | Xanh ngọc. |
| Gốc | Đủ chỗ | Hổ phách có vân chéo. |
| Gốc | Đóng đăng ký | Xám, biểu tượng khóa khi đủ chỗ hiển thị. |
| Gốc | Không có phiên / bảng trống | Nền trắng, viền xám nét đứt. |
| Chồng | Đang chọn | Viền xanh đậm 3 dp và quầng sáng 8 dp; luôn vẽ đủ độ đậm kể cả khi bị lọc. |
| Chồng | Quan tâm | Huy hiệu dấu trang màu chàm ở góc trên phải. |
| Chồng | Đã đăng ký | Huy hiệu tròn xanh đậm có dấu ✓. Với poster session, huy hiệu đặt trên nhãn khu và trên bảng ở mức L2. |
| Chồng | Ngoài bộ lọc | Độ mờ 22%, vẫn nhận chạm. |

Bảng poster tô đặc màu tình trạng. Hội trường và phòng họp dùng nền nhạt cùng tông với viền đậm 2 dp để nhãn bên trong dễ đọc. Loại địa điểm phân biệt bằng hình dạng: hội trường có vạch sân khấu, phòng họp là khối chữ nhật, bảng poster là ô nhỏ xếp hàng.

## 3. Màn hình dọc

Kích thước tham chiếu: 360 × 780 dp (không tính thanh trạng thái).

```text
┌──────────────────────────────┐
│ ExpoFlow     09:00–10:30   ⋮ │  Thanh tiêu đề 56 dp
│ [🔍 Tìm phiên, bài, tác giả ]│  Ô tìm kiếm 48 dp
│ (Loại)(Khu)(Chủ đề)(Tình trạng)│  Chip lọc cuộn ngang 44 dp
│ Đang lọc: Khu B · 42 kết quả ✕│  Dải kết quả, chỉ hiện khi lọc
├──────────────────────────────┤
│                         [ⓘ] │
│      CANVAS SƠ ĐỒ           [⊙] │  Chú thích, Reset View, +/−
│                         [+] │
│                         [−] │
│ (●Mở ●Đủ ●Đóng ○Trống)      │  Chú thích rút gọn
├──────────────────────────────┤
│ ── [Chi tiết] [Quan tâm · 3] │  Bottom Sheet, thu gọn 136 dp
│ B-17 · Phát hiện sớm võng…   │
│ ● Còn nhận · P-B 64/80       │
│ [☆ Quan tâm]  [Đăng ký phiên]│
└──────────────────────────────┘
```

- **Vùng nhìn hiệu dụng** `V` là phần giữa thanh công cụ (hoặc dải kết quả lọc khi hiện) và mép trên Bottom Sheet ở vị trí hiện tại, kể cả khi kéo và mở rộng. Fit, Reset View và định vị đều căn theo `V`.
- **Bottom Sheet** có hai nấc: thu gọn 136 dp và mở rộng cao `min(60% màn hình, màn hình − thanh công cụ − 160 dp)`, khoảng 440 dp với màn tham chiếu. Không có trạng thái ẩn. Phương án ba nấc với nấc mở rộng 70% đã bị loại vì chỉ còn khoảng 56 dp bản đồ.
- **Nút nổi** xếp dọc ở mép phải vùng nhìn, cách Bottom Sheet 12 dp: chú thích, Reset View, phóng to, thu nhỏ. Nút +/− giúp người dùng không pinch được và hỗ trợ kiểm thử trên giả lập.
- Khi sheet mở rộng, nút +/− và chú thích rút gọn tạm ẩn; nút Reset View và nút chú thích vẫn bám theo mép trên sheet.
- **Chú thích rút gọn** hiện ở góc dưới trái khi sheet thu gọn, cao 28 dp. Chạm vào để mở thẻ chú thích đầy đủ rộng 240 dp; chạm ra ngoài hoặc chạm lại để đóng.

## 4. Màn hình ngang

Kích thước tham chiếu: 780 × 360 dp.

```text
┌────────────────────────────────────────────────────────────────┐
│ ExpoFlow [🔍 Tìm…            ] (Loại)(Khu)(Chủ đề)(Tình trạng)│ 48 dp
├──────────────────────────────────────┬─────────────────────────┤
│ Đang lọc: Khu B · 42 ✕               │ ── [Chi tiết][Quan tâm] │
│                                 [ⓘ]  │ B-17 · Phát hiện sớm…   │
│        CANVAS SƠ ĐỒ             [⊙]  │ ● Còn nhận · P-B 64/80  │
│                                 [+]  │ Tóm tắt ………………………… ↕    │
│                                 [−]  │ [☆ Quan tâm][Đăng ký]   │
│ (●Mở ●Đủ ●Đóng ○Trống)               │  Sheet bên phải 360 dp  │
└──────────────────────────────────────┴─────────────────────────┘
```

- Gộp tiêu đề, tìm kiếm và chip lọc vào một hàng 48 dp vì chiều cao ít.
- Bottom Sheet giữ hành vi kéo lên/xuống nhưng neo ở góc dưới phải, rộng 360 dp: thu gọn 112 dp, mở rộng đến sát thanh công cụ. Bản đồ bên trái luôn tương tác được.
- Vùng nhìn hiệu dụng `V` là phần bản đồ bên trái cột Bottom Sheet. Với 780 × 312 dp còn lại, `V` rộng 420 dp và `fitScale ≈ 0,20`.
- Khi xoay màn hình, giữ điểm bản đồ ở tâm `V` và tỷ lệ tương đối `s / fitScale`, rồi giới hạn lại theo biên mới. Lựa chọn, danh sách quan tâm, đăng ký, bộ lọc, tab và nấc Bottom Sheet giữ nguyên.

Lưu ý cần xử lý khi triển khai: chiều rộng sheet 360 dp là giá trị trên màn tham chiếu 780 dp. Với màn ngang hẹp hơn 720 dp, cần giới hạn chiều rộng sheet theo vùng khả dụng để đáp ứng nguyên tắc chừa ít nhất 50% chiều rộng cho bản đồ. Kích thước cuối cùng cần được đo sau khi trừ system insets.

## 5. Tương tác trên sơ đồ

| Thao tác | Kết quả |
| --- | --- |
| Kéo một ngón | Pan. Theo mỗi trục: nếu bản đồ nhỏ hơn `V` thì căn giữa; ngược lại `tx ∈ [V.right − W·s − 48dp, V.left + 48dp]`, tương tự với `ty`. |
| Pinch hai ngón | Zoom quanh tâm hai ngón: giữ điểm bản đồ dưới tiêu điểm, kẹp `s` trong `[minScale, maxScale]`, sau đó áp giới hạn Pan. |
| Chạm đối tượng | Chọn đối tượng; chạm lại chính nó thì bỏ chọn. Dùng `onSingleTapConfirmed` để không nhận nhầm chạm khi đang pinch hoặc nhấc tay sau khi kéo. |
| Chạm vào nền khu poster ở L0 | Không trúng bảng nào thì zoom mượt vào khu đó đến tỷ lệ vừa khu trong `V`. Nếu điểm chạm nằm đúng trong một bảng thì vẫn chọn bảng. |
| Chạm khoảng trống | Bỏ chọn đối tượng đang xem; danh sách quan tâm không đổi. |
| Chạm hai lần | Phóng to gấp đôi quanh điểm chạm, có giới hạn `maxScale` (ưu tiên thấp). |

Hit-testing: đổi điểm chạm sang tọa độ bản đồ, xét bảng poster trước rồi đến phòng họp và hội trường. Nếu điểm nằm trong hình chữ nhật của đối tượng thì chọn ngay. Nếu không, xét các đối tượng có khoảng cách đến hình chữ nhật không quá `r = 8dp / s` và chọn đối tượng gần nhất; hai đối tượng cách đều thì chọn đối tượng nhỏ hơn. Ở L0 không dùng vùng nới với bảng poster để tránh chọn nhầm bảng bên cạnh.

Chuyển động: Reset View và định vị dùng `ValueAnimator` 300 ms, nội suy tâm và tỷ lệ. Reset View căn theo `V`. Khi định vị, đối tượng được đưa vào giữa phần bản đồ chưa bị Bottom Sheet che ở nấc hiện tại, với tỷ lệ tối thiểu 0,6 cho hội trường, 0,8 cho phòng họp, 1,2 cho bảng poster, sau đó viền chọn nháy hai lần. Tôn trọng thiết lập giảm chuyển động của hệ thống.

## 6. Bottom Sheet

### 6.1. Tab và nội dung

| Trạng thái | Tab Chi tiết | Tab Quan tâm |
| --- | --- | --- |
| Thu gọn, chưa chọn | “Chạm hội trường, phòng hoặc bảng poster để xem chi tiết” và dòng tổng: số phiên còn nhận, số mục quan tâm, số phiên đã đăng ký. | Số mục và số mục ngoài bộ lọc. |
| Thu gọn, đã chọn | Mã, tên, tình trạng, hai nút Quan tâm và Đăng ký. | Như trên. |
| Mở rộng — hội trường/phòng | Tên phiên, chủ đề, thời gian, diễn giả/chủ tọa, thanh sức chứa, trạng thái, ghi chú lọc nếu có. | Danh sách cuộn: biểu tượng loại, mã, tên, tình trạng phiên, nhãn “Đã đăng ký” và “Ngoài bộ lọc”. Chạm để định vị, nút ✕ để xóa. Nhóm “Phiên đã đăng ký” ở cuối. |
| Mở rộng — bảng poster | Mã bài, tiêu đề, tác giả, đơn vị, tóm tắt cuộn được, khu/bảng, poster session và thời gian. | Như trên. |

Khi đang lọc, có thêm tab **Kết quả** liệt kê đối tượng khớp điều kiện; chạm để chọn và định vị, giữ tab danh sách. Đã triển khai ngày 29/11/2026: số lượng khớp Canvas, thứ tự theo sơ đồ, trạng thái rỗng có nút xóa lọc; xóa hết điều kiện thì về Chi tiết và giữ lựa chọn, quan tâm, đăng ký. Danh sách giữ vị trí cuộn khi chọn một mục, trở về đầu khi đổi điều kiện lọc. Thanh tab cuộn ngang nếu không đủ chỗ.

### 6.2. Quy tắc đồng bộ

- Chọn trên Canvas chuyển Bottom Sheet sang tab Chi tiết, giữ nguyên nấc hiện tại; nếu đang thu gọn thì chỉ cập nhật phần tóm tắt.
- Chọn một mục trong tab Quan tâm hoặc Kết quả sẽ định vị và chọn đối tượng đó trên Canvas.
- Xóa mục khỏi Quan tâm chỉ bỏ huy hiệu dấu trang; không bỏ chọn, không hủy đăng ký. Có Snackbar “Đã xóa B-17 · Hoàn tác”.
- Danh sách quan tâm giữ thứ tự thêm vào và không trùng ID.

## 7. Luồng từ khám phá đến đăng ký

| Bước | Màn hình | Thao tác và phản hồi |
| --- | --- | --- |
| S0 | Mở ứng dụng | Toàn cảnh vừa `V`, sheet thu gọn với dòng tổng “8 phiên còn nhận đăng ký trong khung 09:00–10:30”. |
| S1 | Khám phá | Pan/zoom, chạm nền khu để zoom vào khu, hoặc tìm “võng mạc” / lọc chip Chủ đề. Dải kết quả hiển thị điều kiện và số kết quả. |
| S2 | Chọn | Chạm bảng B-17: viền chọn xuất hiện, sheet thu gọn hiển thị mã, tên và tình trạng phiên P-B. |
| S3 | Xem chi tiết | Kéo sheet lên nấc mở rộng: tác giả, đơn vị, tóm tắt, P-B 09:00–10:30, 64/80 chỗ. |
| S4 | Quan tâm | Nhấn ☆ thành ★: huy hiệu dấu trang hiện trên Canvas, tab Quan tâm tăng lên 1. |
| S5 | Xác nhận | Nhấn “Đăng ký phiên poster”: thẻ xác nhận ngay trong sheet nêu phiên, giờ, khu và ghi chú “đăng ký mẫu, không gửi dữ liệu”; hai nút Hủy và Xác nhận. |
| S6 | Hoàn tất | Snackbar “Đã đăng ký P-B · Xem”. Nút chuyển thành “Đã đăng ký ✓” kèm “Hủy đăng ký”; huy hiệu ✓ trên nhãn khu B; sức chứa thành 65/80. |
| S7 | Xem lại | Tab Quan tâm hiển thị B-17 với nhãn “Đã đăng ký” và nhóm Phiên đã đăng ký; chạm để định vị lại. |

Nhánh rẽ:

| Tình huống | Xử lý |
| --- | --- |
| Phiên đủ chỗ | Nút đăng ký bị vô hiệu với lý do “Đủ chỗ · 80/80”; vẫn cho Quan tâm. |
| Phiên đóng đăng ký | Nút bị vô hiệu với lý do “Đã đóng đăng ký”. |
| Không có phiên / bảng trống | Ẩn nút đăng ký, hiển thị “Chưa có phiên trong khung giờ này”. |
| Đã đăng ký qua bảng khác cùng phiên | Mở B-03 vẫn thấy “Đã đăng ký P-B (từ B-17)”; không tạo đăng ký thứ hai. |
| Đối tượng ngoài bộ lọc | Vẫn mở chi tiết, có dòng “Mục này nằm ngoài bộ lọc hiện tại · Xóa lọc”. |
| Xoay màn hình ở bước S5 | Giữ thẻ xác nhận nhờ `pendingSessionId` trong trạng thái. |
| Hủy đăng ký | Thực hiện ngay, Snackbar có Hoàn tác; sức chứa trở về giá trị trước. |

## 8. Tìm kiếm và bộ lọc

- Tìm theo mã đối tượng, tên địa điểm, tiêu đề phiên, tiêu đề poster và tác giả; không phân biệt hoa thường và dấu tiếng Việt.
- Chip lọc: Loại (hội trường, phòng họp, poster), Khu (A–D), Chủ đề, Tình trạng, và “Chỉ mục quan tâm”. Trong cùng nhóm là phép OR, giữa các nhóm và với từ khóa là phép AND.
- Dải kết quả: “Đang lọc: Poster · Khu B · “võng mạc” — 3 kết quả · 2 mục quan tâm ngoài bộ lọc · ✕ Xóa”. Khi không có kết quả, dải chuyển sang kiểu cảnh báo: “Không có kết quả cho … · Xóa điều kiện”, mọi đối tượng bị làm mờ.
- Bộ lọc chỉ thay đổi hiển thị: không bỏ chọn, không xóa quan tâm hay đăng ký, và Reset View không xóa bộ lọc.

## 9. Trạng thái giao diện cần lưu

| Trường | Ý nghĩa |
| --- | --- |
| `selectedObjectId` | Đối tượng đang xem, có thể rỗng. |
| `interestIds` | Tập có thứ tự các ID quan tâm. |
| `registeredSessionIds` | Tập ID phiên đã đăng ký mẫu. |
| `filter` | Từ khóa, tập loại, khu, chủ đề, tình trạng và cờ chỉ mục quan tâm. |
| `sheetState`, `sheetTab` | Nấc và tab Bottom Sheet. |
| `pendingSessionId` | Phiên đang chờ xác nhận đăng ký. |
| `camera` | Tâm bản đồ trong `V` và tỷ lệ tương đối `s / fitScale`. |

Đề xuất lưu trong `ViewModel` kèm `SavedStateHandle` để vừa qua được xoay màn hình vừa khôi phục khi tiến trình bị hệ thống dừng. Canvas chỉ nhận trạng thái và phát sự kiện chạm; không tự sửa dữ liệu.

## 10. Màu và chữ trên ứng dụng

| Token | Giá trị | Dùng cho |
| --- | --- | --- |
| `ink` | #10293B | Chữ chính, viền chọn, huy hiệu đăng ký |
| `muted` | #5B6B78 | Chữ phụ, nhãn mốc |
| `floor` / `canvas` | #FFFFFF / #F2F5F7 | Sàn tòa nhà / nền ngoài |
| `corridor` | #E7ECEF | Hành lang, trục chính |
| `brand` | #0F8F84 | Nút chính, chip đang bật |
| `open` | #14A38B | Còn nhận đăng ký |
| `full` | #E39B2D | Đủ chỗ (kèm vân chéo) |
| `closed` | #98A4AE | Đóng đăng ký (kèm khóa) |
| `interest` | #5B5BD6 | Huy hiệu quan tâm |
| Nền khu A/B/C/D | #EEF0FF / #FDEEF1 / #E8F6EE / #EAF3FB | Nền nhẹ phân khu |

Chữ dùng font hệ thống Roboto: nhãn khu 14 sp đậm, tên địa điểm 12 sp, mã bảng 10 sp; nội dung Bottom Sheet 14–16 sp. Vùng chạm của nút và mục danh sách tối thiểu 48 × 48 dp.

## 11. Đối chiếu yêu cầu

| Yêu cầu đề | Phần thiết kế |
| --- | --- |
| 50–250 đối tượng, phân khu, lối đi, nhãn | Mục 2: 180 đối tượng, ba dải, trục chính, hành lang Bắc/Nam, nhãn khu. |
| Ít nhất 03 trạng thái trực quan | Mục 2.5: bốn trạng thái gốc, bốn lớp chồng, có ký hiệu ngoài màu. |
| Pan có biên, zoom quanh tiêu điểm, hit-testing | Mục 5. Công thức chuyển đổi tọa độ giữ như README dự án. |
| Legend không che bản đồ | Chú thích rút gọn 28 dp, thẻ đầy đủ khi cần. |
| Lọc/tìm kiếm, chỉ báo, xóa, kết quả rỗng | Mục 8. |
| Reset View mượt, không xóa lọc/lựa chọn | Mục 5 và 8. |
| Bottom Sheet thu gọn/mở rộng, cuộn, định vị/xóa, đồng bộ hai chiều | Mục 6. |
| Giữ trạng thái khi xoay, dọc/ngang | Mục 4 và 9. |

## 12. Quyết định đã duyệt

Ngày 28/11/2026, sinh viên chọn phương án đề xuất cho cả năm quyết định. Mã triển khai theo các lựa chọn này; những điểm lệch so với bản phác thảo (chiều cao nấc thu gọn đo theo phần đầu sheet, dải lọc được trừ khỏi vùng nhìn `V`) được ghi trong README dự án.

| # | Vấn đề | Phương án đã chọn | Phương án không chọn |
| --- | --- | --- | --- |
| Q1 | Thư viện Bottom Sheet và ViewModel; tại thời điểm thiết kế chưa có AndroidX/Material. | Đã thêm `com.google.android.material:material` và `androidx.lifecycle` để dùng `BottomSheetBehavior`, `ViewModel`, `SavedStateHandle`. | Tự viết sheet bằng View và lưu trạng thái qua `onSaveInstanceState`; ít phụ thuộc nhưng tốn công và dễ lỗi khi kéo. |
| Q2 | Bottom Sheet khi xoay ngang. | Neo góc dưới phải, rộng 360 dp, bản đồ bên trái luôn tương tác. | Giữ sheet toàn chiều rộng như màn dọc; đơn giản hơn nhưng khi mở rộng gần như che hết bản đồ. |
| Q3 | Chạm bảng poster ở mức toàn cảnh (bảng chỉ khoảng 9 × 4 dp). | Chạm trúng bảng thì chọn; chạm nền khu thì zoom vào khu. | Luôn chọn bảng gần nhất; dễ chọn nhầm ở tỷ lệ nhỏ. |
| Q4 | Xác nhận đăng ký. | Thẻ xác nhận ngay trong Bottom Sheet, giữ được khi xoay. | Hộp thoại `DialogFragment`; quen thuộc nhưng che bản đồ và cần xử lý vòng đời riêng. |
| Q5 | Tab Kết quả khi lọc. | Đã triển khai ngày 29/11/2026 sau phần bắt buộc; danh sách khớp Canvas, chọn để định vị, trạng thái rỗng có xóa lọc. | Chỉ dùng dải lọc và làm mờ trên Canvas. |
