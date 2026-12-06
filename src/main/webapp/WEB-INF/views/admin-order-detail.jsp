<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<%@ include file="/WEB-INF/views/common/header-admin.jspf" %>

<p><a href="${ctx}/admin/don-hang">← Danh sách đơn</a></p>

<c:if test="${not empty don}">
    <h2>Đơn <c:out value="${don.ma_don}"/> <small>(chỉ xem)</small></h2>

    <div class="card">
        <p>Khách: <c:out value="${don.ten_khach}"/></p>
        <p>SĐT liên hệ: <strong><c:out value="${don.sdt_lien_he}"/></strong></p>
        <p>Địa chỉ giao: <strong><c:out value="${empty don.dia_chi_giao ? '(không giao tới nhà)' : don.dia_chi_giao}"/></strong></p>
        <p>Ngày đặt: <fmt:formatDate value="${don.ngay_dat}" pattern="dd/MM/yyyy HH:mm"/></p>
        <p>Ngày nhận dự kiến: <fmt:formatDate value="${don.ngay_nhan_du_kien}" pattern="dd/MM/yyyy"/></p>
        <p>Hình thức: ${don.hinh_thuc_ten}</p>
        <p>Trạng thái: <strong>${don.trang_thai_ten}</strong></p>
        <p>Thanh toán: ${don.thanh_toan_ten} (đã trả <fmt:formatNumber value="${don.tien_da_tra}" maxFractionDigits="0"/> / <fmt:formatNumber value="${don.tong_tien}" maxFractionDigits="0"/> đ)</p>
        <c:if test="${not empty don.tien_hoan}">
            <p>Đã hoàn lại: <fmt:formatNumber value="${don.tien_hoan}" maxFractionDigits="0"/> đ</p>
        </c:if>
    </div>

    <div class="card">
        <h3>Sản phẩm</h3>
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

    <div class="card">
        <h3>Ghi chú nội bộ</h3>
        <c:forEach var="g" items="${ghiChu}">
            <p>
                <strong><c:out value="${g.ho_ten}"/></strong>
                · <fmt:formatDate value="${g.ngay_tao}" pattern="dd/MM/yyyy HH:mm"/>:
                <c:out value="${g.noi_dung}"/>
            </p>
        </c:forEach>
        <c:if test="${empty ghiChu}">
            <p>Chưa có ghi chú.</p>
        </c:if>
    </div>
</c:if>

<c:if test="${empty don}">
    <p>Không tìm thấy đơn hàng.</p>
</c:if>

</main>
</body>
</html>
