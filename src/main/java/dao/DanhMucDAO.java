package dao;

import entity.DanhMuc;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import util.Db;

// DAO bảng DANH_MUC: chỉ truy vấn database
public class DanhMucDAO implements CrudDAO<DanhMuc, Integer> {

    @Override
    public int create(DanhMuc entity) throws SQLException {
        try (Connection c = Db.conn();
             PreparedStatement ps = Db.prep(c, "INSERT INTO DANH_MUC (ten, mo_ta, danh_muc_cha_id) VALUES (?, ?, ?)",
                     entity.getTen(), entity.getMoTa(), entity.getDanhMucChaId())) {
            return ps.executeUpdate();
        }
    }

    @Override
    public int update(DanhMuc entity) throws SQLException {
        try (Connection c = Db.conn();
             PreparedStatement ps = Db.prep(c, "UPDATE DANH_MUC SET ten = ?, mo_ta = ?, danh_muc_cha_id = ? WHERE id = ?",
                     entity.getTen(), entity.getMoTa(), entity.getDanhMucChaId(), entity.getId())) {
            return ps.executeUpdate();
        }
    }

    public int delete(Integer id) throws SQLException {
        try (Connection c = Db.conn();
             PreparedStatement ps = Db.prep(c, "UPDATE DANH_MUC SET ngay_xoa = SYSDATETIME() WHERE id = ? AND ngay_xoa IS NULL", id)) {
            return ps.executeUpdate();
        }
    }

    @Override
    public List<DanhMuc> findAll() throws SQLException {
        List<DanhMuc> list = new ArrayList<>();
        try (Connection c = Db.conn();
             PreparedStatement ps = Db.prep(c, "SELECT * FROM DANH_MUC WHERE ngay_xoa IS NULL ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    @Override
    public DanhMuc findById(Integer id) throws SQLException {
        try (Connection c = Db.conn();
             PreparedStatement ps = Db.prep(c, "SELECT * FROM DANH_MUC WHERE id = ? AND ngay_xoa IS NULL", id);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? mapRow(rs) : null;
        }
    }

    // Danh sách danh mục kèm tên cha và số sản phẩm, dùng cho trang admin
    public List<Map<String, Object>> findAllHienThi() throws SQLException {
        return Db.rows("""
                SELECT d.id, d.ten, d.mo_ta, d.danh_muc_cha_id, cha.ten AS ten_cha,
                       (SELECT COUNT(*) FROM SAN_PHAM sp WHERE sp.danh_muc_id = d.id AND sp.ngay_xoa IS NULL) AS so_sp
                FROM DANH_MUC d
                LEFT JOIN DANH_MUC cha ON cha.id = d.danh_muc_cha_id
                WHERE d.ngay_xoa IS NULL
                ORDER BY d.ten
                """);
    }

    // Số sản phẩm đang thuộc danh mục
    public int demSanPham(int danhMucId) throws SQLException {
        return dem("SELECT COUNT(*) FROM SAN_PHAM WHERE danh_muc_id = ? AND ngay_xoa IS NULL", danhMucId);
    }

    // Số danh mục con của danh mục này
    public int demDanhMucCon(int danhMucId) throws SQLException {
        return dem("SELECT COUNT(*) FROM DANH_MUC WHERE danh_muc_cha_id = ? AND ngay_xoa IS NULL", danhMucId);
    }

    private int dem(String sql, int thamSo) throws SQLException {
        try (Connection c = Db.conn();
             PreparedStatement ps = Db.prep(c, sql, thamSo);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private DanhMuc mapRow(ResultSet rs) throws SQLException {
        return new DanhMuc(rs.getInt("id"), rs.getString("ten"), rs.getString("mo_ta"),
                rs.getObject("danh_muc_cha_id", Integer.class));
    }
}
