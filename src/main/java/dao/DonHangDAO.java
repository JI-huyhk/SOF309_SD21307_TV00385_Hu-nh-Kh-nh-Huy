package dao;

import entity.DonHang;
import util.Db;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DonHangDAO implements CrudDAO<DonHang, Integer> {

    @Override
    public int create(DonHang entity) {
        String sql = "INSERT INTO DON_HANG (ma_don, nguoi_dat_id, nguoi_duyet_id, ngay_dat, ngay_nhan_du_kien, ngay_giao_thuc_te, hinh_thuc_giao, bien_so, ten_tai_xe, sdt_tai_xe, loai_xe, khoang_cach_km, khoi_luong_kg, phi_van_chuyen, trang_thai_don, tien_da_tra, tong_tien, loai_huy, ly_do_huy, kho_phu_trach) VALUES (?, ?, ?, COALESCE(?, SYSDATETIME()), ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, COALESCE(?, 'chua_duyet'), COALESCE(?, 0), ?, ?, ?, ?)";
        try (Connection c = Db.conn();
             PreparedStatement ps = Db.prep(c, sql, entity.getMaDon(), entity.getNguoiDatId(), entity.getNguoiDuyetId(), entity.getNgayDat(), entity.getNgayNhanDuKien(), entity.getNgayGiaoThucTe(), entity.getHinhThucGiao(), entity.getBienSo(), entity.getTenTaiXe(), entity.getSdtTaiXe(), entity.getLoaiXe(), entity.getKhoangCachKm(), entity.getKhoiLuongKg(), entity.getPhiVanChuyen(), entity.getTrangThaiDon(), entity.getTienDaTra(), entity.getTongTien(), entity.getLoaiHuy(), entity.getLyDoHuy(), entity.getKhoPhuTrach())) {
            return ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int update(DonHang entity) {
        String sql = "UPDATE DON_HANG SET ma_don = ?, nguoi_dat_id = ?, nguoi_duyet_id = ?, ngay_dat = ?, ngay_nhan_du_kien = ?, ngay_giao_thuc_te = ?, hinh_thuc_giao = ?, bien_so = ?, ten_tai_xe = ?, sdt_tai_xe = ?, loai_xe = ?, khoang_cach_km = ?, khoi_luong_kg = ?, phi_van_chuyen = ?, trang_thai_don = ?, tien_da_tra = ?, tong_tien = ?, loai_huy = ?, ly_do_huy = ?, kho_phu_trach = ? WHERE id = ?";
        try (Connection c = Db.conn();
             PreparedStatement ps = Db.prep(c, sql, entity.getMaDon(), entity.getNguoiDatId(), entity.getNguoiDuyetId(), entity.getNgayDat(), entity.getNgayNhanDuKien(), entity.getNgayGiaoThucTe(), entity.getHinhThucGiao(), entity.getBienSo(), entity.getTenTaiXe(), entity.getSdtTaiXe(), entity.getLoaiXe(), entity.getKhoangCachKm(), entity.getKhoiLuongKg(), entity.getPhiVanChuyen(), entity.getTrangThaiDon(), entity.getTienDaTra(), entity.getTongTien(), entity.getLoaiHuy(), entity.getLyDoHuy(), entity.getKhoPhuTrach(), entity.getId())) {
            return ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public List<DonHang> findAll() {
        List<DonHang> list = new ArrayList<>();
        String sql = "SELECT * FROM DON_HANG ORDER BY id";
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
    public DonHang findById(Integer id) {
        String sql = "SELECT * FROM DON_HANG WHERE id = ?";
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

    private DonHang mapRow(ResultSet rs) throws SQLException {
        return new DonHang(
                rs.getInt("id"),
                rs.getString("ma_don"),
                rs.getInt("nguoi_dat_id"),
                rs.getObject("nguoi_duyet_id", Integer.class),
                rs.getObject("ngay_dat", LocalDateTime.class),
                rs.getObject("ngay_nhan_du_kien", LocalDate.class),
                rs.getObject("ngay_giao_thuc_te", LocalDateTime.class),
                rs.getString("hinh_thuc_giao"),
                rs.getString("bien_so"),
                rs.getString("ten_tai_xe"),
                rs.getString("sdt_tai_xe"),
                rs.getString("loai_xe"),
                rs.getBigDecimal("khoang_cach_km"),
                rs.getBigDecimal("khoi_luong_kg"),
                rs.getBigDecimal("phi_van_chuyen"),
                rs.getString("trang_thai_don"),
                rs.getBigDecimal("tien_da_tra"),
                rs.getBigDecimal("tong_tien"),
                rs.getString("loai_huy"),
                rs.getString("ly_do_huy"),
                rs.getString("kho_phu_trach"));
    }
}
