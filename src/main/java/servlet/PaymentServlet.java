package servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.Map;
import service.Shop;
import service.ThanhToan;
import util.CuaHang;
import util.Web;

// Trang thanh toán riêng của khách cho một đơn (chỉ đơn của chính mình). Hiện mã QR để thanh toán giả lập.
@WebServlet("/thanh-toan")
public class PaymentServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int uid = (Integer) Web.currentUser(req).get("id");
        int id = Web.intParam(req, "id");
        try {
            Map<String, Object> don = Shop.donCuaKhach(id, uid);
            if (don == null) {
                Web.flash(req, "loi", "Không tìm thấy đơn hàng");
                Web.redirect(req, resp, "/don-hang");
                return;
            }
            req.setAttribute("don", don);

            // Từ 5 ngày sau ngày nhận dự kiến là hết hiệu lực: không cho thanh toán, không hiện QR
            java.sql.Date ngayNhan = (java.sql.Date) don.get("ngay_nhan_du_kien");
            boolean hetHieuLuc = java.time.temporal.ChronoUnit.DAYS.between(ngayNhan.toLocalDate(),
                    java.time.LocalDate.now()) >= service.QuaHan.HET_HIEU_LUC;
            req.setAttribute("hetHieuLuc", hetHieuLuc);

            String kieu = Web.param(req, "kieu");
            // Chưa thanh toán gì thì mặc định hiện QR trả 100% ngay, khách có thể đổi sang cọc 30%
            if (kieu.isEmpty() && ((java.math.BigDecimal) don.get("tien_da_tra")).signum() == 0) {
                kieu = "tra_het";
            }
            if (!hetHieuLuc && ("coc".equals(kieu) || "tra_het".equals(kieu))) {
                String goc = CuaHang.urlCongKhai();
                String link = goc + req.getContextPath() + "/thanh-toan-gia-lap?ma="
                        + URLEncoder.encode((String) don.get("ma_don"), StandardCharsets.UTF_8)
                        + "&kieu=" + kieu;
                req.setAttribute("kieu", kieu);
                req.setAttribute("soTien", ThanhToan.soTienPhai(don, kieu));
                req.setAttribute("urlCongKhai", goc);
                req.setAttribute("linkGiaLap", link);
            }
            Web.forward(req, resp, "/WEB-INF/views/payment.jsp");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int uid = (Integer) Web.currentUser(req).get("id");
        int donId = Web.intParam(req, "don_id");
        try {
            boolean ok = "coc".equals(Web.param(req, "kieu"))
                    ? ThanhToan.datCoc(donId, uid)
                    : ThanhToan.traHet(donId, uid);
            if (ok) {
                Web.flash(req, "thongBao", "Đã ghi nhận thanh toán đơn hàng");
            } else {
                Web.flash(req, "loi", "Đơn này không thể thanh toán (đã hủy, đã hết hiệu lực hoặc đã thanh toán)");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            Web.flash(req, "loi", "Lỗi hệ thống, vui lòng thử lại");
        }
        Web.redirect(req, resp, "/thanh-toan?id=" + donId);
    }
}
