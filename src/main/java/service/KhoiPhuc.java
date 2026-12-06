package service;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import util.Db;

// Khôi phục dữ liệu đã xóa mềm (hãng, danh mục, sản phẩm): chỉ đặt lại ngay_xoa = NULL.
// Không khôi phục khi đối tượng cha (hãng, danh mục) vẫn đang bị xóa, để không tạo dữ liệu treo.
public final class KhoiPhuc {

    private KhoiPhuc() {
    }

    public static List<Map<String, Object>> hangDaXoa() throws SQLException {
        return Db.rows("SELECT id, ten, mo_ta, ngay_xoa FROM HANG "
                + "WHERE ngay_xoa IS NOT NULL ORDER BY ngay_xoa DESC");
    }

    public static List<Map<String, Object>> danhMucDaXoa() throws SQLException {
        return Db.rows("""
                SELECT d.id, d.ten, d.mo_ta, d.ngay_xoa, cha.ten AS ten_cha
                FROM DANH_MUC d
                LEFT JOIN DANH_MUC cha ON cha.id = d.danh_muc_cha_id
                WHERE d.ngay_xoa IS NOT NULL
                ORDER BY d.ngay_xoa DESC
                """);
    }

    public static List<Map<String, Object>> sanPhamDaXoa() throws SQLException {
        return Db.rows("""
                SELECT sp.id, sp.ten, sp.ngay_xoa, h.ten AS ten_hang, dm.ten AS ten_danh_muc
                FROM SAN_PHAM sp
                LEFT JOIN HANG h ON h.id = sp.hang_id
                LEFT JOIN DANH_MUC dm ON dm.id = sp.danh_muc_id
                WHERE sp.ngay_xoa IS NOT NULL
                ORDER BY sp.ngay_xoa DESC
                """);
    }

    public static void khoiPhucHang(int id) throws SQLException {
        if (Db.exec("UPDATE HANG SET ngay_xoa = NULL WHERE id = ? AND ngay_xoa IS NOT NULL", id) == 0) {
            throw new IllegalArgumentException("Không tìm thấy hãng đã xóa");
        }
    }

    public static void khoiPhucDanhMuc(int id) throws SQLException {
        if (Db.one("SELECT 1 AS co FROM DANH_MUC d JOIN DANH_MUC cha ON cha.id = d.danh_muc_cha_id "
                + "WHERE d.id = ? AND cha.ngay_xoa IS NOT NULL", id) != null) {
            throw new IllegalArgumentException("Danh mục cha đang bị xóa. Hãy khôi phục danh mục cha trước");
        }
        if (Db.exec("UPDATE DANH_MUC SET ngay_xoa = NULL WHERE id = ? AND ngay_xoa IS NOT NULL", id) == 0) {
            throw new IllegalArgumentException("Không tìm thấy danh mục đã xóa");
        }
    }

    public static void khoiPhucSanPham(int id) throws SQLException {
        if (Db.one("SELECT 1 AS co FROM SAN_PHAM sp "
                + "LEFT JOIN HANG h ON h.id = sp.hang_id "
                + "LEFT JOIN DANH_MUC dm ON dm.id = sp.danh_muc_id "
                + "WHERE sp.id = ? AND (h.ngay_xoa IS NOT NULL OR dm.ngay_xoa IS NOT NULL)", id) != null) {
            throw new IllegalArgumentException("Hãng hoặc danh mục của sản phẩm đang bị xóa. Hãy khôi phục chúng trước");
        }
        if (Db.exec("UPDATE SAN_PHAM SET ngay_xoa = NULL WHERE id = ? AND ngay_xoa IS NOT NULL", id) == 0) {
            throw new IllegalArgumentException("Không tìm thấy sản phẩm đã xóa");
        }
    }
}
