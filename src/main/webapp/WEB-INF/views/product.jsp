<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<%@ include file="/WEB-INF/views/common/header-khach.jspf" %>

<h2>Sản phẩm</h2>
<form method="get" action="${ctx}/san-pham" class="card gom">
    <input name="q" value="<c:out value='${q}'/>" placeholder="Tìm theo tên sản phẩm" style="min-width:240px">
    <button type="submit">Tìm</button>
</form>

<c:choose>
    <c:when test="${empty dsSanPham}">
        <p>Không có sản phẩm phù hợp.</p>
    </c:when>
    <c:otherwise>
        <table>
            <tr>
                <th>Sản phẩm</th>
                <th>Hãng</th>
                <th>Danh mục</th>
                <th>Giá</th>
                <th>Tình trạng</th>
                <th></th>
            </tr>
            <c:forEach var="sp" items="${dsSanPham}">
                <tr>
                    <td>
                        <img onerror="this.remove()" src="${ctx}/anh-san-pham?id=${sp.id}" alt="" style="width:40px; height:40px; object-fit:cover; border-radius:4px; vertical-align:middle; margin-right:6px;">
                        <c:out value="${sp.ten}"/>
                    </td>
                    <td><c:out value="${sp.hang}"/></td>
                    <td><c:out value="${sp.danh_muc}"/></td>
                    <td><fmt:formatNumber value="${sp.gia}" maxFractionDigits="0"/> đ / ${sp.don_vi}</td>
                    <td><c:choose><c:when test="${sp.con_hang && sp.ton_kho > 0}">Còn <fmt:formatNumber value="${sp.ton_kho}" maxFractionDigits="2"/> ${sp.don_vi}</c:when><c:otherwise>Hết hàng</c:otherwise></c:choose></td>
                    <td><a href="${ctx}/chi-tiet?id=${sp.id}">Chi tiết</a></td>
                </tr>
            </c:forEach>
        </table>
        <c:if test="${tongTrang > 1}">
            <p class="gom">
                <c:if test="${trangHienTai > 1}">
                    <a href="<c:url value='/san-pham'><c:param name='q' value='${q}'/><c:param name='trang' value='${trangHienTai - 1}'/></c:url>">← Trang trước</a>
                </c:if>
                <span>Trang ${trangHienTai} / ${tongTrang} (tổng ${tongSanPham} sản phẩm)</span>
                <c:if test="${trangHienTai < tongTrang}">
                    <a href="<c:url value='/san-pham'><c:param name='q' value='${q}'/><c:param name='trang' value='${trangHienTai + 1}'/></c:url>">Trang sau →</a>
                </c:if>
            </p>
        </c:if>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
