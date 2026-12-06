package service;

import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import util.Db;

// Đơn quá hạn nhận hàng. Hệ thống tự đếm từ ngày nhận dự kiến:
// từ 2 ngày là quá hạn (nhân viên gọi khách), từ 5 ngày là không còn hiệu lực (tiền cọc 30% không hoàn).
public final class QuaHan {

    public static final int QUA_HAN = 2;
    public static final int HET_HIEU_LUC = 5;

    private static final String CON_HIEU_LUC =
            "dh.trang_thai_don NOT IN ('da_giao', 'da_huy', 'hu_hai_hoan_tra')";
    private static final String SO_NGAY_TRE =
            "DATEDIFF(DAY, dh.ngay_nhan_du_kien, CAST(SYSDATETIME() AS DATE))";
    private static final DateTimeFormatter DINH_DANG = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private QuaHan() {
    }

    // Tự đổi trạng thái đơn quá 5 ngày sang "het_hieu_luc" (gọi định kỳ bởi CapNhatHetHieuLuc). Trả về số đơn đổi.
    public static int capNhatHetHieuLuc() throws SQLException {
        return Db.exec("""
                UPDATE DON_HANG SET trang_thai_don = 'het_hieu_luc', coc_mat = 1
                WHERE trang_thai_don IN ('chua_duyet', 'da_duyet', 'dang_ban_giao')
                  AND DATEDIFF(DAY, ngay_nhan_du_kien, CAST(SYSDATETIME() AS DATE)) >= 5
                """);
    }

    // Đơn đã hết hiệu lực: trạng thái đã lưu là "het_hieu_luc", hoặc từ 5 ngày sau ngày nhận dự kiến
    // mà chưa giao, chưa hủy, chưa hoàn trả. Khách không thao tác được, chỉ nhân viên và admin.
    public static boolean hetHieuLuc(Map<String, Object> don) {
        Object ngay = don.get("ngay_nhan_du_kien");
        String trangThai = (String) don.get("trang_thai_don");
        if ("het_hieu_luc".equals(trangThai)) {
            return true;
        }
        if (!(ngay instanceof Date)) {
            return false;
        }
        if (List.of("da_giao", "da_huy", "hu_hai_hoan_tra").contains(trangThai)) {
            return false;
        }
        long tre = java.time.temporal.ChronoUnit.DAYS.between(((Date) ngay).toLocalDate(), LocalDate.now());
        return tre >= HET_HIEU_LUC;
    }

    // Mục cho nhân viên: "qua_han" (2 đến 3 ngày) hoặc "khong_hieu_luc" (từ 5 ngày). Trả về mã đơn.
    public static List<Integer> donIdTheoMuc(String muc) throws SQLException {
        String dieuKien = "khong_hieu_luc".equals(muc)
                ? SO_NGAY_TRE + " >= " + HET_HIEU_LUC
                : SO_NGAY_TRE + " >= " + QUA_HAN + " AND " + SO_NGAY_TRE + " < " + HET_HIEU_LUC;
        List<Map<String, Object>> rows = Db.rows(
                "SELECT dh.id FROM DON_HANG dh WHERE " + CON_HIEU_LUC + " AND " + dieuKien
                        + " ORDER BY dh.ngay_nhan_du_kien");
        return rows.stream().map(r -> (Integer) r.get("id")).toList();
    }

    // Đơn của khách đã quá hạn từ 2 ngày, kèm số ngày trễ để hiện thông báo
    public static List<Map<String, Object>> cuaKhachQuaHan(int uid) throws SQLException {
        return Db.rows(
                "SELECT dh.id, dh.ma_don, dh.trang_thai_don, " + SO_NGAY_TRE + " AS so_ngay_tre "
                        + "FROM DON_HANG dh WHERE dh.nguoi_dat_id = ? AND " + CON_HIEU_LUC
                        + " AND " + SO_NGAY_TRE + " >= " + QUA_HAN
                        + " ORDER BY dh.ngay_nhan_du_kien",
                uid);
    }

    // Nhân viên dời ngày nhận sau khi thương lượng với khách. Ngày mới phải từ 5 đến 30 ngày kể từ hôm nay.
    // Dời ngày làm đếm quá hạn tính lại từ ngày mới, và ghi chú nội bộ lại thay đổi.
    public static void doiNgayNhan(int donId, int nhanVienId, LocalDate ngayMoi) throws SQLException {
        Map<String, Object> don = Db.one("SELECT ngay_nhan_du_kien, trang_thai_don, so_lan_doi_ngay FROM DON_HANG WHERE id = ?", donId);
        if (don == null) {
            throw new IllegalArgumentException("Không tìm thấy đơn hàng");
        }
        String trangThai = (String) don.get("trang_thai_don");
        if (List.of("da_giao", "da_huy", "hu_hai_hoan_tra").contains(trangThai)) {
            throw new IllegalArgumentException("Đơn này không thể dời ngày nhận");
        }
        LocalDate hom = LocalDate.now();
        if (ngayMoi.isBefore(hom.plusDays(5)) || ngayMoi.isAfter(hom.plusDays(30))) {
            throw new IllegalArgumentException("Ngày nhận mới phải từ 5 đến 30 ngày kể từ hôm nay");
        }
        if (((Number) don.get("so_lan_doi_ngay")).intValue() >= 1) {
            throw new IllegalArgumentException("Đơn này đã dời ngày nhận 1 lần, không dời thêm được");
        }
        LocalDate cu = ((Date) don.get("ngay_nhan_du_kien")).toLocalDate();
        // Đơn đã hết hiệu lực được dời ngày thì quay về "Chờ duyệt", và không còn bị mất cọc
        boolean hoiPhuc = "het_hieu_luc".equals(trangThai);
        String trangMoi = hoiPhuc ? "chua_duyet" : trangThai;
        Db.exec("UPDATE DON_HANG SET ngay_nhan_du_kien = ?, trang_thai_don = ?, so_lan_doi_ngay = so_lan_doi_ngay + 1, "
                + "coc_mat = CASE WHEN ? = 1 THEN 0 ELSE coc_mat END WHERE id = ?",
                Date.valueOf(ngayMoi), trangMoi, hoiPhuc ? 1 : 0, donId);
        Shop.themGhiChu(donId, nhanVienId,
                "Dời ngày nhận từ " + cu.format(DINH_DANG) + " sang " + ngayMoi.format(DINH_DANG));
    }
}
