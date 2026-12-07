# Nhật ký AI – Tuần 2 (Unit Test Controller với JUnit 5)

- **Dự án:** Hệ thống quản lý bán điện vật liệu (`QuanLyDienVatLieu`)
- **Mục tiêu:** Viết và thực thi bộ kiểm thử đơn vị (Unit Test) với JUnit 5 cho các lớp `*Controller` của dự án, đảm bảo chạy ổn định qua Maven Surefire (`mvn test`).

## 1. Prompt sử dụng với AI
- Viết các lớp kiểm thử đơn vị JUnit 5 trong gói `com.poly.sof309.controllers` cho các controller của hệ thống `QuanLyDienVatLieu`:
    - `AccountControllerTest.java`
    - `CuaHangControllerTest.java`
    - `KiemTraControllerTest.java`
    - `LichSuMuaHangControllerTest.java`
    - `NhanVienControllerTest.java`
    - `PhanLoaiControllerTest.java`
    - `SanPhamControllerTest.java`
    - `ThanhToanControllerTest.java`
    - `TrangThaiDonControllerTest.java`
- Cấu hình `pom.xml` (Maven Surefire) để chạy các lớp `*ControllerTest` độc lập và xuất báo cáo kết quả kiểm thử.

## 2. Kết quả & Điều chỉnh thực tế
- Đã hoàn thiện các lớp test controller theo chuẩn JUnit 5, bao phủ các tình huống luồng chính, dữ liệu biên và xử lý ngoại lệ/điều kiện đầu vào.
- Đã tách cấu hình Maven Surefire cho `*ControllerTest` trong `pom.xml` để không xung đột với bộ kiểm thử giao diện TestNG/Selenium ở các tuần sau.

## 3. Checklist nghiệm thu
- [x] Đầy đủ các lớp `*ControllerTest.java` trong `src/test/java/com/poly/sof309/controllers/`
- [x] Cấu hình `pom.xml` chạy JUnit 5 qua Maven thành công (`BUILD SUCCESS`)
- [x] Lưu nhật ký AI Tuần 2 tại `docs/ai-logs/02_junit_script_ai.md`