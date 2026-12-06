package dao;

import entity.BangPhiVanChuyen;
import util.Db;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BangPhiVanChuyenDAO implements CrudDAO<BangPhiVanChuyen, Integer> {

    @Override
    public int create(BangPhiVanChuyen entity) {
        String sql = "INSERT INTO BANG_PHI_VAN_CHUYEN (loai_xe, bac_km_tu, bac_km_den, bac_kg_tu, bac_kg_den, phi) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = Db.conn();
             PreparedStatement ps = Db.prep(c, sql, entity.getLoaiXe(), entity.getBacKmTu(), entity.getBacKmDen(), entity.getBacKgTu(), entity.getBacKgDen(), entity.getPhi())) {
            return ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int update(BangPhiVanChuyen entity) {
        String sql = "UPDATE BANG_PHI_VAN_CHUYEN SET loai_xe = ?, bac_km_tu = ?, bac_km_den = ?, bac_kg_tu = ?, bac_kg_den = ?, phi = ? WHERE id = ?";
        try (Connection c = Db.conn();
             PreparedStatement ps = Db.prep(c, sql, entity.getLoaiXe(), entity.getBacKmTu(), entity.getBacKmDen(), entity.getBacKgTu(), entity.getBacKgDen(), entity.getPhi(), entity.getId())) {
            return ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public List<BangPhiVanChuyen> findAll() {
        List<BangPhiVanChuyen> list = new ArrayList<>();
        String sql = "SELECT * FROM BANG_PHI_VAN_CHUYEN ORDER BY id";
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
    public BangPhiVanChuyen findById(Integer id) {
        String sql = "SELECT * FROM BANG_PHI_VAN_CHUYEN WHERE id = ?";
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

    private BangPhiVanChuyen mapRow(ResultSet rs) throws SQLException {
        return new BangPhiVanChuyen(
                rs.getInt("id"),
                rs.getString("loai_xe"),
                rs.getBigDecimal("bac_km_tu"),
                rs.getBigDecimal("bac_km_den"),
                rs.getBigDecimal("bac_kg_tu"),
                rs.getBigDecimal("bac_kg_den"),
                rs.getBigDecimal("phi"));
    }
}
