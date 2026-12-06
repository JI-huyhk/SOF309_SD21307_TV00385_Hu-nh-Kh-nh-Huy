package service;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import util.Db;

// Thống kê doanh thu theo từng đơn (mỗi lần khách thanh toán giỏ hàng là một đơn), có lọc theo khoảng ngày
public final class ThongKe {

    public static final ZoneId MUI = ZoneId.of("Asia/Ho_Chi_Minh");

    private static final String DON_THONG_KE = """
            SELECT dh.id, dh.ma_don, dh.ngay_dat, dh.trang_thai_don, dh.tong_tien, dh.tien_da_tra, dh.tien_hoan, dh.coc_mat,
                   nd.ho_ten AS ten_khach
            FROM DON_HANG dh
            JOIN NGUOI_DUNG nd ON nd.id = dh.nguoi_dat_id
            WHERE dh.don_goc_id IS NULL
            ORDER BY dh.ngay_dat DESC
            """;

    private ThongKe() {
    }

    // Danh sách đơn, kèm tên trạng thái để hiển thị
    public static List<Map<String, Object>> donTheoDoanhThu() throws SQLException {
        List<Map<String, Object>> rows = Db.rows(DON_THONG_KE);
        for (Map<String, Object> r : rows) {
            r.put("trang_thai_ten", Shop.tenTrangThai((String) r.get("trang_thai_don")));
        }
        return rows;
    }

    // Chỉ giữ các đơn có ngày đặt nằm trong [tu, den] (tính theo giờ Việt Nam)
    public static List<Map<String, Object>> trongKhoang(List<Map<String, Object>> rows, LocalDate tu, LocalDate den) {
        List<Map<String, Object>> kq = new ArrayList<>();
        for (Map<String, Object> r : rows) {
            LocalDate ngay = ngayDat(r);
            if (!ngay.isBefore(tu) && !ngay.isAfter(den)) {
                kq.add(r);
            }
        }
        return kq;
    }

    // Tổng kết: doanh thu và đã thu chỉ tính các đơn không bị hủy
    public static Map<String, Object> tongKet(List<Map<String, Object>> rows) {
        int soDon = 0;
        int soHuy = 0;
        BigDecimal doanhThu = BigDecimal.ZERO;
        BigDecimal daThu = BigDecimal.ZERO;
        for (Map<String, Object> r : rows) {
            BigDecimal da = (BigDecimal) r.get("tien_da_tra");
            String tt = (String) r.get("trang_thai_don");
            if ("da_huy".equals(tt)) {
                soHuy++;
                // Hủy mà mất cọc: phần giữ lại (đã trả trừ phần hoàn) là doanh thu của cửa hàng. Hủy không mất cọc: không tính gì.
                if (Boolean.TRUE.equals(r.get("coc_mat"))) {
                    BigDecimal hoan = r.get("tien_hoan") == null ? BigDecimal.ZERO : (BigDecimal) r.get("tien_hoan");
                    BigDecimal giuLai = da.subtract(hoan);
                    doanhThu = doanhThu.add(giuLai);
                    daThu = daThu.add(giuLai);
                }
                continue;
            }
            soDon++;
            if ("het_hieu_luc".equals(tt)) {
                // Hết hiệu lực: chỉ tính phần cọc đã thu, không tính phần còn lại của đơn
                doanhThu = doanhThu.add(da);
                daThu = daThu.add(da);
                continue;
            }
            // Hàng hư đã trừ khỏi tổng đơn và phần hoàn tiền mặt đã trừ khỏi số đã thu, nên đơn tính như bình thường
            doanhThu = doanhThu.add((BigDecimal) r.get("tong_tien"));
            daThu = daThu.add(da);
        }
        return Map.of("so_don", soDon, "so_huy", soHuy, "doanh_thu", doanhThu, "da_thu", daThu);
    }

    // Doanh thu của một đơn, theo đúng quy tắc của tongKet
    public static BigDecimal doanhThuDon(Map<String, Object> r) {
        BigDecimal da = (BigDecimal) r.get("tien_da_tra");
        String tt = (String) r.get("trang_thai_don");
        if ("da_huy".equals(tt)) {
            if (!Boolean.TRUE.equals(r.get("coc_mat"))) {
                return BigDecimal.ZERO;
            }
            BigDecimal hoan = r.get("tien_hoan") == null ? BigDecimal.ZERO : (BigDecimal) r.get("tien_hoan");
            return da.subtract(hoan);
        }
        if ("het_hieu_luc".equals(tt)) {
            return da;
        }
        return (BigDecimal) r.get("tong_tien");
    }

    // Doanh thu theo từng ngày trong [tu, den], ngày không có đơn là 0. Key là dd/MM/yyyy.
    public static Map<String, BigDecimal> doanhThuTheoNgay(List<Map<String, Object>> rows, LocalDate tu, LocalDate den) {
        Map<LocalDate, BigDecimal> theo = new LinkedHashMap<>();
        for (LocalDate d = tu; !d.isAfter(den); d = d.plusDays(1)) {
            theo.put(d, BigDecimal.ZERO);
        }
        for (Map<String, Object> r : rows) {
            LocalDate ngay = ngayDat(r);
            if (theo.containsKey(ngay)) {
                theo.put(ngay, theo.get(ngay).add(doanhThuDon(r)));
            }
        }
        DateTimeFormatter dinhDang = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        Map<String, BigDecimal> kq = new LinkedHashMap<>();
        theo.forEach((ngay, tien) -> kq.put(ngay.format(dinhDang), tien));
        return kq;
    }

    // Số đơn theo tên trạng thái (dùng cho biểu đồ tròn)
    public static Map<String, Integer> soDonTheoTrangThai(List<Map<String, Object>> rows) {
        Map<String, Integer> kq = new LinkedHashMap<>();
        for (Map<String, Object> r : rows) {
            kq.merge((String) r.get("trang_thai_ten"), 1, Integer::sum);
        }
        return kq;
    }

    // Top sản phẩm bán chạy: tổng số lượng đã mua trong [tu, den].
    // Không tính đơn đã hủy, đơn hết hiệu lực (không giao được hàng) và đơn giao lại miễn phí.
    public static List<Map<String, Object>> topBanChay(LocalDate tu, LocalDate den, int soLuong) throws SQLException {
        return Db.rows("""
                SELECT TOP (?) sp.id, sp.ten, sp.don_vi, SUM(ct.so_luong) AS tong_so_luong
                FROM CHI_TIET_DON_HANG ct
                JOIN DON_HANG dh ON dh.id = ct.don_hang_id
                JOIN SAN_PHAM sp ON sp.id = ct.san_pham_id
                WHERE dh.don_goc_id IS NULL
                  AND dh.trang_thai_don NOT IN ('da_huy', 'het_hieu_luc')
                  AND dh.ngay_dat >= ? AND dh.ngay_dat < ?
                GROUP BY sp.id, sp.ten, sp.don_vi
                ORDER BY SUM(ct.so_luong) DESC
                """, soLuong,
                Timestamp.valueOf(tu.atStartOfDay()),
                Timestamp.valueOf(den.plusDays(1).atStartOfDay()));
    }

    private static LocalDate ngayDat(Map<String, Object> r) {
        java.util.Date dat = (java.util.Date) r.get("ngay_dat");
        return dat.toInstant().atZone(MUI).toLocalDate();
    }
}
