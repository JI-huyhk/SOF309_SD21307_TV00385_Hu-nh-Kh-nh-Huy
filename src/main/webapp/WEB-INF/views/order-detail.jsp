<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<%@ include file="/WEB-INF/views/common/header-khach.jspf" %>

<p><a href="${ctx}/don-hang">← Đơn của tôi</a></p>

<c:if test="${not empty don}">
    <h2>Đơn <c:out value="${don.ma_don}"/></h2>
    <div class="card">
        <p>Ngày đặt: <fmt:formatDate value="${don.ngay_dat}" pattern="dd/MM/yyyy HH:mm"/></p>
        <p>Ngày nhận dự kiến: <fmt:formatDate value="${don.ngay_nhan_du_kien}" pattern="dd/MM/yyyy"/></p>
        <p>Hình thức giao: ${don.hinh_thuc_ten}</p>
        <c:if test="${not empty don.phi_van_chuyen}">
            <p>Phí vận chuyển: <fmt:formatNumber value="${don.phi_van_chuyen}" maxFractionDigits="0"/> đ</p>
        </c:if>
        <p>Tổng tiền: <strong><fmt:formatNumber value="${don.tong_tien}" maxFractionDigits="0"/> đ</strong></p>
        <p>Thanh toán: ${don.thanh_toan_ten}</p>
        <c:if test="${don.het_hieu_luc}">
            <p class="loi">Đơn này đã hết hiệu lực nên không thể thanh toán. Nếu bạn hủy đơn bây giờ thì tiền cọc sẽ không được hoàn lại. Vui lòng liên hệ nhân viên qua số điện thoại hoặc Zalo của cửa hàng nếu cần hỗ trợ.</p>
        </c:if>
        <c:if test="${!don.het_hieu_luc && don.tien_da_tra < don.tong_tien && don.trang_thai_don != 'da_huy' && don.trang_thai_don != 'hu_hai_hoan_tra'}">
            <p><a href="${ctx}/thanh-toan?id=${don.id}">Thanh toán đơn này</a></p>
        </c:if>
        <p>Trạng thái: <strong>${don.trang_thai_ten}</strong></p>
        <c:if test="${not empty don.tien_hoan && don.tien_hoan > 0}">
            <p>Số tiền hoàn lại: <strong><fmt:formatNumber value="${don.tien_hoan}" maxFractionDigits="0"/> đ</strong></p>
        </c:if>
    </div>

    <div class="card">
        <h3>Sản phẩm trong đơn</h3>
        <table>
            <tr>
                <th>Sản phẩm</th>
                <th>Số lượng</th>
                <th>Đơn giá</th>
                <th>Thành tiền</th>
            </tr>
            <c:forEach var="ct" items="${chiTiet}">
                <tr>
                    <td><c:out value="${ct.ten}"/></td>
                    <td><c:out value="${ct.so_luong}"/> ${ct.don_vi}</td>
                    <td><fmt:formatNumber value="${ct.don_gia}" maxFractionDigits="0"/> đ</td>
                    <td><fmt:formatNumber value="${ct.thanh_tien}" maxFractionDigits="0"/> đ</td>
                </tr>
            </c:forEach>
        </table>
    </div>

    <c:if test="${don.het_hieu_luc || don.trang_thai_don == 'chua_duyet' || don.trang_thai_don == 'da_duyet'}">
        <form method="post" action="${ctx}/don-hang" class="card gom">
            <input type="hidden" name="don_id" value="${don.id}">
            <c:choose>
                <c:when test="${don.mat_coc_neu_huy}">
                    <p class="loi" style="width:100%">Đơn đã dời ngày, hoặc còn dưới 2 ngày trước ngày nhận, hoặc đã quá hạn: hủy bây giờ sẽ mất tiền cọc 30%.</p>
                </c:when>
                <c:otherwise>
                    <p style="width:100%">Hủy trước ngày nhận ít nhất 2 ngày: tiền đã trả sẽ được hoàn lại toàn bộ.</p>
                </c:otherwise>
            </c:choose>
            <label>Lý do hủy đơn:</label>
            <input name="ly_do" required style="min-width:260px">
            <button type="submit" class="btn-phu">Hủy đơn</button>
        </form>
    </c:if>
</c:if>

<c:if test="${empty don}">
    <p>Không tìm thấy đơn hàng.</p>
</c:if>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
