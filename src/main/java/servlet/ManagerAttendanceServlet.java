package servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import service.ChamCong;
import util.Web;

// Quản lý: ghi danh hoặc báo nghỉ cho ca của hôm nay, xem 7 ngày gần nhất
@WebServlet("/manager/cham-cong")
public class ManagerAttendanceServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int uid = (Integer) Web.currentUser(req).get("id");
        LocalDate hom = ChamCong.homNay();
        LocalTime gio = ChamCong.bayGio();
        Map<String, String> trangGhiDanh = new HashMap<>();
        Map<String, String> gioMo = new HashMap<>();
        Map<String, String> gioDong = new HashMap<>();
        for (String ca : ChamCong.CA) {
            trangGhiDanh.put(ca, ChamCong.tinhGhiDanh(ca, gio));
            gioMo.put(ca, ChamCong.gioMo(ca).toString());
            gioDong.put(ca, ChamCong.gioDong(ca).toString());
        }
        try {
            req.setAttribute("homNayChu", hom.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            req.setAttribute("gioHienTai", gio.format(DateTimeFormatter.ofPattern("HH:mm")));
            req.setAttribute("gioMo", gioMo);
            req.setAttribute("gioDong", gioDong);
            req.setAttribute("caList", ChamCong.CA);
            req.setAttribute("trangGhiDanh", trangGhiDanh);
            req.setAttribute("chamHomNay", ChamCong.trongNgay(uid, hom));
            req.setAttribute("lichSu", ChamCong.lichSu(uid, hom.minusDays(6), hom));
            Web.forward(req, resp, "/WEB-INF/views/manager-cham-cong.jsp");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int uid = (Integer) Web.currentUser(req).get("id");
        String ca = Web.param(req, "ca");
        try {
            if ("nghi".equals(Web.param(req, "hanh_dong"))) {
                ChamCong.xinNghi(uid, ca, Web.param(req, "ly_do"));
                Web.flash(req, "thongBao", "Đã gửi báo nghỉ " + ChamCong.tenCa(ca) + ", admin sẽ xử lý");
            } else {
                ChamCong.ghiDanh(uid, ca);
                Web.flash(req, "thongBao", "Đã ghi danh " + ChamCong.tenCa(ca));
            }
        } catch (IllegalArgumentException e) {
            Web.flash(req, "loi", e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            Web.flash(req, "loi", "Lỗi hệ thống, vui lòng thử lại");
        }
        Web.redirect(req, resp, "/manager/cham-cong");
    }
}
