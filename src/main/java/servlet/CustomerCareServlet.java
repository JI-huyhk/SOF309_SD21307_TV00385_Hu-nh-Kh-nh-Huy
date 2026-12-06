package servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import java.io.IOException;
import java.sql.SQLException;
import service.ChamSoc;
import service.Shop;
import util.Web;

// Khách đã đăng nhập: gửi yêu cầu chăm sóc về đơn (kèm ảnh chứng thực nếu có) và xem phản hồi
@WebServlet("/cham-soc")
@MultipartConfig(maxFileSize = 5L * 1024 * 1024)
public class CustomerCareServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int uid = (Integer) Web.currentUser(req).get("id");
        try {
            req.setAttribute("dsDon", Shop.donCuaKhach(uid));
            req.setAttribute("dsYeuCau", ChamSoc.cuaKhach(uid));
            Web.forward(req, resp, "/WEB-INF/views/cham-soc.jsp");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int uid = (Integer) Web.currentUser(req).get("id");
        int donId = Web.intParam(req, "don_id");
        try {
            Part anh = req.getPart("anh");
            ChamSoc.guiYeuCau(uid, donId, Web.param(req, "loai"), Web.param(req, "mo_ta"), anh);
            Web.flash(req, "thongBao", "Đã gửi yêu cầu, nhân viên sẽ phản hồi cho bạn");
        } catch (IllegalArgumentException e) {
            Web.flash(req, "loi", e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            Web.flash(req, "loi", "Lỗi hệ thống, vui lòng thử lại");
        }
        Web.redirect(req, resp, "/cham-soc");
    }
}
