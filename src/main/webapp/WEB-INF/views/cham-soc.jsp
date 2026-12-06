<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<%@ include file="/WEB-INF/views/common/header-khach.jspf" %>

<h2>Chăm sóc khách hàng</h2>

<div class="card">
    <h3>Gửi yêu cầu về đơn hàng</h3>
    <c:choose>
        <c:when test="${empty dsDon}">
            <p>Bạn chưa có đơn hàng nào.</p>
        </c:when>
        <c:otherwise>
            <form method="post" action="${ctx}/cham-soc" enctype="multipart/form-data">
                <p><label>Chọn đơn hàng:<br>
                    <select name="don_id" required>
                        <c:forEach var="d" items="${dsDon}">
                            <option value="${d.id}">${d.ma_don} · ${d.trang_thai_ten}</option>
                        </c:forEach>
                    </select>
                </label></p>

                <p><strong>Lý do:</strong></p>
                <p><label><input type="radio" name="loai" value="giao_tre" required> Giao trễ so với ngày bàn giao (chỉ khi đơn đã quá hạn 2 ngày)</label></p>
                <p><label><input type="radio" name="loai" value="giao_sai"> Giao sai</label></p>
                <p><label><input type="radio" name="loai" value="hu_hai"> Hư hại</label></p>
                <p><label><input type="radio" name="loai" value="thieu_san_pham"> Thiếu sản phẩm</label></p>
                <p><label><input type="radio" name="loai" value="khac"> Khác (bắt buộc mô tả)</label></p>

                <p><label>Mô tả thêm:<br>
                    <textarea name="mo_ta" rows="3" style="width:100%"></textarea>
                </label></p>

                <p><label>Ảnh chứng thực (không bắt buộc, tối đa 5 MB):<br>
                    <input type="file" name="anh" accept="image/*">
                </label></p>

                <button type="submit">Gửi yêu cầu</button>
            </form>
        </c:otherwise>
    </c:choose>
</div>

<div class="card">
    <h3>Yêu cầu đã gửi</h3>
    <c:choose>
        <c:when test="${empty dsYeuCau}">
            <p>Bạn chưa gửi yêu cầu nào.</p>
        </c:when>
        <c:otherwise>
            <table>
                <tr>
                    <th>Thời gian</th>
                    <th>Đơn</th>
                    <th>Lý do</th>
                    <th>Trạng thái</th>
                    <th>Phản hồi của cửa hàng</th>
                </tr>
                <c:forEach var="y" items="${dsYeuCau}">
                    <tr>
                        <td><fmt:formatDate value="${y.ngay_gui}" pattern="dd/MM/yyyy HH:mm"/></td>
                        <td><c:out value="${y.ma_don}"/></td>
                        <td><c:out value="${y.ten_loi}"/></td>
                        <td>${y.trang_thai_ten}</td>
                        <td><c:out value="${empty y.phan_hoi_nv ? 'Chưa có phản hồi' : y.phan_hoi_nv}"/></td>
                    </tr>
                </c:forEach>
            </table>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
