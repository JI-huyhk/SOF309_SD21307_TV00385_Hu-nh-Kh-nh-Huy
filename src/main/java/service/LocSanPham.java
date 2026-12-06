package service;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import util.Db;

// Lọc và sắp xếp sản phẩm ở trang home: theo nhãn (sale, hot, bán chạy), khoảng giá, và thứ tự sắp xếp.
public final class LocSanPham {

    public static final int TOI_DA = 42;

    private static final List<String> SAP_XEP = List.of("ten_asc", "ten_desc", "gia_asc", "gia_desc");

    private LocSanPham() {
    }

    // nhan: danh sách nhãn đã chọn (rỗng = tất cả). giaTu/giaDen: null = không giới hạn.
    public static List<Map<String, Object>> tim(List<String> nhan, String sapXep,
                                                BigDecimal giaTu, BigDecimal giaDen) throws SQLException {
        List<Object> tham = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
                SELECT TOP (?) sp.id, sp.ten, sp.don_vi, sp.gia_tren_don_vi AS gia, sp.con_hang, sp.ton_kho,
                       sp.nhan_hien_thi, dm.ten AS danh_muc, h.ten AS hang
                FROM SAN_PHAM sp
                JOIN DANH_MUC dm ON dm.id = sp.danh_muc_id
                JOIN HANG h ON h.id = sp.hang_id
                WHERE 1 = 1 AND sp.ngay_xoa IS NULL
                """);
        tham.add(TOI_DA);

        List<String> nhanHopLe = nhan == null ? List.of() : nhan.stream()
                .filter(NhanSanPham.NHAN::contains).distinct().toList();
        if (!nhanHopLe.isEmpty()) {
            sql.append(" AND sp.nhan_hien_thi IN (")
                    .append(String.join(", ", java.util.Collections.nCopies(nhanHopLe.size(), "?")))
                    .append(")");
            tham.addAll(nhanHopLe);
        }
        if (giaTu != null) {
            sql.append(" AND sp.gia_tren_don_vi >= ?");
            tham.add(giaTu);
        }
        if (giaDen != null) {
            sql.append(" AND sp.gia_tren_don_vi <= ?");
            tham.add(giaDen);
        }

        String sx = sapXep != null && SAP_XEP.contains(sapXep) ? sapXep : "ten_asc";
        sql.append(switch (sx) {
            case "ten_desc" -> " ORDER BY sp.ten DESC";
            case "gia_asc" -> " ORDER BY sp.gia_tren_don_vi ASC, sp.ten";
            case "gia_desc" -> " ORDER BY sp.gia_tren_don_vi DESC, sp.ten";
            default -> " ORDER BY sp.ten ASC";
        });
        return Db.rows(sql.toString(), tham.toArray());
    }

    // Khoảng giá nhỏ nhất và lớn nhất của mọi sản phẩm, để đặt giới hạn cho thanh trượt
    public static Map<String, Object> khoangGia() throws SQLException {
        Map<String, Object> r = Db.one("SELECT MIN(gia_tren_don_vi) AS min_gia, MAX(gia_tren_don_vi) AS max_gia FROM SAN_PHAM WHERE ngay_xoa IS NULL");
        if (r == null || r.get("min_gia") == null) {
            return Map.of("min_gia", BigDecimal.ZERO, "max_gia", BigDecimal.ZERO);
        }
        return r;
    }
}
