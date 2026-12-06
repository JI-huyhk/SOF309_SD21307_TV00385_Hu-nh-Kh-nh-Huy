package entity;

import java.math.BigDecimal;

public class GioHangChiTiet {
    private int id;
    private int nguoiDungId;
    private int sanPhamId;
    private BigDecimal soLuong;

    public GioHangChiTiet() {
    }

    public GioHangChiTiet(int id, int nguoiDungId, int sanPhamId, BigDecimal soLuong) {
        this.id = id;
        this.nguoiDungId = nguoiDungId;
        this.sanPhamId = sanPhamId;
        this.soLuong = soLuong;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getNguoiDungId() {
        return nguoiDungId;
    }

    public void setNguoiDungId(int nguoiDungId) {
        this.nguoiDungId = nguoiDungId;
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
}
