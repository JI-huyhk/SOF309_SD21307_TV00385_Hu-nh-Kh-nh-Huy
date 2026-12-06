package servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import service.ChamCong;
import util.Web;

// Admin: danh sách đơn xin nghỉ của nhân viên, duyệt hoặc từ chối
@WebServlet("/admin/don-nghi")
public class AdminDonNghiServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setAttribute("dsXinNghi", ChamCong.dsXinNghi());
            Web.forward(req, resp, "/WEB-INF/views/admin-don-nghi.jsp");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int id = Web.intParam(req, "id");
        String hanhDong = Web.param(req, "hanh_dong");
        try {
            if (!"duyet".equals(hanhDong) && !"tu_choi".equals(hanhDong)) {
                throw new IllegalArgumentException("Thao tác không hợp lệ");
            }
            if (ChamCong.duyetNghi(id, "duyet".equals(hanhDong))) {
                Web.flash(req, "thongBao", "duyet".equals(hanhDong) ? "Đã duyệt đơn xin nghỉ" : "Đã từ chối đơn xin nghỉ");
            } else {
                Web.flash(req, "loi", "Đơn này đã được xử lý trước đó");
            }
        } catch (IllegalArgumentException e) {
            Web.flash(req, "loi", e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            Web.flash(req, "loi", "Lỗi hệ thống, vui lòng thử lại");
        }
        Web.redirect(req, resp, "/admin/don-nghi");
    }
}
