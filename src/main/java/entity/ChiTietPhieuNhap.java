package entity;

import java.math.BigDecimal;

public class ChiTietPhieuNhap {
    private int id;
    private int phieuNhapId;
    private int sanPhamId;
    private BigDecimal soLuong;
    private BigDecimal giaNhap;
    // thanh_tien do database tính (cột computed), chỉ đọc
    private BigDecimal thanhTien;

    public ChiTietPhieuNhap() {
    }

    public ChiTietPhieuNhap(int id, int phieuNhapId, int sanPhamId, BigDecimal soLuong,
                            BigDecimal giaNhap, BigDecimal thanhTien) {
        this.id = id;
        this.phieuNhapId = phieuNhapId;
        this.sanPhamId = sanPhamId;
        this.soLuong = soLuong;
        this.giaNhap = giaNhap;
        this.thanhTien = thanhTien;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getPhieuNhapId() {
        return phieuNhapId;
    }

    public void setPhieuNhapId(int phieuNhapId) {
        this.phieuNhapId = phieuNhapId;
    }

    public int getSanPhamId() {
        return sanPhamId;
    }

    public void setSanPhamId(int sanPhamId) {
        this.sanPhamId = sanPhamId;
    }

    public BigDecimal getSoLuong() {
        return soLuong;
    }

    public void setSoLuong(BigDecimal soLuong) {
        this.soLuong = soLuong;
    }

    public BigDecimal getGiaNhap() {
        return giaNhap;
    }

    public void setGiaNhap(BigDecimal giaNhap) {
        this.giaNhap = giaNhap;
    }

    public BigDecimal getThanhTien() {
        return thanhTien;
    }

    public void setThanhTien(BigDecimal thanhTien) {
        this.thanhTien = thanhTien;
    }
}
