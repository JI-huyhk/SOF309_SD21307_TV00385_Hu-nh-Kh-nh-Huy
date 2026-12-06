<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<%@ include file="/WEB-INF/views/common/header-nhanvien.jspf" %>

<h2>Chăm sóc khách hàng</h2>

<form method="get" action="${ctx}/manager/cham-soc" class="card gom">
    <label>Lọc:</label>
    <select name="trang_thai">
        <option value="" ${empty locTrangThai ? 'selected' : ''}>Tất cả</option>
        <option value="cho_xu_ly" ${locTrangThai == 'cho_xu_ly' ? 'selected' : ''}>Chờ xử lý</option>
        <option value="da_phan_hoi" ${locTrangThai == 'da_phan_hoi' ? 'selected' : ''}>Đã phản hồi</option>
    </select>
    <button type="submit">Lọc</button>
</form>

<c:choose>
    <c:when test="${empty dsYeuCau}">
        <p>Không có yêu cầu nào.</p>
    </c:when>
    <c:otherwise>
        <c:forEach var="y" items="${dsYeuCau}">
            <div class="card">
                <p><strong><c:out value="${y.ten_loi}"/></strong>
                    · Đơn <c:out value="${y.ma_don}"/>
                    · Khách <c:out value="${y.ten_khach}"/>
                    · <fmt:formatDate value="${y.ngay_gui}" pattern="dd/MM/yyyy HH:mm"/>
                    · ${y.trang_thai_ten}</p>
                <p>Nội dung: <c:out value="${y.noi_dung_gui}"/></p>
                <c:if test="${not empty y.duong_dan_anh}">
                    <p><a href="${ctx}/manager/cham-soc/anh?id=${y.id}" target="_blank">Xem ảnh chứng thực</a></p>
                </c:if>
                <c:if test="${not empty y.don_hang_id}">
                    <p><a href="${ctx}/manager/don-hang?id=${y.don_hang_id}">Mở đơn ${y.ma_don}</a></p>
                </c:if>
                <form method="post" action="${ctx}/manager/cham-soc" class="gom" style="flex-direction:column; align-items:stretch">
                    <input type="hidden" name="id" value="${y.id}">
                    <textarea name="phan_hoi" rows="3" required style="width:100%"><c:out value="${y.phan_hoi_nv}"/></textarea>
                    <button type="submit">Lưu phản hồi</button>
                </form>
            </div>
        </c:forEach>
    </c:otherwise>
</c:choose>

</main>
</body>
</html>
