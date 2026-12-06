package service;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import util.Db;

// Nhãn hiển thị của sản phẩm: sale, hot, ban_chay. Admin gán thủ công trong trang quản lý sản phẩm.
public final class NhanSanPham {

    public static final List<String> NHAN = List.of("sale", "hot", "ban_chay");

    // Danh sách cho admin, kèm số lượng đã bán (không tính đơn đã hủy), sắp xếp bán nhiều nhất trước
    private static final String DANH_SACH_ADMIN = """
            SELECT sp.id, sp.ten, sp.don_vi, sp.gia_tren_don_vi AS gia, sp.con_hang, sp.ton_kho, sp.nhan_hien_thi,
                   dm.ten AS danh_muc, h.ten AS hang, ISNULL(b.da_ban, 0) AS da_ban
            FROM SAN_PHAM sp
            JOIN DANH_MUC dm ON dm.id = sp.danh_muc_id
            JOIN HANG h ON h.id = sp.hang_id
            LEFT JOIN (
                SELECT ct.san_pham_id, SUM(ct.so_luong) AS da_ban
                FROM CHI_TIET_DON_HANG ct
                JOIN DON_HANG dh ON dh.id = ct.don_hang_id AND dh.trang_thai_don <> 'da_huy'
                GROUP BY ct.san_pham_id
            ) b ON b.san_pham_id = sp.id
            WHERE sp.ngay_xoa IS NULL
            ORDER BY da_ban DESC, sp.ten
            """;

    private NhanSanPham() {
    }

    // Sản phẩm có nhãn đã chọn, dùng cho trang index (ví dụ 3 sản phẩm sale)
    public static List<Map<String, Object>> theoNhan(String nhan, int soLuong) throws SQLException {
        return Db.rows("""
                SELECT TOP (?) sp.id, sp.ten, sp.don_vi, sp.gia_tren_don_vi AS gia, sp.con_hang, sp.ton_kho,
                       dm.ten AS danh_muc, h.ten AS hang
                FROM SAN_PHAM sp
                JOIN DANH_MUC dm ON dm.id = sp.danh_muc_id
                JOIN HANG h ON h.id = sp.hang_id
                WHERE sp.nhan_hien_thi = ? AND sp.ngay_xoa IS NULL
                ORDER BY sp.ten
                """, soLuong, nhan);
    }

    // Danh sách cho admin; chiTop10 = true thì chỉ lấy 10 sản phẩm bán nhiều nhất
    public static List<Map<String, Object>> dsAdmin(boolean chiTop10) throws SQLException {
        List<Map<String, Object>> rows = Db.rows(DANH_SACH_ADMIN);
        if (chiTop10 && rows.size() > 10) {
            return new ArrayList<>(rows.subList(0, 10));
        }
        return rows;
    }

    // Gán nhãn; nhan rỗng nghĩa là bỏ nhãn
    public static boolean datNhan(int spId, String nhan) throws SQLException {
        String gia = (nhan == null || nhan.isBlank()) ? null : nhan.trim();
        if (gia != null && !NHAN.contains(gia)) {
            throw new IllegalArgumentException("Nhãn không hợp lệ");
        }
        return Db.exec("UPDATE SAN_PHAM SET nhan_hien_thi = ? WHERE id = ?", gia, spId) == 1;
    }
}
