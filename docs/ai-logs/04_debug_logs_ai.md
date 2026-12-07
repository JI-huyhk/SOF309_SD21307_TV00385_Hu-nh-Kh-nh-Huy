# Nhật ký Debug cùng AI – Tuần 5 (Y6)

- **Dự án:** `QuanLyDienVatLieu`
- **Mục tiêu:** Ghi nhận quá trình dùng AI phân tích stack trace, xác định nguyên nhân gốc rễ và khắc phục các lỗi thực tế phát sinh khi chạy Unit Test & Selenium TestNG.

## Bảng tổng hợp lỗi thực tế và cách khắc phục

| STT | Ngày | Lỗi / Log hệ thống | Nguyên nhân gốc rễ | Cách sửa đã áp dụng | Kết quả chạy lại |
| :-: | :--- | :--- | :--- | :--- | :--- |
| 1 | 06/12/2026 | Thiếu dependency JUnit 5 / Selenium / TestNG và cấu hình `<plugin>` đặt nhầm trong `<dependencies>` của `pom.xml` khiến `TestListener` và annotation test báo lỗi biên dịch | Cấu trúc XML trong `pom.xml` đặt sai vị trí thẻ `<plugins>` và trùng lặp khai báo `selenium-java` | Viết lại `pom.xml` chuẩn hóa `<build><plugins>` (tách Maven Surefire cho JUnit 5 `*ControllerTest` và Maven Failsafe cho TestNG) và Reload Maven | Hết lỗi biên dịch, nhận diện đầy đủ JUnit 5 và TestNG |
| 2 | 07/12/2026 | `WebDriverException: unknown error: net::ERR_CONNECTION_REFUSED` tại `LoginPage.open` (9 test fail, 2 skip) | Chạy `testng.xml` khi server Tomcat chưa được khởi động nên cổng `8080` từ chối kết nối | Bật server Tomcat và kiểm tra mở được `http://localhost:8080/sof309_assignment_war_exploded/auth/login` trước khi chạy `testng.xml` | `LoginTest` chạy Pass 5/5 (ảnh lỗi lần đầu đã được `TestListener` lưu tại `screenshots/`) |
| 3 | 07/12/2026 | `NullPointerException: Cannot invoke "ProductPage.currentUrl()" because "this.product" is null` tại `CrudTest` (4 test fail, 2 skip) | Khi `testng.xml` lọc chạy theo `groups` (`smoke`, `regression`), TestNG bỏ qua `@BeforeMethod` không khai báo nhóm nếu thiếu thuộc tính `alwaysRun = true`, làm hàm đăng nhập và khởi tạo `product` không chạy | Thêm `alwaysRun = true` vào `@BeforeMethod(alwaysRun = true)` trong `CrudTest.java` | Toàn bộ `testng.xml` chạy Pass **11/11** (0 Fail, 0 Skip) ngày 07/12/2026 |