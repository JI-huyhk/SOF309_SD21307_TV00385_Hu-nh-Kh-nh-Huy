package dao;

import entity.SanPham;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import util.Db;

// DAO bảng SAN_PHAM: chỉ truy vấn database
public class SanPhamDAO implements CrudDAO<SanPham, Integer> {

    // Thêm sản phẩm qua CrudDAO. Chỉ dùng themVaLayId để không lặp câu lệnh INSERT.
    @Override
    public int create(SanPham entity) throws SQLException {
        return themVaLayId(entity) > 0 ? 1 : 0;
    }

    // Thêm sản phẩm mới (tồn kho mặc định 0) và trả về id vừa tạo
    public int themVaLayId(SanPham entity) throws SQLException {
        try (Connection c = Db.conn();
             PreparedStatement ps = Db.prep(c,
                     "INSERT INTO SAN_PHAM (ten, mo_ta, don_vi, gia_tren_don_vi, con_hang, danh_muc_id, hang_id) OUTPUT INSERTED.id VALUES (?, ?, ?, ?, ?, ?, ?)",
                     entity.getTen(), entity.getMoTa(), entity.getDonVi(), entity.getGiaTrenDonVi(), entity.isConHang(),
                     entity.getDanhMucId(), entity.getHangId());
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    @Override
    public int update(SanPham entity) throws SQLException {
        try (Connection c = Db.conn();
             PreparedStatement ps = Db.prep(c,
                     "UPDATE SAN_PHAM SET ten = ?, mo_ta = ?, don_vi = ?, gia_tren_don_vi = ?, con_hang = ?, danh_muc_id = ?, hang_id = ? WHERE id = ?",
                     entity.getTen(), entity.getMoTa(), entity.getDonVi(), entity.getGiaTrenDonVi(), entity.isConHang(),
                     entity.getDanhMucId(), entity.getHangId(), entity.getId())) {
            return ps.executeUpdate();
        }
    }

    public int delete(Integer id) throws SQLException {
        try (Connection c = Db.conn();
             PreparedStatement ps = Db.prep(c, "UPDATE SAN_PHAM SET ngay_xoa = SYSDATETIME() WHERE id = ? AND ngay_xoa IS NULL", id)) {
            return ps.executeUpdate();
        }
    }

    @Override
    public List<SanPham> findAll() throws SQLException {
        List<SanPham> list = new ArrayList<>();
        try (Connection c = Db.conn();
             PreparedStatement ps = Db.prep(c, "SELECT * FROM SAN_PHAM WHERE ngay_xoa IS NULL ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    @Override
    public SanPham findById(Integer id) throws SQLException {
        try (Connection c = Db.conn();
             PreparedStatement ps = Db.prep(c, "SELECT * FROM SAN_PHAM WHERE id = ? AND ngay_xoa IS NULL", id);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? mapRow(rs) : null;
        }
    }

    // Sản phẩm đã nằm trong đơn hoặc phiếu nhập thì không xóa được
    public boolean coDonHoacPhieu(int sanPhamId) throws SQLException {
        return dem("SELECT COUNT(*) FROM CHI_TIET_DON_HANG WHERE san_pham_id = ?", sanPhamId) > 0
                || dem("SELECT COUNT(*) FROM CHI_TIET_PHIEU_NHAP WHERE san_pham_id = ?", sanPhamId) > 0;
    }

    // Gỡ sản phẩm khỏi giỏ hàng trước khi xóa
    public void xoaKhoiGioHang(int sanPhamId) throws SQLException {
        try (Connection c = Db.conn();
             PreparedStatement ps = Db.prep(c, "UPDATE GIO_HANG_CHI_TIET SET ngay_xoa = SYSDATETIME() WHERE san_pham_id = ? AND ngay_xoa IS NULL", sanPhamId)) {
            ps.executeUpdate();
        }
    }

    private int dem(String sql, int thamSo) throws SQLException {
        try (Connection c = Db.conn();
             PreparedStatement ps = Db.prep(c, sql, thamSo);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private SanPham mapRow(ResultSet rs) throws SQLException {
        return new SanPham(
                rs.getInt("id"),
                rs.getString("ten"),
                rs.getString("mo_ta"),
                rs.getString("don_vi"),
                rs.getBigDecimal("gia_tren_don_vi"),
                rs.getBoolean("con_hang"),
                rs.getObject("ngay_tao", LocalDateTime.class),
                rs.getInt("danh_muc_id"),
                rs.getInt("hang_id"),
                rs.getString("nhan_hien_thi"));
    }
}
