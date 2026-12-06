# ĐẶC TẢ NGHIỆP VỤ HỆ THỐNG (SPECIFICATIONS)

## 1. Tổng quan ứng dụng
- **Tên hệ thống:** Hệ thống quản lý bán hàng và vận hành thiết bị điện / vật tư (Danh mục, Hãng, Sản phẩm, Tài khoản, Đơn hàng).
- **Kiến trúc lớp:**
  - `entity`: `DanhMuc`, `DonHang`, `NguoiDung`, `SanPham` (cùng `Hang` tham chiếu trong `QuanLyPhanLoai` / `QuanLySanPham`).
  - `service`: `Accounts`, `QuanLyNguoiDung`, `QuanLyPhanLoai`, `QuanLySanPham`.
  - `dao`: `CrudDAO`, `DanhMucDAO`, `DonHangDAO`, `NguoiDungDAO` (cùng `HangDAO`, `SanPhamDAO` tham chiếu trong `service`).
  - `util`: `CuaHang`, `KiemTra` (cùng `Db` truy vấn SQL Server).
- **Cơ sở dữ liệu:** SQL Server (`SYSDATETIME()`, `OUTPUT INSERTED.id`, BCrypt mật khẩu).

## 2. Nghiệp vụ & ràng buộc chi tiết

### 2.1. Tài khoản & xác thực (`Accounts`)
- Vai trò hợp lệ (`VAI_TRO`): `"khach_hang"`, `"quan_ly"`, `"admin"`.
- Trạng thái hợp lệ (`TRANG_THAI`): `"hoat_dong"`, `"nghi_viec"`, `"bi_xoa_mem"`.
- `dangNhap(email, matKhau)`:
  - Nếu `email == null || email.isBlank() || matKhau == null` -> trả về `null`.
  - Trim `email` khi truy vấn `NGUOI_DUNG`; không tìm thấy hoặc sai mật khẩu (`BCrypt.checkpw`) -> trả về `null`.
  - Nếu `trang_thai` khác `"hoat_dong"` -> ném `IllegalArgumentException("Tài khoản này đã bị khóa hoặc không còn hoạt động. Vui lòng liên hệ cửa hàng.")`.
  - Thành công -> trả về bản ghi người dùng đã xóa `password_hash`.
- `dangKy(hoTen, email, matKhau, soDienThoai, diaChi)`:
  - Hash mật khẩu bằng `BCrypt.hashpw(matKhau, BCrypt.gensalt())`, gán `vai_tro = 'khach_hang'`, `trang_thai = 'hoat_dong'`, `ngay_dong_y_thoa_thuan = SYSDATETIME()`, trả về `id` mới tạo.
- `capNhat(id, vaiTro, trangThai)`:
  - Nếu `vaiTro` không thuộc `VAI_TRO` hoặc `trangThai` không thuộc `TRANG_THAI` -> ném `IllegalArgumentException("Vai trò hoặc trạng thái không hợp lệ")`.

### 2.2. Quản lý người dùng / nhân viên (`QuanLyNguoiDung`)
- Vai trò nhân viên cho phép (`VAI_TRO_NHAN_VIEN`): `"quan_ly"`, `"admin"`.
- `themNhanVien(hoTen, email, matKhau, soDienThoai, vaiTro)`:
  - `hoTen` (sau `trim()`): bắt buộc, độ dài `1..100` (rỗng hoặc `> 100` ném `IllegalArgumentException("Họ tên bắt buộc, tối đa 100 ký tự")`).
  - `email` (sau `trim()`): bắt buộc, hợp lệ theo `KiemTra.email(mail)` (ném `IllegalArgumentException("Email không hợp lệ")`) và chưa tồn tại (`!Accounts.emailDaCo(mail)` -> ném `IllegalArgumentException("Email này đã được dùng")`).
  - `soDienThoai` (sau `trim()`): tùy chọn; nếu khác rỗng phải khớp `KiemTra.sdt(sdt)` (ném `IllegalArgumentException("Số điện thoại phải gồm 10 hoặc 11 chữ số, bắt đầu bằng 0")`).
  - `matKhau`: bắt buộc, độ dài `>= 6` (`matKhau != null && matKhau.length() >= 6`, nếu không ném `IllegalArgumentException("Mật khẩu tối thiểu 6 ký tự")`).
  - `vaiTro`: phải thuộc `["quan_ly", "admin"]` (nếu không ném `IllegalArgumentException("Vai trò phải là nhân viên hoặc admin")`).
- `suaNhanVien(id, hoTen, soDienThoai, matKhauMoi)`:
  - Kiểm tra `hoTen` (`1..100`), `soDienThoai` (nếu có phải hợp lệ `KiemTra.sdt`).
  - Nếu `matKhauMoi != null && !matKhauMoi.isBlank()` và độ dài `< 6` -> ném `IllegalArgumentException("Mật khẩu mới tối thiểu 6 ký tự")`.
  - Tìm người dùng theo `id`; nếu `null` -> ném `IllegalArgumentException("Không tìm thấy người dùng")`.

### 2.3. Quản lý Hãng & Danh mục (`QuanLyPhanLoai`)
- `luuHang(id, ten, moTa)`:
  - `ten` (sau `trim()`): bắt buộc, độ dài `1..100` -> nếu vi phạm ném `IllegalArgumentException("Tên hãng bắt buộc, tối đa 100 ký tự")`.
  - `moTa` (sau `trim()`): tùy chọn, rỗng/blank thành `null`, tối đa `255` ký tự -> quá `255` ném `IllegalArgumentException("Mô tả tối đa 255 ký tự")`.
  - Nếu `hangDAO.coTenTrung(t, id)` -> ném `IllegalArgumentException("Tên hãng đã có")`.
  - Nếu `id <= 0`: thử khôi phục theo tên nếu trùng hãng đã xóa mềm (`khoiPhucTheoTen`), nếu không thì tạo mới.
  - Nếu `id > 0`: không tìm thấy ném `IllegalArgumentException("Không tìm thấy hãng")`; nếu trùng tên hãng đã xóa (`coTenDaXoa`) ném `IllegalArgumentException("Tên này thuộc một hãng đã xóa. Hãy thêm mới hãng với tên đó để khôi phục, hoặc chọn tên khác")`.
- `xoaHang(id)`:
  - Nếu `demSanPham(id) > 0` -> ném `IllegalArgumentException("Hãng đang có sản phẩm nên không xóa được")`.
  - Nếu `delete(id) == 0` -> ném `IllegalArgumentException("Không tìm thấy hãng")`.
- `luuDanhMuc(id, ten, moTa, chaId)`:
  - `ten` (`1..100`), `moTa` (tối đa `255`).
  - Nếu `chaId != null`: nếu `chaId == id` -> ném `IllegalArgumentException("Danh mục cha không thể là chính nó")`; nếu `danhMucDAO.findById(chaId) == null` -> ném `IllegalArgumentException("Danh mục cha không tồn tại")`.
- `xoaDanhMuc(id)`:
  - Không xóa được nếu `demSanPham(id) > 0` ("Danh mục đang có sản phẩm nên không xóa được"), `demDanhMucCon(id) > 0` ("Danh mục đang có danh mục con nên không xóa được"), hoặc `delete(id) == 0` ("Không tìm thấy danh mục").

### 2.4. Quản lý Sản phẩm & Đơn hàng (`QuanLySanPham`, `DonHang`, `DonHangDAO`)
- Đơn vị hợp lệ (`DON_VI`): `"m"`, `"cuon"`, `"cai"`.
- Giá tối đa (`GIA_TOI_DA`): `999999999999999` (`10^15 - 1`).
- `luu(id, ten, moTa, donVi, giaText, conHang, danhMucId, hangId)`:
  - `ten` (sau `trim()`): bắt buộc, độ dài `1..200` (ném `IllegalArgumentException("Tên sản phẩm bắt buộc, tối đa 200 ký tự")`).
  - `moTa` (sau `trim()`): tùy chọn (`null` nếu null/blank), tối đa `500` ký tự (ném `IllegalArgumentException("Mô tả tối đa 500 ký tự")`).
  - `donVi`: phải nằm trong `["m", "cuon", "cai"]` (ném `IllegalArgumentException("Đơn vị không hợp lệ")`).
  - `giaText` qua `gia(s)`: parse `BigDecimal`, nếu lỗi định dạng ném `IllegalArgumentException("Giá không hợp lệ")`; nếu `g.signum() <= 0` ném `IllegalArgumentException("Giá phải lớn hơn 0")`; nếu `g.compareTo(GIA_TOI_DA) > 0` ném `IllegalArgumentException("Giá không hợp lệ")`; làm tròn `setScale(0, RoundingMode.HALF_UP)`.
  - Kiểm tra tồn tại `danhMucId` ("Vui lòng chọn danh mục"), `hangId` ("Vui lòng chọn hãng"), và khi `id > 0` kiểm tra sản phẩm tồn tại ("Không tìm thấy sản phẩm").
- `xoa(id)`:
  - Nếu `coDonHoacPhieu(id)` -> ném `IllegalArgumentException("Sản phẩm đã có đơn hoặc phiếu nhập nên không xóa được. Hãy tắt còn hàng thay thế.")`.
  - Xóa khỏi giỏ hàng trước (`xoaKhoiGioHang(id)`), sau đó xóa sản phẩm (`delete(id)`).
- `DonHang` & `DonHangDAO`:
  - Lưu các thông tin đơn hàng, giao nhận, phương tiện/tài xế (`bienSo`, `tenTaiXe`, `sdtTaiXe`, `loaiXe`, `khoangCachKm`, `khoiLuongKg`, `phiVanChuyen`, `khoPhuTrach`), thanh toán (`tienDaTra`, `tongTien`), trạng thái (`trangThaiDon`) và hủy đơn (`loaiHuy`, `lyDoHuy`).
  - Khi tạo đơn mới trong `DonHangDAO.create(...)`, mặc định `ngay_dat` dùng `COALESCE(?, SYSDATETIME())`, `trang_thai_don` dùng `COALESCE(?, 'chua_duyet')`, `tien_da_tra` dùng `COALESCE(?, 0)`.

### 2.5. Tiện ích kiểm tra & cấu hình (`KiemTra`, `CuaHang`, `DAO`)
- `KiemTra.email(s)`: `s != null && s.length() <= 150 && EMAIL.matcher(s).matches()` với regex `^[^@\s]+@[^@\s]+\.[^@\s]+$`.
- `KiemTra.sdt(s)`: `s != null && SDT.matcher(s).matches()` với regex `^0\d{9,10}$`.
- `CuaHang.urlCongKhai()`: đọc `url_cong_khai` từ `/cuahang.properties` (UTF-8), `trim()`, bỏ dấu `/` ở cuối nếu có.
- Xóa mềm: `NguoiDungDAO.delete(id)` đặt `trang_thai = 'bi_xoa_mem'`; `DanhMucDAO.delete(id)` đặt `ngay_xoa = SYSDATETIME()`.