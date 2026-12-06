package dao;

import entity.Hang;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import util.Db;

// DAO bảng HANG: chỉ truy vấn database, không chứa quy tắc nghiệp vụ (nằm ở service)
public class HangDAO implements CrudDAO<Hang, Integer> {

    @Override
    public int create(Hang entity) throws SQLException {
        try (Connection c = Db.conn();
             PreparedStatement ps = Db.prep(c, "INSERT INTO HANG (ten, mo_ta) VALUES (?, ?)",
                     entity.getTen(), entity.getMoTa())) {
            return ps.executeUpdate();
        }
    }

    @Override
    public int update(Hang entity) throws SQLException {
        try (Connection c = Db.conn();
             PreparedStatement ps = Db.prep(c, "UPDATE HANG SET ten = ?, mo_ta = ? WHERE id = ?",
                     entity.getTen(), entity.getMoTa(), entity.getId())) {
            return ps.executeUpdate();
        }
    }

    public int delete(Integer id) throws SQLException {
        try (Connection c = Db.conn();
             PreparedStatement ps = Db.prep(c, "UPDATE HANG SET ngay_xoa = SYSDATETIME() WHERE id = ? AND ngay_xoa IS NULL", id)) {
            return ps.executeUpdate();
        }
    }

    @Override
    public List<Hang> findAll() throws SQLException {
        List<Hang> list = new ArrayList<>();
        try (Connection c = Db.conn();
             PreparedStatement ps = Db.prep(c, "SELECT * FROM HANG WHERE ngay_xoa IS NULL ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    @Override
    public Hang findById(Integer id) throws SQLException {
        try (Connection c = Db.conn();
             PreparedStatement ps = Db.prep(c, "SELECT * FROM HANG WHERE id = ? AND ngay_xoa IS NULL", id);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? mapRow(rs) : null;
        }
    }

    // Danh sách hãng kèm số sản phẩm, dùng cho trang admin
    public List<Map<String, Object>> findAllKemSoSanPham() throws SQLException {
        return Db.rows("""
                SELECT h.id, h.ten, h.mo_ta,
                       (SELECT COUNT(*) FROM SAN_PHAM sp WHERE sp.hang_id = h.id AND sp.ngay_xoa IS NULL) AS so_sp
                FROM HANG h WHERE h.ngay_xoa IS NULL ORDER BY h.ten
                """);
    }

    // Có hãng khác (id khác idBoQua, chưa bị xóa) đã dùng tên này chưa
    public boolean coTenTrung(String ten, int idBoQua) throws SQLException {
        try (Connection c = Db.conn();
             PreparedStatement ps = Db.prep(c,
                     "SELECT 1 FROM HANG WHERE ten = ? AND id <> ? AND ngay_xoa IS NULL", ten, idBoQua);
             ResultSet rs = ps.executeQuery()) {
            return rs.next();
        }
    }

    // Có hãng đã xóa mềm mang tên này không (HANG.ten là UNIQUE nên tên đó bị giữ chỗ)
    public boolean coTenDaXoa(String ten) throws SQLException {
        try (Connection c = Db.conn();
             PreparedStatement ps = Db.prep(c,
                     "SELECT 1 FROM HANG WHERE ten = ? AND ngay_xoa IS NOT NULL", ten);
             ResultSet rs = ps.executeQuery()) {
            return rs.next();
        }
    }

    // Khôi phục hãng đã xóa mềm có tên này, đặt lại mô tả. Trả về số dòng được khôi phục (0 = không có).
    public int khoiPhucTheoTen(String ten, String moTa) throws SQLException {
        try (Connection c = Db.conn();
             PreparedStatement ps = Db.prep(c,
                     "UPDATE HANG SET ngay_xoa = NULL, mo_ta = ? WHERE ten = ? AND ngay_xoa IS NOT NULL", moTa, ten)) {
            return ps.executeUpdate();
        }
    }

    // Số sản phẩm đang thuộc hãng này
    public int demSanPham(int hangId) throws SQLException {
        try (Connection c = Db.conn();
             PreparedStatement ps = Db.prep(c, "SELECT COUNT(*) FROM SAN_PHAM WHERE hang_id = ? AND ngay_xoa IS NULL", hangId);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private Hang mapRow(ResultSet rs) throws SQLException {
        return new Hang(rs.getInt("id"), rs.getString("ten"), rs.getString("mo_ta"));
    }
}
