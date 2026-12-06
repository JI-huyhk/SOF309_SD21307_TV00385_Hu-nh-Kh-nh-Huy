package servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import service.Shop;
import util.Web;

// Đơn hàng của khách: danh sách, chi tiết, hủy đơn (chỉ đơn của chính mình)
@WebServlet("/don-hang")
public class OrderServlet extends HttpServlet {

    // Đơn đã kết thúc: không hiện ở "Đơn của tôi", xem trong "Lịch sử mua hàng"
    private static final Set<String> KET_THUC = Set.of("da_giao", "da_huy", "het_hieu_luc", "hu_hai_hoan_tra");

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int uid = (Integer) Web.currentUser(req).get("id");
        int id = Web.intParam(req, "id");
        try {
            if (id > 0) {
                Map<String, Object> don = Shop.donCuaKhach(id, uid);
                if (don == null) {
                    Web.flash(req, "loi", "Không tìm thấy đơn hàng");
                    Web.redirect(req, resp, "/don-hang");
                    return;
                }
                req.setAttribute("don", don);
                req.setAttribute("chiTiet", Shop.chiTietDon(id));
                Web.forward(req, resp, "/WEB-INF/views/order-detail.jsp");
            } else {
                List<Map<String, Object>> dangXuLy = new ArrayList<>();
                for (Map<String, Object> d : Shop.donCuaKhach(uid)) {
                    if (!KET_THUC.contains(d.get("trang_thai_don"))) {
                        dangXuLy.add(d);
                    }
                }
                req.setAttribute("dsDon", dangXuLy);
                Web.forward(req, resp, "/WEB-INF/views/order-list.jsp");
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int uid = (Integer) Web.currentUser(req).get("id");
        int donId = Web.intParam(req, "don_id");
        try {
            if (Shop.huyDonKhach(donId, uid, Web.param(req, "ly_do"))) {
                Web.flash(req, "thongBao", "Đã hủy đơn hàng");
            } else {
                Web.flash(req, "loi", "Đơn này không còn hủy được");
            }
        } catch (IllegalArgumentException e) {
            Web.flash(req, "loi", e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            Web.flash(req, "loi", "Lỗi hệ thống, vui lòng thử lại");
        }
        Web.redirect(req, resp, "/don-hang?id=" + donId);
    }
}
