<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<%@ include file="/WEB-INF/views/common/header-khach.jspf" %>

<h2>Giỏ hàng</h2>

<c:choose>
    <c:when test="${empty gio}">
        <p>Giỏ hàng trống. <a href="${ctx}/san-pham">Xem sản phẩm</a></p>
    </c:when>
    <c:otherwise>
        <table>
            <tr>
                <th>Sản phẩm</th>
                <th>Đơn giá</th>
                <th>Số lượng</th>
                <th>Thành tiền</th>
                <th></th>
            </tr>
            <c:forEach var="g" items="${gio}">
                <tr>
                    <td><c:out value="${g.ten}"/></td>
                    <td><fmt:formatNumber value="${g.gia}" maxFractionDigits="0"/> đ / ${g.don_vi}</td>
                    <td>
                        <form method="post" action="${ctx}/gio-hang" class="gom">
                            <input type="hidden" name="action" value="capnhat">
                            <input type="hidden" name="san_pham_id" value="${g.san_pham_id}">
                            <input type="number" name="so_luong" value="${g.so_luong}" min="0" step="${g.don_vi == 'm' ? '0.01' : '1'}" style="width:90px">
                            <button type="submit">Cập nhật</button>
                        </form>
                    </td>
                    <td><fmt:formatNumber value="${g.thanh_tien}" maxFractionDigits="0"/> đ</td>
                    <td>
                        <form method="post" action="${ctx}/gio-hang">
                            <input type="hidden" name="action" value="xoa">
                            <input type="hidden" name="san_pham_id" value="${g.san_pham_id}">
                            <button type="submit" class="btn-phu">Xóa</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
        </table>
        <div class="card">
            <p><strong>Tổng số lượng:</strong>
                <c:forEach var="e" items="${tongSoLuong}" varStatus="st">
                    <c:out value="${e.value}"/>
                    <c:choose>
                        <c:when test="${e.key == 'm'}">mét</c:when>
                        <c:when test="${e.key == 'cuon'}">cuộn</c:when>
                        <c:otherwise>cái</c:otherwise>
                    </c:choose>
                    <c:if test="${!st.last}">, </c:if>
                </c:forEach>
            </p>
            <p><strong>Tổng tiền hàng:</strong> <fmt:formatNumber value="${tongHang}" maxFractionDigits="0"/> đ
                (chưa gồm phí vận chuyển nếu cửa hàng giao)</p>
        </div>
        <a class="btn" href="${ctx}/dat-hang">Tiến hành đặt hàng</a>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
