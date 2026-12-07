package com.poly.sof309.ui.pages;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Lớp cha của mọi Page Object: giữ driver và các thao tác dùng chung, đều chờ bằng WebDriverWait
 * (không dùng Thread.sleep). Page Object chỉ chứa locator + hành động; assert nằm ở Test Class.
 */
public abstract class BasePage {

    protected static final Duration TIMEOUT = Duration.ofSeconds(10);

    /**
     * Độ trễ (ms) sau mỗi thao tác để dễ quan sát khi chạy trên máy. Đổi bằng -Dslow.ms=2000, tắt bằng -Dslow.ms=0.
     * Trên CI (có biến môi trường CI) mặc định là 0 để chạy nhanh.
     */
    private static final long SLOW_MS = Long.getLong("slow.ms", System.getenv("CI") != null ? 0L : 5000L);

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, TIMEOUT);
    }

    /** Chỉ dùng để làm chậm cho dễ quan sát (mặc định 5 giây ở máy local); không dùng để chờ phần tử. */
    private void slowDown() {
        if (SLOW_MS > 0) {
            try {
                Thread.sleep(SLOW_MS);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        }
    }

    protected void click(By locator) {
        WebElement e = wait.until(ExpectedConditions.elementToBeClickable(locator));
        e.click();
        slowDown();
    }

    protected void type(By locator, String text) {
        WebElement e = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        e.clear();
        if (text != null) {
            e.sendKeys(text);
        }
        slowDown();
    }

    protected void select(By locator, String value) {
        WebElement e = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        new Select(e).selectByValue(value);
        slowDown();
    }

    protected String textOf(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator)).getText().trim();
    }

    /** Trả về true nếu phần tử xuất hiện trong thời gian chờ, false nếu không (không ném lỗi). */
    protected boolean appears(By locator) {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
            return true;
        } catch (TimeoutException ex) {
            return false;
        }
    }

    protected void open(String url) {
        driver.get(url);
        slowDown();
    }

    public String currentUrl() {
        return driver.getCurrentUrl();
    }

    /** Chờ URL chứa đoạn text; trả về false nếu hết giờ. */
    public boolean waitUrlContains(String part) {
        try {
            return wait.until(ExpectedConditions.urlContains(part));
        } catch (TimeoutException ex) {
            return false;
        }
    }

    /** Chờ URL KHÔNG còn chứa đoạn text (ví dụ rời khỏi /login sau khi đăng nhập). */
    public boolean waitUrlNotContains(String part) {
        try {
            return wait.until(ExpectedConditions.not(ExpectedConditions.urlContains(part)));
        } catch (TimeoutException ex) {
            return false;
        }
    }
}
