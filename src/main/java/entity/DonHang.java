package entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class DonHang {
    private int id;
    private String maDon;
    private int nguoiDatId;
    private Integer nguoiDuyetId;
    private LocalDateTime ngayDat;
    private LocalDate ngayNhanDuKien;
    private LocalDateTime ngayGiaoThucTe;
    private String hinhThucGiao;
    private String bienSo;
    private String tenTaiXe;
    private String sdtTaiXe;
    private String loaiXe;
    private BigDecimal khoangCachKm;
    private BigDecimal khoiLuongKg;
    private BigDecimal phiVanChuyen;
    private String trangThaiDon;
    private BigDecimal tienDaTra;
    private BigDecimal tongTien;
    private String loaiHuy;
    private String lyDoHuy;
    private String khoPhuTrach;

    public DonHang() {
    }

    public DonHang(int id, String maDon, int nguoiDatId, Integer nguoiDuyetId, LocalDateTime ngayDat, LocalDate ngayNhanDuKien, LocalDateTime ngayGiaoThucTe, String hinhThucGiao, String bienSo, String tenTaiXe, String sdtTaiXe, String loaiXe, BigDecimal khoangCachKm, BigDecimal khoiLuongKg, BigDecimal phiVanChuyen, String trangThaiDon, BigDecimal tienDaTra, BigDecimal tongTien, String loaiHuy, String lyDoHuy, String khoPhuTrach) {
        this.id = id;
        this.maDon = maDon;
        this.nguoiDatId = nguoiDatId;
        this.nguoiDuyetId = nguoiDuyetId;
        this.ngayDat = ngayDat;
        this.ngayNhanDuKien = ngayNhanDuKien;
        this.ngayGiaoThucTe = ngayGiaoThucTe;
        this.hinhThucGiao = hinhThucGiao;
        this.bienSo = bienSo;
        this.tenTaiXe = tenTaiXe;
        this.sdtTaiXe = sdtTaiXe;
        this.loaiXe = loaiXe;
        this.khoangCachKm = khoangCachKm;
        this.khoiLuongKg = khoiLuongKg;
        this.phiVanChuyen = phiVanChuyen;
        this.trangThaiDon = trangThaiDon;
        this.tienDaTra = tienDaTra;
        this.tongTien = tongTien;
        this.loaiHuy = loaiHuy;
        this.lyDoHuy = lyDoHuy;
        this.khoPhuTrach = khoPhuTrach;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getMaDon() {
        return maDon;
    }

    public void setMaDon(String maDon) {
        this.maDon = maDon;
    }

    public int getNguoiDatId() {
        return nguoiDatId;
    }

    public void setNguoiDatId(int nguoiDatId) {
        this.nguoiDatId = nguoiDatId;
    }

    public Integer getNguoiDuyetId() {
        return nguoiDuyetId;
    }

    public void setNguoiDuyetId(Integer nguoiDuyetId) {
        this.nguoiDuyetId = nguoiDuyetId;
    }

    public LocalDateTime getNgayDat() {
        return ngayDat;
    }

    public void setNgayDat(LocalDateTime ngayDat) {
        this.ngayDat = ngayDat;
    }

    public LocalDate getNgayNhanDuKien() {
        return ngayNhanDuKien;
    }

    public void setNgayNhanDuKien(LocalDate ngayNhanDuKien) {
        this.ngayNhanDuKien = ngayNhanDuKien;
    }

    public LocalDateTime getNgayGiaoThucTe() {
        return ngayGiaoThucTe;
    }

    public void setNgayGiaoThucTe(LocalDateTime ngayGiaoThucTe) {
        this.ngayGiaoThucTe = ngayGiaoThucTe;
    }

    public String getHinhThucGiao() {
        return hinhThucGiao;
    }

    public void setHinhThucGiao(String hinhThucGiao) {
        this.hinhThucGiao = hinhThucGiao;
    }

    public String getBienSo() {
        return bienSo;
    }

    public void setBienSo(String bienSo) {
        this.bienSo = bienSo;
    }

    public String getTenTaiXe() {
        return tenTaiXe;
    }

    public void setTenTaiXe(String tenTaiXe) {
        this.tenTaiXe = tenTaiXe;
    }

    public String getSdtTaiXe() {
        return sdtTaiXe;
    }

    public void setSdtTaiXe(String sdtTaiXe) {
        this.sdtTaiXe = sdtTaiXe;
    }

    public String getLoaiXe() {
        return loaiXe;
    }

    public void setLoaiXe(String loaiXe) {
        this.loaiXe = loaiXe;
    }

    public BigDecimal getKhoangCachKm() {
        return khoangCachKm;
    }

    public void setKhoangCachKm(BigDecimal khoangCachKm) {
        this.khoangCachKm = khoangCachKm;
    }

    public BigDecimal getKhoiLuongKg() {
        return khoiLuongKg;
    }

    public void setKhoiLuongKg(BigDecimal khoiLuongKg) {
        this.khoiLuongKg = khoiLuongKg;
    }

    public BigDecimal getPhiVanChuyen() {
        return phiVanChuyen;
    }

    public void setPhiVanChuyen(BigDecimal phiVanChuyen) {
        this.phiVanChuyen = phiVanChuyen;
    }

    public String getTrangThaiDon() {
        return trangThaiDon;
    }

    public void setTrangThaiDon(String trangThaiDon) {
        this.trangThaiDon = trangThaiDon;
    }

    public BigDecimal getTienDaTra() {
        return tienDaTra;
    }

    public void setTienDaTra(BigDecimal tienDaTra) {
        this.tienDaTra = tienDaTra;
    }

    public BigDecimal getTongTien() {
        return tongTien;
    }

    public void setTongTien(BigDecimal tongTien) {
        this.tongTien = tongTien;
    }

    public String getLoaiHuy() {
        return loaiHuy;
    }

    public void setLoaiHuy(String loaiHuy) {
        this.loaiHuy = loaiHuy;
    }

    public String getLyDoHuy() {
        return lyDoHuy;
    }

    public void setLyDoHuy(String lyDoHuy) {
        this.lyDoHuy = lyDoHuy;
    }

    public String getKhoPhuTrach() {
        return khoPhuTrach;
    }

    public void setKhoPhuTrach(String khoPhuTrach) {
        this.khoPhuTrach = khoPhuTrach;
    }
}
