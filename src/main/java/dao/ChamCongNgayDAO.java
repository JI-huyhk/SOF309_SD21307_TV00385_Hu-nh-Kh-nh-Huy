package dao;

import entity.ChamCongNgay;
import util.Db;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ChamCongNgayDAO implements CrudDAO<ChamCongNgay, Integer> {

    @Override
    public int create(ChamCongNgay entity) {
        String sql = "INSERT INTO CHAM_CONG_NGAY (nguoi_dung_id, ngay, trang_thai_ngay, ghi_chu) VALUES (?, ?, ?, ?)";
        try (Connection c = Db.conn();
             PreparedStatement ps = Db.prep(c, sql, entity.getNguoiDungId(), entity.getNgay(), entity.getTrangThaiNgay(), entity.getGhiChu())) {
            return ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int update(ChamCongNgay entity) {
        String sql = "UPDATE CHAM_CONG_NGAY SET nguoi_dung_id = ?, ngay = ?, trang_thai_ngay = ?, ghi_chu = ? WHERE id = ?";
        try (Connection c = Db.conn();
             PreparedStatement ps = Db.prep(c, sql, entity.getNguoiDungId(), entity.getNgay(), entity.getTrangThaiNgay(), entity.getGhiChu(), entity.getId())) {
            return ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public List<ChamCongNgay> findAll() {
        List<ChamCongNgay> list = new ArrayList<>();
        String sql = "SELECT * FROM CHAM_CONG_NGAY ORDER BY id";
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
    public ChamCongNgay findById(Integer id) {
        String sql = "SELECT * FROM CHAM_CONG_NGAY WHERE id = ?";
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

    private ChamCongNgay mapRow(ResultSet rs) throws SQLException {
        return new ChamCongNgay(
                rs.getInt("id"),
                rs.getInt("nguoi_dung_id"),
                rs.getObject("ngay", LocalDate.class),
                rs.getString("trang_thai_ngay"),
                rs.getString("ghi_chu"));
    }
}
