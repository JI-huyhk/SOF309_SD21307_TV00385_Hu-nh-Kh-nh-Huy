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
import service.Shop;
import util.Db;
import util.Web;

// Trang đặt hàng: chỉ khách đã đăng nhập. Tự điền số điện thoại và địa chỉ từ tài khoản, khách sửa được.
@WebServlet("/dat-hang")
public class CheckoutServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int uid = (Integer) Web.currentUser(req).get("id");
        try {
            if (hienForm(req, resp, uid)) {
                Web.forward(req, resp, "/WEB-INF/views/checkout.jsp");
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    // Đổ dữ liệu cho trang đặt hàng. Trả về false nếu giỏ trống (đã chuyển về giỏ hàng).
    private boolean hienForm(HttpServletRequest req, HttpServletResponse resp, int uid)
            throws SQLException, IOException {
        List<Map<String, Object>> gio = Shop.gioHang(uid);
        if (gio.isEmpty()) {
            Web.flash(req, "loi", "Giỏ hàng đang trống");
            Web.redirect(req, resp, "/gio-hang");
            return false;
        }
        Map<String, Object> kh = Db.one("SELECT so_dien_thoai, dia_chi FROM NGUOI_DUNG WHERE id = ?", uid);
        req.setAttribute("sdtMacDinh", kh == null || kh.get("so_dien_thoai") == null ? "" : kh.get("so_dien_thoai"));
        req.setAttribute("diaChiMacDinh", kh == null || kh.get("dia_chi") == null ? "" : kh.get("dia_chi"));
        req.setAttribute("gio", gio);
        req.setAttribute("tongHang", Shop.tongHang(gio));
        req.setAttribute("minNgay", LocalDate.now().plusDays(5).toString());
        req.setAttribute("maxNgay", LocalDate.now().plusDays(30).toString());
        return true;
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int uid = (Integer) Web.currentUser(req).get("id");
        try {
            int donId = Shop.datHang(uid,
                    Web.param(req, "hinh_thuc"),
                    parseNgay(Web.param(req, "ngay_nhan")),
                    Web.param(req, "bien_so"),
                    Web.param(req, "ten_tai_xe"),
                    Web.param(req, "sdt_tai_xe"),
                    Web.param(req, "loai_xe"),
                    Web.soThapPhan(Web.param(req, "khoang_cach_km")),
                    Web.soThapPhan(Web.param(req, "khoi_luong_kg")),
                    Web.param(req, "dia_chi_giao"),
                    Web.param(req, "sdt_lien_he"));
            Web.flash(req, "thongBao", "Đặt hàng thành công, mã đơn #" + donId + ". Quét mã QR để thanh toán.");
            // Đi thẳng tới bước thanh toán để khách quét mã QR
            Web.redirect(req, resp, "/thanh-toan?id=" + donId);
        } catch (IllegalArgumentException e) {
            // Hiện lỗi ngay trên form, giữ nguyên các ô khách đã nhập (đọc lại từ tham số request)
            req.setAttribute("loi", e.getMessage());
            try {
                if (hienForm(req, resp, uid)) {
                    Web.forward(req, resp, "/WEB-INF/views/checkout.jsp");
                }
            } catch (SQLException ex) {
                throw new ServletException(ex);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            Web.flash(req, "loi", "Lỗi hệ thống, vui lòng thử lại");
            Web.redirect(req, resp, "/dat-hang");
        }
    }

    private static LocalDate parseNgay(String s) {
        try {
            return LocalDate.parse(s);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Ngày nhận hàng không hợp lệ");
        }
    }
}
