package servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import service.NhanSanPham;
import service.QuanLySanPham;
import service.Shop;
import util.Web;

// Admin: danh sách sản phẩm (có lọc top bán chạy), bật/tắt còn hàng, gán nhãn, xóa sản phẩm
@WebServlet("/admin/san-pham")
public class AdminProductServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        boolean top10 = "top10".equals(Web.param(req, "loc"));
        try {
            req.setAttribute("dsSanPham", NhanSanPham.dsAdmin(top10));
            req.setAttribute("loc", top10 ? "top10" : "all");
            Web.forward(req, resp, "/WEB-INF/views/admin-products.jsp");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int spId = Web.intParam(req, "san_pham_id");
        String loc = "top10".equals(Web.param(req, "loc")) ? "top10" : "all";
        String hanhDong = Web.param(req, "hanh_dong");
        try {
            if ("nhan".equals(hanhDong)) {
                if (NhanSanPham.datNhan(spId, Web.param(req, "nhan"))) {
                    Web.flash(req, "thongBao", "Đã cập nhật nhãn sản phẩm");
                } else {
                    Web.flash(req, "loi", "Không tìm thấy sản phẩm");
                }
            } else if ("xoa".equals(hanhDong)) {
                QuanLySanPham.xoa(spId);
                Web.flash(req, "thongBao", "Đã xóa sản phẩm");
            } else {
                boolean conHang = "1".equals(Web.param(req, "con_hang"));
                if (Shop.datConHang(spId, conHang)) {
                    Web.flash(req, "thongBao", conHang ? "Đã bật còn hàng" : "Đã tắt còn hàng");
                } else {
                    Web.flash(req, "loi", "Không tìm thấy sản phẩm");
                }
            }
        } catch (IllegalArgumentException e) {
            Web.flash(req, "loi", e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            Web.flash(req, "loi", "Lỗi hệ thống, vui lòng thử lại");
        }
        Web.redirect(req, resp, "/admin/san-pham?loc=" + loc);
    }
}
