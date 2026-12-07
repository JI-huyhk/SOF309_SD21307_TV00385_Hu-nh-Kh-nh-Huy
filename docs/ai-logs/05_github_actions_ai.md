# Nhật ký AI – Tuần 5 (Tự động hóa CI/CD với GitHub Actions – Y5)

- **Dự án:** `QuanLyDienVatLieu`
- **Thời gian thực hiện:** 30/11 – 06/12/2026 (cập nhật 07/12/2026)
- **Mục tiêu:** Thiết lập pipeline CI/CD trên GitHub Actions tự động build dự án Maven, chạy bộ kiểm thử tự động và xuất báo cáo `test-execution-results` lên Artifacts.

## 1. Prompt sử dụng với AI
- Cấu hình workflow `.github/workflows/test.yml` chạy tự động mỗi khi `push` hoặc `pull_request` lên nhánh `main`.
- Tách luồng chạy kiểm thử trong `pom.xml` để không xung đột giữa JUnit 5 (Tuần 2) và TestNG/Selenium (Tuần 3–4):
    - Maven Surefire chạy toàn bộ `*ControllerTest` (JUnit 5).
    - Maven Failsafe chạy suite TestNG (`testng.xml` / `testng-smoke.xml`).
- Cấu hình `DriverManager.java` và `BasePage.java` tự động bật chế độ headless (`--headless=new`, `--no-sandbox`, `--disable-dev-shm-usage`) và tắt độ trễ quan sát (`SLOW_MS = 0`) khi phát hiện biến môi trường `CI`.

## 2. Kết quả & Cấu trúc Pipeline
- **Job `unit-tests`:** Tự động checkout mã nguồn, cài đặt JDK 21 (Temurin) kèm cache Maven, chạy `mvn clean test` để kiểm tra toàn bộ Unit Test Controller và tải thư mục `target/surefire-reports/` cùng `screenshots/` lên Artifact `test-execution-results`.
- **Job `ui-smoke`:** Sử dụng `testng-smoke.xml` để kiểm thử nhóm `smoke` ở chế độ headless khi có server ứng dụng triển khai.

## 3. Checklist nghiệm thu
- [x] Cấu hình chế độ Headless Chrome trong `DriverManager.java` khi chạy trên CI
- [x] Tạo file `.github/workflows/test.yml` và `testng-smoke.xml`
- [x] Tách cấu hình Surefire (JUnit 5) và Failsafe (TestNG) trong `pom.xml`
- [ ] Đẩy toàn bộ mã nguồn lên GitHub, kiểm tra tab **Actions** xanh và tải Artifact `test-execution-results`