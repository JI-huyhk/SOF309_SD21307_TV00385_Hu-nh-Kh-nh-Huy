package service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import util.Db;

// Chuyển trạng thái đơn theo menu của nhân viên (chỉ tiến lên, không lùi), và ghi nhận hàng hư theo từng dòng.
// Trạng thái hiển thị gồm: chờ duyệt, đã duyệt, đang giao, đã giao, đã hủy (hủy làm ở chức năng riêng),
// và hư hại / hoàn trả.
public final class TrangThaiDon {

    // Thứ tự tiến của đơn: chờ duyệt -> đã duyệt (gồm cả chuẩn bị hàng) -> đang bàn giao -> đã giao
    private static final Map<String, Integer> THU_TU = Map.of(
            "chua_duyet", 1, "da_duyet", 2, "dang_ban_giao", 3, "da_giao", 4);

    // Các trạng thái nhân viên được chọn trong menu
    private static final List<String> MUC_CHON = List.of("da_duyet", "dang_ban_giao", "da_giao");

    private static final int DO_DAI_GHI_CHU = 1000;

    private TrangThaiDon() {
    }

    // Các trạng thái nhân viên có thể chuyển tới từ trạng thái hiện tại
    public static List<Map<String, String>> luaChon(String hienTai) {
        List<Map<String, String>> ds = new ArrayList<>();
        Integer r = THU_TU.get(hienTai);
        if (r == null) {
            return ds;
        }
        for (String ma : MUC_CHON) {
            if (THU_TU.get(ma) > r) {
                ds.add(Map.of("ma", ma, "ten", Shop.tenTrangThai(ma)));
            }
        }
        return ds;
    }

    public static boolean chuyenDen(int donId, int nhanVienId, String dich) throws SQLException {
        if (!MUC_CHON.contains(dich)) {
            throw new IllegalArgumentException("Trạng thái không hợp lệ");
        }
        Map<String, Object> don = Db.one("SELECT trang_thai_don, tien_da_tra FROM DON_HANG WHERE id = ?", donId);
        if (don == null) {
            throw new IllegalArgumentException("Không tìm thấy đơn hàng");
        }
        String hienTai = (String) don.get("trang_thai_don");
        if ("chua_duyet".equals(hienTai) && ((BigDecimal) don.get("tien_da_tra")).signum() == 0) {
            throw new IllegalArgumentException("Khách chưa đặt cọc, chưa thể duyệt đơn");
        }
        Integer r = THU_TU.get(hienTai);
        if (r == null || THU_TU.get(dich) <= r) {
            throw new IllegalArgumentException("Không thể chuyển sang trạng thái này");
        }
        return Db.exec("""
                UPDATE DON_HANG SET trang_thai_don = ?,
                    nguoi_duyet_id = COALESCE(nguoi_duyet_id, ?),
                    ngay_giao_thuc_te = CASE WHEN ? = 'da_giao' THEN SYSDATETIME() ELSE ngay_giao_thuc_te END
                WHERE id = ? AND trang_thai_don = ?
                """, dich, nhanVienId, dich, donId, hienTai) == 1;
    }

    // Ghi nhận hàng hư theo từng dòng sản phẩm (slHong: mã dòng đơn -> số lượng hư thêm lần này).
    // Tiền hàng hư trừ vào tổng đơn. Nếu khách đã trả nhiều hơn tổng đơn mới thì hoàn phần chênh bằng tiền mặt.
    // Hàng hư đưa vào "tồn hỏng", không tính vào tồn bán được. Khi cả đơn hỏng hết thì đơn chuyển sang hư hại / hoàn trả.
    public static boolean huHaiTheoDong(int donId, int nhanVienId, Map<Integer, BigDecimal> slHong,
                                        String lyDo, String tenAnh) throws SQLException {
        if (lyDo == null || lyDo.isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập lý do hư hại");
        }
        if (lyDo.trim().length() > 500) {
            throw new IllegalArgumentException("Lý do tối đa 500 ký tự");
        }
        if (tenAnh == null) {
            throw new IllegalArgumentException("Vui lòng đính kèm ảnh chứng minh hàng hư");
        }
        return Db.tx(c -> {
            Map<String, Object> don = Db.one(c, "SELECT trang_thai_don, tong_tien, tien_da_tra FROM DON_HANG WHERE id = ?", donId);
            if (don == null) {
                throw new IllegalArgumentException("Không tìm thấy đơn hàng");
            }
            String tt = (String) don.get("trang_thai_don");
            if (!"dang_ban_giao".equals(tt) && !"da_giao".equals(tt)) {
                throw new IllegalArgumentException("Chỉ ghi nhận hư hại khi đơn đang bàn giao hoặc đã giao");
            }
            // Khóa cọc gốc trước khi tổng đơn thay đổi
            Db.exec(c, "UPDATE DON_HANG SET coc_goc = COALESCE(coc_goc, ROUND(tong_tien * 0.3, 0)) WHERE id = ?", donId);

            List<Map<String, Object>> dong = Db.rows(c, """
                    SELECT ct.id, ct.san_pham_id, ct.so_luong, ct.so_luong_hong, ct.don_gia,
                           COALESCE(ct.thue_suat, sp.thue_suat) AS thue_suat, sp.ten
                    FROM CHI_TIET_DON_HANG ct
                    JOIN SAN_PHAM sp ON sp.id = ct.san_pham_id
                    WHERE ct.don_hang_id = ?
                    """, donId);

            BigDecimal tienHang = BigDecimal.ZERO;
            BigDecimal thueHang = BigDecimal.ZERO;
            StringBuilder mo = new StringBuilder();
            for (Map<String, Object> d : dong) {
                int ctId = (Integer) d.get("id");
                BigDecimal them = slHong.getOrDefault(ctId, BigDecimal.ZERO);
                if (them.signum() < 0) {
                    throw new IllegalArgumentException("Số lượng hư không hợp lệ");
                }
                if (them.signum() == 0) {
                    continue;
                }
                BigDecimal soLuong = (BigDecimal) d.get("so_luong");
                BigDecimal daHong = (BigDecimal) d.get("so_luong_hong");
                String ten = (String) d.get("ten");
                if (daHong.add(them).compareTo(soLuong) > 0) {
                    throw new IllegalArgumentException("Số lượng hư của " + ten + " vượt quá số đã mua");
                }
                BigDecimal tien = them.multiply((BigDecimal) d.get("don_gia")).setScale(0, RoundingMode.HALF_UP);
                // Thuế nằm trong giá (giá đã gồm thuế): tách phần thuế ra để ghi nhận
                int thueSuat = (Integer) d.get("thue_suat");
                BigDecimal thue = tien.multiply(BigDecimal.valueOf(thueSuat))
                        .divide(BigDecimal.valueOf(100 + thueSuat), 0, RoundingMode.HALF_UP);

                Db.exec(c, "UPDATE CHI_TIET_DON_HANG SET so_luong_hong = so_luong_hong + ? WHERE id = ?", them, ctId);
                Db.exec(c, "UPDATE SAN_PHAM SET ton_hong = ton_hong + ? WHERE id = ?", them, d.get("san_pham_id"));

                tienHang = tienHang.add(tien);
                thueHang = thueHang.add(thue);
                if (mo.length() > 0) {
                    mo.append("; ");
                }
                mo.append(ten).append(" x").append(them.stripTrailingZeros().toPlainString());
            }
            if (tienHang.signum() == 0) {
                throw new IllegalArgumentException("Vui lòng nhập số lượng hàng hư");
            }

            // Hàng hư trừ vào tổng đơn. Khách đã trả nhiều hơn tổng mới thì hoàn phần chênh.
            BigDecimal tongMoi = ((BigDecimal) don.get("tong_tien")).subtract(tienHang).max(BigDecimal.ZERO);
            BigDecimal daTra = (BigDecimal) don.get("tien_da_tra");
            BigDecimal hoanMat = daTra.subtract(tongMoi).max(BigDecimal.ZERO);
            BigDecimal daTraMoi = daTra.subtract(hoanMat);
            Db.exec(c, "UPDATE DON_HANG SET tong_tien = ?, tien_da_tra = ?, tien_hoan = COALESCE(tien_hoan, 0) + ? WHERE id = ?",
                    tongMoi, daTraMoi, hoanMat, donId);
            if (hoanMat.signum() > 0) {
                Db.exec(c, "INSERT INTO HOAN_TIEN (don_hang_id, so_tien, ly_do, nguoi_thuc_hien_id) VALUES (?, ?, ?, ?)",
                        donId, hoanMat, lyDo.trim(), nhanVienId);
            }

            // Cả đơn đều hỏng thì chuyển sang hư hại / hoàn trả
            Map<String, Object> con = Db.one(c,
                    "SELECT COUNT(*) AS con FROM CHI_TIET_DON_HANG WHERE don_hang_id = ? AND so_luong_hong < so_luong", donId);
            if (((Number) con.get("con")).intValue() == 0) {
                Db.exec(c, "UPDATE DON_HANG SET trang_thai_don = 'hu_hai_hoan_tra', nguoi_duyet_id = COALESCE(nguoi_duyet_id, ?) WHERE id = ?",
                        nhanVienId, donId);
            }

            String noiDung = "Hàng hư: " + mo + " (tiền hàng " + tienHang.toPlainString() + " đ, gồm thuế "
                    + thueHang.toPlainString() + " đ). Hoàn tiền mặt: " + hoanMat.toPlainString()
                    + " đ. Lý do: " + lyDo.trim() + ". Ảnh: " + tenAnh;
            if (noiDung.length() > DO_DAI_GHI_CHU) {
                noiDung = noiDung.substring(0, DO_DAI_GHI_CHU);
            }
            Db.exec(c, "INSERT INTO GHI_CHU_NOI_BO (don_hang_id, nguoi_viet_id, noi_dung) VALUES (?, ?, ?)",
                    donId, nhanVienId, noiDung);
            return true;
        });
    }
}
