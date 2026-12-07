package com.poly.sof309.ui.tests;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import com.poly.sof309.ui.pages.LoginPage;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/** TC_UI_01, TC_UI_02, TC_AUTH_04 (qua giao diện). Test Class chỉ gọi Page Object và assert. */
public class LoginTest extends BaseTest {

    /** Mỗi dòng: email, mật khẩu, mong đợi đăng nhập thành công hay không. */
    @DataProvider(name = "loginAccounts")
    public Object[][] getLoginData() {
        return new Object[][] {
                {EMAIL, PASSWORD, true},                         // tài khoản admin hợp lệ
                {EMAIL, "sai_mat_khau", false},                  // sai mật khẩu
                {"khongco@demo.local", "123456", false},         // email không tồn tại
                {"quanly@demo.local", "123456", false}           // tài khoản nghi_viec (TC_AUTH_04)
        };
    }

    @Test(groups = "smoke", description = "TC_UI_01: đăng nhập hợp lệ")
    public void testLoginSuccess() {
        LoginPage login = new LoginPage(driver, BASE_URL).open();
        login.login(EMAIL, PASSWORD);

        assertTrue(login.waitUrlNotContains("/auth/login"),
                "Sau đăng nhập phải rời trang đăng nhập, URL hiện tại: " + login.currentUrl());
    }

    @Test(dataProvider = "loginAccounts", groups = "smoke",
            description = "Đăng nhập hàng loạt từ DataProvider (TC_UI_01, TC_UI_02, TC_AUTH_04)")
    public void testLoginDataDriven(String user, String pass, boolean isExpectedSuccess) {
        LoginPage login = new LoginPage(driver, BASE_URL).open();
        login.login(user, pass);

        if (isExpectedSuccess) {
            assertTrue(login.waitUrlNotContains("/auth/login"),
                    "Phải đăng nhập được với " + user + ", URL: " + login.currentUrl());
        } else {
            assertTrue(login.currentUrl().contains("/auth/login"),
                    "Phải ở lại trang đăng nhập với " + user + ", URL: " + login.currentUrl());
            assertTrue(login.isFormDisplayed(), "Form đăng nhập vẫn phải hiển thị");
        }
    }

    /**
     * Test cố tình FAIL để minh chứng ảnh chụp lỗi. Muốn dùng: đổi enabled thành true,
     * chạy testng.xml, mở thư mục screenshots/ sẽ thấy ảnh; xong đổi lại enabled = false.
     */
    @Test(groups = "demo", enabled = false)
    public void testCoTinhThatBaiDeChupAnh() {
        new LoginPage(driver, BASE_URL).open();
        assertFalse(true, "Cố tình fail để kiểm tra TestListener chụp ảnh");
    }
}
