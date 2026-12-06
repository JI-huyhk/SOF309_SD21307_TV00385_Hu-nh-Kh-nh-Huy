package service;

import java.sql.SQLException;
import java.util.List;
import util.Db;

// Kho chỉ là một cột mã, không có bảng kho. Chỉ có 4 mã hợp lệ.
// Đơn hàng: mỗi đơn có một kho chịu trách nhiệm, phải chọn trước khi duyệt.
// Phiếu nhập: có kho nhận hàng, nhân viên chọn khi lập phiếu.
public final class Kho {

    public static final List<String> MA = List.of("17", "12", "28", "39");

    private Kho() {
    }

    // Trả về mã đã cắt khoảng trắng. Mã rỗng hoặc sai thì báo lỗi.
    public static String kiemTra(String ma) {
        if (ma == null || ma.isBlank()) {
            throw new IllegalArgumentException("Chọn kho");
        }
        String m = ma.trim();
        if (!MA.contains(m)) {
            throw new IllegalArgumentException("Mã kho không hợp lệ");
        }
        return m;
    }

    // Đặt kho chịu trách nhiệm cho một đơn
    public static void datChoDon(int donId, String ma) throws SQLException {
        String m = kiemTra(ma);
        int n = Db.exec("UPDATE DON_HANG SET kho_phu_trach = ? WHERE id = ?", m, donId);
        if (n == 0) {
            throw new IllegalArgumentException("Không tìm thấy đơn hàng");
        }
    }
}
