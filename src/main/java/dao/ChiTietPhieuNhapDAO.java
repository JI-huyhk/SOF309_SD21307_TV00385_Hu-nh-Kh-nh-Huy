package dao;

import entity.ChiTietPhieuNhap;
import util.Db;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ChiTietPhieuNhapDAO implements CrudDAO<ChiTietPhieuNhap, Integer> {

    @Override
    public int create(ChiTietPhieuNhap entity) {
        // thanh_tien là cột computed, không ghi vào
        String sql = "INSERT INTO CHI_TIET_PHIEU_NHAP (phieu_nhap_id, san_pham_id, so_luong, gia_nhap) VALUES (?, ?, ?, ?)";
        try (Connection c = Db.conn();
             PreparedStatement ps = Db.prep(c, sql, entity.getPhieuNhapId(), entity.getSanPhamId(),
                     entity.getSoLuong(), entity.getGiaNhap())) {
            return ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int update(ChiTietPhieuNhap entity) {
        String sql = "UPDATE CHI_TIET_PHIEU_NHAP SET phieu_nhap_id = ?, san_pham_id = ?, so_luong = ?, gia_nhap = ? WHERE id = ?";
        try (Connection c = Db.conn();
             PreparedStatement ps = Db.prep(c, sql, entity.getPhieuNhapId(), entity.getSanPhamId(),
                     entity.getSoLuong(), entity.getGiaNhap(), entity.getId())) {
            return ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public List<ChiTietPhieuNhap> findAll() {
        List<ChiTietPhieuNhap> list = new ArrayList<>();
        String sql = "SELECT * FROM CHI_TIET_PHIEU_NHAP ORDER BY id";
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
    public ChiTietPhieuNhap findById(Integer id) {
        String sql = "SELECT * FROM CHI_TIET_PHIEU_NHAP WHERE id = ?";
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

    private ChiTietPhieuNhap mapRow(ResultSet rs) throws SQLException {
        return new ChiTietPhieuNhap(
                rs.getInt("id"),
                rs.getInt("phieu_nhap_id"),
                rs.getInt("san_pham_id"),
                rs.getBigDecimal("so_luong"),
                rs.getBigDecimal("gia_nhap"),
                rs.getBigDecimal("thanh_tien"));
    }
}
