package servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import service.AnhSanPham;
import util.Web;

// Phục vụ ảnh sản phẩm: /anh-san-pham?id=... Không có ảnh thì trả 404 (trang hiển thị sẽ ẩn ảnh đó)
@WebServlet("/anh-san-pham")
public class AnhSanPhamServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int id = Web.intParam(req, "id");
        Path file = AnhSanPham.timAnh(id);
        if (file == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        String loai = Files.probeContentType(file);
        resp.setContentType(loai == null ? "application/octet-stream" : loai);
        resp.setHeader("Cache-Control", "public, max-age=300");
        Files.copy(file, resp.getOutputStream());
    }
}
