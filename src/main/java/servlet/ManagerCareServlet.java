package servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import service.ChamSoc;
import util.Web;

// Nhân viên: xem yêu cầu chăm sóc khách hàng, xem ảnh và phản hồi
@WebServlet("/manager/cham-soc")
public class ManagerCareServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String trang = Web.param(req, "trang_thai");
        try {
            req.setAttribute("locTrangThai", trang);
            req.setAttribute("dsYeuCau", ChamSoc.danhSachNhanVien(trang));
            Web.forward(req, resp, "/WEB-INF/views/manager-cham-soc.jsp");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int nhanVienId = (Integer) Web.currentUser(req).get("id");
        int id = Web.intParam(req, "id");
        try {
            if (ChamSoc.phanHoi(id, nhanVienId, Web.param(req, "phan_hoi"))) {
                Web.flash(req, "thongBao", "Đã lưu phản hồi cho khách");
            } else {
                Web.flash(req, "loi", "Không tìm thấy yêu cầu");
            }
        } catch (IllegalArgumentException e) {
            Web.flash(req, "loi", e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            Web.flash(req, "loi", "Lỗi hệ thống, vui lòng thử lại");
        }
        Web.redirect(req, resp, "/manager/cham-soc");
    }
}
