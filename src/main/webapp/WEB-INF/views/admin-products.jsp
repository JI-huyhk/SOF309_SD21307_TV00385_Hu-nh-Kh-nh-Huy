<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<%@ include file="/WEB-INF/views/common/header-admin.jspf" %>

<h2>Quản lý sản phẩm</h2>
<p>Thêm, sửa, xóa sản phẩm. Gán nhãn hiển thị trên trang chủ: Sale, Hot, Bán chạy. Dùng bộ lọc "Top 10 bán chạy nhất" để chọn từ các sản phẩm được mua nhiều nhất.</p>

<p><a class="btn" href="${ctx}/admin/san-pham/form">+ Thêm sản phẩm</a> <a href="${ctx}/admin/phan-loai">Quản lý hãng và danh mục</a></p>

<form method="get" action="${ctx}/admin/san-pham" class="card gom">
    <label>Lọc:</label>
    <select name="loc">
        <option value="all" ${loc != 'top10' ? 'selected' : ''}>Tất cả sản phẩm</option>
        <option value="top10" ${loc == 'top10' ? 'selected' : ''}>Top 10 bán chạy nhất</option>
    </select>
    <button type="submit">Lọc</button>
</form>

<table>
    <tr>
        <th>Sản phẩm</th>
        <th>Hãng</th>
        <th>Danh mục</th>
        <th>Giá</th>
        <th>Đã bán</th>
        <th>Tình trạng</th>
        <th>Nhãn hiển thị</th>
        <th>Thao tác</th>
    </tr>
    <c:forEach var="sp" items="${dsSanPham}">
        <tr>
            <td><c:out value="${sp.ten}"/></td>
            <td><c:out value="${sp.hang}"/></td>
            <td><c:out value="${sp.danh_muc}"/></td>
            <td><fmt:formatNumber value="${sp.gia}" maxFractionDigits="0"/> đ / ${sp.don_vi}</td>
            <td><fmt:formatNumber value="${sp.da_ban}" maxFractionDigits="2"/> ${sp.don_vi}</td>
            <td>
                ${sp.con_hang ? 'Còn hàng' : 'Hết hàng'}
                <form method="post" action="${ctx}/admin/san-pham">
                    <input type="hidden" name="san_pham_id" value="${sp.id}">
                    <input type="hidden" name="con_hang" value="${sp.con_hang ? '0' : '1'}">
                    <input type="hidden" name="loc" value="${loc}">
                    <button type="submit">${sp.con_hang ? 'Đánh dấu hết hàng' : 'Đánh dấu còn hàng'}</button>
                </form>
            </td>
            <td>
                <form method="post" action="${ctx}/admin/san-pham" class="gom">
                    <input type="hidden" name="san_pham_id" value="${sp.id}">
                    <input type="hidden" name="hanh_dong" value="nhan">
                    <input type="hidden" name="loc" value="${loc}">
                    <select name="nhan">
                        <option value="" ${sp.nhan_hien_thi == null ? 'selected' : ''}>Không gán</option>
                        <option value="sale" ${sp.nhan_hien_thi == 'sale' ? 'selected' : ''}>Sale</option>
                        <option value="hot" ${sp.nhan_hien_thi == 'hot' ? 'selected' : ''}>Hot</option>
                        <option value="ban_chay" ${sp.nhan_hien_thi == 'ban_chay' ? 'selected' : ''}>Bán chạy</option>
                    </select>
                    <button type="submit">Lưu</button>
                </form>
            </td>
            <td>
                <a href="${ctx}/admin/san-pham/form?id=${sp.id}">Sửa</a>
                <form method="post" action="${ctx}/admin/san-pham" class="gom"
                      onsubmit="return confirm('Xóa sản phẩm này? Không xóa được nếu đã có đơn hoặc phiếu nhập.');">
                    <input type="hidden" name="san_pham_id" value="${sp.id}">
                    <input type="hidden" name="hanh_dong" value="xoa">
                    <input type="hidden" name="loc" value="${loc}">
                    <button type="submit" class="btn-phu">Xóa</button>
                </form>
            </td>
        </tr>
    </c:forEach>
</table>

</main>
</body>
</html>
