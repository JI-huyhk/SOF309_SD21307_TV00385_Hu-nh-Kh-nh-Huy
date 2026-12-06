package entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PhieuNhapKho {
    private int id;
    private String maPhieu;
    private int nhanVienId;
    private LocalDateTime ngayNhap;
    private String nhaCungCap;
    private String ghiChu;
    private BigDecimal tongTien;

    public PhieuNhapKho() {
    }

    public PhieuNhapKho(int id, String maPhieu, int nhanVienId, LocalDateTime ngayNhap,
                        String nhaCungCap, String ghiChu, BigDecimal tongTien) {
        this.id = id;
        this.maPhieu = maPhieu;
        this.nhanVienId = nhanVienId;
        this.ngayNhap = ngayNhap;
        this.nhaCungCap = nhaCungCap;
        this.ghiChu = ghiChu;
        this.tongTien = tongTien;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getMaPhieu() {
        return maPhieu;
    }

    public void setMaPhieu(String maPhieu) {
        this.maPhieu = maPhieu;
    }

    public int getNhanVienId() {
        return nhanVienId;
    }

    public void setNhanVienId(int nhanVienId) {
        this.nhanVienId = nhanVienId;
    }

    public LocalDateTime getNgayNhap() {
        return ngayNhap;
    }

    public void setNgayNhap(LocalDateTime ngayNhap) {
        this.ngayNhap = ngayNhap;
    }

    public String getNhaCungCap() {
        return nhaCungCap;
    }

    public void setNhaCungCap(String nhaCungCap) {
        this.nhaCungCap = nhaCungCap;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }

    public BigDecimal getTongTien() {
        return tongTien;
    }

    public void setTongTien(BigDecimal tongTien) {
        this.tongTien = tongTien;
    }
}
