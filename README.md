# Lab A13 – SQLite (2): CRUD hoàn chỉnh

**Môn:** INT4211 – Lập trình trên các thiết bị di động
**Họ tên:** Nguyễn Thị Thanh Triều · **MSSV:** 231A310126 · **Lớp:** [VHU-261] LTDD

App "Quản lý sinh viên" (Java + XML, package `vn.edu.vhu.ltdd.a13crud`, minSdk 24),
tiếp nối Lab A12: bổ sung sửa (Update), xóa (Delete), tìm kiếm và sắp xếp.

## Chức năng

- **CRUD đầy đủ** trong `SinhVienDao` — nơi duy nhất chứa SQL; Activity không có câu SQL nào.
  - `themMoi()` trả về id mới hoặc `-1` khi trùng MSSV (ràng buộc UNIQUE).
  - `capNhat()` / `xoa()` trả về số dòng bị ảnh hưởng; `0` nghĩa là không có dòng nào khớp `id`.
  - `xoaNhieu()` xóa nhiều dòng trong một giao dịch (`beginTransaction` / `setTransactionSuccessful` / `endTransaction`).
- **Nâng cấp CSDL giữ dữ liệu:** `DB_VERSION` tăng 1 → 2, `onUpgrade` dùng
  `ALTER TABLE sinh_vien ADD COLUMN email TEXT` thay vì `DROP TABLE`, nên dữ liệu
  nhập ở bản A12 còn nguyên sau khi cài đè bản A13. Có cả `onDowngrade`.
  `applicationId` giữ nguyên của A12 (`vn.edu.vhu.ltdd.a12sqlite`) để bản A13 là
  bản cập nhật của cùng một app và dùng chung tệp `quanlysv.db`.
- **Tìm kiếm** theo họ tên / mã SV / lớp bằng `LIKE ?` với dấu `%` nằm trong tham số
  (gõ dấu nháy đơn vào ô tìm kiếm không crash, không SQL injection).
- **Ba kiểu sắp xếp:** họ tên A→Z (`COLLATE NOCASE`), điểm cao→thấp, mã sinh viên.
  Tên cột ORDER BY lọc qua danh sách trắng trong DAO vì dấu `?` không thay được tên cột.
- **Một màn hình Form** dùng chung cho thêm mới và sửa, phân biệt bằng
  `EXTRA_SINH_VIEN` qua Intent; kiểm tra dữ liệu ở ba lớp (XML `inputType`,
  Java `setError`, ràng buộc CSDL). Kiểm tra trùng mã loại trừ chính dòng đang sửa
  (`AND id <> ?`) nên sửa mà giữ nguyên MSSV vẫn lưu được.
- Bấm một dòng để sửa, bấm giữ để xóa (có hộp thoại hỏi + Snackbar Hoàn tác),
  menu xóa toàn bộ danh sách.
- MSSV kiểm tra đúng 10 ký tự chữ/số và chuẩn hóa chữ hoa (MSSV 231A310126 có chữ cái).

## Bài nâng cao: xuất CSV

Menu ⋮ → "Xuất danh sách ra CSV": ghi toàn bộ danh sách (sắp theo mã SV) ra tệp
`sinh_vien.csv` trong thư mục riêng của app (`getExternalFilesDir(null)`),
có BOM `\uFEFF` ở đầu để Excel mở đúng tiếng Việt, giá trị chứa dấu phẩy/nháy kép
được bọc trong dấu nháy kép.

## Cấu trúc chính

| Tệp | Vai trò |
|---|---|
| `DbHelper.java` | `SQLiteOpenHelper`, `DB_VERSION = 2`, `onUpgrade` bằng `ALTER TABLE` |
| `SinhVien.java` | Mô hình, `Serializable` để truyền qua Intent |
| `SinhVienDao.java` | CRUD + tìm kiếm + sắp xếp, nơi duy nhất có SQL |
| `SinhVienAdapter.java` | RecyclerView, sự kiện bấm / bấm giữ |
| `MainActivity.java` | Danh sách, SearchView, menu sắp xếp/xuất CSV/xóa hết |
| `FormActivity.java` | Form dùng chung thêm/sửa, kiểm tra dữ liệu bằng `setError` |

Báo cáo kiểm thử: xem `BAO_CAO_A13.md`.
