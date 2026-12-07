package com.poly.sof309.ui.tests;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import com.poly.sof309.ui.pages.LoginPage;
import com.poly.sof309.ui.pages.ProductPage;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * TC_UI_03 và các luồng quản lý sản phẩm. Luồng sửa chỉ chạy sau khi thêm thành công,
 * luồng xóa chỉ chạy sau khi sửa thành công (dependsOnMethods). Các field dưới đây giữ tên sản phẩm
 * giữa các test vì TestNG dùng một instance cho cả class.
 */
public class CrudTest extends BaseTest {

    private ProductPage product;
    private String tenSanPham;
    private String tenSauKhiSua;

    @BeforeMethod(alwaysRun = true)
    public void dangNhapVaoTrangSanPham() {
        LoginPage login = new LoginPage(driver, BASE_URL).open();
        login.login(EMAIL, PASSWORD);
        assertTrue(login.waitUrlNotContains("/auth/login"), "Đăng nhập admin phải thành công trước khi test CRUD");
        product = new ProductPage(driver, BASE_URL).open();
    }

    @DataProvider(name = "giaKhongHopLe")
    public Object[][] getGiaKhongHopLe() {
        return new Object[][] {{"0"}, {"-1"}};
    }

    // ---------- smoke ----------

    @Test(groups = "smoke", description = "Hiển thị danh sách sản phẩm sau khi đăng nhập")
    public void testProductListDisplayed() {
        assertTrue(product.currentUrl().contains("/admin/san-pham"), "Phải ở trang danh sách: " + product.currentUrl());
        assertTrue(product.isListDisplayed(), "Bảng sản phẩm phải hiển thị");
    }

    // ---------- regression ----------

    @Test(groups = "regression", description = "TC_UI_03: thêm sản phẩm hợp lệ")
    public void testCreateProductSuccess() {
        tenSanPham = "Day dien UI " + System.currentTimeMillis(); // duy nhất mỗi lần chạy

        product.addProduct(tenSanPham, "Tao tu dong bang Selenium", "cuon", "150000");

        assertTrue(product.waitUrlContains("/admin/san-pham"), "Sau khi lưu phải về danh sách: " + product.currentUrl());
        assertTrue(product.isInTable(tenSanPham), "Sản phẩm mới phải xuất hiện trong bảng");
    }

    @Test(groups = "regression", dataProvider = "giaKhongHopLe", description = "Kiểm tra lỗi form: giá <= 0 không được thêm")
    public void testCreateProductInvalidPrice(String gia) {
        String ten = "Day dien gia sai " + System.currentTimeMillis();

        product.addProduct(ten, "", "m", gia);

        product.open();
        assertFalse(product.isInTable(ten), "Giá " + gia + " không hợp lệ nên sản phẩm không được xuất hiện");
    }

    @Test(groups = "regression", dependsOnMethods = {"testCreateProductSuccess"}, description = "Sửa sản phẩm vừa thêm")
    public void testEditProductSuccess() {
        tenSauKhiSua = tenSanPham + " sua";

        product.editProduct(tenSanPham, tenSauKhiSua, "120000");

        assertTrue(product.isInTable(tenSauKhiSua), "Bảng phải hiển thị tên mới");
    }

    @Test(groups = "regression", dependsOnMethods = {"testEditProductSuccess"}, description = "Xóa sản phẩm vừa sửa")
    public void testDeleteProduct() {
        product.deleteProduct(tenSauKhiSua);

        assertTrue(product.waitGoneFromTable(tenSauKhiSua), "Sản phẩm phải biến mất sau khi xóa");
    }
}
