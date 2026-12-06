# KẾ HOẠCH KIỂM THỬ (TEST PLAN)

| Thông tin | Nội dung |
| :--- | :--- |
| **Mã tài liệu** | TP-SOF309-TV00385-01 |
| **Tên dự án** | Hệ thống quản lý bán thiết bị điện / vật tư (CSDL `QuanLyDienVatLieu`) |
| **Môn học** | SOF309 - Kiểm thử nâng cao cùng AI |
| **Sinh viên thực hiện** | Huỳnh Khánh Huy - MSSV TV00385 - Lớp SD21307 |
| **Phiên bản** | 1.1 (Tuần 1) |
| **Tài liệu liên quan** | `docs/SPECIFICATIONS.md`, `docs/TEST_CASES.md` (33 test case), `docs/ai-logs/01_test_design_ai.md`, `SCRIPT.sql` |
| **Trạng thái** | Bản đã rà soát, cập nhật ở Tuần 2 và Tuần 4 |

---

## Mục lục

| Mục | Nội dung | Mục | Nội dung |
| :--- | :--- | :--- | :--- |
| 1 | Giới thiệu | 11 | Tiêu chí đạt / không đạt |
| 2 | Tài liệu tham chiếu | 12 | Truy vết test case |
| 3 | Đối tượng kiểm thử | 13 | Quản lý lỗi |
| 4 | Phạm vi kiểm thử | 14 | Vai trò và trách nhiệm |
| 5 | Kế hoạch kiểm thử chi tiết | 15 | Lịch trình |
| 6 | Chiến lược và kỹ thuật | 16 | Phân tích rủi ro |
| 7 | Các cấp độ kiểm thử | 17 | Sản phẩm bàn giao |
| 8 | Môi trường và công cụ | 18 | Quy ước ghi nhận kết quả |
| 9 | Dữ liệu kiểm thử | 19 | Ứng dụng AI trong kiểm thử |
| 10 | Tiêu chí vào, ra, tạm dừng | | |

---

## 1. Giới thiệu

### 1.1. Mục đích
Tài liệu mô tả cách kiểm thử ứng dụng web quản lý bán thiết bị điện / vật tư: phạm vi, kỹ thuật, môi trường, tiêu chí đạt, lịch trình và rủi ro. Đây là cơ sở để viết Unit Test (Tuần 2), Selenium POM + TestNG (Tuần 3 - 4) và cấu hình CI/CD (Tuần 5).

### 1.2. Tóm tắt hệ thống
Ứng dụng quản lý tài khoản và phân quyền (`khach_hang`, `quan_ly`, `admin`), hãng, danh mục (có cấp cha - con), sản phẩm, giỏ hàng, đơn hàng và vận chuyển, nhập kho, chấm công, hỗ trợ khách hàng và hoàn tiền. CSDL SQL Server có nhiều ràng buộc `CHECK`, `UNIQUE`, `FOREIGN KEY` và 2 view tính toán.

### 1.3. Mục tiêu kiểm thử

| Mã | Mục tiêu | Cách đo | Test case liên quan |
| :--- | :--- | :--- | :--- |
| MT1 | Mọi quy tắc nghiệp vụ ở tầng service / util chạy đúng đặc tả | Các ca nhóm `AUTH`, `USR`, `CAT`, `PRD`, `UTL` đạt `Pass` khi chạy thật | `TC_AUTH`, `TC_USR`, `TC_CAT`, `TC_PRD`, `TC_UTL` |
| MT2 | Ràng buộc CSDL khớp với logic ứng dụng, không có chỗ lệch | Các ca nhóm `ORD`, `FEE`, `OPS` đạt `Pass`; mọi chỗ lệch được ghi thành lỗi | `TC_ORD`, `TC_FEE`, `TC_OPS` |
| MT3 | Phát hiện sớm lỗi ở giá trị biên | Mỗi trường có giới hạn đều test ở biên dưới, biên trên và ngay ngoài biên | Bảng 6.3 |
| MT4 | Bộ test chạy tự động, lặp lại được | `mvn test` ổn định, GitHub Actions báo xanh | Toàn bộ |
| MT5 | Truy vết được từ hạng mục kiểm thử đến test case | Bảng ở mục 5 và mục 12 | Toàn bộ |

---

## 2. Tài liệu tham chiếu

| Tài liệu | Đường dẫn | Nội dung |
| :--- | :--- | :--- |
| Đặc tả nghiệp vụ | `docs/SPECIFICATIONS.md` | Quy tắc nghiệp vụ, ràng buộc dữ liệu |
| Bộ kịch bản kiểm thử | `docs/TEST_CASES.md` | 33 test case, 9 cột |
| Nhật ký dùng AI | `docs/ai-logs/01_test_design_ai.md` | Prompt, đánh giá, lỗi của AI |
| Script CSDL | `SCRIPT.sql` | Bảng, `CHECK`, `UNIQUE`, `FK`, view |
| Lộ trình môn học | Bảng Tuần 1 đến Tuần 7 của SOF309 | Sản phẩm và hạn nộp từng tuần |

---

## 3. Đối tượng kiểm thử

| STT | Thành phần | Lớp / bảng chính |
| :--- | :--- | :--- |
| 1 | Xác thực và tài khoản | `Accounts`, `NGUOI_DUNG` |
| 2 | Quản lý nhân viên | `QuanLyNguoiDung`, `NguoiDungDAO` |
| 3 | Quản lý hãng và danh mục | `QuanLyPhanLoai`, `DanhMucDAO`, `HANG`, `DANH_MUC` |
| 4 | Quản lý sản phẩm | `QuanLySanPham`, `SAN_PHAM`, `THUOC_TINH_SAN_PHAM` |
| 5 | Tiện ích kiểm tra và cấu hình | `KiemTra`, `CuaHang` |
| 6 | Đơn hàng và vận chuyển | `DonHang`, `DonHangDAO`, `DON_HANG`, `CHI_TIET_DON_HANG`, `BANG_PHI_VAN_CHUYEN` |
| 7 | Views | `V_CHI_TIET_DON_HANG`, `V_DON_HANG_THANH_TOAN` |
| 8 | Giỏ hàng, chấm công | `GIO_HANG_CHI_TIET`, `CHAM_CONG_NGAY` |
| 9 | Giao diện web | Trang đăng nhập, đăng ký, quản lý sản phẩm / danh mục, đặt hàng |

---

## 4. Phạm vi kiểm thử

### 4.1. Chức năng cần kiểm thử

| Nhóm | Chức năng | Ưu tiên | Lý do |
| :--- | :--- | :--- | :--- |
| AUTH | Đăng nhập, đăng ký, cập nhật vai trò / trạng thái | Cao | Cổng vào hệ thống, ảnh hưởng bảo mật |
| USR | Thêm / sửa nhân viên | Cao | Nhiều ràng buộc đầu vào, có băm mật khẩu |
| CAT | Thêm / sửa / xóa hãng và danh mục | Trung bình | Có logic khôi phục xóa mềm, kiểm tra cha - con |
| PRD | Thêm / sửa / xóa sản phẩm | Cao | Nghiệp vụ cốt lõi, có giá trị biên về tiền |
| ORD | Đơn hàng, chi tiết đơn, view thanh toán | Cao | Nhiều `CHECK` phức tạp, liên quan tiền |
| UTL | `KiemTra.email`, `KiemTra.sdt`, `CuaHang.urlCongKhai` | Trung bình | Hàm thuần, dễ kiểm thử tự động |
| FEE / OPS | Phí vận chuyển, giỏ hàng, chấm công | Trung bình | Ràng buộc `UNIQUE` và `CHECK` ở tầng DB |
| UI | Luồng đăng nhập, CRUD, đặt hàng | Trung bình | Kiểm thử bằng Selenium từ Tuần 3 |

### 4.2. Chức năng không kiểm thử

| Nội dung | Lý do | Cách xử lý |
| :--- | :--- | :--- |
| Hiệu năng, kiểm thử tải | Ngoài yêu cầu môn học | Không thực hiện |
| Bảo mật chuyên sâu (pentest, SQL injection tự động) | Ngoài phạm vi | Chỉ kiểm tra băm BCrypt ở mức chức năng |
| Tương thích nhiều trình duyệt | Giới hạn thời gian | Chỉ dùng Chrome |
| Nhập kho, hỗ trợ khách hàng, hoàn tiền ở mức giao diện | Giới hạn thời gian | Chỉ kiểm tra ràng buộc DB nếu còn thời gian |
| Thư viện bên thứ ba (BCrypt, JDBC) | Giả định đã được nhà cung cấp kiểm thử | Không thực hiện |

---

## 5. Kế hoạch kiểm thử chi tiết

| Mã | Hạng mục kiểm thử | Mô tả phạm vi | Kỹ thuật thiết kế test | Test case liên quan | Ưu tiên | Công cụ | Thời điểm | Tiêu chí hoàn thành |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| KH_01 | Đăng nhập, tài khoản | `Accounts.dangNhap`, `dangKy`, `capNhat`; bảng `NGUOI_DUNG` (`email` `UNIQUE`, `CHECK` `vai_tro`, `trang_thai`) | Phân vùng tương đương, biên (null / blank), chuyển trạng thái tài khoản, ngoại lệ | `TC_AUTH_01` đến `05`, `TC_UI_01`, `TC_UI_02` | Cao | JUnit 5, Selenium | Tuần 2, 3 | Mọi ca ưu tiên Cao chạy xong; tài khoản không hoạt động không đăng nhập được |
| KH_02 | Quản lý nhân viên | `QuanLyNguoiDung.themNhanVien`, `suaNhanVien`; `NguoiDungDAO` | Biên họ tên (`0`, `1`, `100`, `101`), biên mật khẩu (`5`, `6`), phân vùng vai trò, regex email / SĐT, ngoại lệ | `TC_USR_01` đến `05` | Cao | JUnit 5 (`@ParameterizedTest`, `@CsvSource`, `assertThrows`) | Tuần 2 | Mỗi giá trị biên có ít nhất một ca; đúng loại ngoại lệ và thông báo |
| KH_03 | Hãng và danh mục | `QuanLyPhanLoai.luuHang`, `xoaHang`, `luuDanhMuc`, `xoaDanhMuc`; `DanhMucDAO` (xóa mềm) | Biên tên (`100`) và mô tả (`255`), khôi phục hãng xóa mềm, quan hệ cha - con, ngoại lệ khi xóa dữ liệu đang được dùng | `TC_CAT_01` đến `04` | Trung bình | JUnit 5 | Tuần 2 | Không xóa được hãng / danh mục còn sản phẩm; `chaId == id` bị chặn |
| KH_04 | Sản phẩm | `QuanLySanPham.luu`, `xoa`, `gia`; bảng `SAN_PHAM`, `THUOC_TINH_SAN_PHAM` | Biên giá (`0`, `1`, `999999999999999`, `1000000000000000`, `abc`), phân vùng `don_vi`, biên tên (`200`) và mô tả (`500`), kiểm thử `CHECK` DB | `TC_PRD_01` đến `04`, `TC_UI_03` | Cao | JUnit 5, SQL Server, Selenium | Tuần 2, 3 | Giá và đơn vị sai đều bị chặn; sản phẩm đã có đơn không xóa được |
| KH_05 | Đơn hàng và vận chuyển | `DON_HANG`, `CHI_TIET_DON_HANG`, `DonHangDAO`; `CK_DH_NGAY_NHAN`, `CK_DH_HINH_THUC`, `CK_DH_HUY`, `CK_CT_hong_khong_vuot` | Biên ngày giao (`4`, `5`, `30`, `31`), bảng quyết định hình thức giao, biên số lượng hỏng, đoán lỗi (`DonHangDAO` nuốt `SQLException`) | `TC_ORD_01` đến `03`, `05`, `06` | Cao | JUnit 5, SQL Server | Tuần 2 | DB từ chối đúng dữ liệu vi phạm; DAO trả `0` đúng như mô tả |
| KH_06 | View thanh toán | `V_CHI_TIET_DON_HANG`, `V_DON_HANG_THANH_TOAN` | Kiểm thử view: so với giá trị tính tay (`3 x 85000 = 255000`), 3 mức thanh toán | `TC_ORD_04` | Cao | SQL Server, JUnit 5 | Tuần 2 | `thanh_tien` và trạng thái thanh toán đúng cả 3 mức |
| KH_07 | Tiện ích kiểm tra, cấu hình | `KiemTra.email`, `KiemTra.sdt`, `CuaHang.urlCongKhai` | Biên email (`150`, `151`), biên SĐT (`9`, `10`, `11`, `12` chữ số), regex, chuẩn hóa chuỗi | `TC_UTL_01` đến `03` | Trung bình | JUnit 5 (hàm thuần, không cần DB) | Tuần 2 | Mọi nhánh của hàm kiểm tra đều có ca |
| KH_08 | Phí vận chuyển, giỏ hàng, chấm công | `BANG_PHI_VAN_CHUYEN`, `GIO_HANG_CHI_TIET`, `CHAM_CONG_NGAY` | Kiểm thử ràng buộc `UNIQUE` và `CHECK` bằng dữ liệu vi phạm | `TC_FEE_01`, `TC_OPS_01`, `TC_OPS_02` | Trung bình | SQL Server, JUnit 5 | Tuần 2 | DB từ chối dữ liệu trùng hoặc ngoài khoảng |
| KH_09 | Giao diện người dùng | Luồng đăng nhập, đăng ký, CRUD sản phẩm / danh mục, đặt hàng | Kiểm thử hệ thống theo kịch bản, Page Object Model, `WebDriverWait`, `groups = "smoke"`, `@DataProvider` | `TC_UI_01` đến `03` (mở rộng ở Tuần 3 - 4) | Trung bình | Selenium WebDriver, TestNG, Chrome | Tuần 3, 4 | Kịch bản chạy ổn định ở local; có ảnh chụp khi test Fail |
| KH_10 | CI/CD và hồi quy | Toàn bộ bộ test trên GitHub Actions | Kiểm thử hồi quy tự động, Chrome Headless trên Ubuntu | Toàn bộ | Cao | GitHub Actions | Tuần 5 | Tab Actions báo xanh; tải được báo cáo và ảnh lỗi ở Artifacts |
| KH_11 | Rà soát bằng AI và tổng kết | Code review test, phân tích log lỗi | Đối chiếu đầu ra của AI với mã nguồn, ghi vào nhật ký AI | Không áp dụng | Trung bình | Gemini, Claude | Tuần 6 | Đủ 6 file trong `docs/ai-logs/` |

---

## 6. Chiến lược và kỹ thuật kiểm thử

### 6.1. Kỹ thuật thiết kế test case

| Kỹ thuật | Cách áp dụng | Ví dụ cụ thể |
| :--- | :--- | :--- |
| Phân vùng tương đương (EP) | Chia miền giá trị thành nhóm hợp lệ / không hợp lệ, mỗi nhóm lấy một đại diện | `don_vi` hợp lệ: `m`, `cuon`, `cai`; không hợp lệ: `kg`, rỗng, `null` |
| Phân tích giá trị biên (BVA) | Test tại `min`, `min+1`, `max-1`, `max`, `max+1` | Tên sản phẩm: `0`, `1`, `199`, `200`, `201` ký tự |
| Bảng quyết định | Tổ hợp điều kiện của `CK_DH_HINH_THUC` | Xem bảng 6.2 |
| Chuyển đổi trạng thái | Vòng đời tài khoản và đơn hàng | `hoat_dong` rồi `nghi_viec` thì không đăng nhập được |
| Kiểm thử ngoại lệ | Xác nhận ném đúng `IllegalArgumentException` và đúng thông báo | `themNhanVien` với mật khẩu `5` ký tự |
| Kiểm thử ràng buộc CSDL | Chèn dữ liệu vi phạm `CHECK` / `UNIQUE` / `FK` và xác nhận bị từ chối | Trùng `(nguoi_dung_id, san_pham_id)` trong giỏ hàng |
| Kiểm thử view | So sánh kết quả view với giá trị tính tay | `3 x 85000 = 255000` |
| Đoán lỗi | Dựa trên điểm yếu thấy trong code | `DonHangDAO` nuốt `SQLException` |

### 6.2. Bảng quyết định cho `CK_DH_HINH_THUC`

| Điều kiện | R1 | R2 | R3 | R4 |
| :--- | :--- | :--- | :--- | :--- |
| `hinh_thuc_giao` | `tu_thue_xe` | `tu_thue_xe` | `cua_hang_giao` | `cua_hang_giao` |
| `bien_so`, `ten_tai_xe`, `sdt_tai_xe` | Đủ | Thiếu | Không áp dụng | Không áp dụng |
| `loai_xe`, `khoang_cach_km`, `khoi_luong_kg`, `phi_van_chuyen` | Để trống (`loai_xe`, `phi_van_chuyen` là `NULL`) | Để trống | Đủ cả 4 trường | Thiếu một trường |
| **Kết quả mong đợi** | Chấp nhận | Từ chối | Chấp nhận | Từ chối |
| **Test case** | `TC_ORD_01` | `TC_ORD_03` | `TC_ORD_01` | `TC_ORD_03` |

### 6.3. Bảng giá trị biên

| Trường | Biên dưới | Biên trên | Giá trị cần test | Nguồn ràng buộc | Test case |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `ho_ten` | `1` | `100` | `0`, `1`, `100`, `101` | Service, `nvarchar(100)` | `TC_USR_01`, `02` |
| `email` | Đúng định dạng | `150` ký tự | Thiếu `@`, thiếu tên miền, `150`, `151` | `KiemTra.email`, `varchar(150)` | `TC_USR_03`, `TC_UTL_01`, `02` |
| `so_dien_thoai` | `10` chữ số | `11` chữ số | `9`, `10`, `11`, `12` chữ số; không bắt đầu bằng `0`; có chữ | `KiemTra.sdt` (`^0\d{9,10}$`) | `TC_USR_03`, `TC_UTL_02` |
| `mat_khau` | `6` ký tự | Không giới hạn | `5`, `6` | Service | `TC_USR_02`, `05` |
| Tên hãng / danh mục | `1` | `100` | `0`, `1`, `100`, `101` | Service, `nvarchar(100)` | `TC_CAT_01`, `03` |
| Mô tả hãng / danh mục | `0` (`null`) | `255` | `255`, `256` | Service, `nvarchar(255)` | `TC_CAT_01`, `03` |
| Tên sản phẩm | `1` | `200` | `0`, `1`, `200`, `201` | Service, `nvarchar(200)` | `TC_PRD_01`, `02` |
| Mô tả sản phẩm | `0` (`null`) | `500` | `500`, `501` | Service, `nvarchar(500)` | `TC_PRD_01`, `02` |
| Giá sản phẩm | `1` | `999999999999999` | `-1`, `0`, `1`, `999999999999999`, `1000000000000000`, `abc` | `QuanLySanPham.gia`; DB `>= 0` | `TC_PRD_02` |
| Ngày nhận dự kiến - ngày đặt | `5` ngày | `30` ngày | `4`, `5`, `30`, `31` | `CK_DH_NGAY_NHAN` | `TC_ORD_01`, `02` |
| `so_luong_hong` | `0` | `so_luong` | `-1`, `0`, `so_luong`, `so_luong + 0.01` | `CK_CT_hong_khong_vuot` | `TC_ORD_05` |
| `thue_suat` | Không áp dụng | Không áp dụng | `8` và `10` hợp lệ; `5` và `0` không hợp lệ | `CHECK` `thue_suat IN (8, 10)` | `TC_PRD_04` |

### 6.4. Phân loại ưu tiên

| Mức | Phạm vi | Ví dụ |
| :--- | :--- | :--- |
| P1 (Cao) | Đăng nhập, mật khẩu, giá, ràng buộc đơn hàng, xóa dữ liệu đang được tham chiếu | `TC_AUTH_01` đến `04`, `TC_PRD_02`, `03`, `TC_ORD_02`, `03` |
| P2 (Trung bình) | Độ dài chuỗi, khôi phục xóa mềm, định dạng SĐT / email | `TC_USR_02`, `03`, `TC_CAT_02`, `TC_UTL_02` |
| P3 (Thấp) | Thông báo lỗi, hiển thị giao diện | Nội dung thông báo trên form |

---

## 7. Các cấp độ kiểm thử

| Cấp độ | Công cụ | Mục tiêu | Thời điểm |
| :--- | :--- | :--- | :--- |
| Kiểm thử đơn vị | JUnit 5 (`@ParameterizedTest`, `@CsvSource`, `assertThrows`) | Kiểm tra từng hàm service / util | Tuần 2 |
| Kiểm thử tích hợp (DAO - DB) | JUnit + SQL Server test | Kiểm tra ràng buộc CSDL và hành vi DAO | Tuần 2 |
| Kiểm thử hệ thống (UI) | Selenium WebDriver, TestNG | Kiểm tra luồng người dùng đầu cuối | Tuần 3 - 4 |
| Kiểm thử hồi quy tự động | GitHub Actions | Chạy lại toàn bộ test mỗi lần push | Tuần 5 |

---

## 8. Môi trường và công cụ

| Hạng mục | Cấu hình | Ghi chú |
| :--- | :--- | :--- |
| Hệ điều hành phát triển | Windows | Máy cá nhân |
| IDE | IntelliJ IDEA | Chạy Maven, JUnit trực tiếp |
| Ngôn ngữ, build | Java, Maven (`pom.xml`) | Phiên bản JDK theo `pom.xml` |
| Ứng dụng web | `http://localhost:8080` | Phải chạy được trước khi test UI |
| Cơ sở dữ liệu | SQL Server, database `QuanLyDienVatLieu` | Nạp từ `SCRIPT.sql` |
| Unit Test | JUnit 5 | `@ParameterizedTest`, `@CsvSource`, `assertThrows` |
| UI Test | Selenium WebDriver, TestNG, Chrome | Page Object Model |
| CI/CD | GitHub Actions, Ubuntu, Chrome Headless | CI cần xử lý việc không có SQL Server (rủi ro R5) |
| Quản lý mã nguồn | Git, GitHub (repo cá nhân, Public) | Nộp link cho giảng viên |
| AI hỗ trợ | Gemini, Claude | Ghi lại trong `docs/ai-logs/` |

---

## 9. Dữ liệu kiểm thử

| Loại dữ liệu | Nguồn | Cách dùng |
| :--- | :--- | :--- |
| Dữ liệu nền | Dữ liệu mẫu trong `SCRIPT.sql` (tài khoản, hãng, danh mục, sản phẩm, đơn hàng) | Dùng làm điều kiện tiên quyết, không sửa trực tiếp |
| Dữ liệu biên | Sinh bằng code (`"a".repeat(100)`, `"a".repeat(101)`...) | Truyền qua `@CsvSource` hoặc `@MethodSource` |
| Dữ liệu tiêu cực | Chuỗi rỗng, `null`, ký tự đặc biệt, số âm | Dùng cho test case Negative |
| Dữ liệu ghi | Tài khoản / sản phẩm tạo riêng cho test (tiền tố `test_`) | Xóa hoặc rollback sau mỗi test |

> **Nguyên tắc:** Không dùng tài khoản thật, không để test làm hỏng dữ liệu mẫu, mỗi test độc lập với test khác.

---

## 10. Tiêu chí vào, ra, tạm dừng

| Loại | Tiêu chí | Cách kiểm tra |
| :--- | :--- | :--- |
| Vào | Web chạy được ở `localhost:8080` | Mở trình duyệt |
| Vào | CSDL đã nạp `SCRIPT.sql` | Truy vấn thử bảng `NGUOI_DUNG` |
| Vào | `docs/SPECIFICATIONS.md` đã hoàn thành | Đối chiếu với mã nguồn |
| Vào | Java, Maven, JUnit đã cấu hình | `mvn test` chạy được |
| Ra | 100% ca ưu tiên Cao đã chạy | Cột Trạng thái trong `TEST_CASES.md` |
| Ra | `mvn test` đạt 100% `Pass`, hoặc mọi ca `Fail` đều có báo cáo lỗi | Kết quả Maven, báo cáo lỗi |
| Ra | Kết quả thực tế điền từ lần chạy thật | Có log hoặc ảnh chụp |
| Ra | GitHub Actions báo xanh | Tab Actions |
| Tạm dừng | Không kết nối được CSDL, web không khởi động, hoặc quá nửa số ca P1 cùng `Fail` vì một lỗi chung | Dừng, sửa môi trường |
| Tiếp tục | Ca smoke (đăng nhập hợp lệ) chạy lại thành công | Chạy `TC_AUTH_01` |

---

## 11. Tiêu chí đạt / không đạt

| Đối tượng | Đạt khi | Không đạt khi |
| :--- | :--- | :--- |
| Một test case | Kết quả thực tế trùng kết quả mong đợi | Khác kết quả mong đợi, hoặc ném ngoại lệ không dự kiến |
| Một nhóm chức năng | Tất cả ca P1 `Pass` và không còn lỗi mức Cao | Còn lỗi Nghiêm trọng hoặc Cao chưa xử lý |
| Toàn bộ đợt kiểm thử | Đạt các tiêu chí ra ở mục 10 | Không đạt một trong các tiêu chí ra |

---

## 12. Truy vết test case

| Test case | Yêu cầu / ràng buộc được kiểm tra | Loại | Kỹ thuật chính | Hạng mục |
| :--- | :--- | :--- | :--- | :--- |
| `TC_AUTH_01` | Đăng nhập hợp lệ, trim email, không trả `password_hash` | Positive | EP | `KH_01` |
| `TC_AUTH_02` | Email rỗng / blank, mật khẩu `null` | Negative | EP, biên | `KH_01` |
| `TC_AUTH_03` | Sai mật khẩu, email không tồn tại | Negative | EP | `KH_01` |
| `TC_AUTH_04` | Tài khoản `nghi_viec` / `bi_xoa_mem` | Negative | Chuyển trạng thái, ngoại lệ | `KH_01` |
| `TC_AUTH_05` | Vai trò / trạng thái ngoài danh sách | Negative | EP, ngoại lệ | `KH_01` |
| `TC_USR_01` | Thêm nhân viên hợp lệ tại biên | Positive | BVA | `KH_02` |
| `TC_USR_02` | Họ tên `0` / `101` ký tự, mật khẩu `5` ký tự | Negative | BVA | `KH_02` |
| `TC_USR_03` | Email, SĐT, vai trò sai | Negative | EP, regex | `KH_02` |
| `TC_USR_04` | Sửa nhân viên, đổi mật khẩu | Positive | EP | `KH_02` |
| `TC_USR_05` | `id` không tồn tại, mật khẩu mới ngắn | Negative | Ngoại lệ | `KH_02` |
| `TC_CAT_01` | Hãng / danh mục hợp lệ | Positive | BVA | `KH_03` |
| `TC_CAT_02` | Khôi phục hãng đã xóa mềm | Positive | Chuyển trạng thái | `KH_03` |
| `TC_CAT_03` | Vượt biên, trùng tên, `chaId == id` | Negative | BVA, ngoại lệ | `KH_03` |
| `TC_CAT_04` | Xóa khi còn sản phẩm / danh mục con | Negative | Ngoại lệ | `KH_03` |
| `TC_PRD_01` | Sản phẩm hợp lệ | Positive | EP | `KH_04` |
| `TC_PRD_02` | Giá, đơn vị không hợp lệ | Negative | BVA, EP | `KH_04` |
| `TC_PRD_03` | Xóa sản phẩm đã có đơn / phiếu nhập | Negative | Ngoại lệ | `KH_04` |
| `TC_PRD_04` | `CHECK` `thue_suat`, `nhan_hien_thi`, `ton_kho`, `ton_hong` | Negative | Kiểm thử ràng buộc DB | `KH_04` |
| `TC_ORD_01` | Đơn hàng hợp lệ | Positive | EP | `KH_05` |
| `TC_ORD_02` | `CK_DH_NGAY_NHAN` (`4` và `31` ngày) | Negative | BVA | `KH_05` |
| `TC_ORD_03` | `CK_DH_HINH_THUC`, `CK_DH_HUY` | Negative | Bảng quyết định | `KH_05` |
| `TC_ORD_04` | Hai view thanh toán | Positive | Kiểm thử view | `KH_06` |
| `TC_ORD_05` | `CK_CT_hong_khong_vuot` | Negative | BVA | `KH_05` |
| `TC_ORD_06` | `DonHangDAO` trả `0` khi lỗi SQL | Negative | Đoán lỗi | `KH_05` |
| `TC_UTL_01` | `KiemTra.email` hợp lệ, biên `150` | Positive | BVA | `KH_07` |
| `TC_UTL_02` | Email, SĐT sai định dạng / biên | Negative | BVA, regex | `KH_07` |
| `TC_UTL_03` | Chuẩn hóa `url_cong_khai` | Positive | Chuẩn hóa chuỗi | `KH_07` |
| `TC_FEE_01` | Bậc phí sai, trùng `UQ_BP` | Negative | Ràng buộc DB | `KH_08` |
| `TC_OPS_01` | Giỏ hàng trùng, số lượng không dương | Negative | Ràng buộc DB | `KH_08` |
| `TC_OPS_02` | Chấm công trùng ca, ca sai | Negative | Ràng buộc DB | `KH_08` |
| `TC_UI_01` | Đăng nhập hợp lệ trên giao diện | Positive | Kịch bản UI | `KH_09` |
| `TC_UI_02` | Đăng nhập sai mật khẩu trên giao diện | Negative | Kịch bản UI | `KH_09` |
| `TC_UI_03` | Thêm sản phẩm từ giao diện quản trị | Positive | Kịch bản UI | `KH_09` |

### Bảng tổng hợp số lượng test case

| Nhóm | Số test case | Positive | Negative |
| :--- | :---: | :---: | :---: |
| AUTH | 5 | 1 | 4 |
| USR | 5 | 2 | 3 |
| CAT | 4 | 2 | 2 |
| PRD | 4 | 1 | 3 |
| ORD | 6 | 2 | 4 |
| UTL | 3 | 2 | 1 |
| FEE, OPS | 3 | 0 | 3 |
| UI | 3 | 2 | 1 |
| **Tổng** | **33** | **12** | **21** |

---

## 13. Quản lý lỗi

| Mức độ | Mô tả | Ví dụ | Xử lý |
| :--- | :--- | :--- | :--- |
| Nghiêm trọng | Mất dữ liệu, vượt qua đăng nhập, sai tiền | Tài khoản bị khóa vẫn đăng nhập được | Sửa ngay, chạy lại toàn bộ nhóm AUTH |
| Cao | Chức năng chính hỏng | Không lưu được sản phẩm hợp lệ | Sửa trước khi nộp |
| Trung bình | Chức năng phụ hỏng, có cách tránh | Thông báo lỗi sai ngữ cảnh | Sửa nếu còn thời gian |
| Thấp | Lỗi giao diện, chính tả | Căn lề sai | Ghi nhận |

| Trường báo cáo lỗi | Nội dung |
| :--- | :--- |
| Mã lỗi | `BUG-001`, `BUG-002`... |
| Test case liên quan | `TC_xxx` |
| Các bước tái hiện, kết quả mong đợi, kết quả thực tế | Ghi đầy đủ |
| Bằng chứng | Log, stack trace, ảnh trong `screenshots/` |
| Vòng đời | Mới, Đang sửa, Đã sửa, Kiểm tra lại, Đóng (hoặc mở lại nếu chưa đạt) |

---

## 14. Vai trò và trách nhiệm

| Vai trò | Người thực hiện | Trách nhiệm |
| :--- | :--- | :--- |
| QA Lead, Test Designer | Huỳnh Khánh Huy | Lập kế hoạch, thiết kế test case, kiểm chứng đầu ra của AI |
| Tester, Automation | Huỳnh Khánh Huy | Viết và chạy Unit Test, Selenium, ghi kết quả |
| Developer | Huỳnh Khánh Huy | Sửa lỗi phát hiện được |
| Trợ lý AI | Gemini, Claude | Gợi ý test case, rà soát, phân tích log. Không thay thế việc kiểm chứng |
| Người duyệt | Giảng viên | Đánh giá và nghiệm thu |

---

## 15. Lịch trình

| Tuần | Thời gian | Hoạt động | Sản phẩm | Hạn nộp |
| :--- | :--- | :--- | :--- | :--- |
| 1 | 02/11 - 08/11 | Repo, tích hợp web, đặc tả, Test Plan, Test Case | `docs/*.md`, link repo | Chủ Nhật 08/11 |
| 2 | 09/11 - 15/11 | Unit Test controller / service | `src/test/java/.../controllers/` | Chủ Nhật 15/11 |
| 3 | 16/11 - 22/11 | Selenium Page Object Model | `ui/pages/` | Chủ Nhật 22/11 |
| 4 | 23/11 - 29/11 | TestNG: `groups`, `dependsOnMethods`, `DataProvider`, `ITestListener` | `testng.xml`, `screenshots/` | Chủ Nhật 29/11 |
| 5 | 30/11 - 06/12 | GitHub Actions, Chrome Headless, Artifacts | `.github/workflows/test.yml` | Chủ Nhật 06/12 |
| 6 | 07/12 - 09/12 | AI code review, tổng kết, slide | `docs/ai-logs/`, file zip, slide | Thứ Tư 09/12 |
| 7 | 11/12, 14/12, 16/12 | Bảo vệ trước giảng viên | Thuyết trình, demo | Tại lớp |

---

## 16. Phân tích rủi ro

| Mã | Rủi ro | Xác suất | Tác động | Biện pháp giảm thiểu | Kế hoạch dự phòng |
| :--- | :--- | :--- | :--- | :--- | :--- |
| R1 | Service gọi trực tiếp DB nên Unit Test chậm, phụ thuộc dữ liệu | Cao | Cao | Ưu tiên test hàm thuần (`KiemTra`, `QuanLySanPham.gia`); dùng DB test riêng | Mock lớp DAO |
| R2 | `DonHangDAO.create`/`update` bắt `SQLException` và trả `0` nên lỗi bị che | Cao | Trung bình | Test giá trị trả về `0` và kiểm tra bản ghi không được ghi (`TC_ORD_06`) | Ghi nhận là điểm cần cải thiện |
| R3 | Test ghi / xóa làm hỏng dữ liệu mẫu | Trung bình | Cao | Dữ liệu test riêng, rollback, dọn sau mỗi test | Nạp lại `SCRIPT.sql` |
| R4 | UI bất đồng bộ làm test chập chờn | Cao | Trung bình | Dùng `WebDriverWait`, không dùng `Thread.sleep` | Chạy lại, ghi nhận test không ổn định |
| R5 | CI trên GitHub không có SQL Server | Cao | Cao | Dùng service container hoặc tách test cần DB khỏi test chạy trên CI | Test cần DB chạy ở local, CI chỉ chạy test thuần |
| R6 | Test case do AI sinh sai so với code thật | Trung bình | Cao | Đối chiếu từng ca với mã nguồn và `SCRIPT.sql` | Sửa theo code, ghi vào nhật ký AI |
| R7 | Thiếu thời gian trước hạn nộp | Trung bình | Trung bình | Làm ca ưu tiên Cao trước | Hoàn thiện ca Trung bình, Thấp sau |
| R8 | Ràng buộc lệch giữa ứng dụng và DB (giá `>= 0` ở DB, `> 0` ở service) | Trung bình | Trung bình | Có test riêng cho từng tầng | Ghi vào báo cáo lỗi |

---

## 17. Sản phẩm bàn giao

| Sản phẩm | Vị trí | Thời điểm |
| :--- | :--- | :--- |
| Đặc tả nghiệp vụ | `docs/SPECIFICATIONS.md` | Tuần 1 |
| Kế hoạch kiểm thử | `docs/TEST_PLAN.md` | Tuần 1 |
| Bộ kịch bản kiểm thử | `docs/TEST_CASES.md` | Tuần 1, cập nhật kết quả từ Tuần 2 |
| Nhật ký dùng AI | `docs/ai-logs/` (6 file) | Cập nhật mỗi tuần |
| Mã Unit Test | `src/test/java/.../controllers/` | Tuần 2 |
| Mã Selenium POM, TestNG | `src/test/java/.../ui/`, `testng.xml` | Tuần 3 - 4 |
| Cấu hình CI | `.github/workflows/test.yml` | Tuần 5 |
| Báo cáo, ảnh lỗi | Artifacts trên GitHub Actions, `screenshots/` | Tuần 4 - 5 |
| Slide bảo vệ | File PowerPoint hoặc PDF | Tuần 6 |

---

## 18. Quy ước ghi nhận kết quả

| Nội dung | Quy ước |
| :--- | :--- |
| Trước khi chạy | Cột Kết quả thực tế để trống, Trạng thái là `Chưa chạy` |
| Các trạng thái | `Chưa chạy`, `Pass`, `Fail`, `Blocked`, `Skipped` |
| Khi Fail | Ghi mã lỗi ở mục 13, kèm log hoặc ảnh chụp |
| Thông tin khi chạy | Ghi ngày chạy, commit của mã nguồn và người chạy |
| Nguyên tắc | `Pass` / `Fail` chỉ đến từ lần chạy thật; AI chỉ hỗ trợ gợi ý |

---

## 19. Ứng dụng AI trong kiểm thử

| Công việc | Vai trò của AI | Vai trò của sinh viên |
| :--- | :--- | :--- |
| Phân tích đặc tả từ code và SQL | Trích xuất quy tắc, giá trị biên | Đối chiếu với mã nguồn |
| Sinh test case | Đề xuất kịch bản EP, BVA | Loại bỏ, sửa, bổ sung ca không hợp lý |
| Viết Unit Test | Sinh khung code | Chạy, sửa, hiểu từng dòng |
| Phân tích lỗi | Đọc stack trace, gợi ý nguyên nhân | Xác minh nguyên nhân bằng cách chạy lại |
| Code review | Gợi ý tối ưu, phát hiện test chập chờn | Quyết định áp dụng |

> **Nguyên tắc:** AI chỉ gợi ý. Mọi kết quả `Pass` / `Fail` đều phải đến từ lần chạy thật.
