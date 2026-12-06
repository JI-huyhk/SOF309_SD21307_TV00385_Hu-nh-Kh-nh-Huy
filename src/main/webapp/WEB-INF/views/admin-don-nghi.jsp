<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<%@ include file="/WEB-INF/views/common/header-admin.jspf" %>

<h2>Đơn xin nghỉ của nhân viên</h2>
<p>Nhân viên báo nghỉ ở trang chấm công. Duyệt thì ghi nghỉ phép, từ chối thì ghi vắng mặt.</p>

<table>
    <thead>
    <tr>
        <th>Ngày</th>
        <th>Ca</th>
        <th>Nhân viên</th>
        <th>Lý do</th>
        <th></th>
    </tr>
    </thead>
    <tbody>
    <c:forEach var="d" items="${dsXinNghi}">
        <tr>
            <td><fmt:formatDate value="${d.ngay}" pattern="dd/MM/yyyy"/></td>
            <td>${d.ca == 'chieu' ? 'Chiều' : 'Sáng'}</td>
            <td><c:out value="${d.ho_ten}"/></td>
            <td><c:out value="${empty d.ghi_chu ? '(không ghi lý do)' : d.ghi_chu}"/></td>
            <td>
                <form method="post" action="${ctx}/admin/don-nghi" class="gom">
                    <input type="hidden" name="id" value="${d.id}">
                    <button type="submit" name="hanh_dong" value="duyet">Duyệt</button>
                    <button type="submit" name="hanh_dong" value="tu_choi">Từ chối</button>
                </form>
            </td>
        </tr>
    </c:forEach>
    <c:if test="${empty dsXinNghi}">
        <tr><td colspan="5">Không có đơn xin nghỉ nào đang chờ</td></tr>
    </c:if>
    </tbody>
</table>
</main>
</body>
</html>
