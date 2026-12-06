<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<%@ include file="/WEB-INF/views/common/header-admin.jspf" %>

<h2>Khôi phục dữ liệu đã xóa</h2>
<p>Dữ liệu xóa bằng nút Xóa chỉ bị ẩn, không mất khỏi CSDL. Khôi phục để hiện lại. Hãng và danh mục cha phải được khôi phục trước khi khôi phục con.</p>

<h3>Hãng</h3>
<table>
    <thead>
    <tr><th>Tên hãng</th><th>Mô tả</th><th>Xóa lúc</th><th></th></tr>
    </thead>
    <tbody>
    <c:forEach var="h" items="${dsHang}">
        <tr>
            <td><c:out value="${h.ten}"/></td>
            <td><c:out value="${h.mo_ta}"/></td>
            <td><fmt:formatDate value="${h.ngay_xoa}" pattern="dd/MM/yyyy HH:mm"/></td>
            <td>
                <form method="post" action="${ctx}/admin/khoi-phuc" class="gom">
                    <input type="hidden" name="loai" value="hang">
                    <input type="hidden" name="id" value="${h.id}">
                    <button type="submit">Khôi phục</button>
                </form>
            </td>
        </tr>
    </c:forEach>
    <c:if test="${empty dsHang}">
        <tr><td colspan="4">Không có hãng nào đã xóa</td></tr>
    </c:if>
    </tbody>
</table>

<h3>Danh mục</h3>
<table>
    <thead>
    <tr><th>Tên danh mục</th><th>Danh mục cha</th><th>Xóa lúc</th><th></th></tr>
    </thead>
    <tbody>
    <c:forEach var="d" items="${dsDanhMuc}">
        <tr>
            <td><c:out value="${d.ten}"/></td>
            <td><c:out value="${empty d.ten_cha ? '(gốc)' : d.ten_cha}"/></td>
            <td><fmt:formatDate value="${d.ngay_xoa}" pattern="dd/MM/yyyy HH:mm"/></td>
            <td>
                <form method="post" action="${ctx}/admin/khoi-phuc" class="gom">
                    <input type="hidden" name="loai" value="danh_muc">
                    <input type="hidden" name="id" value="${d.id}">
                    <button type="submit">Khôi phục</button>
                </form>
            </td>
        </tr>
    </c:forEach>
    <c:if test="${empty dsDanhMuc}">
        <tr><td colspan="4">Không có danh mục nào đã xóa</td></tr>
    </c:if>
    </tbody>
</table>

<h3>Sản phẩm</h3>
<table>
    <thead>
    <tr><th>Tên sản phẩm</th><th>Hãng</th><th>Danh mục</th><th>Xóa lúc</th><th></th></tr>
    </thead>
    <tbody>
    <c:forEach var="s" items="${dsSanPham}">
        <tr>
            <td><c:out value="${s.ten}"/></td>
            <td><c:out value="${s.ten_hang}"/></td>
            <td><c:out value="${s.ten_danh_muc}"/></td>
            <td><fmt:formatDate value="${s.ngay_xoa}" pattern="dd/MM/yyyy HH:mm"/></td>
            <td>
                <form method="post" action="${ctx}/admin/khoi-phuc" class="gom">
                    <input type="hidden" name="loai" value="san_pham">
                    <input type="hidden" name="id" value="${s.id}">
                    <button type="submit">Khôi phục</button>
                </form>
            </td>
        </tr>
    </c:forEach>
    <c:if test="${empty dsSanPham}">
        <tr><td colspan="5">Không có sản phẩm nào đã xóa</td></tr>
    </c:if>
    </tbody>
</table>
</main>
</body>
</html>
