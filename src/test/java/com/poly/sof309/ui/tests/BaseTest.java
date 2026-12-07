package com.poly.sof309.ui.tests;

import com.poly.sof309.ui.utils.DriverManager;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/**
 * Mở / đóng trình duyệt cho mỗi test và đọc cấu hình. Không chứa locator.
 * Đổi cấu hình bằng VM options: -Dbase.url=... -Dtest.email=... -Dtest.password=... -Dheadless=true
 */
public abstract class BaseTest {

    protected static final String BASE_URL =
            System.getProperty("base.url", "http://localhost:8080/sof309_assignment_war_exploded");
    protected static final String EMAIL = System.getProperty("test.email", "admin@demo.local");
    protected static final String PASSWORD = System.getProperty("test.password", "123456");

    protected WebDriver driver;

    @BeforeMethod(alwaysRun = true)
    public void moTrinhDuyet() {
        DriverManager.initDriver();
        driver = DriverManager.getDriver();
    }

    @AfterMethod(alwaysRun = true)
    public void dongTrinhDuyet() {
        DriverManager.quitDriver();
    }
}
