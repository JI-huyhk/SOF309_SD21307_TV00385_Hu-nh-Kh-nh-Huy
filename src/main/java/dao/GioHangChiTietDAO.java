package dao;

import entity.GioHangChiTiet;
import util.Db;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class GioHangChiTietDAO implements CrudDAO<GioHangChiTiet, Integer> {

    @Override
    public int create(GioHangChiTiet entity) {
        String sql = "INSERT INTO GIO_HANG_CHI_TIET (nguoi_dung_id, san_pham_id, so_luong) VALUES (?, ?, ?)";
        try (Connection c = Db.conn();
             PreparedStatement ps = Db.prep(c, sql, entity.getNguoiDungId(), entity.getSanPhamId(), entity.getSoLuong())) {
            return ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int update(GioHangChiTiet entity) {
        String sql = "UPDATE GIO_HANG_CHI_TIET SET nguoi_dung_id = ?, san_pham_id = ?, so_luong = ? WHERE id = ?";
        try (Connection c = Db.conn();
             PreparedStatement ps = Db.prep(c, sql, entity.getNguoiDungId(), entity.getSanPhamId(), entity.getSoLuong(), entity.getId())) {
            return ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public List<GioHangChiTiet> findAll() {
        List<GioHangChiTiet> list = new ArrayList<>();
        String sql = "SELECT * FROM GIO_HANG_CHI_TIET ORDER BY id";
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
    public GioHangChiTiet findById(Integer id) {
        String sql = "SELECT * FROM GIO_HANG_CHI_TIET WHERE id = ?";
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

    private GioHangChiTiet mapRow(ResultSet rs) throws SQLException {
        return new GioHangChiTiet(
                rs.getInt("id"),
                rs.getInt("nguoi_dung_id"),
                rs.getInt("san_pham_id"),
                rs.getBigDecimal("so_luong"));
    }
}
