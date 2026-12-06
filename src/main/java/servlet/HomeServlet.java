package servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import service.LocSanPham;
import util.Web;

// Trang home: mọi người dùng đều vào được. Có bộ lọc bên trái (nhãn, khoảng giá, sắp xếp). Tối đa 42 sản phẩm.
@WebServlet("/trang-chu")
public class HomeServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String[] nhanChon = req.getParameterValues("nhan");
        List<String> nhan = nhanChon == null ? List.of() : Arrays.asList(nhanChon);
        String sapXep = Web.param(req, "sap_xep");
        try {
            Map<String, Object> kg = LocSanPham.khoangGia();
            BigDecimal minGia = (BigDecimal) kg.get("min_gia");
            BigDecimal maxGia = (BigDecimal) kg.get("max_gia");
            BigDecimal giaTu = kep(decimal(Web.param(req, "gia_tu"), minGia), minGia, maxGia);
            BigDecimal giaDen = kep(decimal(Web.param(req, "gia_den"), maxGia), minGia, maxGia);
            if (giaTu.compareTo(giaDen) > 0) {
                BigDecimal t = giaTu;
                giaTu = giaDen;
                giaDen = t;
            }
            req.setAttribute("dsSanPham", LocSanPham.tim(nhan, sapXep, giaTu, giaDen));
            req.setAttribute("minGia", minGia);
            req.setAttribute("maxGia", maxGia);
            req.setAttribute("giaTu", giaTu);
            req.setAttribute("giaDen", giaDen);
            req.setAttribute("nhanChon", nhan);
            req.setAttribute("sapXep", sapXep == null ? "ten_asc" : sapXep);
        } catch (SQLException e) {
            e.printStackTrace();
            req.setAttribute("loi", "Không tải được sản phẩm, vui lòng thử lại");
        }
        Web.forward(req, resp, "/WEB-INF/views/home.jsp");
    }

    // Kẹp giá trị vào khoảng [lo, hi] để URL kiểu ?gia_tu=-500000 không tạo khoảng giá âm
    private static BigDecimal kep(BigDecimal v, BigDecimal lo, BigDecimal hi) {
        if (v.compareTo(lo) < 0) return lo;
        if (v.compareTo(hi) > 0) return hi;
        return v;
    }

    private static BigDecimal decimal(String s, BigDecimal mac) {
        try {
            return s == null || s.isBlank() ? mac : new BigDecimal(s.trim());
        } catch (NumberFormatException e) {
            return mac;
        }
    }
}
