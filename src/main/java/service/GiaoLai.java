package service;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import util.Db;

// Giao lại cho khách: nhân viên tạo đơn mới với cùng sản phẩm và giá, miễn phí vận chuyển,
// khách không trả thêm tiền. Đơn mới có don_goc_id trỏ về đơn gốc, nên không tính vào doanh thu.
public final class GiaoLai {

    private static final List<String> TRANG_THAI_CHO_PHEP = List.of("da_giao", "hu_hai_hoan_tra");

    private GiaoLai() {
    }

    public static boolean coDonGiaoLai(int donGocId) throws SQLException {
        return Db.one("SELECT 1 AS co FROM DON_HANG WHERE don_goc_id = ?", donGocId) != null;
    }

    // Trả về id đơn giao lại mới
    public static int taoDon(int donGocId, int nhanVienId, LocalDate ngayNhan) throws SQLException {
        LocalDate hom = LocalDate.now();
        if (ngayNhan == null || ngayNhan.isBefore(hom.plusDays(5)) || ngayNhan.isAfter(hom.plusDays(30))) {
            throw new IllegalArgumentException("Ngày nhận phải từ 5 đến 30 ngày kể từ hôm nay");
        }
        return Db.tx(c -> {
            Map<String, Object> g = Db.one(c, "SELECT * FROM DON_HANG WHERE id = ?", donGocId);
            if (g == null) {
                throw new IllegalArgumentException("Không tìm thấy đơn gốc");
            }
            if (!TRANG_THAI_CHO_PHEP.contains((String) g.get("trang_thai_don"))) {
                throw new IllegalArgumentException("Chỉ giao lại cho đơn đã giao hoặc đơn có hư hại");
            }
            if (Db.one(c, "SELECT 1 AS co FROM DON_HANG WHERE don_goc_id = ?", donGocId) != null) {
                throw new IllegalArgumentException("Đơn này đã có đơn giao lại");
            }
            String hinhThuc = (String) g.get("hinh_thuc_giao");
            boolean cuaHang = "cua_hang_giao".equals(hinhThuc);
            String maDon = "GL" + UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase();

            Map<String, Object> moi = Db.one(c, """
                    INSERT INTO DON_HANG (ma_don, nguoi_dat_id, nguoi_duyet_id, ngay_dat, ngay_nhan_du_kien,
                        hinh_thuc_giao, bien_so, ten_tai_xe, sdt_tai_xe, loai_xe, khoang_cach_km, khoi_luong_kg,
                        phi_van_chuyen, trang_thai_don, tien_da_tra, tong_tien, don_goc_id)
                    OUTPUT INSERTED.id
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'da_duyet', 0, 0, ?)
                    """, maDon, g.get("nguoi_dat_id"), nhanVienId, Timestamp.valueOf(LocalDateTime.now()),
                    Date.valueOf(ngayNhan), hinhThuc, g.get("bien_so"), g.get("ten_tai_xe"), g.get("sdt_tai_xe"),
                    g.get("loai_xe"), g.get("khoang_cach_km"), g.get("khoi_luong_kg"),
                    cuaHang ? BigDecimal.ZERO : null, donGocId);
            int id = (Integer) moi.get("id");

            // Nếu đơn gốc có hàng hư thì chỉ giao lại phần hàng hư; không có thì giao lại cả đơn như trước
            boolean coHong = Db.one(c, "SELECT 1 AS co FROM CHI_TIET_DON_HANG WHERE don_hang_id = ? AND so_luong_hong > 0", donGocId) != null;
            String slGiao = coHong ? "ct.so_luong_hong" : "ct.so_luong";
            String dkHong = coHong ? " AND ct.so_luong_hong > 0" : "";

            // Giao lại là gửi hàng lần nữa, nên trừ tồn kho như một đơn mới
            for (Map<String, Object> ct : Db.rows(c, "SELECT ct.san_pham_id, " + slGiao + " AS so_luong, sp.ten "
                    + "FROM CHI_TIET_DON_HANG ct JOIN SAN_PHAM sp ON sp.id = ct.san_pham_id WHERE ct.don_hang_id = ?" + dkHong, donGocId)) {
                TonKho.tru(c, (Integer) ct.get("san_pham_id"), (BigDecimal) ct.get("so_luong"), (String) ct.get("ten"));
            }
            // Sao chép sản phẩm với giá đã chốt ở đơn gốc
            Db.exec(c, "INSERT INTO CHI_TIET_DON_HANG (don_hang_id, san_pham_id, so_luong, don_gia) "
                    + "SELECT ?, ct.san_pham_id, " + slGiao + ", ct.don_gia FROM CHI_TIET_DON_HANG ct WHERE ct.don_hang_id = ?" + dkHong,
                    id, donGocId);
            Db.exec(c, "UPDATE DON_HANG SET tong_tien = "
                    + "(SELECT COALESCE(ROUND(SUM(so_luong * don_gia), 0), 0) FROM CHI_TIET_DON_HANG WHERE don_hang_id = ?) "
                    + "WHERE id = ?", id, id);
            Db.exec(c, "UPDATE DON_HANG SET tien_da_tra = tong_tien WHERE id = ?", id);

            Db.exec(c, "INSERT INTO GHI_CHU_NOI_BO (don_hang_id, nguoi_viet_id, noi_dung) VALUES (?, ?, ?)",
                    id, nhanVienId, "Đơn giao lại cho khách hàng (miễn phí), thay cho đơn " + g.get("ma_don"));
            Db.exec(c, "INSERT INTO GHI_CHU_NOI_BO (don_hang_id, nguoi_viet_id, noi_dung) VALUES (?, ?, ?)",
                    donGocId, nhanVienId, "Đã tạo đơn giao lại miễn phí " + maDon);
            return id;
        });
    }
}
