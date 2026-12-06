package servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import service.QuanLyPhanLoai;
import util.Web;

// Admin: quản lý hãng và danh mục trên một trang
@WebServlet("/admin/phan-loai")
public class AdminCatalogServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setAttribute("dsHang", QuanLyPhanLoai.danhSachHang());
            req.setAttribute("dsDanhMuc", QuanLyPhanLoai.danhSachDanhMuc());
            Web.forward(req, resp, "/WEB-INF/views/admin-catalog.jsp");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String loai = Web.param(req, "loai");
        String hanhDong = Web.param(req, "hanh_dong");
        int id = Web.intParam(req, "id");
        int chaId = Web.intParam(req, "cha_id");
        try {
            if ("hang".equals(loai)) {
                if ("xoa".equals(hanhDong)) {
                    QuanLyPhanLoai.xoaHang(id);
                    Web.flash(req, "thongBao", "Đã xóa hãng");
                } else {
                    QuanLyPhanLoai.luuHang(id, Web.param(req, "ten"), Web.param(req, "mo_ta"));
                    Web.flash(req, "thongBao", "Đã lưu hãng");
                }
            } else if ("danh_muc".equals(loai)) {
                if ("xoa".equals(hanhDong)) {
                    QuanLyPhanLoai.xoaDanhMuc(id);
                    Web.flash(req, "thongBao", "Đã xóa danh mục");
                } else {
                    QuanLyPhanLoai.luuDanhMuc(id, Web.param(req, "ten"), Web.param(req, "mo_ta"),
                            chaId > 0 ? chaId : null);
                    Web.flash(req, "thongBao", "Đã lưu danh mục");
                }
            } else {
                Web.flash(req, "loi", "Loại không hợp lệ");
            }
        } catch (IllegalArgumentException e) {
            Web.flash(req, "loi", e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            Web.flash(req, "loi", "Lỗi hệ thống, vui lòng thử lại");
        }
        Web.redirect(req, resp, "/admin/phan-loai");
    }
}
