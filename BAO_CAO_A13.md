# Báo cáo Lab A13 – SQLite (2): CRUD hoàn chỉnh

**Môn:** INT4211 – Lập trình trên các thiết bị di động
**Họ tên:** Nguyễn Thị Thanh Triều
**MSSV:** 231A310126
**Lớp:** [VHU-261] LTDD
**Repo GitHub:** A13_231A310126 (Public)

## 1. Sản phẩm đã làm

App "Quản lý sinh viên" (Java + XML, package `vn.edu.vhu.ltdd.a13crud`, minSdk 24),
tiếp nối Lab A12 với đủ bốn tác vụ CRUD, tìm kiếm và ba kiểu sắp xếp:

- `SinhVienDao` là nơi duy nhất chứa SQL: `themMoi()` (trả id hoặc −1 khi trùng MSSV),
  `danhSach(tuKhoa, kieuSapXep)`, `layTheoId()`, `trungMaSv()`, `capNhat()` và `xoa()`
  (trả số dòng bị ảnh hưởng), `xoaNhieu()` trong một giao dịch. Hai Activity không
  chứa câu lệnh SQL nào.
- `DbHelper`: `DB_VERSION` tăng 1 → 2, thêm cột `email`. `onUpgrade` dùng
  `ALTER TABLE sinh_vien ADD COLUMN email TEXT` nên dữ liệu cũ còn nguyên, các dòng
  cũ có `email = null`. Có `onDowngrade` để cài bản cũ đè lên không crash.
  `applicationId` giữ nguyên của A12 (`vn.edu.vhu.ltdd.a12sqlite`) để cài đè bản A13
  lên bản A12 là cập nhật cùng một app, dùng chung tệp `quanlysv.db`.
- Tìm kiếm theo họ tên / mã SV / lớp bằng `LIKE ?`, dấu `%` đặt trong tham số;
  sắp xếp theo họ tên (`COLLATE NOCASE`), điểm giảm dần, hoặc mã SV — tên cột
  ORDER BY lọc qua danh sách trắng vì dấu `?` không thay được tên cột.
- Một `FormActivity` dùng chung cho thêm mới và sửa (phân biệt bằng
  `EXTRA_SINH_VIEN` qua Intent), kiểm tra dữ liệu ở ba lớp và báo lỗi bằng
  `setError`. `trungMaSv(maSv, idDangSua)` có mệnh đề `AND id <> ?` để sửa mà
  giữ nguyên mã SV vẫn lưu được.
- Bấm dòng để sửa, bấm giữ để xóa kèm Snackbar Hoàn tác (chèn lại vào CSDL),
  menu xóa toàn bộ trong một giao dịch.
- MSSV kiểm tra đúng 10 ký tự chữ/số, chuẩn hóa chữ hoa (MSSV 231A310126 có chữ cái).

**Bài nâng cao — xuất CSV:** menu ⋮ → "Xuất danh sách ra CSV" ghi toàn bộ danh sách
ra `sinh_vien.csv` trong `getExternalFilesDir(null)`, có BOM để Excel đọc đúng
tiếng Việt, giá trị chứa dấu phẩy/nháy kép được bọc trong dấu nháy kép.

## 2. Bảng 10 tình huống kiểm thử

| # | Tình huống | Kết quả đúng | Kết quả thật |
|---|---|---|---|
| 1 | Thêm sinh viên mới hợp lệ | Xuất hiện trong danh sách, tổng số tăng 1 | |
| 2 | Thêm với mã SV đã tồn tại | Báo lỗi đỏ trên ô mã, KHÔNG thêm | |
| 3 | Sửa họ tên rồi bấm Cập nhật | Danh sách đổi ngay; tắt app mở lại vẫn đổi | |
| 4 | Sửa mã SV thành mã của người khác | Báo lỗi, KHÔNG ghi đè | |
| 5 | Sửa thông tin mà GIỮ NGUYÊN mã SV | Cho phép lưu bình thường | |
| 6 | Bấm giữ một dòng → Xóa → Hoàn tác | Dòng trở lại với đầy đủ thông tin | |
| 7 | Nhập điểm 11, rồi nhập −1 | Báo lỗi, không lưu | |
| 8 | Gõ một dấu nháy đơn vào ô tìm kiếm | Không crash, trả danh sách rỗng | |
| 9 | Đổi kiểu sắp xếp rồi xoay máy | Danh sách giữ đúng thứ tự | |
| 10 | Xóa toàn bộ rồi tắt app, mở lại | Vẫn trống, hiện thông báo danh sách rỗng | |

## 3. Ảnh Database Inspector trước / sau khi nâng DB_VERSION

Quy trình thử nghiệm: gỡ app, tạm đặt `DB_VERSION = 1` (bỏ cột `email` khỏi
`SQL_CREATE`), chạy app và tự nhập hai sinh viên, chụp bảng `sinh_vien` (ảnh
"trước"); khôi phục `DB_VERSION = 2` và cột `email`, chạy lại app mà KHÔNG gỡ,
chụp lại (ảnh "sau") — hai sinh viên tự nhập phải còn nguyên và bảng có thêm cột
`email` với giá trị null.

Ảnh "trước" (DB_VERSION = 1, chưa có cột email):

Ảnh "sau" (DB_VERSION = 2, có cột email, dữ liệu cũ còn nguyên):

## 4. Phân tích

**Vì sao `capNhat()` và `xoa()` trả về 0 chứ không ném ngoại lệ khi không tìm thấy dòng?**

Với SQLite, mệnh đề `WHERE id = ?` không khớp dòng nào không phải là lỗi: câu lệnh
vẫn hợp lệ, chỉ là không có dòng nào bị tác động, nên Android trả về số dòng bị ảnh
hưởng là 0. Không kiểm tra giá trị này thì người dùng bấm Lưu, màn hình đóng lại mà
dữ liệu không đổi và không ai biết — nguyên nhân thường gặp nhất là đối tượng có
`id` bằng 0 hoặc −1 (quên gán id). Vì vậy Form kiểm tra `soDong == 0` để báo
"Bản ghi không còn trong cơ sở dữ liệu", còn xóa thì ghi log số dòng đã xóa.

**Vì sao luôn dùng `id` trong mệnh đề WHERE khi sửa/xóa, không dùng `ma_sv`?**

`id` là khóa chính do SQLite cấp và không bao giờ đổi trong suốt đời của dòng dữ
liệu. Mọi trường khác, kể cả mã sinh viên, đều có thể bị người dùng sửa ngay trong
màn hình Form: nếu tìm dòng bằng mã mới thì sẽ không tìm thấy dòng cũ. `WHERE id = ?`
chỉ khớp đúng một dòng nên không có rủi ro sửa/xóa nhầm.

**Vì sao `onUpgrade` không được `DROP TABLE`? Cột thêm vào phải thế nào?**

`DROP TABLE` rồi tạo lại xóa sạch dữ liệu người dùng mỗi lần cấu trúc bảng thay đổi —
chỉ chấp nhận được khi app chưa phát hành. Cách đúng là
`ALTER TABLE sinh_vien ADD COLUMN email TEXT`: bảng và mọi dòng cũ giữ nguyên.
Cột mới phải cho phép NULL hoặc có DEFAULT, vì các dòng đã có sẵn không có giá trị
cho nó; viết `ADD COLUMN email TEXT NOT NULL` không kèm DEFAULT sẽ bị SQLite từ chối
và app crash ngay lúc mở. `onUpgrade` viết dạng bậc thang `if (oldVersion < 2)` để
máy đang ở bản cũ bất kỳ chạy lần lượt mọi bước nâng cấp tới bản mới nhất.

**Tìm kiếm LIKE và sắp xếp ORDER BY chống SQL injection bằng cách nào?**

Giá trị tìm kiếm đi qua dấu `?` (selectionArgs), chuỗi `%từ khóa%` nằm trong tham số
chứ không nối vào câu SQL, nên SQLite biên dịch câu lệnh trước rồi mới nhét giá trị
vào — gõ dấu nháy đơn chỉ cho danh sách rỗng, không phá được câu lệnh. Ngược lại,
dấu `?` không thay được tên cột, nên chuỗi ORDER BY phải do code tự quyết định:
màn hình chỉ truyền một số nguyên (0/1/2), DAO ánh xạ qua danh sách trắng thành một
trong ba chuỗi viết sẵn.

**Giao dịch trong `xoaNhieu()` để làm gì? Quên `setTransactionSuccessful()` thì sao?**

Giao dịch gom nhiều lệnh xóa thành một việc duy nhất: nhanh hơn (SQLite ghi đĩa một
lần ở `endTransaction` thay vì ghi sau mỗi lệnh) và an toàn hơn (lỗi giữa chừng thì
hủy toàn bộ, không xóa nửa chừng). `endTransaction()` nhìn vào cờ thành công: quên
gọi `setTransactionSuccessful()` ở cuối khối `try` thì toàn bộ thay đổi bị hủy lặng
lẽ, không ngoại lệ, không log. `endTransaction()` phải nằm trong `finally` để luôn
chạy, tránh giao dịch bị treo khi có ngoại lệ.

## 5. Video demo (≤ 2 phút)

Kịch bản: mở app → thêm một sinh viên → bấm vào dòng để sửa họ tên/điểm → Cập nhật,
danh sách đổi ngay → **tắt hẳn app (vuốt khỏi ứng dụng gần đây) rồi mở lại, thay đổi
vẫn còn** → tìm kiếm theo tên → đổi kiểu sắp xếp theo điểm → bấm giữ xóa một dòng
rồi Hoàn tác.
