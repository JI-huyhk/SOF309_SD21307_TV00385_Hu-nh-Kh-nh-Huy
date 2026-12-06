<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ include file="/WEB-INF/views/common/header-khach.jspf" %>

<div class="card" style="max-width:380px; margin:0 auto;">
    <h2>Đăng nhập</h2>
    <form method="post" action="${ctx}/auth/login">
        <label>Email</label><br>
        <input type="email" name="email" value="<c:out value='${emailCu}'/>" required style="width:100%"><br>
        <label>Mật khẩu</label><br>
        <input type="password" name="mat_khau" required style="width:100%"><br>
        <button type="submit">Đăng nhập</button>
    </form>
    <p>Chưa có tài khoản? <a href="${ctx}/auth/register">Đăng ký</a></p>
    <p><a href="${ctx}/auth/quen-mat-khau">Quên mật khẩu?</a></p>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
