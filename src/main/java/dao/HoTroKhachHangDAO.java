package dao;

import entity.HoTroKhachHang;
import util.Db;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class HoTroKhachHangDAO implements CrudDAO<HoTroKhachHang, Integer> {

    @Override
    public int create(HoTroKhachHang entity) {
        String sql = "INSERT INTO HO_TRO_KHACH_HANG (nguoi_dung_id, nguoi_xu_ly_id, tieu_de, noi_dung_gui, phan_hoi_nv, trang_thai, ngay_gui, ngay_phan_hoi) VALUES (?, ?, ?, ?, ?, COALESCE(?, 'cho_xu_ly'), COALESCE(?, SYSDATETIME()), ?)";
        try (Connection c = Db.conn();
             PreparedStatement ps = Db.prep(c, sql, entity.getNguoiDungId(), entity.getNguoiXuLyId(), entity.getTieuDe(), entity.getNoiDungGui(), entity.getPhanHoiNv(), entity.getTrangThai(), entity.getNgayGui(), entity.getNgayPhanHoi())) {
            return ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int update(HoTroKhachHang entity) {
        String sql = "UPDATE HO_TRO_KHACH_HANG SET nguoi_dung_id = ?, nguoi_xu_ly_id = ?, tieu_de = ?, noi_dung_gui = ?, phan_hoi_nv = ?, trang_thai = ?, ngay_gui = ?, ngay_phan_hoi = ? WHERE id = ?";
        try (Connection c = Db.conn();
             PreparedStatement ps = Db.prep(c, sql, entity.getNguoiDungId(), entity.getNguoiXuLyId(), entity.getTieuDe(), entity.getNoiDungGui(), entity.getPhanHoiNv(), entity.getTrangThai(), entity.getNgayGui(), entity.getNgayPhanHoi(), entity.getId())) {
            return ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public List<HoTroKhachHang> findAll() {
        List<HoTroKhachHang> list = new ArrayList<>();
        String sql = "SELECT * FROM HO_TRO_KHACH_HANG ORDER BY id";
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
    public HoTroKhachHang findById(Integer id) {
        String sql = "SELECT * FROM HO_TRO_KHACH_HANG WHERE id = ?";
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

    private HoTroKhachHang mapRow(ResultSet rs) throws SQLException {
        return new HoTroKhachHang(
                rs.getInt("id"),
                rs.getInt("nguoi_dung_id"),
                rs.getObject("nguoi_xu_ly_id", Integer.class),
                rs.getString("tieu_de"),
                rs.getString("noi_dung_gui"),
                rs.getString("phan_hoi_nv"),
                rs.getString("trang_thai"),
                rs.getObject("ngay_gui", LocalDateTime.class),
                rs.getObject("ngay_phan_hoi", LocalDateTime.class));
    }
}
