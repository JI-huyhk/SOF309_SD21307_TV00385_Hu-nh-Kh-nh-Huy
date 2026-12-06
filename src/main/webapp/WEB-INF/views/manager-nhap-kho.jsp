<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<%@ include file="/WEB-INF/views/common/header-nhanvien.jspf" %>

<h2>Nhập kho</h2>

<div class="card">
    <h3>Lập phiếu nhập mới</h3>
    <p>Điền các sản phẩm vừa nhập về kho. Dòng nào để trống sản phẩm thì bỏ qua. Giá nhập là giá trên một đơn vị.</p>
    <form method="post" action="${ctx}/manager/nhap-kho">
        <p>
            <label>Kho nhận hàng<br>
                <select name="kho" required>
                    <option value="">-- Chọn kho --</option>
                    <c:forEach var="k" items="${dsKho}">
                        <option value="${k}" ${param.kho == k ? 'selected' : ''}>Kho ${k}</option>
                    </c:forEach>
                </select>
            </label>
        </p>
        <p>
            <label>Nhà cung cấp (không bắt buộc)<br>
                <input name="nha_cung_cap" maxlength="200" style="min-width:280px" value="${param.nha_cung_cap}">
            </label>
        </p>
        <p>
            <label>Ghi chú (không bắt buộc)<br>
                <input name="ghi_chu" maxlength="255" style="min-width:280px" value="${param.ghi_chu}">
            </label>
        </p>
        <table>
            <tr>
                <th>Sản phẩm</th>
                <th>Số lượng</th>
                <th>Giá nhập (đ / đơn vị)</th>
            </tr>
            <c:forEach begin="0" end="${soDongForm - 1}" var="i">
                <tr>
                    <td>
                        <select name="san_pham_id">
                            <option value="">-- Chọn sản phẩm --</option>
                            <c:forEach var="s" items="${dsSanPham}">
                                <option value="${s.id}" ${paramValues.san_pham_id[i] == s.id ? 'selected' : ''}><c:out value="${s.ten}"/> (${s.don_vi})</option>
                            </c:forEach>
                        </select>
                    </td>
                    <td><input type="number" name="so_luong" min="0.01" step="0.01" value="${paramValues.so_luong[i]}"></td>
                    <td><input type="number" name="gia_nhap" min="0" step="1" value="${paramValues.gia_nhap[i]}"></td>
                </tr>
            </c:forEach>
        </table>
        <p><button type="submit">Lập phiếu nhập</button></p>
    </form>
</div>

<c:if test="${not empty phieu}">
    <div class="card">
        <h3>Phiếu ${phieu.ma_phieu}</h3>
        <p>Ngày nhập: <fmt:formatDate value="${phieu.ngay_nhap}" pattern="dd/MM/yyyy HH:mm"/> · Người lập: <c:out value="${phieu.nguoi_lap}"/></p>
        <p>Kho nhận hàng: <strong>Kho <c:out value="${phieu.kho}"/></strong></p>
        <p>Nhà cung cấp: <c:out value="${phieu.nha_cung_cap}"/></p>
        <c:if test="${not empty phieu.ghi_chu}"><p>Ghi chú: <c:out value="${phieu.ghi_chu}"/></p></c:if>
        <table>
            <tr>
                <th>Sản phẩm</th>
                <th>Số lượng</th>
            </tr>
            <c:forEach var="d" items="${dongPhieu}">
                <tr>
                    <td><c:out value="${d.ten}"/></td>
                    <td><fmt:formatNumber value="${d.so_luong}" maxFractionDigits="2"/> ${d.don_vi}</td>
                </tr>
            </c:forEach>
        </table>
    </div>
</c:if>

<div class="card">
    <h3>Phiếu đã lập</h3>
    <table>
        <tr>
            <th>Mã phiếu</th>
            <th>Ngày nhập</th>
            <th>Nhà cung cấp</th>
            <th>Người lập</th>
            <th></th>
        </tr>
        <c:forEach var="p" items="${dsPhieu}">
            <tr>
                <td>${p.ma_phieu}</td>
                <td><fmt:formatDate value="${p.ngay_nhap}" pattern="dd/MM/yyyy HH:mm"/></td>
                <td><c:out value="${p.nha_cung_cap}"/></td>
                <td><c:out value="${p.nguoi_lap}"/></td>
                <td><a href="${ctx}/manager/nhap-kho?id=${p.id}">Xem</a></td>
            </tr>
        </c:forEach>
        <c:if test="${empty dsPhieu}">
            <tr><td colspan="5">Chưa có phiếu nhập nào</td></tr>
        </c:if>
    </table>
</div>

</main>
</body>
</html>
