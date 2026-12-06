package servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import service.ChamCong;
import util.Web;

// Admin: thống kê chấm công theo từng nhân viên trong một khoảng ngày
@WebServlet("/admin/thong-ke-nhan-vien")
public class ThongKeNhanVienServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        LocalDate hom = ChamCong.homNay();
        LocalDate tu = ngay(Web.param(req, "tu"), hom.withDayOfMonth(1));
        LocalDate den = ngay(Web.param(req, "den"), hom);
        if (tu.isAfter(den)) {
            LocalDate tmp = tu;
            tu = den;
            den = tmp;
        }
        try {
            req.setAttribute("tu", tu.toString());
            req.setAttribute("den", den.toString());
            req.setAttribute("dsNhanVien", ChamCong.thongKeNhanVien(tu, den));
            Web.forward(req, resp, "/WEB-INF/views/admin-thong-ke-nhan-vien.jsp");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private static LocalDate ngay(String s, LocalDate mac) {
        try {
            return s == null || s.isBlank() ? mac : LocalDate.parse(s.trim());
        } catch (DateTimeParseException e) {
            return mac;
        }
    }
}
