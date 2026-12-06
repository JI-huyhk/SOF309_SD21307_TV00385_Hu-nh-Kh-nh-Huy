package servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import service.LichSuNghi;
import util.Web;

// Admin: lịch sử nghỉ của nhân viên (đơn chờ duyệt, đã duyệt, đã từ chối)
@WebServlet("/admin/lich-su-nghi")
public class AdminLichSuNghiServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setAttribute("dsLichSu", LichSuNghi.danhSach());
            Web.forward(req, resp, "/WEB-INF/views/admin-lich-su-nghi.jsp");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
