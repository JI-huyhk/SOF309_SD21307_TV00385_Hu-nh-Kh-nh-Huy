package servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import service.ChamSoc;
import util.Web;

// Nhân viên xem ảnh chứng thực của một yêu cầu chăm sóc
@WebServlet("/manager/cham-soc/anh")
public class CareAnhServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int id = Web.intParam(req, "id");
        try {
            String ten = ChamSoc.duongDanAnh(id);
            Path file = ten == null ? null : ChamSoc.fileAnh(ten);
            if (file == null || !Files.exists(file)) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            String loai = Files.probeContentType(file);
            resp.setContentType(loai == null ? "application/octet-stream" : loai);
            Files.copy(file, resp.getOutputStream());
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
