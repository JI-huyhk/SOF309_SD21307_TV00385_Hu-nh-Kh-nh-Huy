package service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import util.Db;

// Chấm công theo ca. Mỗi ngày có ca sáng và ca chiều.
// - Nhân viên (quản lý) bấm "Ghi danh" trong giờ mở của ca, hoặc bấm "Nghỉ" để báo nghỉ.
// - Admin xem danh sách, và đổi trạng thái của từng người từng ca (kể cả khi chưa ghi danh).
// Nhân viên chỉ thao tác với ngày hôm nay.
// Xóa là xóa mềm: đặt ngay_xoa, không DELETE. Các truy vấn chỉ đọc dòng có ngay_xoa IS NULL.
// Vì UNIQUE(nguoi_dung_id, ngay, ca), ghi lại một ca đã xóa mềm thì khôi phục dòng cũ, không thêm dòng mới.
public final class ChamCong {

    public static final List<String> CA = List.of("sang", "chieu");
    // Trạng thái nhân viên gửi lên (ghi danh, nghỉ)
    public static final List<String> TRANG_THAI = List.of("co_mat", "xin_nghi", "nghi_phep", "vang_mat");
    // Trạng thái admin được chọn. xin_nghi chỉ do nhân viên gửi.
    public static final List<String> ADMIN_CHON = List.of("co_mat", "nghi_phep", "vang_mat");

    // Khung giờ ghi danh, tính cả hai đầu. Ngoài khung thì nút ghi danh không hiện.
    // Ca 1 (sáng): 07:30 - 07:50. Ca 2 (chiều): 13:00 - 13:20.
    public static final LocalTime MO_SANG = LocalTime.of(7, 30);
    public static final LocalTime DONG_SANG = LocalTime.of(7, 50);
    public static final LocalTime MO_CHIEU = LocalTime.of(13, 0);
    public static final LocalTime DONG_CHIEU = LocalTime.of(13, 20);

    private static final ZoneId MUI_GIO = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final int LY_DO_TOI_DA = 255;

    private ChamCong() {
    }

    public static LocalDate homNay() {
        return LocalDate.now(MUI_GIO);
    }

    public static LocalTime bayGio() {
        return LocalTime.now(MUI_GIO);
    }

    public static String tenCa(String ca) {
        return "chieu".equals(ca) ? "ca 2 (chiều)" : "ca 1 (sáng)";
    }

    public static LocalTime gioMo(String ca) {
        return "chieu".equals(ca) ? MO_CHIEU : MO_SANG;
    }

    public static LocalTime gioDong(String ca) {
        return "chieu".equals(ca) ? DONG_CHIEU : DONG_SANG;
    }

    // mo: đang trong khung ghi danh. chua_mo: chưa tới giờ mở. het_gio: đã qua khung ghi danh.
    public static String tinhGhiDanh(String ca, LocalTime gio) {
        if (gio.isBefore(gioMo(ca))) {
            return "chua_mo";
        }
        return gio.isAfter(gioDong(ca)) ? "het_gio" : "mo";
    }

    // Trạng thái hai ca của một ngày. Key là ca, value là dòng đã có (ca chưa có thì không có key).
    public static Map<String, Map<String, Object>> trongNgay(int uid, LocalDate ngay) throws SQLException {
        Map<String, Map<String, Object>> kq = new HashMap<>();
        for (Map<String, Object> r : Db.rows(
                "SELECT ca, trang_thai_ngay, ghi_chu FROM CHAM_CONG_NGAY "
                        + "WHERE nguoi_dung_id = ? AND ngay = ? AND ngay_xoa IS NULL",
                uid, ngay)) {
            kq.put((String) r.get("ca"), r);
        }
        return kq;
    }

    public static List<Map<String, Object>> lichSu(int uid, LocalDate tu, LocalDate den) throws SQLException {
        return Db.rows(
                "SELECT ngay, ca, trang_thai_ngay, ghi_chu FROM CHAM_CONG_NGAY "
                        + "WHERE nguoi_dung_id = ? AND ngay BETWEEN ? AND ? AND ngay_xoa IS NULL ORDER BY ngay DESC, ca",
                uid, tu, den);
    }

    // Admin: mọi quản lý đang làm việc, kèm trạng thái hai ca của ngày đã chọn
    public static List<Map<String, Object>> nhanVienTrongNgay(LocalDate ngay) throws SQLException {
        return Db.rows("""
                SELECT nd.id, nd.ho_ten, nd.vai_tro,
                       s.trang_thai_ngay AS trang_sang, s.ghi_chu AS ghi_sang,
                       c.trang_thai_ngay AS trang_chieu, c.ghi_chu AS ghi_chieu
                FROM NGUOI_DUNG nd
                LEFT JOIN CHAM_CONG_NGAY s ON s.nguoi_dung_id = nd.id AND s.ngay = ? AND s.ca = 'sang'
                        AND s.ngay_xoa IS NULL
                LEFT JOIN CHAM_CONG_NGAY c ON c.nguoi_dung_id = nd.id AND c.ngay = ? AND c.ca = 'chieu'
                        AND c.ngay_xoa IS NULL
                WHERE nd.vai_tro IN ('quan_ly', 'admin') AND nd.trang_thai = 'hoat_dong'
                ORDER BY nd.vai_tro, nd.ho_ten
                """, ngay, ngay);
    }

    // Nhân viên bấm ghi danh cho ca của hôm nay
    public static void ghiDanh(int uid, String ca) throws SQLException {
        if (ca == null || !CA.contains(ca)) {
            throw new IllegalArgumentException("Ca không hợp lệ");
        }
        String tt = tinhGhiDanh(ca, bayGio());
        if ("chua_mo".equals(tt)) {
            throw new IllegalArgumentException("Chưa tới giờ ghi danh " + tenCa(ca) + ".");
        }
        if ("het_gio".equals(tt)) {
            throw new IllegalArgumentException("Đã hết giờ ghi danh " + tenCa(ca) + ". Vui lòng báo admin.");
        }
        LocalDate ngay = homNay();
        if (coDong(uid, ngay, ca)) {
            throw new IllegalArgumentException("Bạn đã chấm " + tenCa(ca) + " hôm nay rồi");
        }
        ghiHoacKhoiPhuc(uid, ngay, ca, "co_mat", null);
    }

    // Nhân viên báo nghỉ cho ca của hôm nay. Admin sẽ xử lý vào ngày đó.
    public static void xinNghi(int uid, String ca, String lyDo) throws SQLException {
        if (ca == null || !CA.contains(ca)) {
            throw new IllegalArgumentException("Ca không hợp lệ");
        }
        String ly = lyDo == null || lyDo.isBlank() ? null : lyDo.trim();
        if (ly != null && ly.length() > LY_DO_TOI_DA) {
            throw new IllegalArgumentException("Lý do tối đa 255 ký tự");
        }
        LocalDate ngay = homNay();
        if (coDong(uid, ngay, ca)) {
            throw new IllegalArgumentException("Bạn đã chấm " + tenCa(ca) + " hôm nay rồi");
        }
        ghiHoacKhoiPhuc(uid, ngay, ca, "xin_nghi", ly);
    }

    // Admin đặt trạng thái cho một người, một ca, một ngày. Trạng thái rỗng = xóa mềm dòng (về chưa ghi danh).
    // Giữ nguyên lý do nghỉ đã có khi đổi trạng thái.
    public static void adminDat(LocalDate ngay, int uid, String ca, String trang) throws SQLException {
        if (ca == null || !CA.contains(ca)) {
            throw new IllegalArgumentException("Ca không hợp lệ");
        }
        if (trang == null || trang.isBlank()) {
            Db.exec("UPDATE CHAM_CONG_NGAY SET ngay_xoa = SYSDATETIME() "
                    + "WHERE nguoi_dung_id = ? AND ngay = ? AND ca = ? AND ngay_xoa IS NULL", uid, ngay, ca);
            return;
        }
        if (!ADMIN_CHON.contains(trang)) {
            throw new IllegalArgumentException("Trạng thái không hợp lệ");
        }
        // Dòng đã xóa mềm được khôi phục: lý do nghỉ cũ không còn ý nghĩa nên bỏ đi
        int n = Db.exec("UPDATE CHAM_CONG_NGAY SET trang_thai_ngay = ?, ngay_xoa = NULL, "
                + "ghi_chu = CASE WHEN ngay_xoa IS NULL THEN ghi_chu ELSE NULL END "
                + "WHERE nguoi_dung_id = ? AND ngay = ? AND ca = ?", trang, uid, ngay, ca);
        if (n == 0) {
            ghiHoacKhoiPhuc(uid, ngay, ca, trang, null);
        }
    }

    // Đơn xin nghỉ đang chờ admin (trạng thái xin_nghi, chưa bị xóa), cũ nhất trước
    public static List<Map<String, Object>> dsXinNghi() throws SQLException {
        return Db.rows("""
                SELECT c.id, c.ngay, c.ca, c.ghi_chu, nd.id AS nguoi_dung_id, nd.ho_ten
                FROM CHAM_CONG_NGAY c
                JOIN NGUOI_DUNG nd ON nd.id = c.nguoi_dung_id
                WHERE c.trang_thai_ngay = 'xin_nghi' AND c.ngay_xoa IS NULL
                ORDER BY c.ngay, c.ca, nd.ho_ten
                """);
    }

    // Admin duyệt đơn xin nghỉ: đồng ý thì thành nghỉ phép, từ chối thì thành vắng mặt.
    // Chỉ xử lý dòng vẫn đang là xin_nghi và chưa bị xóa.
    public static boolean duyetNghi(int id, boolean dongY) throws SQLException {
        String trang = dongY ? "nghi_phep" : "vang_mat";
        return Db.exec("UPDATE CHAM_CONG_NGAY SET trang_thai_ngay = ? "
                + "WHERE id = ? AND trang_thai_ngay = 'xin_nghi' AND ngay_xoa IS NULL", trang, id) > 0;
    }

    // Thống kê: mỗi quản lý/admin đang làm việc, đếm số ca theo từng trạng thái trong khoảng ngày.
    // Ca chưa có dòng nào (hoặc dòng đã xóa mềm) thì không được đếm.
    public static List<Map<String, Object>> thongKeNhanVien(LocalDate tu, LocalDate den) throws SQLException {
        return Db.rows("""
                SELECT nd.id, nd.ho_ten, nd.vai_tro,
                       COUNT(CASE WHEN c.trang_thai_ngay = 'co_mat' THEN 1 END) AS co_mat,
                       COUNT(CASE WHEN c.trang_thai_ngay = 'xin_nghi' THEN 1 END) AS xin_nghi,
                       COUNT(CASE WHEN c.trang_thai_ngay = 'nghi_phep' THEN 1 END) AS nghi_phep,
                       COUNT(CASE WHEN c.trang_thai_ngay = 'vang_mat' THEN 1 END) AS vang_mat,
                       COUNT(c.id) AS tong_ca
                FROM NGUOI_DUNG nd
                LEFT JOIN CHAM_CONG_NGAY c ON c.nguoi_dung_id = nd.id AND c.ngay BETWEEN ? AND ?
                        AND c.ngay_xoa IS NULL
                WHERE nd.vai_tro IN ('quan_ly', 'admin') AND nd.trang_thai = 'hoat_dong'
                GROUP BY nd.id, nd.ho_ten, nd.vai_tro
                ORDER BY nd.vai_tro, nd.ho_ten
                """, tu, den);
    }

    // Ghi một ca. Nếu đã có dòng (kể cả dòng đã xóa mềm) thì cập nhật và bỏ đánh dấu xóa,
    // vì UNIQUE(nguoi_dung_id, ngay, ca) không cho có hai dòng cho cùng một ca.
    private static void ghiHoacKhoiPhuc(int uid, LocalDate ngay, String ca, String trang, String ghiChu)
            throws SQLException {
        int n = Db.exec("UPDATE CHAM_CONG_NGAY SET trang_thai_ngay = ?, ghi_chu = ?, ngay_xoa = NULL "
                + "WHERE nguoi_dung_id = ? AND ngay = ? AND ca = ?", trang, ghiChu, uid, ngay, ca);
        if (n == 0) {
            Db.exec("INSERT INTO CHAM_CONG_NGAY (nguoi_dung_id, ngay, ca, trang_thai_ngay, ghi_chu) "
                    + "VALUES (?, ?, ?, ?, ?)", uid, ngay, ca, trang, ghiChu);
        }
    }

    private static boolean coDong(int uid, LocalDate ngay, String ca) throws SQLException {
        return Db.one("SELECT 1 AS co FROM CHAM_CONG_NGAY "
                + "WHERE nguoi_dung_id = ? AND ngay = ? AND ca = ? AND ngay_xoa IS NULL",
                uid, ngay, ca) != null;
    }
}
