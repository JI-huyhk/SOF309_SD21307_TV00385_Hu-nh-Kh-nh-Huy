package servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import service.PhieuNhap;
import service.QuanLySanPham;
import util.Web;

// Nhân viên: lập phiếu nhập kho và xem các phiếu đã lập. Không hiện giá nhập.
@WebServlet("/manager/nhap-kho")
public class ManagerPhieuNhapServlet extends HttpServlet {

    private static final int SO_DONG_FORM = 8;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        hienThi(req, resp, Web.intParam(req, "id"));
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int uid = (Integer) Web.currentUser(req).get("id");
        String[] spIds = req.getParameterValues("san_pham_id");
        String[] soLuong = req.getParameterValues("so_luong");
        String[] giaNhap = req.getParameterValues("gia_nhap");
        List<PhieuNhap.Dong> dong = new ArrayList<>();
        if (spIds != null) {
            for (int i = 0; i < spIds.length; i++) {
                String sp = spIds[i] == null ? "" : spIds[i].trim();
                if (sp.isEmpty()) {
                    continue;
                }
                String sl = soLuong != null && i < soLuong.length ? soLuong[i] : "";
                String gia = giaNhap != null && i < giaNhap.length ? giaNhap[i] : "";
                dong.add(new PhieuNhap.Dong(sp, sl, gia));
            }
        }
        try {
            int id = PhieuNhap.lap(uid, Web.param(req, "kho"), Web.param(req, "nha_cung_cap"), Web.param(req, "ghi_chu"), dong);
            Web.flash(req, "thongBao", "Đã lập phiếu nhập kho");
            Web.redirect(req, resp, "/manager/nhap-kho?id=" + id);
        } catch (IllegalArgumentException e) {
            // Lỗi: giữ nguyên form để sửa lại
            req.setAttribute("loi", e.getMessage());
            hienThi(req, resp, 0);
        } catch (SQLException e) {
            e.printStackTrace();
            req.setAttribute("loi", "Lỗi hệ thống, vui lòng thử lại");
            hienThi(req, resp, 0);
        }
    }

    private void hienThi(HttpServletRequest req, HttpServletResponse resp, int id)
            throws ServletException, IOException {
        try {
            req.setAttribute("dsPhieu", PhieuNhap.danhSach());
            req.setAttribute("dsSanPham", QuanLySanPham.danhSachSanPham());
            req.setAttribute("soDongForm", SO_DONG_FORM);
            req.setAttribute("dsKho", service.Kho.MA);
            if (id > 0) {
                Map<String, Object> phieu = PhieuNhap.phieu(id);
                if (phieu != null) {
                    req.setAttribute("phieu", phieu);
                    req.setAttribute("dongPhieu", PhieuNhap.dong(id));
                }
            }
            Web.forward(req, resp, "/WEB-INF/views/manager-nhap-kho.jsp");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
