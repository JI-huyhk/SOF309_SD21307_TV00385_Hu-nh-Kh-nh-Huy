<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ include file="/WEB-INF/views/common/header-khach.jspf" %>

<div class="card" style="max-width:420px; margin:0 auto;">
    <h2>Đăng ký tài khoản khách hàng</h2>
    <p>Đã có tài khoản? <a href="${ctx}/auth/login">Đăng nhập</a> · <a href="${ctx}/auth/quen-mat-khau">Quên mật khẩu?</a></p>
    <form method="post" action="${ctx}/auth/register">
        <label>Họ và tên *</label><br>
        <input name="ho_ten" value="<c:out value='${hoTen}'/>" required style="width:100%"><br>
        <label>Email *</label><br>
        <input type="email" name="email" value="<c:out value='${email}'/>" required style="width:100%"><br>
        <label>Số điện thoại</label><br>
        <input name="so_dien_thoai" value="<c:out value='${soDienThoai}'/>" style="width:100%"><br>
        <label>Địa chỉ</label><br>
        <input name="dia_chi" value="<c:out value='${diaChi}'/>" style="width:100%"><br>
        <label>Mật khẩu * (tối thiểu 6 ký tự)</label><br>
        <input type="password" name="mat_khau" required style="width:100%"><br>
        <label>Nhập lại mật khẩu *</label><br>
        <input type="password" name="mat_khau_lai" required style="width:100%"><br>
        <label style="display:block; margin:12px 0;">
            <input type="checkbox" name="dong_y" value="1" required>
            Tôi đồng ý điều khoản đặt cọc: khi đặt hàng tôi đặt cọc 30% tổng tiền đơn. Nếu quá 5 ngày kể từ ngày nhận dự kiến mà tôi không nhận hàng hoặc không thương lượng lại ngày nhận, đơn không còn hiệu lực và tiền cọc sẽ không được hoàn lại.
        </label>
        <button type="submit">Đăng ký</button>
    </form>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
