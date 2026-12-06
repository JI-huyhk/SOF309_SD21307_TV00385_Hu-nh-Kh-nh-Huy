package util;

import java.util.regex.Pattern;

// Kiểm tra định dạng dữ liệu người dùng nhập. Dùng chung cho đăng ký, nhân viên và đặt hàng.
public final class KiemTra {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final Pattern SDT = Pattern.compile("^0\\d{9,10}$");

    private KiemTra() {
    }

    // Email phải có phần trước @, và phần sau @ có dấu chấm (ví dụ a@b.c)
    public static boolean email(String s) {
        return s != null && s.length() <= 150 && EMAIL.matcher(s).matches();
    }

    // Số điện thoại gồm 10 hoặc 11 chữ số, bắt đầu bằng 0
    public static boolean sdt(String s) {
        return s != null && SDT.matcher(s).matches();
    }
}
