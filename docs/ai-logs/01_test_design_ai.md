# NHẬT KÝ SỬ DỤNG AI THIẾT KẾ KIỂM THỬ

| Thông tin | Nội dung |
| :--- | :--- |
| **Tên file** | `docs/ai-logs/01_test_design_ai.md` |
| **Môn học** | SOF309 - Kiểm thử nâng cao cùng AI |
| **Giai đoạn** | Tuần 1 - Y1 (tích hợp web), Y2 (thiết kế test bằng AI) |
| **Sinh viên** | Huỳnh Khánh Huy - TV00385 - SD21307 |
| **Công cụ AI** | Gemini (soạn thảo ban đầu), Claude (rà soát, viết lại, xuất tài liệu) |
| **Sản phẩm đầu ra** | `docs/SPECIFICATIONS.md`, `docs/TEST_PLAN.md`, `docs/TEST_CASES.md` (33 test case) |

---

## 1. Mục tiêu sử dụng AI

| STT | Mục tiêu | Kết quả mong muốn |
| :--- | :--- | :--- |
| 1 | Rút nhanh quy tắc nghiệp vụ từ mã nguồn Java và script SQL Server | Bản đặc tả theo từng lớp, từng bảng |
| 2 | Gợi ý bộ test case theo Phân vùng tương đương (EP) và Phân tích giá trị biên (BVA) | Danh sách ca có giá trị biên cụ thể |
| 3 | Chuẩn hóa tài liệu theo mẫu bảng của giảng viên | Bảng 9 cột, một bảng liền |
| 4 | Rà soát chất lượng và tìm điểm AI làm sai | Danh sách lỗi và cách xử lý |

---

## 2. Ngữ cảnh cung cấp cho AI (RAG)

| Nhóm | Nội dung đưa vào | Mục đích |
| :--- | :--- | :--- |
| Entity | `DanhMuc`, `DonHang`, `NguoiDung`, `SanPham` | Biết các trường dữ liệu |
| Service | `Accounts`, `QuanLyNguoiDung`, `QuanLyPhanLoai`, `QuanLySanPham` | Lấy quy tắc nghiệp vụ, thông báo lỗi |
| Util | `KiemTra`, `CuaHang` | Lấy regex email / SĐT, chuẩn hóa URL |
| DAO | `CrudDAO`, `DanhMucDAO`, `DonHangDAO`, `NguoiDungDAO` | Lấy hành vi xóa mềm, giá trị mặc định, cách xử lý lỗi |
| CSDL | `SCRIPT.sql` (`QuanLyDienVatLieu`) | Lấy `CHECK`, `UNIQUE`, `FK`, view |
| Mẫu | Bảng test case của giảng viên (9 cột) | Chuẩn hóa định dạng |

---

## 3. Quá trình làm việc với AI

| Vòng | Mục đích | Công cụ | Kết quả | Đánh giá |
| :--- | :--- | :--- | :--- | :--- |
| 1 | Đặc tả nghiệp vụ và khung test | Gemini | Đặc tả theo lớp, bảng giá trị biên, danh sách ngoại lệ | Bám sát code; phần UI còn chung chung |
| 2 | Bổ sung ràng buộc CSDL | Gemini | Thêm `CHECK`, `UNIQUE`, 2 view | Phạm vi rộng hơn rõ rệt; cần đối chiếu tên constraint |
| 3 | Chuẩn hóa theo mẫu của giảng viên | Gemini | Bảng 20 test case dạng Markdown | Đúng form nhưng điền sẵn `Pass` khi chưa chạy |
| 4 | Bổ sung cột Kết quả thực tế | Gemini | Bảng 9 cột | Cột mới chép lại kết quả mong đợi; sai nghiêm trọng |
| 5 | Rà soát độc lập | Claude | Danh sách lỗi của AI (mục 5) | Phát hiện 7 vấn đề |
| 6 | Viết lại và mở rộng | Claude | 33 test case, Test Plan dạng bảng, bản Word | Kết quả thực tế để trống, trạng thái `Chưa chạy` |

### 3.1. Chi tiết các prompt

| Vòng | Kỹ thuật prompt | Nội dung prompt |
| :--- | :--- | :--- |
| 1 | Gán vai trò, cung cấp ngữ cảnh, nêu kỹ thuật, nêu đầu ra | "Bạn là QA Lead. Dưới đây là đặc tả nghiệp vụ dự án Web của tôi: [nội dung từ code entity, service, dao, util]. Hãy áp dụng kỹ thuật Phân vùng tương đương và Phân tích giá trị biên để thiết kế Test Plan và Bộ Test Case chi tiết cho Controller và UI." |
| 2 | Bổ sung ngữ cảnh | "Đây là script SQL Server của dự án [dán SCRIPT.sql]. Hãy làm kỹ phần test case và test plan, bổ sung các ràng buộc CHECK, UNIQUE, FOREIGN KEY và view." |
| 3 | Cho mẫu định dạng | "Làm đúng form 8 cột như ảnh (Test Case ID, Chức năng, Mô tả, Loại test, Các bước thực hiện, Dữ liệu kiểm thử, Kết quả mong đợi, Trạng thái), viết ra code .md." |
| 4 | Sửa theo phản hồi | "Thiếu kết quả thực tế." |
| 5 | Yêu cầu rà soát | Đưa lại toàn bộ bảng và hỏi chỗ nào cần sửa trước khi nộp |
| 6 | Cho mẫu định dạng, yêu cầu chi tiết | Gửi ảnh bảng mẫu; yêu cầu Test Plan và nhật ký AI làm dạng bảng, chi tiết, xuất ra Word |

---

## 4. Đánh giá chất lượng đầu ra của AI

| Tiêu chí | Đánh giá | Ghi chú |
| :--- | :--- | :--- |
| Bám sát mã nguồn | Tốt | Trích đúng điều kiện, giá trị biên từ code |
| Độ phủ ràng buộc DB | Tốt | Có `CHECK`, `UNIQUE`, view |
| Tính đúng của thông báo lỗi | Cần kiểm tra | Một số câu do AI diễn đạt lại |
| Tính trung thực của kết quả | Kém ở bản đầu | Điền sẵn `Pass` và kết quả thực tế dù chưa chạy |
| Phần UI | Trung bình | Chưa có locator, URL cụ thể |
| Độ phủ chức năng | Chưa đủ ở bản đầu | Thiếu `KiemTra`, `CuaHang`, giỏ hàng, phí vận chuyển; đã bổ sung ở vòng 6 |

---

## 5. Lỗi và điểm yếu phát hiện ở đầu ra của AI

| STT | Vấn đề | Mức độ | Cách xử lý |
| :--- | :--- | :--- | :--- |
| 1 | Cột Kết quả thực tế và `Pass` được điền sẵn khi chưa chạy test (ảo giác về kết quả) | Cao | Đổi trạng thái thành `Chưa chạy`, để trống kết quả thực tế, chỉ cập nhật sau `mvn test` (Tuần 2) |
| 2 | `DonHangDAO.create`/`update` bắt `SQLException` và trả `0`, nhưng test case ghi "ném exception" | Cao | Sửa kết quả mong đợi thành "DB từ chối, DAO trả về `0`"; thêm `TC_ORD_06` |
| 3 | `TC_ORD_04` gộp Positive và Negative trong một dòng | Trung bình | Tách thành `TC_ORD_04` (view) và `TC_ORD_05` (số lượng hỏng) |
| 4 | Ràng buộc giá lệch giữa tầng: DB cho phép `>= 0`, service yêu cầu `> 0` | Trung bình | Ghi rõ trong Test Plan (rủi ro R8), có test cho từng tầng |
| 5 | Tên constraint và thông báo lỗi do AI suy ra | Trung bình | Đối chiếu với `SCRIPT.sql` và mã nguồn (xem mục 6) |
| 6 | AI gợi ý tên repo có dấu gạch do GitHub tự bỏ dấu (`Hu-nh-Kh-nh-Huy`) | Thấp | Hỏi giảng viên hoặc đổi tên repo cho gọn |
| 7 | AI viết sẵn nội dung UI mà chưa biết route thật của controller | Thấp | Bổ sung locator và URL khi viết Selenium POM (Tuần 3) |

---

## 6. Danh sách đối chiếu thủ công (sinh viên tự đánh dấu sau khi kiểm tra)

| STT | Nội dung cần đối chiếu | Đã kiểm tra | Ghi chú |
| :--- | :--- | :---: | :--- |
| 1 | Mỗi điều kiện `throw new IllegalArgumentException` trong service khớp với test case tương ứng | ☐ | |
| 2 | Thông báo lỗi trong test case khớp chuỗi trong code | ☐ | |
| 3 | Regex `KiemTra.email` và `KiemTra.sdt` khớp với test case | ☐ | |
| 4 | Tên constraint trong test case khớp `SCRIPT.sql` | ☐ | |
| 5 | Giá trị biên (`100`, `150`, `200`, `255`, `500`, `6`, `999999999999999`) khớp code | ☐ | |
| 6 | Hành vi `DonHangDAO` (trả `0` khi lỗi) khớp mô tả | ☐ | |
| 7 | Dữ liệu mẫu (`admin@demo.local`, `quanly@demo.local`, `id = 1`) có trong CSDL thật | ☐ | |
| 8 | Số lượng test case trong `TEST_CASES.md` (33) khớp với Test Plan | ☐ | |

> **Lưu ý:** Chỉ đánh dấu những mục đã thật sự kiểm tra, vì nội dung này có thể bị hỏi trong buổi vấn đáp.

---

## 7. Kết quả cuối của Tuần 1

| Sản phẩm | Số lượng / trạng thái | Ghi chú |
| :--- | :--- | :--- |
| Test case | 33 (12 Positive, 21 Negative) | Nhóm `AUTH`, `USR`, `CAT`, `PRD`, `ORD`, `UTL`, `FEE`, `OPS`, `UI` |
| Hạng mục trong Test Plan | 11 (`KH_01` đến `KH_11`) | Có cột truy vết đến test case |
| Kết quả thực tế | Chưa có | Cập nhật sau khi chạy test thật |
| Lỗi của AI đã ghi nhận | 7 | Xem mục 5 |

---

## 8. Bài học rút ra

| STT | Bài học | Giải thích |
| :--- | :--- | :--- |
| 1 | AI dễ "ảo giác" kết quả chạy | AI chưa chạy test nhưng vẫn điền `Pass`; mọi kết quả phải đến từ lần chạy thật |
| 2 | Ngữ cảnh càng đủ thì đầu ra càng sát | Khi bổ sung `SCRIPT.sql`, độ phủ tăng đáng kể so với chỉ có code Java |
| 3 | Cần đối chiếu từng chi tiết | Tên constraint, thông báo lỗi và hành vi DAO đều có thể bị AI diễn đạt sai |
| 4 | Prompt cụ thể cho kết quả tốt hơn | Nêu vai trò, kỹ thuật, định dạng đầu ra giúp giảm phải sửa |
| 5 | Người kiểm thử vẫn chịu trách nhiệm cuối | AI giúp tăng tốc, nhưng độ đúng do người kiểm thử xác nhận |

---

## 9. Mẫu prompt dùng lại cho các tuần sau

| Tuần | Mục đích | Mẫu prompt |
| :--- | :--- | :--- |
| 2 | Viết Unit Test | "Bạn là kỹ sư kiểm thử Java. Dưới đây là lớp [tên lớp] và các test case [mã TC] trong `TEST_CASES.md`. Hãy viết JUnit 5 dùng `@ParameterizedTest` + `@CsvSource` cho các giá trị biên và `assertThrows` cho ngoại lệ. Với các hàm gọi DB, hãy chỉ ra chỗ cần mock hoặc tách logic." |
| 3 | Viết Selenium POM | "Dưới đây là HTML của trang [tên trang]. Hãy viết Page Object cho trang này, dùng `WebDriverWait` thay cho `Thread.sleep`, và nêu rõ locator nào dễ gãy." |
| 5 | Phân tích lỗi CI | "Đây là stack trace khi chạy test trên GitHub Actions: [log]. Hãy phân tích nguyên nhân gốc và đề xuất cách sửa. Nêu rõ giả định để tôi kiểm chứng." |
| 6 | Code review | "Hãy rà soát bộ test này: tìm test chập chờn, trùng lặp, và ca chưa phủ giá trị biên. Chỉ nêu vấn đề kèm dòng code liên quan." |

---

## 10. Cam kết trung thực khi dùng AI

| STT | Cam kết |
| :--- | :--- |
| 1 | Toàn bộ nội dung do AI sinh đã được đọc và đối chiếu trước khi đưa vào repo |
| 2 | Các chỗ AI sai đã được ghi ở mục 5, không che giấu |
| 3 | Kết quả `Pass` / `Fail` trong `TEST_CASES.md` chỉ cập nhật từ lần chạy thật |
| 4 | Prompt và quá trình làm việc với AI được lưu trong thư mục `docs/ai-logs/` |
