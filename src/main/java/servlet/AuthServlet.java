package servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;
import service.Accounts;
import util.Web;

// Đăng nhập, đăng xuất, đăng ký khách hàng mới
@WebServlet({"/auth/login", "/auth/logout", "/auth/register"})
public class AuthServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        switch (req.getServletPath()) {
            case "/auth/logout" -> {
                Web.logout(req);
                Web.flash(req, "thongBao", "Bạn đã đăng xuất");
                Web.redirect(req, resp, "/trang-chu");
            }
            case "/auth/register" -> Web.forward(req, resp, "/WEB-INF/views/register.jsp");
            default -> Web.forward(req, resp, "/WEB-INF/views/login.jsp");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if ("/auth/register".equals(req.getServletPath())) {
            dangKy(req, resp);
        } else {
            dangNhap(req, resp);
        }
    }

    private void dangNhap(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String email = Web.param(req, "email");
        try {
            Map<String, Object> u = Accounts.dangNhap(email, req.getParameter("mat_khau"));
            if (u == null) {
                req.setAttribute("loi", "Sai email hoặc mật khẩu");
                req.setAttribute("emailCu", email);
                Web.forward(req, resp, "/WEB-INF/views/login.jsp");
                return;
            }
            Web.login(req, u);
            Web.redirect(req, resp, duongVao((String) u.get("vai_tro")));
        } catch (IllegalArgumentException e) {
            req.setAttribute("loi", e.getMessage());
            req.setAttribute("emailCu", email);
            Web.forward(req, resp, "/WEB-INF/views/login.jsp");
        } catch (SQLException e) {
            e.printStackTrace();
            req.setAttribute("loi", "Lỗi hệ thống, vui lòng thử lại");
            Web.forward(req, resp, "/WEB-INF/views/login.jsp");
        }
    }

    // Admin vào trang quản trị, nhân viên vào trang đơn hàng, khách vào trang chủ
    private static String duongVao(String vaiTro) {
        return switch (vaiTro == null ? "" : vaiTro) {
            case "admin" -> "/admin/thong-ke";
            case "quan_ly" -> "/manager/don-hang";
            default -> "/trang-chu";
        };
    }

    private void dangKy(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String hoTen = Web.param(req, "ho_ten");
        String email = Web.param(req, "email").toLowerCase();
        String soDienThoai = Web.param(req, "so_dien_thoai");
        String diaChi = Web.param(req, "dia_chi");
        String matKhau = req.getParameter("mat_khau");
        String nhapLai = req.getParameter("mat_khau_lai");

        // Giữ lại dữ liệu đã nhập để người dùng không phải nhập lại
        req.setAttribute("hoTen", hoTen);
        req.setAttribute("email", email);
        req.setAttribute("soDienThoai", soDienThoai);
        req.setAttribute("diaChi", diaChi);

        String loi = null;
        if (hoTen.isEmpty() || email.isEmpty()) {
            loi = "Vui lòng nhập họ tên và email";
        } else if (!util.KiemTra.email(email)) {
            loi = "Email không hợp lệ";
        } else if (!soDienThoai.isEmpty() && !util.KiemTra.sdt(soDienThoai)) {
            loi = "Số điện thoại phải gồm 10 hoặc 11 chữ số, bắt đầu bằng 0";
        } else if (matKhau == null || matKhau.length() < 6) {
            loi = "Mật khẩu tối thiểu 6 ký tự";
        } else if (!matKhau.equals(nhapLai)) {
            loi = "Mật khẩu nhập lại không khớp";
        } else if (!"1".equals(Web.param(req, "dong_y"))) {
            loi = "Vui lòng đồng ý điều khoản đặt cọc để đăng ký";
        }

        try {
            if (loi == null && Accounts.emailDaCo(email)) {
                loi = "Email này đã có tài khoản, hãy đăng nhập";
            }
            if (loi != null) {
                req.setAttribute("loi", loi);
                Web.forward(req, resp, "/WEB-INF/views/register.jsp");
                return;
            }
            int id = Accounts.dangKy(hoTen, email, matKhau,
                    soDienThoai.isEmpty() ? null : soDienThoai,
                    diaChi.isEmpty() ? null : diaChi);

            Map<String, Object> u = new LinkedHashMap<>();
            u.put("id", id);
            u.put("ho_ten", hoTen);
            u.put("email", email);
            u.put("vai_tro", "khach_hang");
            u.put("trang_thai", "hoat_dong");
            Web.login(req, u);
            Web.flash(req, "thongBao", "Đăng ký thành công, chào " + hoTen);
            Web.redirect(req, resp, "/trang-chu");
        } catch (SQLException e) {
            e.printStackTrace();
            req.setAttribute("loi", "Lỗi hệ thống, vui lòng thử lại");
            Web.forward(req, resp, "/WEB-INF/views/register.jsp");
        }
    }
}
