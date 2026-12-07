package com.poly.sof309.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Trang đăng ký khách hàng: {ctx}/auth/register (register.jsp). */
public class RegisterPage extends BasePage {

    private static final By HO_TEN = By.name("ho_ten");
    private static final By EMAIL = By.name("email");
    private static final By SDT = By.name("so_dien_thoai");
    private static final By DIA_CHI = By.name("dia_chi");
    private static final By MAT_KHAU = By.name("mat_khau");
    private static final By MAT_KHAU_LAI = By.name("mat_khau_lai");
    private static final By DONG_Y = By.name("dong_y");
    private static final By BTN_REGISTER = By.xpath("//form[contains(@action,'/auth/register')]//button[@type='submit']");

    private final String baseUrl;

    public RegisterPage(WebDriver driver, String baseUrl) {
        super(driver);
        this.baseUrl = baseUrl;
    }

    public RegisterPage open() {
        open(baseUrl + "/auth/register");
        return this;
    }

    public void register(String hoTen, String email, String sdt, String diaChi,
                         String matKhau, String matKhauLai) {
        type(HO_TEN, hoTen);
        type(EMAIL, email);
        type(SDT, sdt);
        type(DIA_CHI, diaChi);
        type(MAT_KHAU, matKhau);
        type(MAT_KHAU_LAI, matKhauLai);
        click(DONG_Y); // checkbox điều khoản đặt cọc là bắt buộc
        click(BTN_REGISTER);
    }

    public boolean isFormDisplayed() {
        return appears(BTN_REGISTER);
    }
}
