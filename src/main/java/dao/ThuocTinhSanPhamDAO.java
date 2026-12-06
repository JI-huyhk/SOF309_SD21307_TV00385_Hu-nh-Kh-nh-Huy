package dao;

import entity.ThuocTinhSanPham;
import util.Db;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ThuocTinhSanPhamDAO implements CrudDAO<ThuocTinhSanPham, Integer> {

    @Override
    public int create(ThuocTinhSanPham entity) {
        String sql = "INSERT INTO THUOC_TINH_SAN_PHAM (san_pham_id, ten_thuoc_tinh, gia_tri) VALUES (?, ?, ?)";
        try (Connection c = Db.conn();
             PreparedStatement ps = Db.prep(c, sql, entity.getSanPhamId(), entity.getTenThuocTinh(), entity.getGiaTri())) {
            return ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int update(ThuocTinhSanPham entity) {
        String sql = "UPDATE THUOC_TINH_SAN_PHAM SET san_pham_id = ?, ten_thuoc_tinh = ?, gia_tri = ? WHERE id = ?";
        try (Connection c = Db.conn();
             PreparedStatement ps = Db.prep(c, sql, entity.getSanPhamId(), entity.getTenThuocTinh(), entity.getGiaTri(), entity.getId())) {
            return ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public List<ThuocTinhSanPham> findAll() {
        List<ThuocTinhSanPham> list = new ArrayList<>();
        String sql = "SELECT * FROM THUOC_TINH_SAN_PHAM ORDER BY id";
        try (Connection c = Db.conn();
             PreparedStatement ps = Db.prep(c, sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public ThuocTinhSanPham findById(Integer id) {
        String sql = "SELECT * FROM THUOC_TINH_SAN_PHAM WHERE id = ?";
        try (Connection c = Db.conn();
             PreparedStatement ps = Db.prep(c, sql, id);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return mapRow(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    private ThuocTinhSanPham mapRow(ResultSet rs) throws SQLException {
        return new ThuocTinhSanPham(
                rs.getInt("id"),
                rs.getInt("san_pham_id"),
                rs.getString("ten_thuoc_tinh"),
                rs.getString("gia_tri"));
    }
}
