<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<%@ include file="/WEB-INF/views/common/header-khach.jspf" %>

<h2>Đặt hàng</h2>

<div class="card">
    <h3>Sản phẩm</h3>
    <table>
        <c:forEach var="g" items="${gio}">
            <tr>
                <td><c:out value="${g.ten}"/></td>
                <td><c:out value="${g.so_luong}"/> ${g.don_vi}</td>
                <td><fmt:formatNumber value="${g.thanh_tien}" maxFractionDigits="0"/> đ</td>
            </tr>
        </c:forEach>
    </table>
    <p><strong>Tạm tính hàng: <fmt:formatNumber value="${tongHang}" maxFractionDigits="0"/> đ</strong></p>
</div>

<form method="post" action="${ctx}/dat-hang" class="card">
    <h3>Thông tin liên hệ và giao hàng</h3>
    <p><label><strong>Số điện thoại liên hệ</strong><br>
        <input name="sdt_lien_he" maxlength="15" required style="width:260px" value="<c:out value='${not empty param.sdt_lien_he ? param.sdt_lien_he : sdtMacDinh}'/>"></label></p>
    <p><label><strong>Địa chỉ giao hàng</strong> (bắt buộc nếu cửa hàng giao)<br>
        <textarea name="dia_chi_giao" maxlength="255" rows="2" style="width:100%"><c:out value="${not empty param.dia_chi_giao ? param.dia_chi_giao : diaChiMacDinh}"/></textarea></label></p>

    <p><strong>Ngày nhận hàng dự kiến</strong> (từ ${minNgay} đến ${maxNgay})<br>
        <input type="date" name="ngay_nhan" min="${minNgay}" max="${maxNgay}" value="${param.ngay_nhan}" required></p>

    <p><strong>Hình thức giao</strong><br>
        <label><input type="radio" name="hinh_thuc" value="tu_thue_xe" ${empty param.hinh_thuc || param.hinh_thuc == 'tu_thue_xe' ? 'checked' : ''}> Khách tự thuê xe</label><br>
        <label><input type="radio" name="hinh_thuc" value="cua_hang_giao" ${param.hinh_thuc == 'cua_hang_giao' ? 'checked' : ''}> Cửa hàng giao</label></p>

    <fieldset>
        <legend>Nếu khách tự thuê xe</legend>
        <label>Biển số xe</label><br>
        <input name="bien_so" style="width:260px" value="<c:out value='${param.bien_so}'/>"><br>
        <label>Tên tài xế</label><br>
        <input name="ten_tai_xe" style="width:260px" value="<c:out value='${param.ten_tai_xe}'/>"><br>
        <label>Số điện thoại tài xế</label><br>
        <input name="sdt_tai_xe" style="width:260px" value="<c:out value='${param.sdt_tai_xe}'/>">
    </fieldset>

    <fieldset>
        <legend>Nếu cửa hàng giao (phí tính theo bảng phí)</legend>
        <label>Loại xe</label><br>
        <select name="loai_xe">
            <option value="xe_may" ${param.loai_xe == 'xe_may' ? 'selected' : ''}>Xe máy</option>
            <option value="xe_ba_gac" ${param.loai_xe == 'xe_ba_gac' ? 'selected' : ''}>Xe ba gác</option>
            <option value="xe_tai" ${param.loai_xe == 'xe_tai' ? 'selected' : ''}>Xe tải</option>
        </select><br>
        <label>Khoảng cách (km)</label><br>
        <input name="khoang_cach_km" type="number" step="0.1" min="0.1" value="<c:out value='${param.khoang_cach_km}'/>"><br>
        <label>Khối lượng (kg)</label><br>
        <input name="khoi_luong_kg" type="number" step="0.1" min="0.1" value="<c:out value='${param.khoi_luong_kg}'/>">
    </fieldset>

    <p><button type="submit">Đặt hàng</button> <a href="${ctx}/gio-hang">Quay lại giỏ hàng</a></p>
</form>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
