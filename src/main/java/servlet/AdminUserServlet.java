package servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import service.Accounts;
import service.QuanLyNguoiDung;
import util.Web;

// Admin: danh sách người dùng; thêm nhân viên; sửa thông tin; đổi vai trò và trạng thái
@WebServlet("/admin/nguoi-dung")
public class AdminUserServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setAttribute("dsNguoiDung", Accounts.danhSach());
            req.setAttribute("dsVaiTroNhanVien", QuanLyNguoiDung.VAI_TRO_NHAN_VIEN);
            Web.forward(req, resp, "/WEB-INF/views/admin-users.jsp");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int me = (Integer) Web.currentUser(req).get("id");
        int id = Web.intParam(req, "id");
        String hanhDong = Web.param(req, "hanh_dong");
        try {
            if ("them".equals(hanhDong)) {
                int moi = QuanLyNguoiDung.themNhanVien(Web.param(req, "ho_ten"), Web.param(req, "email"),
                        req.getParameter("mat_khau"), Web.param(req, "so_dien_thoai"), Web.param(req, "vai_tro"));
                Web.flash(req, "thongBao", "Đã thêm nhân viên #" + moi);
            } else if ("sua".equals(hanhDong)) {
                QuanLyNguoiDung.suaNhanVien(id, Web.param(req, "ho_ten"), Web.param(req, "so_dien_thoai"),
                        req.getParameter("mat_khau_moi"));
                Web.flash(req, "thongBao", "Đã cập nhật thông tin người dùng #" + id);
            } else if (id == me) {
                Web.flash(req, "loi", "Không thể đổi quyền hoặc trạng thái của chính mình");
            } else if (Accounts.capNhat(id, Web.param(req, "vai_tro"), Web.param(req, "trang_thai"))) {
                Web.flash(req, "thongBao", "Đã cập nhật người dùng #" + id);
            } else {
                Web.flash(req, "loi", "Không tìm thấy người dùng");
            }
        } catch (IllegalArgumentException e) {
            if ("them".equals(hanhDong)) {
                // Giữ form thêm nhân viên để không phải nhập lại (đọc từ tham số request)
                req.setAttribute("loi", e.getMessage());
                try {
                    req.setAttribute("dsNguoiDung", Accounts.danhSach());
                    req.setAttribute("dsVaiTroNhanVien", QuanLyNguoiDung.VAI_TRO_NHAN_VIEN);
                    Web.forward(req, resp, "/WEB-INF/views/admin-users.jsp");
                    return;
                } catch (SQLException ex) {
                    throw new ServletException(ex);
                }
            }
            Web.flash(req, "loi", e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            Web.flash(req, "loi", "Lỗi hệ thống, vui lòng thử lại");
        }
        Web.redirect(req, resp, "/admin/nguoi-dung");
    }
}
