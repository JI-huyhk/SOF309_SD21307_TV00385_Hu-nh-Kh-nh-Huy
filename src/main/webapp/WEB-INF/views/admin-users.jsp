<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ include file="/WEB-INF/views/common/header-admin.jspf" %>

<h2>Quản lý người dùng</h2>
<p>Thêm nhân viên, sửa thông tin, đổi vai trò hoặc trạng thái. Không thể đổi quyền hoặc trạng thái của tài khoản đang đăng nhập.</p>

<div class="card">
    <h3>Thêm nhân viên</h3>
    <form method="post" action="${ctx}/admin/nguoi-dung" class="gom">
        <input type="hidden" name="hanh_dong" value="them">
        <input name="ho_ten" required maxlength="100" placeholder="Họ tên" value="<c:out value='${param.ho_ten}'/>">
        <input type="email" name="email" required maxlength="150" placeholder="Email đăng nhập" value="<c:out value='${param.email}'/>">
        <input type="password" name="mat_khau" required minlength="6" placeholder="Mật khẩu (tối thiểu 6 ký tự)">
        <input name="so_dien_thoai" maxlength="15" placeholder="Số điện thoại" value="<c:out value='${param.so_dien_thoai}'/>">
        <select name="vai_tro">
            <option value="quan_ly" ${param.vai_tro == 'quan_ly' ? 'selected' : ''}>Nhân viên / quản lý</option>
            <option value="admin" ${param.vai_tro == 'admin' ? 'selected' : ''}>Admin</option>
        </select>
        <button type="submit">Thêm</button>
    </form>
</div>

<table>
    <tr>
        <th>ID</th>
        <th>Họ tên</th>
        <th>Email</th>
        <th>Vai trò / Trạng thái</th>
        <th>Sửa thông tin</th>
    </tr>
    <c:forEach var="n" items="${dsNguoiDung}">
        <tr>
            <td>${n.id}</td>
            <td>
                <c:out value="${n.ho_ten}"/>
                <c:if test="${n.vai_tro == 'khach_hang'}">
                    · <a href="${ctx}/admin/lich-su?uid=${n.id}">Lịch sử mua hàng</a>
                </c:if>
            </td>
            <td><c:out value="${n.email}"/></td>
            <td>
                <c:choose>
                    <c:when test="${n.id == u.id}">
                        <span>${n.vai_tro} · ${n.trang_thai} (tài khoản của bạn)</span>
                    </c:when>
                    <c:otherwise>
                        <form method="post" action="${ctx}/admin/nguoi-dung" class="gom">
                            <input type="hidden" name="id" value="${n.id}">
                            <select name="vai_tro">
                                <option value="khach_hang" ${n.vai_tro == 'khach_hang' ? 'selected' : ''}>Khách hàng</option>
                                <option value="quan_ly" ${n.vai_tro == 'quan_ly' ? 'selected' : ''}>Nhân viên / quản lý</option>
                                <option value="admin" ${n.vai_tro == 'admin' ? 'selected' : ''}>Admin</option>
                            </select>
                            <select name="trang_thai">
                                <option value="hoat_dong" ${n.trang_thai == 'hoat_dong' ? 'selected' : ''}>Hoạt động</option>
                                <option value="nghi_viec" ${n.trang_thai == 'nghi_viec' ? 'selected' : ''}>Nghỉ việc</option>
                                <option value="bi_xoa_mem" ${n.trang_thai == 'bi_xoa_mem' ? 'selected' : ''}>Đã xóa mềm</option>
                            </select>
                            <button type="submit">Lưu</button>
                        </form>
                    </c:otherwise>
                </c:choose>
            </td>
            <td>
                <details>
                    <summary>Sửa</summary>
                    <form method="post" action="${ctx}/admin/nguoi-dung" class="gom">
                        <input type="hidden" name="id" value="${n.id}">
                        <input type="hidden" name="hanh_dong" value="sua">
                        <input name="ho_ten" required maxlength="100" value="<c:out value='${n.ho_ten}'/>">
                        <input name="so_dien_thoai" maxlength="15" value="<c:out value='${n.so_dien_thoai}'/>" placeholder="Số điện thoại">
                        <input type="password" name="mat_khau_moi" minlength="6" placeholder="Mật khẩu mới (để trống nếu giữ nguyên)">
                        <button type="submit">Lưu</button>
                    </form>
                </details>
            </td>
        </tr>
    </c:forEach>
</table>

</main>
</body>
</html>
