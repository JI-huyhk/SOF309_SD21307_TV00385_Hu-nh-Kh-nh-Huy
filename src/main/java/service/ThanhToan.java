package service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.Map;
import util.Db;

// Thanh toán đơn. Khách chọn trả 100% hoặc đặt cọc 30%; phần còn lại thu khi giao hàng (nhân viên ghi nhận).
// Thanh toán giả lập qua QR chỉ ghi nhận trạng thái, không trừ tiền thật.
public final class ThanhToan {

    private static final BigDecimal TY_LE_COC = new BigDecimal("0.3");

    private ThanhToan() {
    }

    // Khách trả 100%: chỉ khi chưa thanh toán gì và đơn không bị hủy / hư hại
    public static boolean traHet(int donId, int uid) throws SQLException {
        return Db.exec("""
                UPDATE DON_HANG SET tien_da_tra = tong_tien
                WHERE id = ? AND nguoi_dat_id = ?
                  AND trang_thai_don NOT IN ('da_huy', 'hu_hai_hoan_tra')
                  AND tien_da_tra = 0
                  AND DATEDIFF(DAY, ngay_nhan_du_kien, CAST(SYSDATETIME() AS DATE)) < 5
                """, donId, uid) == 1;
    }

    // Khách đặt cọc 30% tổng tiền: chỉ khi chưa thanh toán gì
    public static boolean datCoc(int donId, int uid) throws SQLException {
        return Db.exec("""
                UPDATE DON_HANG SET tien_da_tra = ROUND(tong_tien * 0.3, 0)
                WHERE id = ? AND nguoi_dat_id = ?
                  AND trang_thai_don NOT IN ('da_huy', 'hu_hai_hoan_tra')
                  AND tien_da_tra = 0
                  AND DATEDIFF(DAY, ngay_nhan_du_kien, CAST(SYSDATETIME() AS DATE)) < 5
                """, donId, uid) == 1;
    }

    // Số tiền khách phải trả cho cách đã chọn: "coc" = 30% tổng đơn, còn lại = phần chưa trả
    public static BigDecimal soTienPhai(Map<String, Object> don, String kieu) {
        BigDecimal tong = (BigDecimal) don.get("tong_tien");
        BigDecimal daTra = (BigDecimal) don.get("tien_da_tra");
        if ("coc".equals(kieu)) {
            return tong.multiply(TY_LE_COC).setScale(0, RoundingMode.HALF_UP);
        }
        return tong.subtract(daTra).max(BigDecimal.ZERO);
    }

    public static Map<String, Object> theoMaDon(String maDon) throws SQLException {
        if (maDon == null || maDon.isBlank()) {
            return null;
        }
        return Db.one("SELECT id, ma_don, tong_tien, tien_da_tra, trang_thai_don FROM DON_HANG WHERE ma_don = ?",
                maDon.trim());
    }

    // Thanh toán giả lập qua mã QR: không cần đăng nhập, chỉ cần đúng mã đơn. Không trừ tiền thật.
    public static boolean giaLap(String maDon, String kieu) throws SQLException {
        if (maDon == null || maDon.isBlank()) {
            return false;
        }
        String ma = maDon.trim();
        if ("coc".equals(kieu)) {
            return Db.exec("""
                    UPDATE DON_HANG SET tien_da_tra = ROUND(tong_tien * 0.3, 0)
                    WHERE ma_don = ? AND trang_thai_don NOT IN ('da_huy', 'hu_hai_hoan_tra') AND tien_da_tra = 0
                      AND DATEDIFF(DAY, ngay_nhan_du_kien, CAST(SYSDATETIME() AS DATE)) < 5
                    """, ma) == 1;
        }
        return Db.exec("""
                UPDATE DON_HANG SET tien_da_tra = tong_tien
                WHERE ma_don = ? AND trang_thai_don NOT IN ('da_huy', 'hu_hai_hoan_tra') AND tien_da_tra = 0
                  AND DATEDIFF(DAY, ngay_nhan_du_kien, CAST(SYSDATETIME() AS DATE)) < 5
                """, ma) == 1;
    }

    // Nhân viên ghi nhận đã thu đủ phần còn lại khi giao hàng
    public static boolean thuDu(int donId) throws SQLException {
        return Db.exec("""
                UPDATE DON_HANG SET tien_da_tra = tong_tien
                WHERE id = ?
                  AND trang_thai_don IN ('dang_ban_giao', 'da_giao')
                  AND tien_da_tra < tong_tien
                """, donId) == 1;
    }
}
