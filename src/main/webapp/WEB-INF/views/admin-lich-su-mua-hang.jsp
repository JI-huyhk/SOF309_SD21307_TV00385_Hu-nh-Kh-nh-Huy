<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<%@ include file="/WEB-INF/views/common/header-admin.jspf" %>

<h2>Lịch sử mua hàng</h2>
<p><a href="${ctx}/admin/thong-ke">← Quay lại thống kê</a></p>
<p>Mỗi đơn là một lần khách thanh toán giỏ hàng. Đơn đã hủy không tính doanh thu, trừ đơn hủy mất cọc: khi đó chỉ tính tiền cọc. Đơn hết hiệu lực cũng chỉ tính tiền cọc.</p>

<c:choose>
    <c:when test="${empty dsDon}">
        <p>Chưa có đơn hàng nào.</p>
    </c:when>
    <c:otherwise>
        <table>
            <tr>
                <th>Mã đơn</th>
                <th>Khách</th>
                <th>Ngày đặt</th>
                <th>Trạng thái</th>
                <th>Tổng tiền</th>
                <th>Đã thu</th>
            </tr>
            <c:forEach var="d" items="${dsDon}">
                <tr>
                    <td>${d.ma_don}</td>
                    <td><c:out value="${d.ten_khach}"/></td>
                    <td><fmt:formatDate value="${d.ngay_dat}" pattern="dd/MM/yyyy HH:mm"/></td>
                    <td>${d.trang_thai_ten}</td>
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
