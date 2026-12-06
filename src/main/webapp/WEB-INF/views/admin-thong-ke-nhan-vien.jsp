<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<%@ include file="/WEB-INF/views/common/header-admin.jspf" %>

<h2>Thống kê chấm công nhân viên</h2>
<p>Đếm số ca theo trạng thái trong khoảng ngày đã chọn. Ca chưa chấm không được đếm.</p>

<form method="get" action="${ctx}/admin/thong-ke-nhan-vien" class="gom">
    <label>Từ ngày <input type="date" name="tu" value="${tu}" required></label>
    <label>đến ngày <input type="date" name="den" value="${den}" required></label>
    <button type="submit">Xem</button>
</form>

<c:choose>
    <c:when test="${empty dsNhanVien}">
        <p>Chưa có quản lý hoặc admin nào đang hoạt động.</p>
    </c:when>
    <c:otherwise>
        <table>
            <tr>
                <th>Nhân viên</th>
                <th>Vai trò</th>
                <th>Có mặt</th>
                <th>Xin nghỉ</th>
                <th>Nghỉ phép</th>
                <th>Vắng mặt</th>
                <th>Tổng ca đã chấm</th>
            </tr>
            <c:forEach var="nv" items="${dsNhanVien}">
                <tr>
                    <td><c:out value="${nv.ho_ten}"/></td>
                    <td>${nv.vai_tro == 'admin' ? 'Admin' : 'Quản lý'}</td>
                    <td>${nv.co_mat}</td>
                    <td>${nv.xin_nghi}</td>
                    <td>${nv.nghi_phep}</td>
                    <td>${nv.vang_mat}</td>
                    <td><strong>${nv.tong_ca}</strong></td>
                </tr>
            </c:forEach>
        </table>
    </c:otherwise>
</c:choose>

</main>
</body>
</html>
