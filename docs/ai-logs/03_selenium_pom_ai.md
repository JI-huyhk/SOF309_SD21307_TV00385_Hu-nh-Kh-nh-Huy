# Nhật ký AI – Tuần 3 & Tuần 4 (Selenium Page Object Model, TestNG DataProvider & Listener)

- **Dự án:** Hệ thống quản lý bán điện vật liệu (`QuanLyDienVatLieu`)
- **Thời gian thực hiện:** 16/11 – 29/11/2026 (cập nhật 07/12/2026)
- **Mục tiêu:** Xây dựng framework kiểm thử giao diện tự động theo chuẩn Page Object Model (POM), tích hợp TestNG (`groups`, `dependsOnMethods`, `@DataProvider`) và tự động chụp ảnh màn hình khi lỗi (`ITestListener`).

## 1. Prompt sử dụng với AI
- Thiết kế kiến trúc Page Object Model (POM) với Selenium WebDriver trong gói `com.poly.sof309.ui`:
    - `utils/DriverManager.java`: quản lý vòng đời ChromeDriver theo `ThreadLocal` và hỗ trợ chạy headless khi có biến môi trường `CI`.
    - `pages/BasePage.java`, `pages/LoginPage.java`, `pages/RegisterPage.java`, `pages/ProductPage.java`: đóng gói toàn bộ locator và thao tác UI (dùng `WebDriverWait`, tách biệt hoàn toàn với `assert`).
    - `tests/BaseTest.java`, `tests/LoginTest.java`, `tests/CrudTest.java`: viết kịch bản kiểm thử tự động cho đăng nhập (`@DataProvider` 4 bộ tài khoản) và luồng CRUD sản phẩm (`smoke` và `regression` với `dependsOnMethods`).
    - `listeners/TestListener.java`: triển khai `ITestListener` tự động chụp ảnh màn hình lưu vào `screenshots/` khi có test thất bại.
    - `testng.xml`: cấu hình chạy tuần tự 2 nhóm `smoke` và `regression`, khai báo `TestListener`.

## 2. Kết quả & Điều chỉnh thực tế
- Đã tách rạch ròi tầng Page Object (`com.poly.sof309.ui.pages`) và tầng Test (`com.poly.sof309.ui.tests`), không dùng `Thread.sleep()` để chờ phần tử (chỉ dùng tùy chọn `-Dslow.ms` trong `BasePage` để quan sát thao tác trên máy local, tự tắt về `0` trên CI).
- Chạy thực tế bộ `testng.xml` với server Tomcat đang bật: **11/11 test cases đạt Pass (0 Fail, 0 Skip)**, bao gồm đăng nhập hợp lệ, 4 bộ dữ liệu `@DataProvider`, hiển thị danh sách sản phẩm, thêm mới, kiểm tra giá `<= 0`, sửa và xóa sản phẩm.

## 3. Checklist nghiệm thu
- [x] Tổ chức đúng cấu trúc gói `pages`, `tests`, `listeners`, `utils` trong `src/test/java/com/poly/sof309/ui/`
- [x] Áp dụng `@DataProvider`, `groups = {"smoke", "regression"}` và `dependsOnMethods`
- [x] Cấu hình `TestListener` tự động lưu ảnh vào thư mục `screenshots/` khi test fail
- [x] Chạy `testng.xml` đạt 11/11 Pass trên trình duyệt Chrome thật