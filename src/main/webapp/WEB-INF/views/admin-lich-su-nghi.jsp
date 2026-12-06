<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<%@ include file="/WEB-INF/views/common/header-admin.jspf" %>

<h2>Lịch sử nghỉ của nhân viên</h2>
<p>Gồm đơn xin nghỉ chờ duyệt, đã duyệt (nghỉ phép) và đã từ chối (vắng mặt). Đơn đã duyệt vẫn còn ở đây.</p>

<table>
    <thead>
    <tr>
        <th>Ngày</th>
        <th>Ca</th>
        <th>Nhân viên</th>
        <th>Lý do</th>
        <th>Trạng thái</th>
    </tr>
    </thead>
    <tbody>
    <c:forEach var="d" items="${dsLichSu}">
        <tr>
            <td><fmt:formatDate value="${d.ngay}" pattern="dd/MM/yyyy"/></td>
            <td>${d.ca == 'chieu' ? 'Chiều' : 'Sáng'}</td>
            <td><c:out value="${d.ho_ten}"/></td>
            <td><c:out value="${empty d.ghi_chu ? '(không ghi lý do)' : d.ghi_chu}"/></td>
            <td>
                <c:choose>
                    <c:when test="${d.trang_thai_ngay == 'xin_nghi'}">Chờ duyệt</c:when>
                    <c:when test="${d.trang_thai_ngay == 'nghi_phep'}">Nghỉ phép</c:when>
                    <c:otherwise>Vắng mặt</c:otherwise>
                </c:choose>
            </td>
        </tr>
    </c:forEach>
    <c:if test="${empty dsLichSu}">
        <tr><td colspan="5">Chưa có lịch sử nghỉ nào</td></tr>
    </c:if>
    </tbody>
</table>
</main>
</body>
</html>
