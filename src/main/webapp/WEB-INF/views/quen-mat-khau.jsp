<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ include file="/WEB-INF/views/common/header-khach.jspf" %>

<div class="card" style="max-width:380px; margin:0 auto;">
    <h2>Quên mật khẩu</h2>
    <p>Nhập email đã đăng ký. Hệ thống sẽ gửi mã xác nhận 6 số tới email đó.</p>
    <form method="post" action="${ctx}/auth/quen-mat-khau">
        <label>Email</label><br>
        <input type="email" name="email" required style="width:100%"><br>
        <button type="submit">Gửi mã xác nhận</button>
    </form>
    <p><a href="${ctx}/auth/login">Quay lại đăng nhập</a></p>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
