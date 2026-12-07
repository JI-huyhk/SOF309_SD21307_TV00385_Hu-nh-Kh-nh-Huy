package com.poly.sof309.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

/**
 * Quản lý sản phẩm của admin. Gồm 2 màn hình:
 *  - danh sách {ctx}/admin/san-pham (admin-products.jsp): bảng, nút Sửa / Xóa
 *  - form      {ctx}/admin/san-pham/form (admin-product-form.jsp): thêm / sửa
 */
public class ProductPage extends BasePage {

    // ---- Danh sách ----
    private static final By LINK_THEM = By.xpath("//a[contains(@href,'/admin/san-pham/form') and not(contains(@href,'id='))]");

    // ---- Form thêm / sửa ----
    private static final By TEN = By.name("ten");
    private static final By MO_TA = By.name("mo_ta");
    private static final By DON_VI = By.name("don_vi");
    private static final By GIA = By.name("gia");
    private static final By DANH_MUC = By.name("danh_muc_id");
    private static final By HANG = By.name("hang_id");
    private static final By BTN_LUU = By.xpath("//form[contains(@action,'/admin/san-pham/form')]//button[@type='submit']");

    private final String baseUrl;

    public ProductPage(WebDriver driver, String baseUrl) {
        super(driver);
        this.baseUrl = baseUrl;
    }

    public ProductPage open() {
        open(baseUrl + "/admin/san-pham");
        return this;
    }

    // ---- Thêm ----

    public void clickThem() {
        click(LINK_THEM);
    }

    public void fillForm(String ten, String moTa, String donVi, String gia) {
        type(TEN, ten);
        type(MO_TA, moTa);
        select(DON_VI, donVi);
        type(GIA, gia);
        chonOptionDauTien(DANH_MUC); // danh mục và hãng bắt buộc: chọn mục đầu tiên có sẵn trong DB
        chonOptionDauTien(HANG);
    }

    public void save() {
        click(BTN_LUU);
    }

    /** Từ trang danh sách: bấm "+ Thêm sản phẩm", điền form, bấm lưu. */
    public void addProduct(String ten, String moTa, String donVi, String gia) {
        clickThem();
        fillForm(ten, moTa, donVi, gia);
        save();
    }

    // ---- Sửa ----

    public void editProduct(String tenHienTai, String tenMoi, String giaMoi) {
        click(rowAction(tenHienTai, "a", "Sửa"));
        type(TEN, tenMoi);
        type(GIA, giaMoi);
        save();
    }

    // ---- Xóa ----

    public void deleteProduct(String ten) {
        click(rowAction(ten, "button", "Xóa"));
        wait.until(ExpectedConditions.alertIsPresent()).accept(); // confirm() của trình duyệt
    }

    // ---- Đọc kết quả ----

    /** Bảng danh sách sản phẩm (có hàng tiêu đề) đang hiển thị. */
    public boolean isListDisplayed() {
        return appears(By.xpath("//table//tr[th]"));
    }

    public boolean isInTable(String ten) {
        return appears(rowOf(ten));
    }

    /** Chờ cho tới khi dòng sản phẩm biến mất khỏi bảng (dùng sau khi xóa). */
    public boolean waitGoneFromTable(String ten) {
        return wait.until(ExpectedConditions.invisibilityOfElementLocated(rowOf(ten)));
    }

    // ---- Locator động (XPath tương đối); tên sản phẩm test không chứa dấu nháy ----

    private static By rowOf(String ten) {
        return By.xpath("//table//tr[td[1][normalize-space()='" + ten + "']]");
    }

    private static By rowAction(String ten, String tag, String label) {
        return By.xpath("//table//tr[td[1][normalize-space()='" + ten + "']]//" + tag + "[normalize-space()='" + label + "']");
    }

    private void chonOptionDauTien(By locator) {
        WebElement e = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        new Select(e).selectByIndex(1); // index 0 là "-- Chọn --"
    }
}
