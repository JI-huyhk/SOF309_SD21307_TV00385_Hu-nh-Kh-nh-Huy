package servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import service.ThongKe;
import util.Web;

// Admin: thống kê doanh thu, số đơn và top sản phẩm bán chạy trong một khoảng ngày (mặc định 30 ngày gần nhất)
@WebServlet("/admin/thong-ke")
public class ThongKeServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        LocalDate hom = LocalDate.now(ThongKe.MUI);
        LocalDate tu = hom.minusDays(29);
        LocalDate den = hom;
        String loi = null;

        String sTu = orEmpty(Web.param(req, "tu"));
        String sDen = orEmpty(Web.param(req, "den"));
        if (!sTu.isEmpty() || !sDen.isEmpty()) {
            try {
                LocalDate a = LocalDate.parse(sTu);
                LocalDate b = LocalDate.parse(sDen);
                if (a.isAfter(b)) {
                    loi = "Ngày bắt đầu phải trước hoặc bằng ngày kết thúc";
                } else {
                    tu = a;
                    den = b;
                }
            } catch (DateTimeParseException e) {
                loi = "Vui lòng chọn đủ ngày bắt đầu và ngày kết thúc";
            }
        }

        try {
            List<Map<String, Object>> trongKhoang = ThongKe.trongKhoang(ThongKe.donTheoDoanhThu(), tu, den);
            req.setAttribute("loi", loi);
            req.setAttribute("tu", tu.toString());
            req.setAttribute("den", den.toString());
            req.setAttribute("tongKet", ThongKe.tongKet(trongKhoang));
            req.setAttribute("bieuDoNgay", ThongKe.doanhThuTheoNgay(trongKhoang, tu, den));
            req.setAttribute("bieuDoTrangThai", ThongKe.soDonTheoTrangThai(trongKhoang));
            req.setAttribute("topBanChay", ThongKe.topBanChay(tu, den, 5));
            Web.forward(req, resp, "/WEB-INF/views/admin-stats.jsp");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private static String orEmpty(String s) {
        return s == null ? "" : s.trim();
    }
}
