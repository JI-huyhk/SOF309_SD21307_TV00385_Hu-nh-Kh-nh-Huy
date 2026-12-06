<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<%@ include file="/WEB-INF/views/common/header-admin.jspf" %>

<h2>Phiếu nhập kho</h2>
<p>Nhân viên lập phiếu khi hàng về kho. Admin xem được giá nhập và tổng tiền.</p>

<c:if test="${not empty phieu}">
    <div class="card">
        <h3>Phiếu ${phieu.ma_phieu}</h3>
        <p>Ngày nhập: <fmt:formatDate value="${phieu.ngay_nhap}" pattern="dd/MM/yyyy HH:mm"/> · Người lập: <c:out value="${phieu.nguoi_lap}"/></p>
        <p>Kho nhận hàng: <strong>Kho <c:out value="${phieu.kho}"/></strong></p>
        <p>Nhà cung cấp: <c:out value="${phieu.nha_cung_cap}"/></p>
        <c:if test="${not empty phieu.ghi_chu}"><p>Ghi chú: <c:out value="${phieu.ghi_chu}"/></p></c:if>
        <table>
            <tr>
                <th>Sản phẩm</th>
                <th>Số lượng</th>
                <th>Giá nhập / đơn vị</th>
                <th>Thành tiền</th>
            </tr>
            <c:forEach var="d" items="${dongPhieu}">
                <tr>
                    <td><c:out value="${d.ten}"/></td>
                    <td><fmt:formatNumber value="${d.so_luong}" maxFractionDigits="2"/> ${d.don_vi}</td>
                    <td><fmt:formatNumber value="${d.gia_nhap}" maxFractionDigits="0"/> đ</td>
                    <td><fmt:formatNumber value="${d.thanh_tien}" maxFractionDigits="0"/> đ</td>
                </tr>
            </c:forEach>
        </table>
        <p><strong>Tổng tiền nhập: <fmt:formatNumber value="${phieu.tong_tien}" maxFractionDigits="0"/> đ</strong></p>
    </div>
</c:if>

<div class="card">
    <h3>Danh sách phiếu</h3>
    <table>
        <tr>
            <th>Mã phiếu</th>
            <th>Ngày nhập</th>
            <th>Nhà cung cấp</th>
            <th>Người lập</th>
            <th>Tổng tiền</th>
            <th></th>
        </tr>
        <c:forEach var="p" items="${dsPhieu}">
            <tr>
                <td>${p.ma_phieu}</td>
                <td><fmt:formatDate value="${p.ngay_nhap}" pattern="dd/MM/yyyy HH:mm"/></td>
                <td><c:out value="${p.nha_cung_cap}"/></td>
                <td><c:out value="${p.nguoi_lap}"/></td>
                <td><fmt:formatNumber value="${p.tong_tien}" maxFractionDigits="0"/> đ</td>
                <td><a href="${ctx}/admin/nhap-kho?id=${p.id}">Xem</a></td>
            </tr>
        </c:forEach>
        <c:if test="${empty dsPhieu}">
            <tr><td colspan="6">Chưa có phiếu nhập nào</td></tr>
        </c:if>
    </table>
</div>

</main>
</body>
</html>
