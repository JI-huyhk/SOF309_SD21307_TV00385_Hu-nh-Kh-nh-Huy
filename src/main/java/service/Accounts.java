package service;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import org.mindrot.jbcrypt.BCrypt;
import util.Db;

// Tài khoản: đăng nhập, đăng ký, quản lý người dùng (admin)
public final class Accounts {

    public static final List<String> VAI_TRO = List.of("khach_hang", "quan_ly", "admin");
    public static final List<String> TRANG_THAI = List.of("hoat_dong", "nghi_viec", "bi_xoa_mem");

    private Accounts() {
    }

    // Trả về người dùng (không kèm mật khẩu) nếu đúng email, mật khẩu và đang hoạt động; ngược lại null
    public static Map<String, Object> dangNhap(String email, String matKhau) throws SQLException {
        if (email == null || email.isBlank() || matKhau == null) {
            return null;
        }
        Map<String, Object> u = Db.one(
                "SELECT id, ho_ten, email, password_hash, vai_tro, trang_thai FROM NGUOI_DUNG WHERE email = ?",
                email.trim());
        if (u == null) {
            return null;
        }
        boolean dung;
        try {
            dung = BCrypt.checkpw(matKhau, (String) u.get("password_hash"));
        } catch (IllegalArgumentException e) {
            dung = false;
        }
        if (!dung) {
            return null;
        }
        if (!"hoat_dong".equals(u.get("trang_thai"))) {
            throw new IllegalArgumentException("Tài khoản này đã bị khóa hoặc không còn hoạt động. Vui lòng liên hệ cửa hàng.");
        }
        u.remove("password_hash");
        return u;
    }

    public static boolean emailDaCo(String email) throws SQLException {
        return Db.one("SELECT id FROM NGUOI_DUNG WHERE email = ?", email) != null;
    }

    // Đăng ký khách hàng mới, trả về id
    public static int dangKy(String hoTen, String email, String matKhau, String soDienThoai, String diaChi)
            throws SQLException {
        Map<String, Object> r = Db.one("""
                INSERT INTO NGUOI_DUNG (ho_ten, email, password_hash, so_dien_thoai, dia_chi, vai_tro, trang_thai,
                    ngay_dong_y_thoa_thuan)
                OUTPUT INSERTED.id
                VALUES (?, ?, ?, ?, ?, 'khach_hang', 'hoat_dong', SYSDATETIME())
                """, hoTen, email, BCrypt.hashpw(matKhau, BCrypt.gensalt()), soDienThoai, diaChi);
        return (Integer) r.get("id");
    }

    public static List<Map<String, Object>> danhSach() throws SQLException {
        return Db.rows("SELECT id, ho_ten, email, so_dien_thoai, vai_tro, trang_thai FROM NGUOI_DUNG ORDER BY id");
    }

    public static boolean capNhat(int id, String vaiTro, String trangThai) throws SQLException {
        if (!VAI_TRO.contains(vaiTro) || !TRANG_THAI.contains(trangThai)) {
            throw new IllegalArgumentException("Vai trò hoặc trạng thái không hợp lệ");
        }
        return Db.exec("UPDATE NGUOI_DUNG SET vai_tro = ?, trang_thai = ? WHERE id = ?",
                vaiTro, trangThai, id) == 1;
    }
}
