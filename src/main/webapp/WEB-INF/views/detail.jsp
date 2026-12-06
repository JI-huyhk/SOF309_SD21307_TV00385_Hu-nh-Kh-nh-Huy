<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<%@ include file="/WEB-INF/views/common/header-khach.jspf" %>

<h2><c:out value="${sp.ten}"/></h2>
<div class="card">
    <img onerror="this.remove()" src="${ctx}/anh-san-pham?id=${sp.id}" alt="" style="max-width:100%; max-height:240px; border-radius:6px; margin-bottom:8px;">
    <p><c:out value="${sp.mo_ta}"/></p>
    <p>Hãng: <c:out value="${sp.hang}"/> · Danh mục: <c:out value="${sp.danh_muc}"/></p>
    <p class="gia"><fmt:formatNumber value="${sp.gia}" maxFractionDigits="0"/> đ / ${sp.don_vi}</p>
    <p><c:choose><c:when test="${sp.con_hang && sp.ton_kho > 0}">Còn <fmt:formatNumber value="${sp.ton_kho}" maxFractionDigits="2"/> ${sp.don_vi}</c:when><c:otherwise>Hết hàng</c:otherwise></c:choose></p>
    <c:if test="${not empty thuocTinh}">
        <table>
            <c:forEach var="t" items="${thuocTinh}">
                <tr>
                    <th><c:out value="${t.ten_thuoc_tinh}"/></th>
                    <td><c:out value="${t.gia_tri}"/></td>
                </tr>
            </c:forEach>
        </table>
    </c:if>
</div>

<div class="card">
    <c:choose>
        <c:when test="${u == null}">
            <p>Vui lòng <a href="${ctx}/auth/login">đăng nhập</a> để mua hàng.</p>
        </c:when>
        <c:when test="${u.vai_tro == 'khach_hang' && sp.con_hang && sp.ton_kho > 0}">
            <form method="post" action="${ctx}/gio-hang" class="gom">
                <input type="hidden" name="action" value="them">
                <input type="hidden" name="san_pham_id" value="${sp.id}">
                <label>Số lượng (${sp.don_vi}):</label>
                <button type="button" class="btn-phu" onclick="doiSoLuong(-1)">−</button>
                <input type="number" id="soLuong" name="so_luong" value="1" min="1" step="${sp.don_vi == 'm' ? 'any' : '1'}" style="width:90px">
                <button type="button" class="btn-phu" onclick="doiSoLuong(1)">+</button>
                <button type="submit">Thêm vào giỏ hàng</button>
            </form>
            <script>
                function doiSoLuong(buoc) {
                    var o = document.getElementById('soLuong');
                    var v = parseFloat(o.value);
                    if (isNaN(v)) v = 1;
                    o.value = Math.max(1, v + buoc);
                }
            </script>
        </c:when>
        <c:when test="${u.vai_tro == 'khach_hang'}">
            <p>Sản phẩm tạm hết hàng.</p>
        </c:when>
        <c:otherwise>
            <p>Tài khoản nhân viên không đặt hàng trên trang khách.</p>
        </c:otherwise>
    </c:choose>
</div>

<a href="${ctx}/san-pham">← Quay lại danh sách</a>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
