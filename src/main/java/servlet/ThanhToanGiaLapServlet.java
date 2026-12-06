package servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;
import service.ThanhToan;
import util.Web;

// Trang thanh toán GIẢ LẬP mở bằng mã QR. Không cần đăng nhập, chỉ cần đúng mã đơn. Không trừ tiền thật.
@WebServlet("/thanh-toan-gia-lap")
public class ThanhToanGiaLapServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        hienThi(req, resp, Web.param(req, "ma"), Web.param(req, "kieu"), false);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String ma = Web.param(req, "ma");
        String kieu = Web.param(req, "kieu");
        boolean ok;
        try {
            ok = ThanhToan.giaLap(ma, kieu);
        } catch (SQLException e) {
            e.printStackTrace();
            throw new ServletException(e);
        }
        if (ok) {
            req.setAttribute("thongBao", "Đã ghi nhận thanh toán giả lập");
        } else {
            req.setAttribute("loi", "Đơn không còn thanh toán được hoặc mã không đúng");
        }
        hienThi(req, resp, ma, kieu, ok);
    }

    private void hienThi(HttpServletRequest req, HttpServletResponse resp, String ma, String kieu, boolean daXong)
            throws ServletException, IOException {
        try {
            Map<String, Object> don = ThanhToan.theoMaDon(ma);
            if (don == null) {
                req.setAttribute("loi", "Không tìm thấy đơn với mã này");
            } else {
                String cach = "coc".equals(kieu) ? "coc" : "tra_het";
                req.setAttribute("don", don);
                req.setAttribute("kieu", cach);
                req.setAttribute("soTien", ThanhToan.soTienPhai(don, cach));
            }
            req.setAttribute("ma", ma);
            req.setAttribute("daXong", daXong);
            Web.forward(req, resp, "/WEB-INF/views/thanh-toan-gia-lap.jsp");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
