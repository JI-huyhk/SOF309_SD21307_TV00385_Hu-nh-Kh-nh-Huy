<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<%@ include file="/WEB-INF/views/common/header-khach.jspf" %>

<section class="card">
    <h2>Vật liệu điện</h2>
    <p>Dây điện, tủ điện và phụ kiện điện cho gia đình và công trình.</p>
    <div class="gom">
        <c:if test="${u == null}">
            <a class="btn" href="${ctx}/auth/register">Đăng ký</a>
            <a class="btn" href="${ctx}/auth/login">Đăng nhập</a>
        </c:if>
        <a class="btn btn-phu" href="${ctx}/trang-chu">Ghé thăm cửa hàng</a>
    </div>
</section>

<h3>Khuyến mãi (sale)</h3>
<c:choose>
    <c:when test="${empty dsSale}">
        <p>Chưa có sản phẩm khuyến mãi.</p>
    </c:when>
    <c:otherwise>
        <div class="grid">
            <c:forEach var="sp" items="${dsSale}">
                <div class="card sp">
                    <strong><c:out value="${sp.ten}"/></strong>
                    <span class="gia"><fmt:formatNumber value="${sp.gia}" maxFractionDigits="0"/> đ / ${sp.don_vi}</span>
                    <a href="${ctx}/chi-tiet?id=${sp.id}">Xem chi tiết</a>
                </div>
            </c:forEach>
        </div>
    </c:otherwise>
</c:choose>

<h3>Hàng mới (hot)</h3>
<c:choose>
    <c:when test="${empty dsHot}">
        <p>Chưa có hàng mới.</p>
    </c:when>
    <c:otherwise>
        <div class="grid">
            <c:forEach var="sp" items="${dsHot}">
                <div class="card sp">
                    <strong><c:out value="${sp.ten}"/></strong>
                    <span class="gia"><fmt:formatNumber value="${sp.gia}" maxFractionDigits="0"/> đ / ${sp.don_vi}</span>
                    <a href="${ctx}/chi-tiet?id=${sp.id}">Xem chi tiết</a>
                </div>
            </c:forEach>
        </div>
    </c:otherwise>
</c:choose>

<h3>Bán chạy</h3>
<c:choose>
    <c:when test="${empty dsBanChay}">
        <p>Chưa có sản phẩm bán chạy.</p>
    </c:when>
    <c:otherwise>
        <div class="grid">
            <c:forEach var="sp" items="${dsBanChay}">
                <div class="card sp">
                    <strong><c:out value="${sp.ten}"/></strong>
                    <span class="gia"><fmt:formatNumber value="${sp.gia}" maxFractionDigits="0"/> đ / ${sp.don_vi}</span>
                    <a href="${ctx}/chi-tiet?id=${sp.id}">Xem chi tiết</a>
                </div>
            </c:forEach>
        </div>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
