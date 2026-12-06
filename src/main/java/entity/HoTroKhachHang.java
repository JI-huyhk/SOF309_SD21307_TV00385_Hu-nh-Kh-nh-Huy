package entity;

import java.time.LocalDateTime;

public class HoTroKhachHang {
    private int id;
    private int nguoiDungId;
    private Integer nguoiXuLyId;
    private String tieuDe;
    private String noiDungGui;
    private String phanHoiNv;
    private String trangThai;
    private LocalDateTime ngayGui;
    private LocalDateTime ngayPhanHoi;

    public HoTroKhachHang() {
    }

    public HoTroKhachHang(int id, int nguoiDungId, Integer nguoiXuLyId, String tieuDe, String noiDungGui, String phanHoiNv, String trangThai, LocalDateTime ngayGui, LocalDateTime ngayPhanHoi) {
        this.id = id;
        this.nguoiDungId = nguoiDungId;
        this.nguoiXuLyId = nguoiXuLyId;
        this.tieuDe = tieuDe;
        this.noiDungGui = noiDungGui;
        this.phanHoiNv = phanHoiNv;
        this.trangThai = trangThai;
        this.ngayGui = ngayGui;
        this.ngayPhanHoi = ngayPhanHoi;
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

    public Integer getNguoiXuLyId() {
        return nguoiXuLyId;
    }

    public void setNguoiXuLyId(Integer nguoiXuLyId) {
        this.nguoiXuLyId = nguoiXuLyId;
    }

    public String getTieuDe() {
        return tieuDe;
    }

    public void setTieuDe(String tieuDe) {
        this.tieuDe = tieuDe;
    }

    public String getNoiDungGui() {
        return noiDungGui;
    }

    public void setNoiDungGui(String noiDungGui) {
        this.noiDungGui = noiDungGui;
    }

    public String getPhanHoiNv() {
        return phanHoiNv;
    }

    public void setPhanHoiNv(String phanHoiNv) {
        this.phanHoiNv = phanHoiNv;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public LocalDateTime getNgayGui() {
        return ngayGui;
    }

    public void setNgayGui(LocalDateTime ngayGui) {
        this.ngayGui = ngayGui;
    }

    public LocalDateTime getNgayPhanHoi() {
        return ngayPhanHoi;
    }

    public void setNgayPhanHoi(LocalDateTime ngayPhanHoi) {
        this.ngayPhanHoi = ngayPhanHoi;
    }
}
