package util;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Map;

// Tiện ích web: người dùng đăng nhập trong session, thông báo, chuyển trang, đọc tham số
public final class Web {

    private static final String KEY_USER = "user";

    private Web() {
    }

    // Người dùng đang đăng nhập (gồm id, ho_ten, email, vai_tro), hoặc null nếu là khách vãng lai
    @SuppressWarnings("unchecked")
    public static Map<String, Object> currentUser(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        return s == null ? null : (Map<String, Object>) s.getAttribute(KEY_USER);
    }

    public static void login(HttpServletRequest req, Map<String, Object> user) {
        req.getSession(true).setAttribute(KEY_USER, user);
    }

    public static void logout(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        if (s != null) {
            s.invalidate();
        }
    }

    // Thông báo cho trang kế tiếp sau khi chuyển hướng. key là "loi" hoặc "thongBao"
    public static void flash(HttpServletRequest req, String key, String msg) {
        req.getSession(true).setAttribute(key, msg);
    }

    // Gọi ở đầu header: chuyển thông báo từ session sang request để JSP hiển thị một lần
    public static void moveFlash(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        if (s == null) {
            return;
        }
        for (String key : new String[]{"loi", "thongBao"}) {
            Object v = s.getAttribute(key);
            if (v != null) {
                req.setAttribute(key, v);
                s.removeAttribute(key);
            }
        }
    }

    public static String param(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        return v == null ? "" : v.trim();
    }

    public static int intParam(HttpServletRequest req, String name) {
        try {
            return Integer.parseInt(param(req, name));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    // Số thập phân: rỗng trả về null, sai định dạng thì ném IllegalArgumentException
    public static BigDecimal soThapPhan(String s) {
        if (s == null || s.isBlank()) {
            return null;
        }
        try {
            return new BigDecimal(s.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Giá trị số không hợp lệ: " + s);
        }
    }

    public static void forward(HttpServletRequest req, HttpServletResponse resp, String path)
            throws ServletException, IOException {
        RequestDispatcher rd = req.getRequestDispatcher(path);
        rd.forward(req, resp);
    }

    public static void redirect(HttpServletRequest req, HttpServletResponse resp, String path)
            throws IOException {
        resp.sendRedirect(req.getContextPath() + path);
    }
}
