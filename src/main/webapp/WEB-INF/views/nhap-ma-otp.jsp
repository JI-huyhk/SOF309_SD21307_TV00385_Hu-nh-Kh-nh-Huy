<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ include file="/WEB-INF/views/common/header-khach.jspf" %>

<div class="card" style="max-width:380px; margin:0 auto;">
    <h2>Nhập mã xác nhận</h2>
    <p>Nhập mã 6 số đã gửi tới email của bạn. Mã có hiệu lực trong 5 phút, nhập sai tối đa 5 lần.</p>
    <form method="post" action="${ctx}/auth/nhap-ma">
        <label>Mã xác nhận</label><br>
        <input name="ma" required pattern="[0-9]{6}" maxlength="6" inputmode="numeric" autocomplete="one-time-code" style="width:100%"><br>
        <button type="submit">Xác nhận</button>
    </form>
    <p>Chưa nhận được mã? <a href="${ctx}/auth/quen-mat-khau">Gửi lại</a> (sau 60 giây)</p>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
