package servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import service.Shop;
import util.Web;

// /san-pham: danh sách và tìm kiếm (ai cũng xem được)
// /chi-tiet: chi tiết một sản phẩm
@WebServlet({"/san-pham", "/chi-tiet"})
public class ProductServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            if ("/chi-tiet".equals(req.getServletPath())) {
                int id = Web.intParam(req, "id");
                Map<String, Object> sp = Shop.sanPham(id);
                if (sp == null) {
                    Web.flash(req, "loi", "Không tìm thấy sản phẩm");
                    Web.redirect(req, resp, "/san-pham");
                    return;
                }
                req.setAttribute("sp", sp);
                req.setAttribute("thuocTinh", Shop.thuocTinh(id));
                Web.forward(req, resp, "/WEB-INF/views/detail.jsp");
            } else {
                String q = Web.param(req, "q");
                req.setAttribute("q", q);
                phanTrang(req, Shop.timSanPham(q));
                Web.forward(req, resp, "/WEB-INF/views/product.jsp");
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    // Danh sách sản phẩm chia trang, mỗi trang 10 sản phẩm
    private static final int SP_MOI_TRANG = 10;

    private static void phanTrang(HttpServletRequest req, List<Map<String, Object>> ds) {
        int tong = ds.size();
        int soTrang = Math.max(1, (tong + SP_MOI_TRANG - 1) / SP_MOI_TRANG);
        int trang = Math.min(Math.max(1, Web.intParam(req, "trang")), soTrang);
        int tu = (trang - 1) * SP_MOI_TRANG;
        int den = Math.min(tong, tu + SP_MOI_TRANG);
        req.setAttribute("dsSanPham", ds.subList(tu, den));
        req.setAttribute("trangHienTai", trang);
        req.setAttribute("tongTrang", soTrang);
        req.setAttribute("tongSanPham", tong);
    }
}
