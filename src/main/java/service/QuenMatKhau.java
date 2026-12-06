package service;

import jakarta.servlet.http.HttpSession;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.sql.SQLException;
import org.mindrot.jbcrypt.BCrypt;
import util.Db;
import util.KiemTra;
import util.Mail;

// Quên mật khẩu bằng mã OTP 6 số gửi qua email.
// Mã được lưu trong session của trình duyệt đang đăng ký (không dùng bảng DB):
// - băm SHA-256, hết hạn sau 5 phút, nhập sai tối đa 5 lần, gửi lại sau ít nhất 60 giây.
// - Mật khẩu cũ không lấy lại được (đã băm BCrypt), nên người dùng đặt mật khẩu mới.
public final class QuenMatKhau {

    public static final int HET_HAN_PHUT = 5;
    public static final int SO_LAN_SAI_TOI_DA = 5;
    public static final int CHO_GUI_LAI_GIAY = 60;

    public static final String K_EMAIL = "qmk_email";
    private static final String K_BAM = "qmk_bam";
    private static final String K_HET_HAN = "qmk_het_han";
    private static final String K_SAI = "qmk_sai";
    private static final String K_GUI_LUC = "qmk_gui_luc";

    private static final SecureRandom NGAU_NHIEN = new SecureRandom();

    private QuenMatKhau() {
    }

    // Tạo mã và gửi email. Nếu email chưa có tài khoản thì không gửi, nhưng vẫn không báo lỗi,
    // để người dùng không dò được email nào đã đăng ký.
    public static void guiMa(HttpSession session, String email) throws SQLException {
        if (!KiemTra.email(email)) {
            throw new IllegalArgumentException("Email không hợp lệ");
        }
        long now = System.currentTimeMillis();
        Long guiLuc = (Long) session.getAttribute(K_GUI_LUC);
        if (guiLuc != null && now - guiLuc < CHO_GUI_LAI_GIAY * 1000L) {
            throw new IllegalArgumentException("Vui lòng đợi " + CHO_GUI_LAI_GIAY + " giây trước khi yêu cầu mã mới");
        }
        xoaOtp(session);
        session.setAttribute(K_EMAIL, email);
        session.setAttribute(K_GUI_LUC, now);
        if (!Accounts.emailDaCo(email)) {
            return;
        }
        String ma = String.format("%06d", NGAU_NHIEN.nextInt(1_000_000));
        session.setAttribute(K_BAM, bam(email, ma));
        session.setAttribute(K_HET_HAN, now + HET_HAN_PHUT * 60_000L);
        session.setAttribute(K_SAI, 0);
        try {
            Mail.gui(email, "Mã xác nhận đặt lại mật khẩu",
                    "Mã xác nhận của bạn là: " + ma + "\n"
                            + "Mã có hiệu lực trong " + HET_HAN_PHUT + " phút.\n"
                            + "Nếu bạn không yêu cầu, hãy bỏ qua email này.");
        } catch (Exception e) {
            xoaOtp(session);
            throw new IllegalStateException("Không gửi được email. Kiểm tra cấu hình mail hoặc thử lại sau.", e);
        }
    }

    // Kiểm tra mã. Ném IllegalArgumentException nếu hết hạn, đã nhập sai quá nhiều, hoặc sai.
    public static void xacNhanMa(HttpSession session, String email, String ma) {
        String bamDung = (String) session.getAttribute(K_BAM);
        Long hetHan = (Long) session.getAttribute(K_HET_HAN);
        Integer soLanSai = (Integer) session.getAttribute(K_SAI);
        if (bamDung == null || hetHan == null || soLanSai == null || !email.equals(session.getAttribute(K_EMAIL))) {
            throw new IllegalArgumentException("Mã đã hết hạn hoặc chưa được gửi. Hãy yêu cầu mã mới");
        }
        if (System.currentTimeMillis() > hetHan) {
            xoaOtp(session);
            throw new IllegalArgumentException("Mã đã hết hạn. Hãy yêu cầu mã mới");
        }
        if (soLanSai >= SO_LAN_SAI_TOI_DA) {
            throw new IllegalArgumentException("Bạn đã nhập sai quá " + SO_LAN_SAI_TOI_DA + " lần. Hãy yêu cầu mã mới");
        }
        byte[] nhap = bam(email, ma).getBytes(StandardCharsets.US_ASCII);
        if (!MessageDigest.isEqual(nhap, bamDung.getBytes(StandardCharsets.US_ASCII))) {
            session.setAttribute(K_SAI, soLanSai + 1);
            throw new IllegalArgumentException("Mã xác nhận không đúng");
        }
        xoaOtp(session);
    }

    // Đặt mật khẩu mới cho tài khoản
    public static void datMatKhauMoi(String email, String matKhauMoi) throws SQLException {
        Db.exec("UPDATE NGUOI_DUNG SET password_hash = ? WHERE email = ?",
                BCrypt.hashpw(matKhauMoi, BCrypt.gensalt()), email);
    }

    private static void xoaOtp(HttpSession session) {
        session.removeAttribute(K_BAM);
        session.removeAttribute(K_HET_HAN);
        session.removeAttribute(K_SAI);
    }

    private static String bam(String email, String ma) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] h = md.digest((email.toLowerCase() + "|" + ma).getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : h) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
