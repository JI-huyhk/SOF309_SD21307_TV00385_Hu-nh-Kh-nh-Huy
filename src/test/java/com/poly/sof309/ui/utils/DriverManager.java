package com.poly.sof309.ui.utils;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

/**
 * Quản lý WebDriver tập trung. Dùng ThreadLocal để mỗi luồng test có trình duyệt riêng,
 * và để TestListener lấy được đúng driver đang chạy khi test fail.
 */
public final class DriverManager {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverManager() {
    }

    public static void initDriver() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized", "--remote-allow-origins=*");
        boolean chayTrenCI = System.getenv("CI") != null; // GitHub Actions tự đặt biến môi trường CI=true
        if (chayTrenCI || Boolean.getBoolean("headless")) {
            options.addArguments("--headless=new", "--window-size=1366,768");
        }
        if (chayTrenCI) {
            options.addArguments("--no-sandbox", "--disable-dev-shm-usage");
        }
        DRIVER.set(new ChromeDriver(options)); // Selenium Manager tự tải chromedriver phù hợp
    }

    public static WebDriver getDriver() {
        return DRIVER.get();
    }

    public static void quitDriver() {
        WebDriver d = DRIVER.get();
        if (d != null) {
            d.quit();
            DRIVER.remove();
        }
    }
}
