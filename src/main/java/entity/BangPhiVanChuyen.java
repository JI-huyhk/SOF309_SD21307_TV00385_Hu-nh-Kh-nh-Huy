package entity;

import java.math.BigDecimal;

public class BangPhiVanChuyen {
    private int id;
    private String loaiXe;
    private BigDecimal bacKmTu;
    private BigDecimal bacKmDen;
    private BigDecimal bacKgTu;
    private BigDecimal bacKgDen;
    private BigDecimal phi;

    public BangPhiVanChuyen() {
    }

    public BangPhiVanChuyen(int id, String loaiXe, BigDecimal bacKmTu, BigDecimal bacKmDen, BigDecimal bacKgTu, BigDecimal bacKgDen, BigDecimal phi) {
        this.id = id;
        this.loaiXe = loaiXe;
        this.bacKmTu = bacKmTu;
        this.bacKmDen = bacKmDen;
        this.bacKgTu = bacKgTu;
        this.bacKgDen = bacKgDen;
        this.phi = phi;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getLoaiXe() {
        return loaiXe;
    }

    public void setLoaiXe(String loaiXe) {
        this.loaiXe = loaiXe;
    }

    public BigDecimal getBacKmTu() {
        return bacKmTu;
    }

    public void setBacKmTu(BigDecimal bacKmTu) {
        this.bacKmTu = bacKmTu;
    }

    public BigDecimal getBacKmDen() {
        return bacKmDen;
    }

    public void setBacKmDen(BigDecimal bacKmDen) {
        this.bacKmDen = bacKmDen;
    }

    public BigDecimal getBacKgTu() {
        return bacKgTu;
    }

    public void setBacKgTu(BigDecimal bacKgTu) {
        this.bacKgTu = bacKgTu;
    }

    public BigDecimal getBacKgDen() {
        return bacKgDen;
    }

    public void setBacKgDen(BigDecimal bacKgDen) {
        this.bacKgDen = bacKgDen;
    }

    public BigDecimal getPhi() {
        return phi;
    }

    public void setPhi(BigDecimal phi) {
        this.phi = phi;
    }
}
