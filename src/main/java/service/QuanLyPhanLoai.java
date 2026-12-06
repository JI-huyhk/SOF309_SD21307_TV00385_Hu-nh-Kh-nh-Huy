package service;

import dao.DanhMucDAO;
import dao.HangDAO;
import entity.DanhMuc;
import entity.Hang;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import util.Db;

// Admin: thêm, sửa, xóa hãng và danh mục
public final class QuanLyPhanLoai {

    private static final HangDAO hangDAO = new HangDAO();
    private static final DanhMucDAO danhMucDAO = new DanhMucDAO();

    private QuanLyPhanLoai() {
    }

    public static List<Map<String, Object>> danhSachHang() throws SQLException {
        return hangDAO.findAllKemSoSanPham();
    }

    public static List<Map<String, Object>> danhSachDanhMuc() throws SQLException {
        return danhMucDAO.findAllHienThi();
    }

    // id <= 0: thêm mới. Quy tắc nghiệp vụ ở đây, thao tác dữ liệu qua HangDAO
    public static void luuHang(int id, String ten, String moTa) throws SQLException {
        String t = bat(ten, 100, "Tên hãng bắt buộc, tối đa 100 ký tự");
        String mt = tuyChon(moTa, 255, "Mô tả tối đa 255 ký tự");
        if (hangDAO.coTenTrung(t, id)) {
            throw new IllegalArgumentException("Tên hãng đã có");
        }
        if (id <= 0) {
            // Tên trùng hãng đã xóa mềm: khôi phục hãng đó (HANG.ten là UNIQUE nên không thêm dòng mới được)
            if (hangDAO.khoiPhucTheoTen(t, mt) == 0) {
                hangDAO.create(new Hang(0, t, mt));
            }
        } else {
            if (hangDAO.findById(id) == null) {
                throw new IllegalArgumentException("Không tìm thấy hãng");
            }
            if (hangDAO.coTenDaXoa(t)) {
                throw new IllegalArgumentException("Tên này thuộc một hãng đã xóa. Hãy thêm mới hãng với tên đó để khôi phục, hoặc chọn tên khác");
            }
            hangDAO.update(new Hang(id, t, mt));
        }
    }

    public static void xoaHang(int id) throws SQLException {
        if (hangDAO.demSanPham(id) > 0) {
            throw new IllegalArgumentException("Hãng đang có sản phẩm nên không xóa được");
        }
        if (hangDAO.delete(id) == 0) {
            throw new IllegalArgumentException("Không tìm thấy hãng");
        }
    }

    // chaId null: danh mục gốc. id <= 0: thêm mới. Quy tắc ở đây, thao tác dữ liệu qua DanhMucDAO
    public static void luuDanhMuc(int id, String ten, String moTa, Integer chaId) throws SQLException {
        String t = bat(ten, 100, "Tên danh mục bắt buộc, tối đa 100 ký tự");
        String mt = tuyChon(moTa, 255, "Mô tả tối đa 255 ký tự");
        if (chaId != null) {
            if (chaId == id) {
                throw new IllegalArgumentException("Danh mục cha không thể là chính nó");
            }
            if (danhMucDAO.findById(chaId) == null) {
                throw new IllegalArgumentException("Danh mục cha không tồn tại");
            }
        }
        if (id <= 0) {
            danhMucDAO.create(new DanhMuc(0, t, mt, chaId));
        } else {
            if (danhMucDAO.findById(id) == null) {
                throw new IllegalArgumentException("Không tìm thấy danh mục");
            }
            danhMucDAO.update(new DanhMuc(id, t, mt, chaId));
        }
    }

    public static void xoaDanhMuc(int id) throws SQLException {
        if (danhMucDAO.demSanPham(id) > 0) {
            throw new IllegalArgumentException("Danh mục đang có sản phẩm nên không xóa được");
        }
        if (danhMucDAO.demDanhMucCon(id) > 0) {
            throw new IllegalArgumentException("Danh mục đang có danh mục con nên không xóa được");
        }
        if (danhMucDAO.delete(id) == 0) {
            throw new IllegalArgumentException("Không tìm thấy danh mục");
        }
    }

    private static String bat(String s, int max, String loi) {
        if (s == null || s.isBlank() || s.trim().length() > max) {
            throw new IllegalArgumentException(loi);
        }
        return s.trim();
    }

    private static String tuyChon(String s, int max, String loi) {
        if (s == null || s.isBlank()) {
            return null;
        }
        if (s.trim().length() > max) {
            throw new IllegalArgumentException(loi);
        }
        return s.trim();
    }
}
