package service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import util.Db;

// Phiếu nhập kho: nhân viên lập, admin xem được giá nhập và tổng tiền.
// Không theo dõi số lượng tồn kho.
public final class PhieuNhap {

    // Một dòng từ form, còn ở dạng chuỗi để kiểm tra trong service
    public record Dong(String sanPhamId, String soLuong, String giaNhap) {
    }

    private static final String DANH_SACH = """
            SELECT p.id, p.ma_phieu, p.ngay_nhap, p.kho, p.nha_cung_cap, p.ghi_chu, p.tong_tien, nd.ho_ten AS nguoi_lap
            FROM PHIEU_NHAP_KHO p
            JOIN NGUOI_DUNG nd ON nd.id = p.nhan_vien_id
            """;

    private PhieuNhap() {
    }

    // Lập phiếu và các dòng trong một giao dịch. Trả về id phiếu.
    public static int lap(int nhanVienId, String kho, String nhaCungCap, String ghiChu, List<Dong> dong) throws SQLException {
        String maKho = Kho.kiemTra(kho);
        String ncc = tuyChon(nhaCungCap, 200, "Nhà cung cấp tối đa 200 ký tự");
        String gc = tuyChon(ghiChu, 255, "Ghi chú tối đa 255 ký tự");
        if (dong == null || dong.isEmpty()) {
            throw new IllegalArgumentException("Phiếu nhập cần ít nhất một sản phẩm");
        }
        return Db.tx(c -> {
            Map<String, Object> h = Db.one(c, """
                    INSERT INTO PHIEU_NHAP_KHO (nhan_vien_id, kho, nha_cung_cap, ghi_chu)
                    OUTPUT INSERTED.id
                    VALUES (?, ?, ?, ?)
                    """, nhanVienId, maKho, ncc, gc);
            int id = (Integer) h.get("id");
            BigDecimal tong = BigDecimal.ZERO;
            for (Dong d : dong) {
                int spId = soNguyen(d.sanPhamId());
                BigDecimal sl = soLuong(d.soLuong());
                BigDecimal gia = gia(d.giaNhap());
                if (Db.one(c, "SELECT 1 AS co FROM SAN_PHAM WHERE id = ? AND ngay_xoa IS NULL", spId) == null) {
                    throw new IllegalArgumentException("Có sản phẩm không tồn tại");
                }
                Db.exec(c, "INSERT INTO CHI_TIET_PHIEU_NHAP (phieu_nhap_id, san_pham_id, so_luong, gia_nhap) "
                        + "VALUES (?, ?, ?, ?)", id, spId, sl, gia);
                Db.exec(c, "UPDATE SAN_PHAM SET ton_kho = ton_kho + ? WHERE id = ?", sl, spId);
                tong = tong.add(sl.multiply(gia).setScale(0, RoundingMode.HALF_UP));
            }
            Db.exec(c, "UPDATE PHIEU_NHAP_KHO SET ma_phieu = ?, tong_tien = ? WHERE id = ?",
                    "PN" + String.format("%06d", id), tong, id);
            return id;
        });
    }

    public static List<Map<String, Object>> danhSach() throws SQLException {
        return Db.rows(DANH_SACH + " ORDER BY p.id DESC");
    }

    public static Map<String, Object> phieu(int id) throws SQLException {
        return Db.one(DANH_SACH + " WHERE p.id = ?", id);
    }

    public static List<Map<String, Object>> dong(int phieuId) throws SQLException {
        return Db.rows("""
                SELECT ct.so_luong, ct.gia_nhap, ct.thanh_tien, sp.ten, sp.don_vi
                FROM CHI_TIET_PHIEU_NHAP ct
                JOIN SAN_PHAM sp ON sp.id = ct.san_pham_id
                WHERE ct.phieu_nhap_id = ?
                ORDER BY ct.id
                """, phieuId);
    }

    private static int soNguyen(String s) {
        try {
            int n = Integer.parseInt(s == null ? "" : s.trim());
            if (n > 0) {
                return n;
            }
        } catch (NumberFormatException e) {
            // rơi xuống dòng ném lỗi bên dưới
        }
        throw new IllegalArgumentException("Sản phẩm không hợp lệ");
    }

    private static BigDecimal soLuong(String s) {
        try {
            BigDecimal b = new BigDecimal(s == null ? "" : s.trim());
            if (b.signum() > 0 && b.scale() <= 2) {
                return b.setScale(2, RoundingMode.UNNECESSARY);
            }
        } catch (NumberFormatException | ArithmeticException e) {
            // rơi xuống dòng ném lỗi bên dưới
        }
        throw new IllegalArgumentException("Số lượng phải lớn hơn 0, tối đa 2 chữ số thập phân");
    }

    private static BigDecimal gia(String s) {
        try {
            BigDecimal b = new BigDecimal(s == null ? "" : s.trim());
            if (b.signum() >= 0 && b.compareTo(new BigDecimal("999999999999999")) <= 0) {
                return b.setScale(0, RoundingMode.HALF_UP);
            }
        } catch (NumberFormatException e) {
            // rơi xuống dòng ném lỗi bên dưới
        }
        throw new IllegalArgumentException("Giá nhập không hợp lệ");
    }

    private static String tuyChon(String s, int max, String loi) {
        if (s == null || s.isBlank()) {
            return null;
        }
        if (s.trim().length() > max) {
            throw new IllegalArgumentException(loi);
        }
        return s.trim();
    }
}
