<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<%@ include file="/WEB-INF/views/common/header-admin.jspf" %>

<h2>Lịch sử mua hàng: <c:out value="${khach.hoTen}"/></h2>
<p>Email: <c:out value="${khach.email}"/> · <a href="${ctx}/admin/nguoi-dung">Quay lại danh sách người dùng</a></p>

<div class="gom">
    <div class="card">Số đơn: <strong>${tongKet.so_don}</strong></div>
    <div class="card">Đơn đã hủy: <strong>${tongKet.so_huy}</strong></div>
    <div class="card">Tổng đã mua: <strong><fmt:formatNumber value="${tongKet.doanh_thu}" maxFractionDigits="0"/> đ</strong></div>
    <div class="card">Đã trả: <strong><fmt:formatNumber value="${tongKet.da_thu}" maxFractionDigits="0"/> đ</strong></div>
</div>

<c:choose>
    <c:when test="${empty dsDon}">
        <p>Khách này chưa mua hàng.</p>
    </c:when>
    <c:otherwise>
        <table>
            <tr>
                <th>Mã đơn</th>
                <th>Ngày đặt</th>
                <th>Hình thức</th>
                <th>Trạng thái</th>
                <th>Thanh toán</th>
                <th>Tổng tiền</th>
                <th>Đã trả</th>
            </tr>
            <c:forEach var="d" items="${dsDon}">
                <tr>
                    <td><a href="${ctx}/admin/don-hang?id=${d.id}">${d.ma_don}</a></td>
                    <td><fmt:formatDate value="${d.ngay_dat}" pattern="dd/MM/yyyy HH:mm"/></td>
                    <td>${d.hinh_thuc_ten}</td>
                    <td>${d.trang_thai_ten}</td>
                    <td>${d.thanh_toan_ten}</td>
                    <td><fmt:formatNumber value="${d.tong_tien}" maxFractionDigits="0"/> đ</td>
                    <td><fmt:formatNumber value="${d.tien_da_tra}" maxFractionDigits="0"/> đ</td>
                </tr>
            </c:forEach>
        </table>
    </c:otherwise>
</c:choose>

</main>
</body>
</html>
