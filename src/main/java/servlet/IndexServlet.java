package servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import service.NhanSanPham;
import util.Web;

// Trang vào đầu tiên của mọi người dùng: đăng ký/đăng nhập, mỗi mục (sale, hot, bán chạy) 3 sản phẩm do admin gán nhãn
@WebServlet("/index")
public class IndexServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setAttribute("dsSale", NhanSanPham.theoNhan("sale", 3));
            req.setAttribute("dsHot", NhanSanPham.theoNhan("hot", 3));
            req.setAttribute("dsBanChay", NhanSanPham.theoNhan("ban_chay", 3));
        } catch (SQLException e) {
            e.printStackTrace();
            req.setAttribute("loi", "Không tải được sản phẩm, vui lòng thử lại");
        }
        Web.forward(req, resp, "/WEB-INF/views/index.jsp");
    }
}
