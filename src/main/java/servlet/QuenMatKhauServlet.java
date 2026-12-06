package servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import service.QuenMatKhau;
import util.Web;

// Quên mật khẩu: nhập email -> nhập mã OTP -> đặt mật khẩu mới.
// Bước sau chỉ mở khi bước trước đã xong, trạng thái lưu trong session.
@WebServlet({"/auth/quen-mat-khau", "/auth/nhap-ma", "/auth/dat-mat-khau-moi"})
public class QuenMatKhauServlet extends HttpServlet {

    private static final String SESSION_EMAIL = "qmk_email";
    private static final String SESSION_XAC_NHAN = "qmk_xac_nhan";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        switch (req.getServletPath()) {
            case "/auth/nhap-ma" -> {
                if (session.getAttribute(SESSION_EMAIL) == null) {
                    Web.flash(req, "loi", "Hãy nhập email trước");
                    Web.redirect(req, resp, "/auth/quen-mat-khau");
                } else {
                    Web.forward(req, resp, "/WEB-INF/views/nhap-ma-otp.jsp");
                }
            }
            case "/auth/dat-mat-khau-moi" -> {
                if (session.getAttribute(SESSION_XAC_NHAN) == null) {
                    Web.flash(req, "loi", "Hãy xác nhận mã OTP trước");
                    Web.redirect(req, resp, "/auth/quen-mat-khau");
                } else {
                    Web.forward(req, resp, "/WEB-INF/views/dat-mat-khau-moi.jsp");
                }
            }
            default -> Web.forward(req, resp, "/WEB-INF/views/quen-mat-khau.jsp");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        switch (req.getServletPath()) {
            case "/auth/nhap-ma" -> xacNhanMa(req, resp);
            case "/auth/dat-mat-khau-moi" -> datMatKhauMoi(req, resp);
            default -> guiMa(req, resp);
        }
    }

    private void guiMa(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String email = Web.param(req, "email").toLowerCase();
        try {
            HttpSession session = req.getSession();
            QuenMatKhau.guiMa(session, email);
            session.setAttribute(SESSION_EMAIL, email);
            session.removeAttribute(SESSION_XAC_NHAN);
            Web.flash(req, "thongBao", "Nếu email đã đăng ký, mã xác nhận 6 số đã được gửi tới hộp thư");
            Web.redirect(req, resp, "/auth/nhap-ma");
        } catch (IllegalArgumentException | IllegalStateException e) {
            req.setAttribute("loi", e.getMessage());
            Web.forward(req, resp, "/WEB-INF/views/quen-mat-khau.jsp");
        } catch (SQLException e) {
            e.printStackTrace();
            req.setAttribute("loi", "Lỗi hệ thống, vui lòng thử lại");
            Web.forward(req, resp, "/WEB-INF/views/quen-mat-khau.jsp");
        }
    }

    private void xacNhanMa(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        String email = (String) session.getAttribute(SESSION_EMAIL);
        if (email == null) {
            Web.flash(req, "loi", "Hãy nhập email trước");
            Web.redirect(req, resp, "/auth/quen-mat-khau");
            return;
        }
        try {
            QuenMatKhau.xacNhanMa(session, email, Web.param(req, "ma"));
            session.setAttribute(SESSION_XAC_NHAN, email);
            Web.redirect(req, resp, "/auth/dat-mat-khau-moi");
        } catch (IllegalArgumentException e) {
            req.setAttribute("loi", e.getMessage());
            Web.forward(req, resp, "/WEB-INF/views/nhap-ma-otp.jsp");
        }
    }

    private void datMatKhauMoi(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        String email = (String) session.getAttribute(SESSION_XAC_NHAN);
        if (email == null) {
            Web.flash(req, "loi", "Hãy xác nhận mã OTP trước");
            Web.redirect(req, resp, "/auth/quen-mat-khau");
            return;
        }
        String matKhau = req.getParameter("mat_khau");
        String nhapLai = req.getParameter("mat_khau_lai");
        String loi = null;
        if (matKhau == null || matKhau.length() < 6) {
            loi = "Mật khẩu tối thiểu 6 ký tự";
        } else if (!matKhau.equals(nhapLai)) {
            loi = "Mật khẩu nhập lại không khớp";
        }
        if (loi != null) {
            req.setAttribute("loi", loi);
            Web.forward(req, resp, "/WEB-INF/views/dat-mat-khau-moi.jsp");
            return;
        }
        try {
            QuenMatKhau.datMatKhauMoi(email, matKhau);
            session.removeAttribute(SESSION_EMAIL);
            session.removeAttribute(SESSION_XAC_NHAN);
            Web.flash(req, "thongBao", "Đã đặt lại mật khẩu. Hãy đăng nhập bằng mật khẩu mới");
            Web.redirect(req, resp, "/auth/login");
        } catch (SQLException e) {
            e.printStackTrace();
            req.setAttribute("loi", "Lỗi hệ thống, vui lòng thử lại");
            Web.forward(req, resp, "/WEB-INF/views/dat-mat-khau-moi.jsp");
        }
    }
}
