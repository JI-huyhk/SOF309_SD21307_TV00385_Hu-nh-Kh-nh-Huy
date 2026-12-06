package service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import util.Db;

// Tồn kho sản phẩm. Phiếu nhập kho tăng tồn; đặt hàng và giao lại trừ tồn; hủy đơn trả lại tồn.
public final class TonKho {

    private TonKho() {
    }

    // Trừ tồn của một sản phẩm. Thiếu hàng thì báo lỗi (cả giao dịch sẽ được hủy).
    public static void tru(Connection c, int spId, BigDecimal soLuong, String ten) throws SQLException {
        int n = Db.exec(c, "UPDATE SAN_PHAM SET ton_kho = ton_kho - ? WHERE id = ? AND ton_kho >= ?",
                soLuong, spId, soLuong);
        if (n != 1) {
            throw new IllegalArgumentException("Sản phẩm " + ten + " không đủ số lượng trong kho");
        }
    }

    // Trả lại tồn cho tất cả sản phẩm của một đơn
    public static void hoanTraDon(Connection c, int donId) throws SQLException {
        // Phần hàng đã hư không quay lại tồn bán được (đã nằm ở tồn hỏng)
        Db.exec(c, "UPDATE sp SET ton_kho = sp.ton_kho + ct.so_luong - ct.so_luong_hong "
                + "FROM SAN_PHAM sp JOIN CHI_TIET_DON_HANG ct ON ct.san_pham_id = sp.id "
                + "WHERE ct.don_hang_id = ?", donId);
    }
}
