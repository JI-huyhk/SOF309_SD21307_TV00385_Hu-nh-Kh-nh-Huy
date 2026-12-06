package servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import service.Shop;
import util.Web;

// Giỏ hàng: chỉ khách đã đăng nhập (RoleFilter đã chặn khách vãng lai)
@WebServlet("/gio-hang")
public class CartServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int uid = (Integer) Web.currentUser(req).get("id");
        try {
            List<Map<String, Object>> gio = Shop.gioHang(uid);
            req.setAttribute("gio", gio);
            req.setAttribute("tongHang", Shop.tongHang(gio));
            req.setAttribute("tongSoLuong", Shop.tongSoLuong(gio));
            Web.forward(req, resp, "/WEB-INF/views/cart.jsp");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    // action: them | capnhat | xoa
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int uid = (Integer) Web.currentUser(req).get("id");
        String action = Web.param(req, "action");
        int spId = Web.intParam(req, "san_pham_id");
        try {
            BigDecimal soLuong = Web.soThapPhan(Web.param(req, "so_luong"));
            switch (action) {
                case "them" -> Shop.themGio(uid, spId, soLuong);
                case "capnhat" -> Shop.capNhatGio(uid, spId, soLuong);
                case "xoa" -> Shop.xoaGio(uid, spId);
                default -> throw new IllegalArgumentException("Thao tác không hợp lệ");
            }
            Web.flash(req, "thongBao", "xoa".equals(action) ? "Đã xóa khỏi giỏ hàng" : "Đã cập nhật giỏ hàng");
        } catch (IllegalArgumentException e) {
            Web.flash(req, "loi", e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            Web.flash(req, "loi", "Lỗi hệ thống, vui lòng thử lại");
        }
        // Thêm vào giỏ: ở lại trang chi tiết và chỉ hiện thông báo; muốn xem thì vào giỏ hàng
        if ("them".equals(action)) {
            Web.redirect(req, resp, "/chi-tiet?id=" + spId);
        } else {
            Web.redirect(req, resp, "/gio-hang");
        }
    }
}
