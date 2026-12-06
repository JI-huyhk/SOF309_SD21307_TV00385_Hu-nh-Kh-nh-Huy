package entity;

import java.time.LocalDate;

public class ChamCongNgay {
    private int id;
    private int nguoiDungId;
    private LocalDate ngay;
    private String trangThaiNgay;
    private String ghiChu;

    public ChamCongNgay() {
    }

    public ChamCongNgay(int id, int nguoiDungId, LocalDate ngay, String trangThaiNgay, String ghiChu) {
        this.id = id;
        this.nguoiDungId = nguoiDungId;
        this.ngay = ngay;
        this.trangThaiNgay = trangThaiNgay;
        this.ghiChu = ghiChu;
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

    public LocalDate getNgay() {
        return ngay;
    }

    public void setNgay(LocalDate ngay) {
        this.ngay = ngay;
    }

    public String getTrangThaiNgay() {
        return trangThaiNgay;
    }

    public void setTrangThaiNgay(String trangThaiNgay) {
        this.trangThaiNgay = trangThaiNgay;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }
}
