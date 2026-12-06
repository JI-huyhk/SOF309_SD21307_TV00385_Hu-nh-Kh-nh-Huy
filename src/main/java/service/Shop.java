package service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import util.Db;

// Nghiệp vụ mua bán: sản phẩm, giỏ hàng, đặt đơn, xử lý đơn, ghi chú, tồn kho.
public final class Shop {

    private static final List<String> LOAI_XE = List.of("xe_may", "xe_ba_gac", "xe_tai");
    private static final List<String> LOAI_HUY = List.of("khach_yeu_cau", "khong_lien_lac", "kho_het_hang", "doi_ngay");

    private static final String SP = """
            SELECT sp.id, sp.ten, sp.mo_ta, sp.don_vi, sp.gia_tren_don_vi AS gia, sp.con_hang, sp.ton_kho,
                   dm.ten AS danh_muc, h.ten AS hang
            FROM SAN_PHAM sp
            JOIN DANH_MUC dm ON dm.id = sp.danh_muc_id
            JOIN HANG h ON h.id = sp.hang_id
            WHERE sp.ngay_xoa IS NULL
            """;

    private static final String DON = """
            SELECT dh.*, v.trang_thai_thanh_toan, nd.ho_ten AS ten_khach
            FROM DON_HANG dh
            JOIN V_DON_HANG_THANH_TOAN v ON v.don_hang_id = dh.id
            JOIN NGUOI_DUNG nd ON nd.id = dh.nguoi_dat_id
            """;

    private static final String GIO = """
            SELECT g.san_pham_id, sp.ten, sp.don_vi, sp.gia_tren_don_vi AS gia, sp.con_hang, sp.ton_kho,
                   g.so_luong, ROUND(g.so_luong * sp.gia_tren_don_vi, 0) AS thanh_tien
            FROM GIO_HANG_CHI_TIET g
            JOIN SAN_PHAM sp ON sp.id = g.san_pham_id
            WHERE g.nguoi_dung_id = ? AND g.ngay_xoa IS NULL AND sp.ngay_xoa IS NULL
            ORDER BY sp.ten
            """;

    private Shop() {
    }

    // ---------- Sản phẩm ----------

    public static List<Map<String, Object>> timSanPham(String tuKhoa) throws SQLException {
        if (tuKhoa == null || tuKhoa.isBlank()) {
            return Db.rows(SP + " ORDER BY sp.ten");
        }
        return Db.rows(SP + " AND sp.ten LIKE ? ORDER BY sp.ten", "%" + tuKhoa.trim() + "%");
    }

    // Trang chủ: tối đa soLuong sản phẩm (42), lấy trực tiếp từ CSDL
    public static List<Map<String, Object>> sanPhamTrangChu(int soLuong) throws SQLException {
        return Db.rows("""
                SELECT TOP (?) sp.id, sp.ten, sp.mo_ta, sp.don_vi, sp.gia_tren_don_vi AS gia, sp.con_hang, sp.ton_kho,
                       dm.ten AS danh_muc, h.ten AS hang
                FROM SAN_PHAM sp
                JOIN DANH_MUC dm ON dm.id = sp.danh_muc_id
                JOIN HANG h ON h.id = sp.hang_id
                WHERE sp.ngay_xoa IS NULL
                ORDER BY sp.ten
                """, soLuong);
    }

    public static Map<String, Object> sanPham(int id) throws SQLException {
        return Db.one(SP + " AND sp.id = ?", id);
    }

    public static List<Map<String, Object>> thuocTinh(int spId) throws SQLException {
        return Db.rows("SELECT ten_thuoc_tinh, gia_tri FROM THUOC_TINH_SAN_PHAM WHERE san_pham_id = ? ORDER BY ten_thuoc_tinh",
                spId);
    }

    // Bán chạy: tổng số lượng đã bán, không tính đơn đã hủy
    public static List<Map<String, Object>> banChay(int soLuong) throws SQLException {
        return Db.rows("""
                SELECT TOP (?) sp.id, sp.ten, sp.don_vi, sp.gia_tren_don_vi AS gia, sp.con_hang, sp.ton_kho,
                       dm.ten AS danh_muc, h.ten AS hang, SUM(ct.so_luong) AS da_ban
                FROM CHI_TIET_DON_HANG ct
                JOIN DON_HANG dh ON dh.id = ct.don_hang_id AND dh.trang_thai_don <> 'da_huy'
                JOIN SAN_PHAM sp ON sp.id = ct.san_pham_id
                JOIN DANH_MUC dm ON dm.id = sp.danh_muc_id
                JOIN HANG h ON h.id = sp.hang_id
                WHERE sp.ngay_xoa IS NULL
                GROUP BY sp.id, sp.ten, sp.don_vi, sp.gia_tren_don_vi, sp.con_hang, sp.ton_kho, dm.ten, h.ten
                ORDER BY da_ban DESC
                """, soLuong);
    }

    // Hàng mới (hot): thêm trong 30 ngày gần đây
    public static List<Map<String, Object>> hangMoi(int soLuong) throws SQLException {
        return Db.rows("""
                SELECT TOP (?) sp.id, sp.ten, sp.don_vi, sp.gia_tren_don_vi AS gia, sp.con_hang, sp.ton_kho,
                       dm.ten AS danh_muc, h.ten AS hang
                FROM SAN_PHAM sp
                JOIN DANH_MUC dm ON dm.id = sp.danh_muc_id
                JOIN HANG h ON h.id = sp.hang_id
                WHERE sp.ngay_tao >= DATEADD(DAY, -30, SYSDATETIME()) AND sp.ngay_xoa IS NULL
                ORDER BY sp.ngay_tao DESC
                """, soLuong);
    }

    public static boolean datConHang(int spId, boolean conHang) throws SQLException {
        return Db.exec("UPDATE SAN_PHAM SET con_hang = ? WHERE id = ?", conHang, spId) == 1;
    }

    // ---------- Giỏ hàng (chỉ khách đã đăng nhập) ----------

    public static List<Map<String, Object>> gioHang(int uid) throws SQLException {
        return Db.rows(GIO, uid);
    }

    public static BigDecimal tongHang(List<Map<String, Object>> gio) {
        BigDecimal t = BigDecimal.ZERO;
        for (Map<String, Object> r : gio) {
            t = t.add((BigDecimal) r.get("thanh_tien"));
        }
        return t;
    }

    // Tổng số lượng theo từng đơn vị (không cộng chung cuộn, mét, cái)
    public static Map<String, BigDecimal> tongSoLuong(List<Map<String, Object>> gio) {
        Map<String, BigDecimal> t = new TreeMap<>();
        for (Map<String, Object> r : gio) {
            t.merge((String) r.get("don_vi"), (BigDecimal) r.get("so_luong"), BigDecimal::add);
        }
        return t;
    }

    public static void themGio(int uid, int spId, BigDecimal soLuong) throws SQLException {
        Db.tx(c -> {
            Map<String, Object> sp = Db.one(c, SP + " AND sp.id = ?", spId);
            if (sp == null || !(Boolean) sp.get("con_hang")) {
                throw new IllegalArgumentException("Sản phẩm đã hết hàng hoặc không tồn tại");
            }
            kiemSoLuong(soLuong, (String) sp.get("don_vi"));
            Map<String, Object> dang = Db.one(c,
                    "SELECT so_luong FROM GIO_HANG_CHI_TIET WHERE nguoi_dung_id = ? AND san_pham_id = ? AND ngay_xoa IS NULL",
                    uid, spId);
            BigDecimal daCo = dang == null ? BigDecimal.ZERO : (BigDecimal) dang.get("so_luong");
            kiemTonKho(daCo.add(soLuong), sp);
            // Dòng đã xóa mềm được dùng lại: đặt lại số lượng và bỏ dấu xóa
            int sua = Db.exec(c,
                    "UPDATE GIO_HANG_CHI_TIET SET so_luong = CASE WHEN ngay_xoa IS NULL THEN so_luong + ? ELSE ? END, "
                    + "ngay_xoa = NULL WHERE nguoi_dung_id = ? AND san_pham_id = ?",
                    soLuong, soLuong, uid, spId);
            if (sua == 0) {
                Db.exec(c, "INSERT INTO GIO_HANG_CHI_TIET (nguoi_dung_id, san_pham_id, so_luong) VALUES (?, ?, ?)",
                        uid, spId, soLuong);
            }
            return null;
        });
    }

    // Số lượng <= 0 thì xóa khỏi giỏ
    public static void capNhatGio(int uid, int spId, BigDecimal soLuong) throws SQLException {
        if (soLuong == null || soLuong.signum() <= 0) {
            xoaGio(uid, spId);
            return;
        }
        Db.tx(c -> {
            Map<String, Object> sp = Db.one(c, SP + " AND sp.id = ?", spId);
            if (sp == null) {
                throw new IllegalArgumentException("Sản phẩm không tồn tại");
            }
            kiemSoLuong(soLuong, (String) sp.get("don_vi"));
            kiemTonKho(soLuong, sp);
            Db.exec(c, "UPDATE GIO_HANG_CHI_TIET SET so_luong = ? WHERE nguoi_dung_id = ? AND san_pham_id = ? AND ngay_xoa IS NULL",
                    soLuong, uid, spId);
            return null;
        });
    }

    public static void xoaGio(int uid, int spId) throws SQLException {
        Db.exec("UPDATE GIO_HANG_CHI_TIET SET ngay_xoa = SYSDATETIME() WHERE nguoi_dung_id = ? AND san_pham_id = ? AND ngay_xoa IS NULL", uid, spId);
    }

    // Số lượng trong giỏ không được vượt tồn kho hiện có
    private static void kiemTonKho(BigDecimal tong, Map<String, Object> sp) {
        BigDecimal tonKho = (BigDecimal) sp.get("ton_kho");
        if (tonKho == null || tong.compareTo(tonKho) > 0) {
            String con = tonKho == null ? "0" : tonKho.stripTrailingZeros().toPlainString();
            throw new IllegalArgumentException("Số lượng vượt quá tồn kho hiện có (còn " + con + " " + sp.get("don_vi") + ")");
        }
    }

    private static void kiemSoLuong(BigDecimal soLuong, String donVi) {
        if (soLuong == null || soLuong.signum() <= 0) {
            throw new IllegalArgumentException("Số lượng phải lớn hơn 0");
        }
        if (!"m".equals(donVi) && soLuong.stripTrailingZeros().scale() > 0) {
            throw new IllegalArgumentException("Sản phẩm này mua theo số nguyên");
        }
    }

    // ---------- Đặt hàng (chỉ khách đã đăng nhập) ----------

    // Phí theo bảng phí; trả về null nếu không có bậc phù hợp
    private static BigDecimal phiVanChuyen(Connection c, String loaiXe, BigDecimal km, BigDecimal kg)
            throws SQLException {
        Map<String, Object> r = Db.one(c, """
                SELECT TOP 1 phi FROM BANG_PHI_VAN_CHUYEN
                WHERE loai_xe = ? AND ? >= bac_km_tu AND ? < bac_km_den
                  AND ? >= bac_kg_tu AND ? < bac_kg_den
                ORDER BY phi
                """, loaiXe, km, km, kg, kg);
        return r == null ? null : (BigDecimal) r.get("phi");
    }

    // Tạo đơn từ giỏ hàng trong một giao dịch, trả về id đơn
    public static int datHang(int uid, String hinhThuc, LocalDate ngayNhan, String bienSo, String tenTaiXe,
                              String sdtTaiXe, String loaiXe, BigDecimal km, BigDecimal kg,
                              String diaChiGiao, String sdtLienHe) throws SQLException {
        long soNgay = ChronoUnit.DAYS.between(LocalDate.now(), ngayNhan);
        if (soNgay < 5 || soNgay > 30) {
            throw new IllegalArgumentException("Ngày nhận hàng phải từ 5 đến 30 ngày kể từ hôm nay");
        }
        boolean tuThueXe = "tu_thue_xe".equals(hinhThuc);
        if (!tuThueXe && !"cua_hang_giao".equals(hinhThuc)) {
            throw new IllegalArgumentException("Hình thức giao không hợp lệ");
        }
        if (tuThueXe && (blank(bienSo) || blank(tenTaiXe) || blank(sdtTaiXe))) {
            throw new IllegalArgumentException("Nhập biển số, tên và số điện thoại tài xế");
        }
        if (!tuThueXe && (!LOAI_XE.contains(loaiXe) || km == null || kg == null
                || km.signum() <= 0 || kg.signum() <= 0)) {
            throw new IllegalArgumentException("Chọn loại xe, khoảng cách và khối lượng hợp lệ");
        }

        String diaChi = diaChiGiao == null ? null : diaChiGiao.trim();
        String sdt = sdtLienHe == null ? null : sdtLienHe.trim();
        if (blank(sdt) || !util.KiemTra.sdt(sdt)) {
            throw new IllegalArgumentException("Số điện thoại liên hệ phải gồm 10 hoặc 11 chữ số, bắt đầu bằng 0");
        }
        if (tuThueXe && !util.KiemTra.sdt(sdtTaiXe.trim())) {
            throw new IllegalArgumentException("Số điện thoại tài xế phải gồm 10 hoặc 11 chữ số, bắt đầu bằng 0");
        }
        if (diaChi != null && diaChi.length() > 255) {
            throw new IllegalArgumentException("Địa chỉ giao hàng tối đa 255 ký tự");
        }
        if (!tuThueXe && blank(diaChi)) {
            throw new IllegalArgumentException("Nhập địa chỉ giao hàng khi cửa hàng giao");
        }

        String maDon = "DH" + UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase();

        return Db.tx(c -> {
            List<Map<String, Object>> gio = Db.rows(c, GIO, uid);
            if (gio.isEmpty()) {
                throw new IllegalArgumentException("Giỏ hàng trống");
            }
            for (Map<String, Object> r : gio) {
                if (!(Boolean) r.get("con_hang")) {
                    throw new IllegalArgumentException("Sản phẩm " + r.get("ten") + " đã hết hàng");
                }
            }
            BigDecimal phi = null;
            if (!tuThueXe) {
                phi = phiVanChuyen(c, loaiXe, km, kg);
                if (phi == null) {
                    throw new IllegalArgumentException("Loại xe này không giao được với khoảng cách hoặc khối lượng đã nhập");
                }
            }
            BigDecimal tong = tongHang(gio).add(phi == null ? BigDecimal.ZERO : phi);

            Map<String, Object> don = Db.one(c, """
                    INSERT INTO DON_HANG (ma_don, nguoi_dat_id, ngay_dat, ngay_nhan_du_kien, hinh_thuc_giao,
                        bien_so, ten_tai_xe, sdt_tai_xe, loai_xe, khoang_cach_km, khoi_luong_kg, phi_van_chuyen,
                        trang_thai_don, tien_da_tra, tong_tien, dia_chi_giao, sdt_lien_he)
                    OUTPUT INSERTED.id
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'chua_duyet', 0, ?, ?, ?)
                    """, maDon, uid, Timestamp.valueOf(LocalDateTime.now()), Date.valueOf(ngayNhan), hinhThuc,
                    tuThueXe ? bienSo : null, tuThueXe ? tenTaiXe : null, tuThueXe ? sdtTaiXe : null,
                    tuThueXe ? null : loaiXe, tuThueXe ? null : km, tuThueXe ? null : kg, phi, tong, diaChi, sdt);
            int donId = (Integer) don.get("id");

            for (Map<String, Object> r : gio) {
                TonKho.tru(c, (Integer) r.get("san_pham_id"), (BigDecimal) r.get("so_luong"), (String) r.get("ten"));
            }
            for (Map<String, Object> r : gio) {
                Db.exec(c, "INSERT INTO CHI_TIET_DON_HANG (don_hang_id, san_pham_id, so_luong, don_gia) VALUES (?, ?, ?, ?)",
                        donId, r.get("san_pham_id"), r.get("so_luong"), r.get("gia"));
            }
            Db.exec(c, "UPDATE GIO_HANG_CHI_TIET SET ngay_xoa = SYSDATETIME() WHERE nguoi_dung_id = ? AND ngay_xoa IS NULL", uid);
            return donId;
        });
    }

    // ---------- Đơn hàng ----------

    public static List<Map<String, Object>> donCuaKhach(int uid) throws SQLException {
        List<Map<String, Object>> rows = Db.rows(DON + " WHERE dh.nguoi_dat_id = ? ORDER BY dh.ngay_dat DESC", uid);
        themNhan(rows);
        return rows;
    }

    public static Map<String, Object> donCuaKhach(int donId, int uid) throws SQLException {
        List<Map<String, Object>> rows = Db.rows(DON + " WHERE dh.id = ? AND dh.nguoi_dat_id = ?", donId, uid);
        themNhan(rows);
        return rows.isEmpty() ? null : rows.get(0);
    }

    public static Map<String, Object> don(int donId) throws SQLException {
        List<Map<String, Object>> rows = Db.rows(DON + " WHERE dh.id = ?", donId);
        themNhan(rows);
        return rows.isEmpty() ? null : rows.get(0);
    }

    public static List<Map<String, Object>> donNhanVien(String trangThai) throws SQLException {
        List<Map<String, Object>> rows = (trangThai == null || trangThai.isBlank())
                ? Db.rows(DON + " ORDER BY dh.ngay_dat DESC")
                : Db.rows(DON + " WHERE dh.trang_thai_don = ? ORDER BY dh.ngay_dat DESC", trangThai);
        themNhan(rows);
        return rows;
    }

    public static List<Map<String, Object>> chiTietDon(int donId) throws SQLException {
        return Db.rows("""
                SELECT v.id AS ct_id, v.san_pham_id, sp.ten, v.don_vi, v.so_luong, v.don_gia, v.thanh_tien,
                       ct.so_luong_hong
                FROM V_CHI_TIET_DON_HANG v
                JOIN CHI_TIET_DON_HANG ct ON ct.id = v.id
                JOIN SAN_PHAM sp ON sp.id = v.san_pham_id
                WHERE v.don_hang_id = ?
                """, donId);
    }

    // Điều kiện SQL: còn từ 2 ngày trở lên tới ngày nhận và đơn chưa dời ngày lần nào (đã dời thì hủy mất cọc)
    private static final String HOAN_NEU_TRUOC_2_NGAY =
            "DATEDIFF(DAY, CAST(SYSDATETIME() AS DATE), ngay_nhan_du_kien) >= 2 AND so_lan_doi_ngay = 0";

    // Cột coc_mat và tien_hoan khi hủy. Nếu thỏa điều kiện: hoàn toàn bộ tiền đã trả (không mất cọc).
    // Nếu không: giữ cọc 30%, phần đã trả vượt cọc (nếu có) được hoàn.
    private static String capNhatHoanCoc(String dieuKienHoan) {
        return """
                    coc_mat = CASE WHEN (%1$s) THEN 0 WHEN tien_da_tra > 0 THEN 1 ELSE 0 END,
                    tien_hoan = CASE WHEN (%1$s) THEN tien_da_tra
                                     WHEN tien_da_tra > COALESCE(coc_goc, ROUND(tong_tien * 0.3, 0)) THEN tien_da_tra - COALESCE(coc_goc, ROUND(tong_tien * 0.3, 0))
                                     ELSE 0 END
                """.formatted(dieuKienHoan);
    }

    // Khách hủy được khi đơn còn chua_duyet, da_duyet hoặc het_hieu_luc (hết hiệu lực thì mất cọc)
    public static boolean huyDonKhach(int donId, int uid, String lyDo) throws SQLException {
        if (blank(lyDo)) {
            throw new IllegalArgumentException("Vui lòng nhập lý do hủy");
        }
        if (lyDo.trim().length() > 500) {
            throw new IllegalArgumentException("Lý do hủy tối đa 500 ký tự");
        }
        // Hủy trước ngày nhận ít nhất 2 ngày: hoàn lại toàn bộ tiền đã trả. Ngược lại: mất cọc 30%
        return Db.tx(c -> {
            int n = Db.exec(c, """
                    UPDATE DON_HANG SET trang_thai_don = 'da_huy', loai_huy = 'khach_yeu_cau', ly_do_huy = ?,
                    """ + capNhatHoanCoc(HOAN_NEU_TRUOC_2_NGAY) + """
                    WHERE id = ? AND nguoi_dat_id = ? AND trang_thai_don IN ('chua_duyet', 'da_duyet', 'het_hieu_luc')
                    """, lyDo.trim(), donId, uid);
            if (n == 1) {
                TonKho.hoanTraDon(c, donId);
            }
            return n == 1;
        });
    }

    // Chuỗi trạng thái: chua_duyet -> da_duyet -> dang_ban_giao -> da_giao
    public static String tiepTheo(String trangThai) {
        return switch (trangThai) {
            case "chua_duyet" -> "da_duyet";
            case "da_duyet" -> "dang_ban_giao";
            case "dang_ban_giao" -> "da_giao";
            default -> null;
        };
    }

    public static boolean chuyenTrangThai(int donId, int nhanVienId) throws SQLException {
        Map<String, Object> don = Db.one("SELECT trang_thai_don, tien_da_tra FROM DON_HANG WHERE id = ?", donId);
        if (don == null) {
            return false;
        }
        String hienTai = (String) don.get("trang_thai_don");
        String tiep = tiepTheo(hienTai);
        if (tiep == null) {
            return false;
        }
        if ("chua_duyet".equals(hienTai) && ((BigDecimal) don.get("tien_da_tra")).signum() == 0) {
            throw new IllegalArgumentException("Khách chưa đặt cọc, chưa thể duyệt đơn");
        }
        return Db.exec("""
                UPDATE DON_HANG SET trang_thai_don = ?,
                    nguoi_duyet_id = COALESCE(nguoi_duyet_id, ?),
                    ngay_giao_thuc_te = CASE WHEN ? = 'da_giao' THEN SYSDATETIME() ELSE ngay_giao_thuc_te END
                WHERE id = ? AND trang_thai_don = ?
                """, tiep, nhanVienId, tiep, donId, hienTai) == 1;
    }

    public static boolean huyDonNhanVien(int donId, int nhanVienId, String loaiHuy, String lyDo) throws SQLException {
        if (!LOAI_HUY.contains(loaiHuy)) {
            throw new IllegalArgumentException("Loại hủy không hợp lệ");
        }
        if (blank(lyDo)) {
            throw new IllegalArgumentException("Vui lòng nhập lý do hủy");
        }
        return Db.tx(c -> {
            // Lỗi do cửa hàng (hết hàng) thì luôn hoàn đủ; các lý do khác theo mốc 2 ngày như khách hủy
            String dieuKien = "kho_het_hang".equals(loaiHuy) ? "1 = 1" : HOAN_NEU_TRUOC_2_NGAY;
            int n = Db.exec(c, """
                    UPDATE DON_HANG SET trang_thai_don = 'da_huy', loai_huy = ?, ly_do_huy = ?,
                        nguoi_duyet_id = COALESCE(nguoi_duyet_id, ?),
                    """ + capNhatHoanCoc(dieuKien) + """
                    WHERE id = ? AND trang_thai_don NOT IN ('da_giao', 'da_huy', 'hu_hai_hoan_tra')
                    """, loaiHuy, lyDo.trim(), nhanVienId, donId);
            if (n == 1) {
                TonKho.hoanTraDon(c, donId);
            }
            return n == 1;
        });
    }

    public static List<Map<String, Object>> ghiChu(int donId) throws SQLException {
        return Db.rows("""
                SELECT g.noi_dung, g.ngay_tao, n.ho_ten
                FROM GHI_CHU_NOI_BO g
                JOIN NGUOI_DUNG n ON n.id = g.nguoi_viet_id
                WHERE g.don_hang_id = ?
                ORDER BY g.ngay_tao DESC
                """, donId);
    }

    public static void themGhiChu(int donId, int nhanVienId, String noiDung) throws SQLException {
        if (blank(noiDung)) {
            throw new IllegalArgumentException("Ghi chú không được để trống");
        }
        if (noiDung.trim().length() > 1000) {
            throw new IllegalArgumentException("Ghi chú tối đa 1000 ký tự");
        }
        Db.exec("INSERT INTO GHI_CHU_NOI_BO (don_hang_id, nguoi_viet_id, noi_dung) VALUES (?, ?, ?)",
                donId, nhanVienId, noiDung.trim());
    }

    // ---------- Nhãn tiếng Việt cho trạng thái ----------

    public static String tenTrangThai(String ma) {
        if (ma == null) {
            return "";
        }
        return switch (ma) {
            case "chua_duyet" -> "Chờ duyệt";
            case "dang_chuan_bi" -> "Đang chuẩn bị";
            case "da_duyet" -> "Đã duyệt";
            case "dang_ban_giao" -> "Đang bàn giao";
            case "da_giao" -> "Đã giao";
            case "da_huy" -> "Đã hủy";
            case "hu_hai_hoan_tra" -> "Hư hại, hoàn trả";
            case "het_hieu_luc" -> "Hết hiệu lực";
            case "chua_thanh_toan" -> "Chưa thanh toán";
            case "da_tra_mot_phan" -> "Trả một phần";
            case "da_thanh_toan_du" -> "Đã thanh toán đủ";
            case "tu_thue_xe" -> "Khách tự thuê xe";
            case "cua_hang_giao" -> "Cửa hàng giao";
            default -> ma;
        };
    }

    private static void themNhan(List<Map<String, Object>> rows) {
        for (Map<String, Object> r : rows) {
            boolean het = QuaHan.hetHieuLuc(r);
            r.put("het_hieu_luc", het);
            // Khách hủy bây giờ có mất cọc không: còn dưới 2 ngày tới ngày nhận (hoặc đã quá ngày) thì mất
            boolean matCocNeuHuy = false;
            Object ngay = r.get("ngay_nhan_du_kien");
            if (ngay instanceof Date && !List.of("da_giao", "da_huy", "hu_hai_hoan_tra").contains(r.get("trang_thai_don"))) {
                long conLai = ChronoUnit.DAYS.between(LocalDate.now(), ((Date) ngay).toLocalDate());
                matCocNeuHuy = conLai < 2 || (r.get("so_lan_doi_ngay") instanceof Number n && n.intValue() >= 1);
            }
            r.put("mat_coc_neu_huy", matCocNeuHuy);
            String ttTen = het ? "Hết hiệu lực" : tenTrangThai((String) r.get("trang_thai_don"));
            if ("da_huy".equals(r.get("trang_thai_don")) && Boolean.TRUE.equals(r.get("coc_mat"))) {
                ttTen = "Đã hủy (mất cọc)";
            }
            r.put("trang_thai_ten", ttTen);
            r.put("thanh_toan_ten", tenTrangThai((String) r.get("trang_thai_thanh_toan")));
            r.put("hinh_thuc_ten", tenTrangThai((String) r.get("hinh_thuc_giao")));
        }
    }

    private static boolean blank(String s) {
        return s == null || s.isBlank();
    }
}
