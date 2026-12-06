package dao;

import entity.PhieuNhapKho;
import util.Db;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PhieuNhapKhoDAO implements CrudDAO<PhieuNhapKho, Integer> {

    @Override
    public int create(PhieuNhapKho entity) {
        String sql = "INSERT INTO PHIEU_NHAP_KHO (ma_phieu, nhan_vien_id, nha_cung_cap, ghi_chu, tong_tien) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = Db.conn();
             PreparedStatement ps = Db.prep(c, sql, entity.getMaPhieu(), entity.getNhanVienId(),
                     entity.getNhaCungCap(), entity.getGhiChu(), entity.getTongTien())) {
            return ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int update(PhieuNhapKho entity) {
        String sql = "UPDATE PHIEU_NHAP_KHO SET ma_phieu = ?, nha_cung_cap = ?, ghi_chu = ?, tong_tien = ? WHERE id = ?";
        try (Connection c = Db.conn();
             PreparedStatement ps = Db.prep(c, sql, entity.getMaPhieu(), entity.getNhaCungCap(),
                     entity.getGhiChu(), entity.getTongTien(), entity.getId())) {
            return ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public List<PhieuNhapKho> findAll() {
        List<PhieuNhapKho> list = new ArrayList<>();
        String sql = "SELECT * FROM PHIEU_NHAP_KHO ORDER BY id";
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
    public PhieuNhapKho findById(Integer id) {
        String sql = "SELECT * FROM PHIEU_NHAP_KHO WHERE id = ?";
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

    private PhieuNhapKho mapRow(ResultSet rs) throws SQLException {
        return new PhieuNhapKho(
                rs.getInt("id"),
                rs.getString("ma_phieu"),
                rs.getInt("nhan_vien_id"),
                rs.getObject("ngay_nhap", LocalDateTime.class),
                rs.getString("nha_cung_cap"),
                rs.getString("ghi_chu"),
                rs.getBigDecimal("tong_tien"));
    }
}
