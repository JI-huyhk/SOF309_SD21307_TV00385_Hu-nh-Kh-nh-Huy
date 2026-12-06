<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<%@ include file="/WEB-INF/views/common/header-khach.jspf" %>

<div class="card" style="border:2px dashed #b45309;">
    <p><strong>THANH TOÁN GIẢ LẬP (BẢN DEMO)</strong></p>
    <p>Trang này chỉ mô phỏng bước thanh toán. Không trừ tiền thật, không liên kết ngân hàng hay ví điện tử.</p>
</div>

<c:if test="${daXong}">
    <div class="card">
        <p>Đã ghi nhận thanh toán giả lập cho đơn <strong><c:out value="${ma}"/></strong>. Bạn có thể đóng trang này.</p>
    </div>
</c:if>

<c:if test="${not empty don && !daXong}">
    <div class="card">
        <p>Mã đơn: <strong><c:out value="${don.ma_don}"/></strong></p>
        <p>Tổng đơn: <fmt:formatNumber value="${don.tong_tien}" maxFractionDigits="0"/> đ</p>
        <p>Đã thanh toán: <fmt:formatNumber value="${don.tien_da_tra}" maxFractionDigits="0"/> đ</p>
        <p>Số tiền thanh toán lần này:
            <strong><fmt:formatNumber value="${soTien}" maxFractionDigits="0"/> đ</strong>
            (${kieu == 'coc' ? 'đặt cọc 30%' : 'trả 100%'})
        </p>
        <form method="post" action="${ctx}/thanh-toan-gia-lap">
            <input type="hidden" name="ma" value="${ma}">
            <input type="hidden" name="kieu" value="${kieu}">
            <button type="submit">Xác nhận đã thanh toán (giả lập)</button>
        </form>
    </div>
</c:if>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
