package service;

import jakarta.servlet.http.Part;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import util.Db;

// Chăm sóc khách hàng: khách gửi yêu cầu về một đơn (giao trễ, giao sai, hư hại, thiếu sản phẩm, khác),
// nhân viên xem và phản hồi.
public final class ChamSoc {

    public static final List<String> LOI = List.of("giao_tre", "giao_sai", "hu_hai", "thieu_san_pham", "khac");
    private static final List<String> DUOI_ANH = List.of(".jpg", ".jpeg", ".png", ".webp", ".gif");
    private static final long CO_TOI_DA = 5L * 1024 * 1024;

    private static final String DANH_SACH = """
            SELECT h.id, h.tieu_de, h.noi_dung_gui, h.phan_hoi_nv, h.trang_thai, h.loai_van_de,
                   h.duong_dan_anh, h.ngay_gui, h.ngay_phan_hoi, h.don_hang_id, dh.ma_don, nd.ho_ten AS ten_khach
            FROM HO_TRO_KHACH_HANG h
            JOIN NGUOI_DUNG nd ON nd.id = h.nguoi_dung_id
            LEFT JOIN DON_HANG dh ON dh.id = h.don_hang_id
            """;

    private ChamSoc() {
    }

    public static String tenLoi(String ma) {
        if (ma == null) {
            return "";
        }
        return switch (ma) {
            case "giao_tre" -> "Giao trễ";
            case "giao_sai" -> "Giao sai";
            case "hu_hai" -> "Hư hại";
            case "thieu_san_pham" -> "Thiếu sản phẩm";
            case "khac" -> "Khác";
            default -> ma;
        };
    }

    // Khách gửi yêu cầu. Giao trễ chỉ được báo khi đơn đã quá hạn 2 ngày. Khác bắt buộc có mô tả.
    public static int guiYeuCau(int uid, int donId, String loai, String moTa, Part anh) throws SQLException, IOException {
        if (!LOI.contains(loai)) {
            throw new IllegalArgumentException("Vui lòng chọn lý do");
        }
        Map<String, Object> don = Db.one(
                "SELECT ma_don, DATEDIFF(DAY, ngay_nhan_du_kien, CAST(SYSDATETIME() AS DATE)) AS tre "
                        + "FROM DON_HANG WHERE id = ? AND nguoi_dat_id = ?", donId, uid);
        if (don == null) {
            throw new IllegalArgumentException("Vui lòng chọn đơn hàng của bạn");
        }
        if ("giao_tre".equals(loai) && (Integer) don.get("tre") < QuaHan.QUA_HAN) {
            throw new IllegalArgumentException("Chỉ báo giao trễ khi đơn đã quá hạn nhận 2 ngày");
        }
        String mo = moTa == null ? "" : moTa.trim();
        if ("khac".equals(loai) && mo.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng mô tả vấn đề khi chọn Khác");
        }
        String tenAnh = luuAnh(anh);
        String noiDung = mo.isEmpty() ? tenLoi(loai) : mo;
        Map<String, Object> r = Db.one("""
                INSERT INTO HO_TRO_KHACH_HANG (nguoi_dung_id, don_hang_id, loai_van_de, tieu_de, noi_dung_gui, duong_dan_anh)
                OUTPUT INSERTED.id
                VALUES (?, ?, ?, ?, ?, ?)
                """, uid, donId, loai, tenLoi(loai) + " - " + don.get("ma_don"), noiDung, tenAnh);
        return (Integer) r.get("id");
    }

    public static List<Map<String, Object>> cuaKhach(int uid) throws SQLException {
        List<Map<String, Object>> rows = Db.rows(DANH_SACH + " WHERE h.nguoi_dung_id = ? ORDER BY h.ngay_gui DESC", uid);
        themTen(rows);
        return rows;
    }

    // Nhân viên: lọc theo trạng thái (cho_xu_ly, da_phan_hoi), rỗng thì lấy tất cả
    public static List<Map<String, Object>> danhSachNhanVien(String trangThai) throws SQLException {
        List<Map<String, Object>> rows = (trangThai == null || trangThai.isBlank())
                ? Db.rows(DANH_SACH + " ORDER BY h.ngay_gui DESC")
                : Db.rows(DANH_SACH + " WHERE h.trang_thai = ? ORDER BY h.ngay_gui DESC", trangThai);
        themTen(rows);
        return rows;
    }

    public static boolean phanHoi(int id, int nhanVienId, String noiDung) throws SQLException {
        if (noiDung == null || noiDung.isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập nội dung phản hồi");
        }
        return Db.exec("""
                UPDATE HO_TRO_KHACH_HANG
                SET phan_hoi_nv = ?, nguoi_xu_ly_id = ?, trang_thai = 'da_phan_hoi', ngay_phan_hoi = SYSDATETIME()
                WHERE id = ?
                """, noiDung.trim(), nhanVienId, id) == 1;
    }

    // Đường dẫn file ảnh của một yêu cầu, hoặc null
    public static String duongDanAnh(int id) throws SQLException {
        Map<String, Object> r = Db.one("SELECT duong_dan_anh FROM HO_TRO_KHACH_HANG WHERE id = ?", id);
        return r == null ? null : (String) r.get("duong_dan_anh");
    }

    public static Path thuMucAnh() throws IOException {
        String goc = System.getProperty("catalina.base", System.getProperty("java.io.tmpdir"));
        Path dir = Path.of(goc, "webshop-uploads");
        Files.createDirectories(dir);
        return dir;
    }

    public static Path fileAnh(String ten) throws IOException {
        return thuMucAnh().resolve(ten);
    }

    // Lưu ảnh chứng thực, trả về tên file (null nếu khách không gửi ảnh)
    public static String luuAnh(Part anh) throws IOException {
        if (anh == null || anh.getSize() == 0) {
            return null;
        }
        if (anh.getSize() > CO_TOI_DA) {
            throw new IllegalArgumentException("Ảnh tối đa 5 MB");
        }
        String ten = anh.getSubmittedFileName() == null ? "" : anh.getSubmittedFileName().toLowerCase();
        String duoi = ten.contains(".") ? ten.substring(ten.lastIndexOf('.')) : "";
        if (!DUOI_ANH.contains(duoi)) {
            throw new IllegalArgumentException("Chỉ nhận ảnh jpg, png, webp hoặc gif");
        }
        String luu = UUID.randomUUID() + duoi;
        try (InputStream in = anh.getInputStream()) {
            Files.copy(in, fileAnh(luu), StandardCopyOption.REPLACE_EXISTING);
        }
        return luu;
    }

    private static void themTen(List<Map<String, Object>> rows) {
        for (Map<String, Object> r : rows) {
            r.put("ten_loi", tenLoi((String) r.get("loai_van_de")));
            r.put("trang_thai_ten", "da_phan_hoi".equals(r.get("trang_thai")) ? "Đã phản hồi" : "Chờ xử lý");
        }
    }
}
