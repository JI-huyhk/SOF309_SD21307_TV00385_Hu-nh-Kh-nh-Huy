<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<%@ include file="/WEB-INF/views/common/header-nhanvien.jspf" %>

<h2>Chấm công</h2>
<p>Hôm nay: <strong>${homNayChu}</strong> · Bây giờ: <strong>${gioHienTai}</strong></p>
<p>Ca 1 (sáng): nút ghi danh từ ${gioMo['sang']} đến ${gioDong['sang']}. Ca 2 (chiều): nút ghi danh từ ${gioMo['chieu']} đến ${gioDong['chieu']}. Nếu nghỉ, bấm "Báo nghỉ" để admin xử lý.</p>

<c:forEach var="ca" items="${caList}">
    <c:set var="cc" value="${chamHomNay[ca]}"/>
    <c:set var="tt" value="${trangGhiDanh[ca]}"/>
    <div class="card">
        <h3>${ca == 'chieu' ? 'Ca 2 (chiều)' : 'Ca 1 (sáng)'}</h3>

        <c:choose>
            <c:when test="${not empty cc}">
                <p>Trạng thái:
                    <strong>${cc.trang_thai_ngay == 'co_mat' ? 'Có mặt' : cc.trang_thai_ngay == 'xin_nghi' ? 'Đã báo nghỉ, chờ admin xử lý' : cc.trang_thai_ngay == 'nghi_phep' ? 'Nghỉ phép' : 'Vắng mặt'}</strong>
                </p>
                <c:if test="${not empty cc.ghi_chu}">
                    <p>Lý do: <c:out value="${cc.ghi_chu}"/></p>
                </c:if>
            </c:when>
            <c:otherwise>
                <p>Trạng thái: <strong>Chưa ghi danh</strong></p>

                <c:if test="${tt == 'mo'}">
                    <form method="post" action="${ctx}/manager/cham-cong" class="gom">
                        <input type="hidden" name="ca" value="${ca}">
                        <input type="hidden" name="hanh_dong" value="ghi_danh">
                        <button type="submit">Ghi danh</button>
                    </form>
                </c:if>
                <c:if test="${tt == 'chua_mo'}">
                    <p>Nút ghi danh mở từ ${gioMo[ca]} đến ${gioDong[ca]}.</p>
                </c:if>
                <c:if test="${tt == 'het_gio'}">
                    <p>Đã hết giờ ghi danh (đến ${gioDong[ca]}). Vui lòng báo admin.</p>
                </c:if>

                <form method="post" action="${ctx}/manager/cham-cong" class="gom">
                    <input type="hidden" name="ca" value="${ca}">
                    <input type="hidden" name="hanh_dong" value="nghi">
                    <input name="ly_do" maxlength="255" placeholder="Lý do nghỉ (không bắt buộc)" style="min-width:240px">
                    <button type="submit" class="btn-phu">Báo nghỉ</button>
                </form>
            </c:otherwise>
        </c:choose>
    </div>
</c:forEach>

<div class="card">
    <h3>7 ngày gần nhất</h3>
    <table>
        <tr>
            <th>Ngày</th>
            <th>Ca</th>
            <th>Trạng thái</th>
            <th>Ghi chú</th>
        </tr>
        <c:forEach var="r" items="${lichSu}">
            <tr>
                <td><fmt:formatDate value="${r.ngay}" pattern="dd/MM/yyyy"/></td>
                <td>${r.ca == 'chieu' ? 'Chiều' : 'Sáng'}</td>
                <td>${r.trang_thai_ngay == 'co_mat' ? 'Có mặt' : r.trang_thai_ngay == 'xin_nghi' ? 'Chờ duyệt nghỉ' : r.trang_thai_ngay == 'nghi_phep' ? 'Nghỉ phép' : 'Vắng mặt'}</td>
                <td><c:out value="${r.ghi_chu}"/></td>
            </tr>
        </c:forEach>
        <c:if test="${empty lichSu}">
            <tr><td colspan="4">Chưa có dữ liệu</td></tr>
        </c:if>
    </table>
</div>

</main>
</body>
</html>
