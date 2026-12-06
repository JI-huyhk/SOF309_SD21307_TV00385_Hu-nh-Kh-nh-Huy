<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ include file="/WEB-INF/views/common/header-admin.jspf" %>

<h2>${laMoi ? 'Thêm sản phẩm' : 'Sửa sản phẩm'}</h2>
<p><a href="${ctx}/admin/san-pham">← Quay lại danh sách sản phẩm</a></p>

<form method="post" action="${ctx}/admin/san-pham/form" class="card" enctype="multipart/form-data">
    <input type="hidden" name="id" value="${sp.id}">

    <p>
        <label>Tên sản phẩm<br>
            <input name="ten" required maxlength="200" style="width:100%" value="<c:out value='${sp.ten}'/>">
        </label>
    </p>
    <p>
        <label>Mô tả<br>
            <textarea name="mo_ta" rows="3" maxlength="500" style="width:100%"><c:out value="${sp.mo_ta}"/></textarea>
        </label>
    </p>
    <p>
        <label>Ảnh sản phẩm (jpg, png, webp, gif, tối đa 2 MB)<br>
            <c:if test="${not laMoi}">
                <img onerror="this.remove()" src="${ctx}/anh-san-pham?id=${sp.id}" alt="" style="max-width:160px; max-height:160px; display:block; margin:4px 0;">
            </c:if>
            <img id="anhXemTruoc" alt="" style="max-width:160px; max-height:160px; display:none; margin:4px 0;">
            <input type="file" name="anh" accept="image/jpeg,image/png,image/webp,image/gif"
                   onchange="xemTruocAnh(this)">
        </label>
        <br><small>Không chọn ảnh thì giữ ảnh hiện tại.</small>
    </p>
    <p>
        <label>Đơn vị<br>
            <select name="don_vi">
                <c:forEach var="dv" items="${dsDonVi}">
                    <option value="${dv}" ${sp.don_vi == dv ? 'selected' : ''}>${dv == 'm' ? 'Mét (m)' : (dv == 'cuon' ? 'Cuộn' : 'Cái')}</option>
                </c:forEach>
            </select>
        </label>
    </p>
    <p>
        <label>Giá bán trên một đơn vị (đ)<br>
            <input type="number" name="gia" min="0" step="1" required value="${sp.gia}">
        </label>
    </p>
    <p>
        <label>Danh mục<br>
            <select name="danh_muc_id" required>
                <option value="">-- Chọn danh mục --</option>
                <c:forEach var="d" items="${dsDanhMuc}">
                    <option value="${d.id}" ${sp.danh_muc_id == d.id ? 'selected' : ''}><c:out value="${d.ten}"/></option>
                </c:forEach>
            </select>
        </label>
    </p>
    <p>
        <label>Hãng<br>
            <select name="hang_id" required>
                <option value="">-- Chọn hãng --</option>
                <c:forEach var="h" items="${dsHang}">
                    <option value="${h.id}" ${sp.hang_id == h.id ? 'selected' : ''}><c:out value="${h.ten}"/></option>
                </c:forEach>
            </select>
        </label>
    </p>
    <p>
        <label><input type="checkbox" name="con_hang" value="1" ${sp.con_hang ? 'checked' : ''}> Còn hàng</label>
    </p>
    <p>
        <button type="submit">${laMoi ? 'Thêm sản phẩm' : 'Lưu thay đổi'}</button>
    </p>
    <p>Hãng và danh mục chưa có thì thêm ở mục "Hãng và danh mục" trước.</p>
</form>

<script>
    function xemTruocAnh(input) {
        var xem = document.getElementById('anhXemTruoc');
        if (input.files && input.files[0]) {
            xem.src = URL.createObjectURL(input.files[0]);
            xem.style.display = 'block';
        } else {
            xem.removeAttribute('src');
            xem.style.display = 'none';
        }
    }
</script>

</main>
</body>
</html>
