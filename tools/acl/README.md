# Tạo dữ liệu poster ACL 2024

Hai script sinh `app/src/main/java/vn/edu/mobile/spatialmap/model/AclPapers.java` từ siêu dữ liệu ACL Anthology (CC BY 4.0). Ứng dụng không chạy các script này; chúng được lưu để có thể tái tạo và kiểm tra dữ liệu đã dùng. Nguồn và các thay đổi được ghi trong [README tiếng Anh](../../README.md#data-and-attribution) và [README tiếng Việt](../../README.vi.md#dữ-liệu-và-trạng-thái).

Cần Python 3.8 trở lên, chỉ dùng thư viện chuẩn.

1. Tải `data/xml/2024.acl.xml` từ [repository ACL Anthology](https://github.com/acl-org/acl-anthology/blob/master/data/xml/2024.acl.xml).
2. Chạy tại thư mục gốc của repository:

```text
python tools/acl/acl_parse.py 2024.acl.xml acl2024-long.json
python tools/acl/acl_select.py acl2024-long.json app/src/main/java/vn/edu/mobile/spatialmap/model/AclPapers.java
```

- `acl_parse.py` đọc các bài trong tập Long Papers, gộp chữ trong thẻ định dạng, chuẩn hóa khoảng trắng và ghi ra JSON gồm mã Anthology, tiêu đề, tác giả, đơn vị, tóm tắt.
- `acl_select.py` chỉ giữ bài có tóm tắt, có đơn vị và tiêu đề tối đa 120 ký tự; chọn theo từ khóa tiêu đề vào bốn khu A–D (42/42/42/38 bài), không trùng; đặt bài UniBridge (`2024.acl-long.174`) ở vị trí thứ 17 của khu B (bảng B-17). Danh sách tác giả rút còn 5 người kèm "et al.", tối đa 2 đơn vị.

Kết quả phụ thuộc phiên bản tệp XML tại thời điểm tải. Nếu Anthology sửa siêu dữ liệu, tệp sinh ra có thể khác bản trong repository; khi đó cần chạy lại `.\gradlew.bat checkMapCore` để kiểm tra số lượng bài và các ca tìm kiếm.
