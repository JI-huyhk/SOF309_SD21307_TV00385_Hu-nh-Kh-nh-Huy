package filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import util.Web;

// Phân quyền theo đường dẫn:
// - giỏ hàng, đặt hàng, đơn của tôi, lịch sử mua hàng: chỉ khách đã đăng nhập (khach_hang)
// - /manager/*: chỉ nhân viên (quan_ly)
// - /admin/*: chỉ admin
// Chưa đăng nhập thì chuyển sang trang đăng nhập; sai quyền thì báo lỗi và về trang chủ.
@WebFilter(urlPatterns = {"/gio-hang", "/dat-hang", "/don-hang", "/lich-su-mua-hang", "/thanh-toan", "/manager/*", "/admin/*"})
public class RoleFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String path = req.getServletPath();

        List<String> duocVao;
        if (path.startsWith("/admin/")) {
            duocVao = List.of("admin");
        } else if (path.startsWith("/manager/")) {
            duocVao = List.of("quan_ly");
        } else {
            duocVao = List.of("khach_hang");
        }

        Map<String, Object> u = Web.currentUser(req);
        if (u == null) {
            Web.flash(req, "loi", "Vui lòng đăng nhập để tiếp tục");
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }
        if (!duocVao.contains(u.get("vai_tro"))) {
            // Không trả trang 403 trắng của Tomcat: báo lỗi tiếng Việt và về trang chủ
            Web.flash(req, "loi", "Tài khoản của bạn không có quyền truy cập khu vực này");
            resp.sendRedirect(req.getContextPath() + "/trang-chu");
            return;
        }
        chain.doFilter(request, response);
    }
}
