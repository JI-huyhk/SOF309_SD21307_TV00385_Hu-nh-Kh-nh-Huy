package dao;

import entity.ChiTietDonHang;
import util.Db;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ChiTietDonHangDAO implements CrudDAO<ChiTietDonHang, Integer> {

    @Override
    public int create(ChiTietDonHang entity) {
        String sql = "INSERT INTO CHI_TIET_DON_HANG (don_hang_id, san_pham_id, so_luong, don_gia) VALUES (?, ?, ?, ?)";
        try (Connection c = Db.conn();
             PreparedStatement ps = Db.prep(c, sql, entity.getDonHangId(), entity.getSanPhamId(), entity.getSoLuong(), entity.getDonGia())) {
            return ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int update(ChiTietDonHang entity) {
        String sql = "UPDATE CHI_TIET_DON_HANG SET don_hang_id = ?, san_pham_id = ?, so_luong = ?, don_gia = ? WHERE id = ?";
        try (Connection c = Db.conn();
             PreparedStatement ps = Db.prep(c, sql, entity.getDonHangId(), entity.getSanPhamId(), entity.getSoLuong(), entity.getDonGia(), entity.getId())) {
            return ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public List<ChiTietDonHang> findAll() {
        List<ChiTietDonHang> list = new ArrayList<>();
        String sql = "SELECT * FROM CHI_TIET_DON_HANG ORDER BY id";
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
    public ChiTietDonHang findById(Integer id) {
        String sql = "SELECT * FROM CHI_TIET_DON_HANG WHERE id = ?";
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

    private ChiTietDonHang mapRow(ResultSet rs) throws SQLException {
        return new ChiTietDonHang(
                rs.getInt("id"),
                rs.getInt("don_hang_id"),
                rs.getInt("san_pham_id"),
                rs.getBigDecimal("so_luong"),
                rs.getBigDecimal("don_gia"));
    }
}
