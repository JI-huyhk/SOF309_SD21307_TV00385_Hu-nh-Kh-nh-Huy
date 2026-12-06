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
import service.ThongKe;
import util.Web;

// Admin: lịch sử mua hàng (danh sách đơn và doanh thu từng đơn), tách riêng khỏi trang thống kê
@WebServlet("/admin/thong-ke/lich-su")
public class ThongKeLichSuServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            List<Map<String, Object>> dsDon = ThongKe.donTheoDoanhThu();
            req.setAttribute("dsDon", dsDon);
            Web.forward(req, resp, "/WEB-INF/views/admin-lich-su-mua-hang.jsp");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
