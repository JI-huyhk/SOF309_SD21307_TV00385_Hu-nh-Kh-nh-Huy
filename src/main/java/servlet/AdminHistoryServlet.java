package servlet;

import entity.NguoiDung;
import dao.NguoiDungDAO;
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
import service.ThongKe;
import util.Web;

// Admin: lịch sử mua hàng và tổng chi tiêu của một khách hàng
@WebServlet("/admin/lich-su")
public class AdminHistoryServlet extends HttpServlet {

    private final NguoiDungDAO nguoiDungDAO = new NguoiDungDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int uid = Web.intParam(req, "uid");
        try {
            NguoiDung khach = nguoiDungDAO.findById(uid);
            if (khach == null) {
                Web.flash(req, "loi", "Không tìm thấy khách hàng");
                Web.redirect(req, resp, "/admin/nguoi-dung");
                return;
            }
            List<Map<String, Object>> dsDon = Shop.donCuaKhach(uid);
            req.setAttribute("khach", khach);
            req.setAttribute("dsDon", dsDon);
            req.setAttribute("tongKet", ThongKe.tongKet(dsDon));
            Web.forward(req, resp, "/WEB-INF/views/admin-history.jsp");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
