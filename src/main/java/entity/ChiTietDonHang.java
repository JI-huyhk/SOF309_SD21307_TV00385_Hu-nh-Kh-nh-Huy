package entity;

import java.math.BigDecimal;

public class ChiTietDonHang {
    private int id;
    private int donHangId;
    private int sanPhamId;
    private BigDecimal soLuong;
    private BigDecimal donGia;

    public ChiTietDonHang() {
    }

    public ChiTietDonHang(int id, int donHangId, int sanPhamId, BigDecimal soLuong, BigDecimal donGia) {
        this.id = id;
        this.donHangId = donHangId;
        this.sanPhamId = sanPhamId;
        this.soLuong = soLuong;
        this.donGia = donGia;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getDonHangId() {
        return donHangId;
    }

    public void setDonHangId(int donHangId) {
        this.donHangId = donHangId;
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

    public BigDecimal getDonGia() {
        return donGia;
    }

    public void setDonGia(BigDecimal donGia) {
        this.donGia = donGia;
    }
}
