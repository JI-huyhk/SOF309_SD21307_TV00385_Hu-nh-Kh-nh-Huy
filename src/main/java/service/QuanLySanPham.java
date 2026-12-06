package service;

import dao.DanhMucDAO;
import dao.HangDAO;
import dao.SanPhamDAO;
import entity.SanPham;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import util.Db;

// Admin: thêm, sửa, xóa sản phẩm. Quy tắc ở service, thao tác dữ liệu qua DAO
public final class QuanLySanPham {

    public static final List<String> DON_VI = List.of("m", "cuon", "cai");
    private static final BigDecimal GIA_TOI_DA = new BigDecimal("999999999999999");

    private static final SanPhamDAO sanPhamDAO = new SanPhamDAO();
    private static final DanhMucDAO danhMucDAO = new DanhMucDAO();
    private static final HangDAO hangDAO = new HangDAO();

    private QuanLySanPham() {
    }

    public static Map<String, Object> chiTiet(int id) throws SQLException {
        return Db.one("""
                SELECT id, ten, mo_ta, don_vi, gia_tren_don_vi AS gia, con_hang, danh_muc_id, hang_id
                FROM SAN_PHAM WHERE id = ? AND ngay_xoa IS NULL
                """, id);
    }

    public static List<Map<String, Object>> danhSachSanPham() throws SQLException {
        return Db.rows("SELECT id, ten, don_vi FROM SAN_PHAM WHERE ngay_xoa IS NULL ORDER BY ten");
    }

    public static List<Map<String, Object>> danhSachDanhMuc() throws SQLException {
        return Db.rows("SELECT id, ten FROM DANH_MUC WHERE ngay_xoa IS NULL ORDER BY ten");
    }

    public static List<Map<String, Object>> danhSachHang() throws SQLException {
        return Db.rows("SELECT id, ten FROM HANG WHERE ngay_xoa IS NULL ORDER BY ten");
    }

    // id <= 0: thêm mới. Trả về id của sản phẩm đã lưu.
    public static int luu(int id, String ten, String moTa, String donVi, String giaText, boolean conHang,
                          int danhMucId, int hangId) throws SQLException {
        String t = ten == null ? "" : ten.trim();
        if (t.isEmpty() || t.length() > 200) {
            throw new IllegalArgumentException("Tên sản phẩm bắt buộc, tối đa 200 ký tự");
        }
        String mt = moTa == null || moTa.isBlank() ? null : moTa.trim();
        if (mt != null && mt.length() > 500) {
            throw new IllegalArgumentException("Mô tả tối đa 500 ký tự");
        }
        if (donVi == null || !DON_VI.contains(donVi)) {
            throw new IllegalArgumentException("Đơn vị không hợp lệ");
        }
        BigDecimal gia = gia(giaText);
        if (danhMucDAO.findById(danhMucId) == null) {
            throw new IllegalArgumentException("Vui lòng chọn danh mục");
        }
        if (hangDAO.findById(hangId) == null) {
            throw new IllegalArgumentException("Vui lòng chọn hãng");
        }
        if (id <= 0) {
            return sanPhamDAO.themVaLayId(new SanPham(0, t, mt, donVi, gia, conHang, null, danhMucId, hangId, null));
        }
        SanPham sp = sanPhamDAO.findById(id);
        if (sp == null) {
            throw new IllegalArgumentException("Không tìm thấy sản phẩm");
        }
        sp.setTen(t);
        sp.setMoTa(mt);
        sp.setDonVi(donVi);
        sp.setGiaTrenDonVi(gia);
        sp.setConHang(conHang);
        sp.setDanhMucId(danhMucId);
        sp.setHangId(hangId);
        sanPhamDAO.update(sp);
        return id;
    }

    // Xóa được khi chưa có đơn hoặc phiếu nhập nào dùng sản phẩm. Nếu đã có thì chỉ nên tắt còn hàng.
    public static void xoa(int id) throws SQLException {
        if (sanPhamDAO.coDonHoacPhieu(id)) {
            throw new IllegalArgumentException(
                    "Sản phẩm đã có đơn hoặc phiếu nhập nên không xóa được. Hãy tắt còn hàng thay thế.");
        }
        sanPhamDAO.xoaKhoiGioHang(id);
        if (sanPhamDAO.delete(id) == 0) {
            throw new IllegalArgumentException("Không tìm thấy sản phẩm");
        }
    }

    static BigDecimal gia(String s) {
        BigDecimal g;
        try {
            g = new BigDecimal(s == null ? "" : s.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Giá không hợp lệ");
        }
        if (g.signum() <= 0) {
            throw new IllegalArgumentException("Giá phải lớn hơn 0");
        }
        if (g.compareTo(GIA_TOI_DA) > 0) {
            throw new IllegalArgumentException("Giá không hợp lệ");
        }
        return g.setScale(0, RoundingMode.HALF_UP);
    }
}
