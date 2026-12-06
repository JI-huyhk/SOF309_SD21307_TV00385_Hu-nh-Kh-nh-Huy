<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<%@ include file="/WEB-INF/views/common/header-khach.jspf" %>

<h2>Lịch sử mua hàng</h2>
<p>Toàn bộ đơn hàng của bạn, gồm đơn đã giao, đã hủy và đang xử lý. Đơn đang xử lý xem thêm ở mục "Đơn của tôi".</p>

<div class="gom">
    <div class="card">Tổng số đơn: <strong>${tongKet.tong_so}</strong></div>
    <div class="card">Đã giao: <strong>${tongKet.da_giao}</strong></div>
    <div class="card">Đã hủy: <strong>${tongKet.da_huy}</strong></div>
    <div class="card">Tổng tiền đã mua: <strong><fmt:formatNumber value="${tongKet.da_mua}" maxFractionDigits="0"/> đ</strong></div>
</div>

<c:choose>
    <c:when test="${empty dsDon}">
        <p>Bạn chưa mua đơn nào. <a href="${ctx}/san-pham">Mua sắm ngay</a></p>
    </c:when>
    <c:otherwise>
        <table>
            <tr>
                <th>Mã đơn</th>
                <th>Ngày đặt</th>
                <th>Trạng thái</th>
                <th>Tổng tiền</th>
            </tr>
            <c:forEach var="d" items="${dsDon}">
                <tr>
                    <td><a href="${ctx}/don-hang?id=${d.id}">${d.ma_don}</a></td>
                    <td><fmt:formatDate value="${d.ngay_dat}" pattern="dd/MM/yyyy"/></td>
                    <td>${d.trang_thai_ten}</td>
                    <td><fmt:formatNumber value="${d.tong_tien}" maxFractionDigits="0"/> đ</td>
                </tr>
            </c:forEach>
        </table>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
