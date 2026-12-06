package service;

import jakarta.servlet.http.Part;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.UUID;

// Ảnh sản phẩm: file lưu trên server, tên file theo mã sản phẩm (ví dụ 12.jpg). Không cần cột trong DB.
public final class AnhSanPham {

    public static final long CO_TOI_DA = 2L * 1024 * 1024;
    private static final List<String> DUOI_ANH = List.of(".jpg", ".jpeg", ".png", ".webp", ".gif");

    private AnhSanPham() {
    }

    // Ảnh đã đọc và kiểm tra, sẵn sàng ghi ra đĩa
    public record Anh(byte[] noiDung, String duoi) {
    }

    // Kiểm tra dung lượng và định dạng, rồi đọc toàn bộ nội dung vào bộ nhớ
    public static Anh docVaKiemTra(Part part) throws IOException {
        if (part.getSize() > CO_TOI_DA) {
            throw new IllegalArgumentException("Ảnh tối đa 2 MB");
        }
        String ten = part.getSubmittedFileName() == null ? "" : part.getSubmittedFileName().toLowerCase();
        String duoi = ten.contains(".") ? ten.substring(ten.lastIndexOf('.')) : "";
        if (!DUOI_ANH.contains(duoi)) {
            throw new IllegalArgumentException("Chỉ nhận ảnh jpg, png, webp hoặc gif");
        }
        byte[] noiDung;
        try (InputStream in = part.getInputStream()) {
            noiDung = in.readAllBytes();
        }
        if (noiDung.length > CO_TOI_DA) {
            throw new IllegalArgumentException("Ảnh tối đa 2 MB");
        }
        return new Anh(noiDung, duoi);
    }

    // Ghi ảnh cho sản phẩm; xóa ảnh cũ (kể cả đuôi khác) trước khi ghi
    public static void ghi(int spId, Anh anh) throws IOException {
        xoa(spId);
        Files.write(thuMuc().resolve(spId + anh.duoi()), anh.noiDung(),
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
    }

    public static void xoa(int spId) throws IOException {
        Path dir = thuMuc();
        for (String duoi : DUOI_ANH) {
            Files.deleteIfExists(dir.resolve(spId + duoi));
        }
    }

    // File ảnh của sản phẩm, hoặc null nếu chưa có ảnh
    public static Path timAnh(int spId) throws IOException {
        Path dir = thuMuc();
        for (String duoi : DUOI_ANH) {
            Path p = dir.resolve(spId + duoi);
            if (Files.exists(p)) {
                return p;
            }
        }
        return null;
    }

    public static Path thuMuc() throws IOException {
        String goc = System.getProperty("catalina.base", System.getProperty("java.io.tmpdir"));
        Path dir = Path.of(goc, "webshop-uploads", "san-pham");
        Files.createDirectories(dir);
        return dir;
    }
}
