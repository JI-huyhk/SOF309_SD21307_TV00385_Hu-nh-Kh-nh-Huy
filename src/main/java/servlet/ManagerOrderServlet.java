package servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import service.QuaHan;
import service.Shop;
import service.ThanhToan;
import util.Web;

// Giao diện nhân viên (chỉ quản lý, admin không vào được khu này): xem đơn, chuyển trạng thái, ghi chú, hủy đơn
@WebServlet("/manager/don-hang")
@MultipartConfig(maxFileSize = 5L * 1024 * 1024)
public class ManagerOrderServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int id = Web.intParam(req, "id");
        try {
            if (id > 0) {
                Map<String, Object> don = Shop.don(id);
                if (don == null) {
                    Web.flash(req, "loi", "Không tìm thấy đơn hàng");
                    Web.redirect(req, resp, "/manager/don-hang");
                    return;
                }
                String tiep = Shop.tiepTheo((String) don.get("trang_thai_don"));
                req.setAttribute("don", don);
                req.setAttribute("dsKho", service.Kho.MA);
                req.setAttribute("chiTiet", Shop.chiTietDon(id));
                req.setAttribute("ghiChu", Shop.ghiChu(id));
                req.setAttribute("tiep", tiep);
                req.setAttribute("luaChon", service.TrangThaiDon.luaChon((String) don.get("trang_thai_don")));
                req.setAttribute("tiepTen", tiep == null ? null : Shop.tenTrangThai(tiep));
                req.setAttribute("coGiaoLai", service.GiaoLai.coDonGiaoLai(id));
                Web.forward(req, resp, "/WEB-INF/views/manager-order-detail.jsp");
            } else {
                String loc = Web.param(req, "trang_thai");
                req.setAttribute("locTrangThai", loc);
                if ("qua_han".equals(loc) || "khong_hieu_luc".equals(loc)) {
                    List<Map<String, Object>> ds = new ArrayList<>();
                    for (int maDon : QuaHan.donIdTheoMuc(loc)) {
                        ds.add(Shop.don(maDon));
                    }
                    req.setAttribute("dsDon", ds);
                } else {
                    req.setAttribute("dsDon", Shop.donNhanVien(loc));
                }
                Web.forward(req, resp, "/WEB-INF/views/manager-orders.jsp");
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    // action: chuyen | ghichu | huy
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int nhanVienId = (Integer) Web.currentUser(req).get("id");
        int donId = Web.intParam(req, "don_id");
        String action = Web.param(req, "action");
        try {
            switch (action) {
                case "chuyen" -> {
                    Map<String, Object> dang = Shop.don(donId);
                    if (dang != null) {
                        kiemKhoTruocDuyet(donId, Shop.tiepTheo((String) dang.get("trang_thai_don")));
                    }
                    if (Shop.chuyenTrangThai(donId, nhanVienId)) {
                        Web.flash(req, "thongBao", "Đã chuyển sang trạng thái tiếp theo");
                    } else {
                        Web.flash(req, "loi", "Không thể chuyển trạng thái của đơn này");
                    }
                }
                case "chuyen_den" -> {
                    kiemKhoTruocDuyet(donId, Web.param(req, "trang_thai"));
                    if (service.TrangThaiDon.chuyenDen(donId, nhanVienId, Web.param(req, "trang_thai"))) {
                        Web.flash(req, "thongBao", "Đã cập nhật trạng thái đơn");
                    } else {
                        Web.flash(req, "loi", "Đơn đã thay đổi, vui lòng thử lại");
                    }
                }
                case "kho" -> {
                    service.Kho.datChoDon(donId, Web.param(req, "kho"));
                    Web.flash(req, "thongBao", "Đã cập nhật kho chịu trách nhiệm");
                }
                case "hu_hai" -> {
                    // Mỗi dòng sản phẩm gửi một ô "sl_hong_<mã dòng đơn>" với số lượng hư lần này
                    java.util.Map<Integer, java.math.BigDecimal> slHong = new java.util.HashMap<>();
                    for (Map<String, Object> ct : Shop.chiTietDon(donId)) {
                        int ctId = (Integer) ct.get("ct_id");
                        String gia = req.getParameter("sl_hong_" + ctId);
                        if (gia == null || gia.isBlank()) {
                            continue;
                        }
                        try {
                            slHong.put(ctId, new java.math.BigDecimal(gia.trim()));
                        } catch (NumberFormatException e) {
                            throw new IllegalArgumentException("Số lượng hư không hợp lệ");
                        }
                    }
                    String tenAnh = service.ChamSoc.luuAnh(req.getPart("anh"));
                    if (service.TrangThaiDon.huHaiTheoDong(donId, nhanVienId, slHong, Web.param(req, "ly_do"), tenAnh)) {
                        Web.flash(req, "thongBao", "Đã ghi nhận hàng hư và hoàn tiền");
                    } else {
                        Web.flash(req, "loi", "Đơn này không thể ghi nhận hàng hư");
                    }
                }
                case "doi_ngay" -> {
                    String ngay = Web.param(req, "ngay_moi");
                    LocalDate ngayMoi;
                    try {
                        ngayMoi = LocalDate.parse(ngay);
                    } catch (DateTimeParseException | NullPointerException e) {
                        throw new IllegalArgumentException("Ngày nhận mới không hợp lệ");
                    }
                    QuaHan.doiNgayNhan(donId, nhanVienId, ngayMoi);
                    Web.flash(req, "thongBao", "Đã cập nhật ngày nhận");
                }
                case "thu_du" -> {
                    if (ThanhToan.thuDu(donId)) {
                        Web.flash(req, "thongBao", "Đã ghi nhận thu đủ tiền đơn hàng");
                    } else {
                        Web.flash(req, "loi", "Đơn này không còn tiền cần thu");
                    }
                }
                case "ghichu" -> {
                    Shop.themGhiChu(donId, nhanVienId, Web.param(req, "noi_dung"));
                    Web.flash(req, "thongBao", "Đã thêm ghi chú nội bộ");
                }
                case "huy" -> {
                    if (Shop.huyDonNhanVien(donId, nhanVienId, Web.param(req, "loai_huy"), Web.param(req, "ly_do"))) {
                        Web.flash(req, "thongBao", "Đã hủy đơn hàng");
                    } else {
                        Web.flash(req, "loi", "Đơn này không còn hủy được");
                    }
                }
                case "giao_lai" -> {
                    java.time.LocalDate ngayMoi;
                    try {
                        ngayMoi = LocalDate.parse(Web.param(req, "ngay_moi"));
                    } catch (DateTimeParseException e) {
                        throw new IllegalArgumentException("Ngày nhận không hợp lệ");
                    }
                    int donMoi = service.GiaoLai.taoDon(donId, nhanVienId, ngayMoi);
                    Web.flash(req, "thongBao", "Đã tạo đơn giao lại miễn phí");
                    Web.redirect(req, resp, "/manager/don-hang?id=" + donMoi);
                    return;
                }
                default -> throw new IllegalArgumentException("Thao tác không hợp lệ");
            }
        } catch (IllegalArgumentException e) {
            Web.flash(req, "loi", e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            Web.flash(req, "loi", "Lỗi hệ thống, vui lòng thử lại");
        }
        Web.redirect(req, resp, "/manager/don-hang?id=" + donId);
    }

    // Đơn chưa duyệt phải có kho chịu trách nhiệm trước khi chuyển sang đã duyệt
    private static void kiemKhoTruocDuyet(int donId, String trangThaiMoi) throws SQLException {
        if (!"da_duyet".equals(trangThaiMoi)) {
            return;
        }
        Map<String, Object> don = Shop.don(donId);
        if (don != null && "chua_duyet".equals(don.get("trang_thai_don")) && don.get("kho_phu_trach") == null) {
            throw new IllegalArgumentException("Chọn kho chịu trách nhiệm trước khi duyệt đơn");
        }
    }
}
