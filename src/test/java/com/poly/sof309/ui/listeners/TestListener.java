package com.poly.sof309.ui.listeners;

import com.poly.sof309.ui.utils.DriverManager;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestListener;
import org.testng.ITestResult;

/**
 * Tự động chụp ảnh màn hình vào thư mục screenshots/ mỗi khi một test thất bại.
 * TestNG gọi onTestFailure TRƯỚC @AfterMethod nên trình duyệt vẫn còn mở lúc chụp.
 */
public class TestListener implements ITestListener {

    private static final Path THU_MUC_ANH = Paths.get("screenshots");

    @Override
    public void onTestFailure(ITestResult result) {
        WebDriver driver = DriverManager.getDriver();
        if (driver == null) {
            System.err.println("[TestListener] Không có driver để chụp ảnh cho: " + result.getName());
            return;
        }
        try {
            File nguon = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Files.createDirectories(THU_MUC_ANH);
            Path dich = THU_MUC_ANH.resolve(result.getName() + "_" + System.currentTimeMillis() + ".png");
            Files.copy(nguon.toPath(), dich, StandardCopyOption.REPLACE_EXISTING);
            System.out.println("[TestListener] Đã lưu ảnh lỗi: " + dich.toAbsolutePath());
        } catch (IOException | RuntimeException e) {
            System.err.println("[TestListener] Chụp ảnh thất bại: " + e.getMessage());
        }
    }
}
