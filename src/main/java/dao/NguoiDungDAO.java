package dao;

import entity.NguoiDung;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import util.Db;

// DAO bảng NGUOI_DUNG: chỉ truy vấn database
public class NguoiDungDAO implements CrudDAO<NguoiDung, Integer> {

    @Override
    public int create(NguoiDung entity) throws SQLException {
        try (Connection c = Db.conn();
             PreparedStatement ps = Db.prep(c,
                     "INSERT INTO NGUOI_DUNG (ho_ten, email, password_hash, so_dien_thoai, dia_chi, vai_tro, trang_thai, ngay_tao, ngay_dong_y_thoa_thuan) VALUES (?, ?, ?, ?, ?, ?, COALESCE(?, 'hoat_dong'), COALESCE(?, SYSDATETIME()), ?)",
                     entity.getHoTen(), entity.getEmail(), entity.getPasswordHash(), entity.getSoDienThoai(), entity.getDiaChi(),
                     entity.getVaiTro(), entity.getTrangThai(), entity.getNgayTao(), entity.getNgayDongYThoaThuan())) {
            return ps.executeUpdate();
        }
    }

    // Thêm người dùng mới (trạng thái hoạt động) và trả về id vừa tạo
    public int themVaLayId(NguoiDung entity) throws SQLException {
        try (Connection c = Db.conn();
             PreparedStatement ps = Db.prep(c,
                     "INSERT INTO NGUOI_DUNG (ho_ten, email, password_hash, so_dien_thoai, vai_tro, trang_thai) OUTPUT INSERTED.id VALUES (?, ?, ?, ?, ?, 'hoat_dong')",
                     entity.getHoTen(), entity.getEmail(), entity.getPasswordHash(), entity.getSoDienThoai(), entity.getVaiTro());
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    @Override
    public int update(NguoiDung entity) throws SQLException {
        try (Connection c = Db.conn();
             PreparedStatement ps = Db.prep(c,
                     "UPDATE NGUOI_DUNG SET ho_ten = ?, email = ?, password_hash = ?, so_dien_thoai = ?, dia_chi = ?, vai_tro = ?, trang_thai = ?, ngay_tao = ?, ngay_dong_y_thoa_thuan = ? WHERE id = ?",
                     entity.getHoTen(), entity.getEmail(), entity.getPasswordHash(), entity.getSoDienThoai(), entity.getDiaChi(),
                     entity.getVaiTro(), entity.getTrangThai(), entity.getNgayTao(), entity.getNgayDongYThoaThuan(), entity.getId())) {
            return ps.executeUpdate();
        }
    }

    public int delete(Integer id) throws SQLException {
        try (Connection c = Db.conn();
             PreparedStatement ps = Db.prep(c, "UPDATE NGUOI_DUNG SET trang_thai = 'bi_xoa_mem' WHERE id = ?", id)) {
            return ps.executeUpdate();
        }
    }

    @Override
    public List<NguoiDung> findAll() throws SQLException {
        List<NguoiDung> list = new ArrayList<>();
        try (Connection c = Db.conn();
             PreparedStatement ps = Db.prep(c, "SELECT * FROM NGUOI_DUNG ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    @Override
    public NguoiDung findById(Integer id) throws SQLException {
        try (Connection c = Db.conn();
             PreparedStatement ps = Db.prep(c, "SELECT * FROM NGUOI_DUNG WHERE id = ?", id);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? mapRow(rs) : null;
        }
    }

    public NguoiDung findByEmail(String email) throws SQLException {
        try (Connection c = Db.conn();
             PreparedStatement ps = Db.prep(c, "SELECT * FROM NGUOI_DUNG WHERE email = ?", email);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? mapRow(rs) : null;
        }
    }

    private NguoiDung mapRow(ResultSet rs) throws SQLException {
        return new NguoiDung(
                rs.getInt("id"),
                rs.getString("ho_ten"),
                rs.getString("email"),
                rs.getString("password_hash"),
                rs.getString("so_dien_thoai"),
                rs.getString("dia_chi"),
                rs.getString("vai_tro"),
                rs.getString("trang_thai"),
                rs.getObject("ngay_tao", LocalDateTime.class),
                rs.getObject("ngay_dong_y_thoa_thuan", LocalDateTime.class));
    }
}
