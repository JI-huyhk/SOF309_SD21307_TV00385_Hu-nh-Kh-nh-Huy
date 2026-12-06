<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<%@ include file="/WEB-INF/views/common/header-admin.jspf" %>

<h2>Thống kê doanh thu</h2>

<form method="get" action="${ctx}/admin/thong-ke" class="card gom" style="align-items:flex-end;">
    <label>Từ ngày<br><input type="date" name="tu" value="${tu}" required></label>
    <label>Đến ngày<br><input type="date" name="den" value="${den}" required></label>
    <button type="submit">Xem thống kê</button>
    <a href="${ctx}/admin/thong-ke">Mặc định (30 ngày gần nhất)</a>
</form>
<c:if test="${not empty loi}">
    <p style="color:#b00020;">${loi}</p>
</c:if>

<div class="gom" style="align-items:stretch;">
    <div class="card" style="flex:1 1 460px; min-width:280px;">
        <h3 style="margin-top:0;">Doanh thu theo ngày</h3>
        <div style="position:relative; height:360px;">
            <canvas id="bieuDoNgay"></canvas>
        </div>
    </div>
    <div class="card" style="flex:1 1 460px; min-width:280px;">
        <h3 style="margin-top:0;">Số đơn theo trạng thái</h3>
        <div style="position:relative; height:360px;">
            <canvas id="bieuDoTrangThai"></canvas>
        </div>
    </div>
</div>

<div class="gom">
    <div class="card">Số đơn: <strong>${tongKet.so_don}</strong></div>
    <div class="card">Đơn đã hủy: <strong>${tongKet.so_huy}</strong></div>
    <div class="card">Doanh thu: <strong><fmt:formatNumber value="${tongKet.doanh_thu}" maxFractionDigits="0"/> đ</strong></div>
    <div class="card">Đã thu: <strong><fmt:formatNumber value="${tongKet.da_thu}" maxFractionDigits="0"/> đ</strong></div>
</div>

<h3>Top 5 sản phẩm bán chạy</h3>
<p>Tổng số lượng đã mua trong khoảng ngày đã chọn. Không tính đơn đã hủy, đơn hết hiệu lực và đơn giao lại.</p>
<c:choose>
    <c:when test="${empty topBanChay}">
        <p>Chưa có đơn nào trong khoảng này.</p>
    </c:when>
    <c:otherwise>
        <table>
            <tr>
                <th>Hạng</th>
                <th>Sản phẩm</th>
                <th>Số lượng đã mua</th>
            </tr>
            <c:forEach var="t" items="${topBanChay}" varStatus="s">
                <tr>
                    <td>${s.count}</td>
                    <td><c:out value="${t.ten}"/></td>
                    <td><fmt:formatNumber value="${t.tong_so_luong}" maxFractionDigits="2"/> ${t.don_vi}</td>
                </tr>
            </c:forEach>
        </table>
    </c:otherwise>
</c:choose>

<script src="https://cdnjs.cloudflare.com/ajax/libs/Chart.js/4.4.1/chart.umd.min.js"></script>
<script>
    const nhanNgay = [<c:forEach var="e" items="${bieuDoNgay}" varStatus="s">"${e.key}"<c:if test="${!s.last}">,</c:if></c:forEach>];
    const doanhThuNgay = [<c:forEach var="e" items="${bieuDoNgay}" varStatus="s"><fmt:formatNumber value="${e.value}" groupingUsed="false" maxFractionDigits="0"/><c:if test="${!s.last}">,</c:if></c:forEach>];
    const nhanTrangThai = [<c:forEach var="e" items="${bieuDoTrangThai}" varStatus="s">"${e.key}"<c:if test="${!s.last}">,</c:if></c:forEach>];
    const soDonTrangThai = [<c:forEach var="e" items="${bieuDoTrangThai}" varStatus="s">${e.value}<c:if test="${!s.last}">,</c:if></c:forEach>];

    new Chart(document.getElementById('bieuDoNgay'), {
        type: 'bar',
        data: { labels: nhanNgay, datasets: [{ label: 'Doanh thu (đ)', data: doanhThuNgay }] },
        options: { maintainAspectRatio: false, scales: { y: { beginAtZero: true } } }
    });
    new Chart(document.getElementById('bieuDoTrangThai'), {
        type: 'doughnut',
        data: { labels: nhanTrangThai, datasets: [{ label: 'Số đơn', data: soDonTrangThai }] },
        options: { maintainAspectRatio: false }
    });
</script>
</main>
</body>
</html>
