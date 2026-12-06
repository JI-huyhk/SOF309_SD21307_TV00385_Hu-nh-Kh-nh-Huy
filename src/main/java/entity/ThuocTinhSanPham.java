package entity;

public class ThuocTinhSanPham {
    private int id;
    private int sanPhamId;
    private String tenThuocTinh;
    private String giaTri;

    public ThuocTinhSanPham() {
    }

    public ThuocTinhSanPham(int id, int sanPhamId, String tenThuocTinh, String giaTri) {
        this.id = id;
        this.sanPhamId = sanPhamId;
        this.tenThuocTinh = tenThuocTinh;
        this.giaTri = giaTri;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getSanPhamId() {
        return sanPhamId;
    }

    public void setSanPhamId(int sanPhamId) {
        this.sanPhamId = sanPhamId;
    }

    public String getTenThuocTinh() {
        return tenThuocTinh;
    }

    public void setTenThuocTinh(String tenThuocTinh) {
        this.tenThuocTinh = tenThuocTinh;
    }

    public String getGiaTri() {
        return giaTri;
    }

    public void setGiaTri(String giaTri) {
        this.giaTri = giaTri;
    }
}
