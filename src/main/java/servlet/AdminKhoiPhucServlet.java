package servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import service.KhoiPhuc;
import util.Web;

// Admin: xem và khôi phục hãng, danh mục, sản phẩm đã xóa mềm
@WebServlet("/admin/khoi-phuc")
public class AdminKhoiPhucServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setAttribute("dsHang", KhoiPhuc.hangDaXoa());
            req.setAttribute("dsDanhMuc", KhoiPhuc.danhMucDaXoa());
            req.setAttribute("dsSanPham", KhoiPhuc.sanPhamDaXoa());
            Web.forward(req, resp, "/WEB-INF/views/admin-khoi-phuc.jsp");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String loai = Web.param(req, "loai");
        int id = Web.intParam(req, "id");
        try {
            if ("hang".equals(loai)) {
                KhoiPhuc.khoiPhucHang(id);
            } else if ("danh_muc".equals(loai)) {
                KhoiPhuc.khoiPhucDanhMuc(id);
            } else if ("san_pham".equals(loai)) {
                KhoiPhuc.khoiPhucSanPham(id);
            } else {
                throw new IllegalArgumentException("Loại dữ liệu không hợp lệ");
            }
            Web.flash(req, "thongBao", "Đã khôi phục");
        } catch (IllegalArgumentException e) {
            Web.flash(req, "loi", e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            Web.flash(req, "loi", "Lỗi hệ thống, vui lòng thử lại");
        }
        Web.redirect(req, resp, "/admin/khoi-phuc");
    }
}
