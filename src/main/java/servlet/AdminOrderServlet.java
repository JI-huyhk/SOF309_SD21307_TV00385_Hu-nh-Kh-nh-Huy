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
import service.QuaHan;
import service.Shop;
import util.Web;

// Admin xem đơn hàng, chỉ đọc. Không có thao tác xử lý đơn (việc của nhân viên).
@WebServlet("/admin/don-hang")
public class AdminOrderServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int id = Web.intParam(req, "id");
        try {
            if (id > 0) {
                Map<String, Object> don = Shop.don(id);
                if (don == null) {
                    Web.flash(req, "loi", "Không tìm thấy đơn hàng");
                    Web.redirect(req, resp, "/admin/don-hang");
                    return;
                }
                req.setAttribute("don", don);
                req.setAttribute("chiTiet", Shop.chiTietDon(id));
                req.setAttribute("ghiChu", Shop.ghiChu(id));
                Web.forward(req, resp, "/WEB-INF/views/admin-order-detail.jsp");
            } else {
                String loc = Web.param(req, "trang_thai");
                req.setAttribute("locTrangThai", loc);
                List<Map<String, Object>> ds;
                if ("qua_han".equals(loc) || "khong_hieu_luc".equals(loc)) {
                    ds = new ArrayList<>();
                    for (int maDon : QuaHan.donIdTheoMuc(loc)) {
                        ds.add(Shop.don(maDon));
                    }
                } else {
                    ds = Shop.donNhanVien(loc);
                }
                phanTrang(req, ds);
                Web.forward(req, resp, "/WEB-INF/views/admin-orders.jsp");
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    // Chia danh sách đơn thành các trang 10 đơn. Trang không hợp lệ thì lấy trang gần nhất.
    private static final int DON_MOI_TRANG = 10;

    private static void phanTrang(HttpServletRequest req, List<Map<String, Object>> ds) {
        int tong = ds.size();
        int soTrang = Math.max(1, (tong + DON_MOI_TRANG - 1) / DON_MOI_TRANG);
        int trang = Math.min(Math.max(1, Web.intParam(req, "trang")), soTrang);
        int tu = (trang - 1) * DON_MOI_TRANG;
        int den = Math.min(tong, tu + DON_MOI_TRANG);
        req.setAttribute("dsDon", ds.subList(tu, den));
        req.setAttribute("trangHienTai", trang);
        req.setAttribute("tongTrang", soTrang);
        req.setAttribute("tongDon", tong);
    }
}
