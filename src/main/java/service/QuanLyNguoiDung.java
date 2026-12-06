package service;

import dao.NguoiDungDAO;
import entity.NguoiDung;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import org.mindrot.jbcrypt.BCrypt;
import util.Db;

// Admin: thêm nhân viên, sửa thông tin và đặt lại mật khẩu
public final class QuanLyNguoiDung {

    public static final List<String> VAI_TRO_NHAN_VIEN = List.of("quan_ly", "admin");
    private static final NguoiDungDAO nguoiDungDAO = new NguoiDungDAO();

    private QuanLyNguoiDung() {
    }

    public static int themNhanVien(String hoTen, String email, String matKhau, String soDienThoai, String vaiTro)
            throws SQLException {
        String ten = hoTen == null ? "" : hoTen.trim();
        String mail = email == null ? "" : email.trim();
        if (ten.isEmpty() || ten.length() > 100) {
            throw new IllegalArgumentException("Họ tên bắt buộc, tối đa 100 ký tự");
        }
        if (mail.isEmpty() || !util.KiemTra.email(mail)) {
            throw new IllegalArgumentException("Email không hợp lệ");
        }
        String sdt = soDienThoai == null ? "" : soDienThoai.trim();
        if (!sdt.isEmpty() && !util.KiemTra.sdt(sdt)) {
            throw new IllegalArgumentException("Số điện thoại phải gồm 10 hoặc 11 chữ số, bắt đầu bằng 0");
        }
        if (matKhau == null || matKhau.length() < 6) {
            throw new IllegalArgumentException("Mật khẩu tối thiểu 6 ký tự");
        }
        if (!VAI_TRO_NHAN_VIEN.contains(vaiTro)) {
            throw new IllegalArgumentException("Vai trò phải là nhân viên hoặc admin");
        }
        if (Accounts.emailDaCo(mail)) {
            throw new IllegalArgumentException("Email này đã được dùng");
        }
        NguoiDung nd = new NguoiDung(0, ten, mail, BCrypt.hashpw(matKhau, BCrypt.gensalt()), blank(soDienThoai),
                null, vaiTro, "hoat_dong", null, null);
        return nguoiDungDAO.themVaLayId(nd);
    }

    // Sửa họ tên và số điện thoại. Nếu nhập mật khẩu mới thì đổi luôn.
    public static void suaNhanVien(int id, String hoTen, String soDienThoai, String matKhauMoi)
            throws SQLException {
        String ten = hoTen == null ? "" : hoTen.trim();
        if (ten.isEmpty() || ten.length() > 100) {
            throw new IllegalArgumentException("Họ tên bắt buộc, tối đa 100 ký tự");
        }
        String sdt = soDienThoai == null ? "" : soDienThoai.trim();
        if (!sdt.isEmpty() && !util.KiemTra.sdt(sdt)) {
            throw new IllegalArgumentException("Số điện thoại phải gồm 10 hoặc 11 chữ số, bắt đầu bằng 0");
        }
        boolean doiMatKhau = matKhauMoi != null && !matKhauMoi.isBlank();
        if (doiMatKhau && matKhauMoi.length() < 6) {
            throw new IllegalArgumentException("Mật khẩu mới tối thiểu 6 ký tự");
        }
        NguoiDung nd = nguoiDungDAO.findById(id);
        if (nd == null) {
            throw new IllegalArgumentException("Không tìm thấy người dùng");
        }
        nd.setHoTen(ten);
        nd.setSoDienThoai(blank(soDienThoai));
        if (doiMatKhau) {
            nd.setPasswordHash(BCrypt.hashpw(matKhauMoi, BCrypt.gensalt()));
        }
        nguoiDungDAO.update(nd);
    }

    private static String blank(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
