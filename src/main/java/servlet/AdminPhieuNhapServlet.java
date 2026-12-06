package servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;
import service.PhieuNhap;
import util.Web;

// Admin: xem phiếu nhập kho, kèm giá nhập và tổng tiền
@WebServlet("/admin/nhap-kho")
public class AdminPhieuNhapServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int id = Web.intParam(req, "id");
        try {
            req.setAttribute("dsPhieu", PhieuNhap.danhSach());
            if (id > 0) {
                Map<String, Object> phieu = PhieuNhap.phieu(id);
                if (phieu != null) {
                    req.setAttribute("phieu", phieu);
                    req.setAttribute("dongPhieu", PhieuNhap.dong(id));
                }
            }
            Web.forward(req, resp, "/WEB-INF/views/admin-nhap-kho.jsp");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
