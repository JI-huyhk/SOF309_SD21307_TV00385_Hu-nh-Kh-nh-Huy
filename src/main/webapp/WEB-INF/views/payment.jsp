<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<%@ include file="/WEB-INF/views/common/header-khach.jspf" %>

<p><a href="${ctx}/don-hang?id=${don.id}">← Quay lại đơn hàng</a></p>

<c:if test="${not empty don}">
    <h2>Thanh toán đơn <c:out value="${don.ma_don}"/></h2>

    <div class="card">
        <p>Tổng tiền đơn: <strong><fmt:formatNumber value="${don.tong_tien}" maxFractionDigits="0"/> đ</strong></p>
        <p>Đã thanh toán: <fmt:formatNumber value="${don.tien_da_tra}" maxFractionDigits="0"/> đ</p>
        <p>Còn phải trả: <strong><fmt:formatNumber value="${don.tong_tien - don.tien_da_tra}" maxFractionDigits="0"/> đ</strong></p>
    </div>

    <c:choose>
        <c:when test="${don.trang_thai_don == 'da_huy' || don.trang_thai_don == 'hu_hai_hoan_tra'}">
            <p>Đơn này không thể thanh toán.</p>
        </c:when>
        <c:when test="${don.tien_da_tra >= don.tong_tien}">
            <p>Đơn này đã được thanh toán đủ.</p>
        </c:when>
        <c:when test="${hetHieuLuc && don.tien_da_tra == 0}">
            <div class="card loi">
                <p>Đơn này đã hết hiệu lực (quá 5 ngày không nhận hàng) nên không thể thanh toán. Vui lòng liên hệ nhân viên để được hỗ trợ.</p>
            </div>
        </c:when>
        <c:when test="${don.tien_da_tra > 0}">
            <div class="card">
                <p>Bạn đã đặt cọc. Phần còn lại <strong><fmt:formatNumber value="${don.tong_tien - don.tien_da_tra}" maxFractionDigits="0"/> đ</strong> sẽ thanh toán khi nhận hàng.</p>
            </div>
        </c:when>
        <c:otherwise>
            <div class="card">
                <p><strong>Chọn cách thanh toán:</strong></p>
                <p>
                    <a class="btn" href="${ctx}/thanh-toan?id=${don.id}&kieu=tra_het">Trả 100%</a>
                    <a class="btn btn-phu" href="${ctx}/thanh-toan?id=${don.id}&kieu=coc">Đặt cọc 30%</a>
                </p>
                <p>Đặt cọc là đồng ý điều khoản: quá 5 ngày không nhận hàng thì mất tiền cọc.</p>
            </div>

            <c:if test="${not empty kieu}">
                <div class="card">
                    <p>Số tiền: <strong><fmt:formatNumber value="${soTien}" maxFractionDigits="0"/> đ</strong>
                        (${kieu == 'coc' ? 'đặt cọc 30%' : 'trả 100%'})</p>
                    <p>Quét mã QR bằng điện thoại để thanh toán. Đây là bản demo giả lập, không trừ tiền thật.</p>
                    <c:if test="${empty urlCongKhai}">
                        <p class="loi">Chưa cấu hình url_cong_khai trong cuahang.properties, điện thoại sẽ không quét được mã này.</p>
                    </c:if>
                    <div id="qrThanhToan" data-link="<c:out value='${linkGiaLap}'/>"></div>
                    <p>Hoặc mở đường link: <a href="<c:out value='${linkGiaLap}'/>">trang thanh toán giả lập</a></p>
                </div>
                <script src="https://cdnjs.cloudflare.com/ajax/libs/qrcodejs/1.0.0/qrcode.min.js"></script>
                <script>
                    (function () {
                        var el = document.getElementById('qrThanhToan');
                        new QRCode(el, { text: el.getAttribute('data-link'), width: 220, height: 220 });
                    })();
                </script>
            </c:if>
        </c:otherwise>
    </c:choose>
</c:if>

<c:if test="${empty don}">
    <p>Không tìm thấy đơn hàng.</p>
</c:if>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
