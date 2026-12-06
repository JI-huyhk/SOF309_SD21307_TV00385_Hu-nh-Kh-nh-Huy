<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ include file="/WEB-INF/views/common/header-admin.jspf" %>

<h2>Hãng và danh mục</h2>
<p>Không xóa được hãng hoặc danh mục đang có sản phẩm. Danh mục đang có danh mục con thì phải xóa con trước.</p>

<h3>Hãng</h3>
<form method="post" action="${ctx}/admin/phan-loai" class="card gom">
    <input type="hidden" name="loai" value="hang">
    <input type="hidden" name="hanh_dong" value="luu">
    <input type="hidden" name="id" value="0">
    <input name="ten" required maxlength="100" placeholder="Tên hãng">
    <input name="mo_ta" maxlength="255" placeholder="Mô tả (không bắt buộc)">
    <button type="submit">Thêm hãng</button>
</form>

<table>
    <tr>
        <th>Tên hãng</th>
        <th>Mô tả</th>
        <th>Số sản phẩm</th>
        <th>Thao tác</th>
    </tr>
    <c:forEach var="h" items="${dsHang}">
        <tr>
            <td><c:out value="${h.ten}"/></td>
            <td><c:out value="${h.mo_ta}"/></td>
            <td>${h.so_sp}</td>
            <td>
                <details>
                    <summary>Sửa</summary>
                    <form method="post" action="${ctx}/admin/phan-loai" class="gom">
                        <input type="hidden" name="loai" value="hang">
                        <input type="hidden" name="hanh_dong" value="luu">
                        <input type="hidden" name="id" value="${h.id}">
                        <input name="ten" required maxlength="100" value="<c:out value='${h.ten}'/>">
                        <input name="mo_ta" maxlength="255" value="<c:out value='${h.mo_ta}'/>">
                        <button type="submit">Lưu</button>
                    </form>
                </details>
                <form method="post" action="${ctx}/admin/phan-loai" class="gom"
                      onsubmit="return confirm('Xóa hãng này?');">
                    <input type="hidden" name="loai" value="hang">
                    <input type="hidden" name="hanh_dong" value="xoa">
                    <input type="hidden" name="id" value="${h.id}">
                    <button type="submit" class="btn-phu">Xóa</button>
                </form>
            </td>
        </tr>
    </c:forEach>
</table>

<h3>Danh mục</h3>
<form method="post" action="${ctx}/admin/phan-loai" class="card gom">
    <input type="hidden" name="loai" value="danh_muc">
    <input type="hidden" name="hanh_dong" value="luu">
    <input type="hidden" name="id" value="0">
    <input name="ten" required maxlength="100" placeholder="Tên danh mục">
    <input name="mo_ta" maxlength="255" placeholder="Mô tả (không bắt buộc)">
    <select name="cha_id">
        <option value="0">(Danh mục gốc)</option>
        <c:forEach var="c" items="${dsDanhMuc}">
            <option value="${c.id}"><c:out value="${c.ten}"/></option>
        </c:forEach>
    </select>
    <button type="submit">Thêm danh mục</button>
</form>

<table>
    <tr>
        <th>Tên danh mục</th>
        <th>Danh mục cha</th>
        <th>Mô tả</th>
        <th>Số sản phẩm</th>
        <th>Thao tác</th>
    </tr>
    <c:forEach var="d" items="${dsDanhMuc}">
        <tr>
            <td><c:out value="${d.ten}"/></td>
            <td><c:out value="${d.ten_cha}"/></td>
            <td><c:out value="${d.mo_ta}"/></td>
            <td>${d.so_sp}</td>
            <td>
                <details>
                    <summary>Sửa</summary>
                    <form method="post" action="${ctx}/admin/phan-loai" class="gom">
                        <input type="hidden" name="loai" value="danh_muc">
                        <input type="hidden" name="hanh_dong" value="luu">
                        <input type="hidden" name="id" value="${d.id}">
                        <input name="ten" required maxlength="100" value="<c:out value='${d.ten}'/>">
                        <input name="mo_ta" maxlength="255" value="<c:out value='${d.mo_ta}'/>">
                        <select name="cha_id">
                            <option value="0">(Danh mục gốc)</option>
                            <c:forEach var="c" items="${dsDanhMuc}">
                                <c:if test="${c.id != d.id}">
                                    <option value="${c.id}" ${d.danh_muc_cha_id == c.id ? 'selected' : ''}><c:out value="${c.ten}"/></option>
                                </c:if>
                            </c:forEach>
                        </select>
                        <button type="submit">Lưu</button>
                    </form>
                </details>
                <form method="post" action="${ctx}/admin/phan-loai" class="gom"
                      onsubmit="return confirm('Xóa danh mục này?');">
                    <input type="hidden" name="loai" value="danh_muc">
                    <input type="hidden" name="hanh_dong" value="xoa">
                    <input type="hidden" name="id" value="${d.id}">
                    <button type="submit" class="btn-phu">Xóa</button>
                </form>
            </td>
        </tr>
    </c:forEach>
</table>

</main>
</body>
</html>
