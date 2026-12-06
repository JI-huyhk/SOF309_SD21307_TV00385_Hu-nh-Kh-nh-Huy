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
import service.LichSuMuaHang;
import service.Shop;
import util.Web;

// Khách: lịch sử mua hàng, gồm toàn bộ đơn (đã giao, đã hủy, đang xử lý)
@WebServlet("/lich-su-mua-hang")
public class LichSuMuaHangServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int uid = (Integer) Web.currentUser(req).get("id");
        try {
            List<Map<String, Object>> dsDon = Shop.donCuaKhach(uid);
            req.setAttribute("dsDon", dsDon);
            req.setAttribute("tongKet", LichSuMuaHang.tongKet(dsDon));
            Web.forward(req, resp, "/WEB-INF/views/lich-su-mua-hang.jsp");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
