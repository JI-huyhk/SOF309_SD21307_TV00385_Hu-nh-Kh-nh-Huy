package util;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

// Thông tin liên hệ của cửa hàng, đọc từ cuahang.properties (không ghi cứng trong code)
public final class CuaHang {

    private static final Properties P = new Properties();

    static {
        try (InputStream in = CuaHang.class.getResourceAsStream("/cuahang.properties")) {
            if (in != null) {
                P.load(new InputStreamReader(in, StandardCharsets.UTF_8));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private CuaHang() {
    }

    public static String soDienThoai() {
        return P.getProperty("so_dien_thoai", "");
    }

    public static String zalo() {
        return P.getProperty("zalo", "");
    }

    // Địa chỉ gốc công khai của web (ví dụ link ngrok), không có dấu / ở cuối
    public static String urlCongKhai() {
        String v = P.getProperty("url_cong_khai", "").trim();
        return v.endsWith("/") ? v.substring(0, v.length() - 1) : v;
    }
}
