package com.poly.sof309.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Trang đăng nhập: GET/POST {ctx}/auth/login (login.jsp). Locator gom ở đầu lớp. */
public class LoginPage extends BasePage {

    private static final By EMAIL = By.name("email");
    private static final By PASSWORD = By.name("mat_khau");
    private static final By BTN_LOGIN = By.xpath("//form[contains(@action,'/auth/login')]//button[@type='submit']");

    private final String baseUrl;

    public LoginPage(WebDriver driver, String baseUrl) {
        super(driver);
        this.baseUrl = baseUrl;
    }

    public LoginPage open() {
        open(baseUrl + "/auth/login");
        return this;
    }

    public void login(String user, String pass) {
        type(EMAIL, user);
        type(PASSWORD, pass);
        click(BTN_LOGIN);
    }

    /** Form đăng nhập đang hiển thị (dùng để khẳng định vẫn ở lại trang đăng nhập). */
    public boolean isFormDisplayed() {
        return appears(BTN_LOGIN);
    }
}
