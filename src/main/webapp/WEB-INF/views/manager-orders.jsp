<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<%@ include file="/WEB-INF/views/common/header-nhanvien.jspf" %>

<h2>Danh sách đơn hàng</h2>

<form method="get" action="${ctx}/manager/don-hang" class="card gom">
    <label>Lọc theo trạng thái:</label>
    <select name="trang_thai">
        <option value="">-- Tất cả --</option>
        <option value="chua_duyet" ${locTrangThai == 'chua_duyet' ? 'selected' : ''}>Chưa duyệt</option>
        <option value="da_duyet" ${locTrangThai == 'da_duyet' ? 'selected' : ''}>Đã duyệt</option>
        <option value="dang_ban_giao" ${locTrangThai == 'dang_ban_giao' ? 'selected' : ''}>Đang bàn giao</option>
        <option value="da_giao" ${locTrangThai == 'da_giao' ? 'selected' : ''}>Đã giao</option>
        <option value="da_huy" ${locTrangThai == 'da_huy' ? 'selected' : ''}>Đã hủy</option>
        <option value="hu_hai_hoan_tra" ${locTrangThai == 'hu_hai_hoan_tra' ? 'selected' : ''}>Hư hại / hoàn trả</option>
        <option value="qua_han" ${locTrangThai == 'qua_han' ? 'selected' : ''}>Quá hạn (2 đến 3 ngày)</option>
        <option value="khong_hieu_luc" ${locTrangThai == 'khong_hieu_luc' ? 'selected' : ''}>Không còn hiệu lực (từ 5 ngày)</option>
    </select>
    <button type="submit">Lọc</button>
</form>

<c:choose>
    <c:when test="${empty dsDon}">
        <p>Không có đơn hàng phù hợp.</p>
    </c:when>
    <c:otherwise>
        <table>
            <tr>
                <th>Mã đơn</th>
                <th>Khách</th>
                <th>Ngày đặt</th>
                <th>Ngày nhận dự kiến</th>
                <th>Hình thức</th>
                <th>Trạng thái</th>
                <th>Thanh toán</th>
                <th>Tổng tiền</th>
            </tr>
            <c:forEach var="d" items="${dsDon}">
                <tr>
                    <td><a href="${ctx}/manager/don-hang?id=${d.id}">${d.ma_don}</a></td>
                    <td><c:out value="${d.ten_khach}"/></td>
                    <td><fmt:formatDate value="${d.ngay_dat}" pattern="dd/MM/yyyy HH:mm"/></td>
                    <td><fmt:formatDate value="${d.ngay_nhan_du_kien}" pattern="dd/MM/yyyy"/></td>
                    <td>${d.hinh_thuc_ten}</td>
                    <td>${d.trang_thai_ten}</td>
                    <td>${d.thanh_toan_ten}</td>
                    <td><fmt:formatNumber value="${d.tong_tien}" maxFractionDigits="0"/> đ</td>
                </tr>
            </c:forEach>
        </table>
    </c:otherwise>
</c:choose>

</main>
</body>
</html>
