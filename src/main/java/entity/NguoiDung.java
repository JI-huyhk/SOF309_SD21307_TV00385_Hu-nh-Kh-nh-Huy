package entity;

import java.time.LocalDateTime;

public class NguoiDung {
    private int id;
    private String hoTen;
    private String email;
    private String passwordHash;
    private String soDienThoai;
    private String diaChi;
    private String vaiTro;
    private String trangThai;
    private LocalDateTime ngayTao;
    private LocalDateTime ngayDongYThoaThuan;

    public NguoiDung() {
    }

    public NguoiDung(int id, String hoTen, String email, String passwordHash, String soDienThoai, String diaChi, String vaiTro, String trangThai, LocalDateTime ngayTao, LocalDateTime ngayDongYThoaThuan) {
        this.id = id;
        this.hoTen = hoTen;
        this.email = email;
        this.passwordHash = passwordHash;
        this.soDienThoai = soDienThoai;
        this.diaChi = diaChi;
        this.vaiTro = vaiTro;
        this.trangThai = trangThai;
        this.ngayTao = ngayTao;
        this.ngayDongYThoaThuan = ngayDongYThoaThuan;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getHoTen() {
        return hoTen;
    }

    public void setHoTen(String hoTen) {
        this.hoTen = hoTen;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getSoDienThoai() {
        return soDienThoai;
    }

    public void setSoDienThoai(String soDienThoai) {
        this.soDienThoai = soDienThoai;
    }

    public String getDiaChi() {
        return diaChi;
    }

    public void setDiaChi(String diaChi) {
        this.diaChi = diaChi;
    }

    public String getVaiTro() {
        return vaiTro;
    }

    public void setVaiTro(String vaiTro) {
        this.vaiTro = vaiTro;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public LocalDateTime getNgayTao() {
        return ngayTao;
    }

    public void setNgayTao(LocalDateTime ngayTao) {
        this.ngayTao = ngayTao;
    }

    public LocalDateTime getNgayDongYThoaThuan() {
        return ngayDongYThoaThuan;
    }

    public void setNgayDongYThoaThuan(LocalDateTime ngayDongYThoaThuan) {
        this.ngayDongYThoaThuan = ngayDongYThoaThuan;
    }
}
