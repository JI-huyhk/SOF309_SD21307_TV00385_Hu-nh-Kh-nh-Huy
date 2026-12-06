<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<%@ include file="/WEB-INF/views/common/header-khach.jspf" %>

<h2>Đơn hàng của tôi</h2>

<c:choose>
    <c:when test="${empty dsDon}">
        <p>Bạn chưa có đơn hàng nào. <a href="${ctx}/san-pham">Mua sắm ngay</a></p>
    </c:when>
    <c:otherwise>
        <table>
            <tr>
                <th>Mã đơn</th>
                <th>Ngày đặt</th>
                <th>Ngày nhận dự kiến</th>
                <th>Hình thức</th>
                <th>Trạng thái</th>
                <th>Thanh toán</th>
                <th>Tổng tiền</th>
            </tr>
            <c:forEach var="d" items="${dsDon}">
                <tr>
                    <c:set var="laQuaHan" value="false"/>
                    <c:forEach var="q" items="${donQuaHan}">
                        <c:if test="${q.id == d.id}"><c:set var="laQuaHan" value="true"/></c:if>
                    </c:forEach>
                    <td><a href="${ctx}/don-hang?id=${d.id}" class="${laQuaHan == 'true' ? 'chu-do' : ''}">${d.ma_don}</a></td>
                    <td><fmt:formatDate value="${d.ngay_dat}" pattern="dd/MM/yyyy"/></td>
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

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
