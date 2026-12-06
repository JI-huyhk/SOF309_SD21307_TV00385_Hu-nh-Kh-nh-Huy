package entity;

import java.time.LocalDateTime;

public class GhiChuNoiBo {
    private int id;
    private int donHangId;
    private int nguoiVietId;
    private String noiDung;
    private LocalDateTime ngayTao;

    public GhiChuNoiBo() {
    }

    public GhiChuNoiBo(int id, int donHangId, int nguoiVietId, String noiDung, LocalDateTime ngayTao) {
        this.id = id;
        this.donHangId = donHangId;
        this.nguoiVietId = nguoiVietId;
        this.noiDung = noiDung;
        this.ngayTao = ngayTao;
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

    public int getNguoiVietId() {
        return nguoiVietId;
    }

    public void setNguoiVietId(int nguoiVietId) {
        this.nguoiVietId = nguoiVietId;
    }

    public String getNoiDung() {
        return noiDung;
    }

    public void setNoiDung(String noiDung) {
        this.noiDung = noiDung;
    }

    public LocalDateTime getNgayTao() {
        return ngayTao;
    }

    public void setNgayTao(LocalDateTime ngayTao) {
        this.ngayTao = ngayTao;
    }
}
