package entity;

public class DanhMuc {
    private int id;
    private String ten;
    private String moTa;
    private Integer danhMucChaId;

    public DanhMuc() {
    }

    public DanhMuc(int id, String ten, String moTa, Integer danhMucChaId) {
        this.id = id;
        this.ten = ten;
        this.moTa = moTa;
        this.danhMucChaId = danhMucChaId;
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

    public Integer getDanhMucChaId() {
        return danhMucChaId;
    }

    public void setDanhMucChaId(Integer danhMucChaId) {
        this.danhMucChaId = danhMucChaId;
    }
}
