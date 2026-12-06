package entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class SanPham {
    private int id;
    private String ten;
    private String moTa;
    private String donVi;
    private BigDecimal giaTrenDonVi;
    private boolean conHang;
    private LocalDateTime ngayTao;
    private int danhMucId;
    private int hangId;
    private String nhanHienThi;

    public SanPham() {
    }

    public SanPham(int id, String ten, String moTa, String donVi, BigDecimal giaTrenDonVi, boolean conHang, LocalDateTime ngayTao, int danhMucId, int hangId, String nhanHienThi) {
        this.id = id;
        this.ten = ten;
        this.moTa = moTa;
        this.donVi = donVi;
        this.giaTrenDonVi = giaTrenDonVi;
        this.conHang = conHang;
        this.ngayTao = ngayTao;
        this.danhMucId = danhMucId;
        this.hangId = hangId;
        this.nhanHienThi = nhanHienThi;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTen() {
        return ten;
    }

    public void setTen(String ten) {
        this.ten = ten;
    }

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }

    public String getDonVi() {
        return donVi;
    }

    public void setDonVi(String donVi) {
        this.donVi = donVi;
    }

    public BigDecimal getGiaTrenDonVi() {
        return giaTrenDonVi;
    }

    public void setGiaTrenDonVi(BigDecimal giaTrenDonVi) {
        this.giaTrenDonVi = giaTrenDonVi;
    }

    public boolean isConHang() {
        return conHang;
    }

    public void setConHang(boolean conHang) {
        this.conHang = conHang;
    }

    public LocalDateTime getNgayTao() {
        return ngayTao;
    }

    public void setNgayTao(LocalDateTime ngayTao) {
        this.ngayTao = ngayTao;
    }

    public int getDanhMucId() {
        return danhMucId;
    }

    public void setDanhMucId(int danhMucId) {
        this.danhMucId = danhMucId;
    }

    public int getHangId() {
        return hangId;
    }

    public void setHangId(int hangId) {
        this.hangId = hangId;
    }

    public String getNhanHienThi() {
        return nhanHienThi;
    }

    public void setNhanHienThi(String nhanHienThi) {
        this.nhanHienThi = nhanHienThi;
    }
}
