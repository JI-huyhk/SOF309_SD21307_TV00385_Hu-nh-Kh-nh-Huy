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
import java.util.HashMap;
import java.util.Map;
import service.AnhSanPham;
import service.QuanLySanPham;
import util.Web;

// Admin: form thêm mới hoặc sửa sản phẩm
@WebServlet("/admin/san-pham/form")
@MultipartConfig(maxFileSize = 2L * 1024 * 1024, maxRequestSize = 3L * 1024 * 1024)
public class AdminProductFormServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int id = Web.intParam(req, "id");
        try {
            Map<String, Object> sp;
            if (id > 0) {
                sp = QuanLySanPham.chiTiet(id);
                if (sp == null) {
                    Web.flash(req, "loi", "Không tìm thấy sản phẩm");
                    Web.redirect(req, resp, "/admin/san-pham");
                    return;
                }
            } else {
                sp = new HashMap<>();
                sp.put("id", 0);
                sp.put("ten", "");
                sp.put("mo_ta", "");
                sp.put("don_vi", "m");
                sp.put("gia", "");
                sp.put("con_hang", Boolean.TRUE);
                sp.put("danh_muc_id", 0);
                sp.put("hang_id", 0);
            }
            nap(req, sp, id <= 0);
            Web.forward(req, resp, "/WEB-INF/views/admin-product-form.jsp");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int id = Web.intParam(req, "id");
        String gia = Web.param(req, "gia");
        boolean conHang = "1".equals(Web.param(req, "con_hang"));
        int danhMucId = Web.intParam(req, "danh_muc_id");
        int hangId = Web.intParam(req, "hang_id");
        try {
            AnhSanPham.Anh anh = docAnh(req);
            int spId = QuanLySanPham.luu(id, Web.param(req, "ten"), Web.param(req, "mo_ta"), Web.param(req, "don_vi"),
                    gia, conHang, danhMucId, hangId);
            if (anh != null) {
                AnhSanPham.ghi(spId, anh);
            }
            Web.flash(req, "thongBao", id > 0 ? "Đã cập nhật sản phẩm" : "Đã thêm sản phẩm mới");
            Web.redirect(req, resp, "/admin/san-pham");
        } catch (IllegalArgumentException e) {
            // Giữ lại thông tin đã nhập để sửa lại, không bắt nhập lại từ đầu
            Map<String, Object> sp = new HashMap<>();
            sp.put("id", id);
            sp.put("ten", Web.param(req, "ten"));
            sp.put("mo_ta", Web.param(req, "mo_ta"));
            sp.put("don_vi", Web.param(req, "don_vi"));
            sp.put("gia", gia);
            sp.put("con_hang", conHang);
            sp.put("danh_muc_id", danhMucId);
            sp.put("hang_id", hangId);
            req.setAttribute("loi", e.getMessage());
            try {
                nap(req, sp, id <= 0);
            } catch (SQLException ex) {
                throw new ServletException(ex);
            }
            Web.forward(req, resp, "/WEB-INF/views/admin-product-form.jsp");
        } catch (SQLException e) {
            e.printStackTrace();
            req.setAttribute("loi", "Lỗi hệ thống, vui lòng thử lại");
            try {
                Map<String, Object> sp = new HashMap<>();
                sp.put("id", id);
                nap(req, sp, id <= 0);
            } catch (SQLException ex) {
                throw new ServletException(ex);
            }
            Web.forward(req, resp, "/WEB-INF/views/admin-product-form.jsp");
        }
    }

    // Đọc file ảnh nếu có. Không chọn ảnh thì trả về null (giữ ảnh cũ).
    private static AnhSanPham.Anh docAnh(HttpServletRequest req) throws IOException, ServletException {
        Part part;
        try {
            part = req.getPart("anh");
        } catch (IllegalStateException e) {
            throw new IllegalArgumentException("Ảnh quá lớn, tối đa 2 MB");
        }
        if (part == null || part.getSize() == 0) {
            return null;
        }
        return AnhSanPham.docVaKiemTra(part);
    }

    private static void nap(HttpServletRequest req, Map<String, Object> sp, boolean laMoi) throws SQLException {
        req.setAttribute("sp", sp);
        req.setAttribute("laMoi", laMoi);
        req.setAttribute("dsDonVi", QuanLySanPham.DON_VI);
        req.setAttribute("dsDanhMuc", QuanLySanPham.danhSachDanhMuc());
        req.setAttribute("dsHang", QuanLySanPham.danhSachHang());
    }
}
