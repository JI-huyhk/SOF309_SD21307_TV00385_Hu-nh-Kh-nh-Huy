<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ include file="/WEB-INF/views/common/header-khach.jspf" %>

<div class="card" style="max-width:380px; margin:0 auto;">
    <h2>Đặt mật khẩu mới</h2>
    <p>Mã đã được xác nhận. Hãy đặt mật khẩu mới cho tài khoản của bạn (tối thiểu 6 ký tự).</p>
    <form method="post" action="${ctx}/auth/dat-mat-khau-moi">
        <label>Mật khẩu mới</label><br>
        <input type="password" name="mat_khau" required minlength="6" style="width:100%"><br>
        <label>Nhập lại mật khẩu mới</label><br>
        <input type="password" name="mat_khau_lai" required minlength="6" style="width:100%"><br>
        <button type="submit">Đặt mật khẩu</button>
    </form>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
