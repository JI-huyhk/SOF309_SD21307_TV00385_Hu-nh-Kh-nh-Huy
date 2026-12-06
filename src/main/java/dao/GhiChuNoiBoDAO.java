package dao;

import entity.GhiChuNoiBo;
import util.Db;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class GhiChuNoiBoDAO implements CrudDAO<GhiChuNoiBo, Integer> {

    @Override
    public int create(GhiChuNoiBo entity) {
        String sql = "INSERT INTO GHI_CHU_NOI_BO (don_hang_id, nguoi_viet_id, noi_dung, ngay_tao) VALUES (?, ?, ?, COALESCE(?, SYSDATETIME()))";
        try (Connection c = Db.conn();
             PreparedStatement ps = Db.prep(c, sql, entity.getDonHangId(), entity.getNguoiVietId(), entity.getNoiDung(), entity.getNgayTao())) {
            return ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int update(GhiChuNoiBo entity) {
        String sql = "UPDATE GHI_CHU_NOI_BO SET don_hang_id = ?, nguoi_viet_id = ?, noi_dung = ?, ngay_tao = ? WHERE id = ?";
        try (Connection c = Db.conn();
             PreparedStatement ps = Db.prep(c, sql, entity.getDonHangId(), entity.getNguoiVietId(), entity.getNoiDung(), entity.getNgayTao(), entity.getId())) {
            return ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public List<GhiChuNoiBo> findAll() {
        List<GhiChuNoiBo> list = new ArrayList<>();
        String sql = "SELECT * FROM GHI_CHU_NOI_BO ORDER BY id";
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
    public GhiChuNoiBo findById(Integer id) {
        String sql = "SELECT * FROM GHI_CHU_NOI_BO WHERE id = ?";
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

    private GhiChuNoiBo mapRow(ResultSet rs) throws SQLException {
        return new GhiChuNoiBo(
                rs.getInt("id"),
                rs.getInt("don_hang_id"),
                rs.getInt("nguoi_viet_id"),
                rs.getString("noi_dung"),
                rs.getObject("ngay_tao", LocalDateTime.class));
    }
}
