<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<%@ include file="/WEB-INF/views/common/header-khach.jspf" %>

<h2>Sản phẩm</h2>

<div style="display:flex; gap:16px; flex-wrap:wrap; align-items:flex-start;">

    <form method="get" action="${ctx}/trang-chu" class="card" style="width:240px; max-width:100%;">
        <p><strong>Nhãn</strong></p>
        <p><label><input type="checkbox" name="nhan" value="sale" ${nhanChon.contains('sale') ? 'checked' : ''}> Sale</label></p>
        <p><label><input type="checkbox" name="nhan" value="hot" ${nhanChon.contains('hot') ? 'checked' : ''}> Hot</label></p>
        <p><label><input type="checkbox" name="nhan" value="ban_chay" ${nhanChon.contains('ban_chay') ? 'checked' : ''}> Bán chạy</label></p>

        <p><strong>Khoảng giá (đ)</strong></p>
        <p>
            Từ <span id="lbTu"><fmt:formatNumber value="${giaTu}" maxFractionDigits="0"/></span>
            đến <span id="lbDen"><fmt:formatNumber value="${giaDen}" maxFractionDigits="0"/></span>
        </p>
        <div class="khoang-gia">
            <input type="range" id="giaTu" name="gia_tu" min="${minGia}" max="${maxGia}" step="1" value="${giaTu}">
            <input type="range" id="giaDen" name="gia_den" min="${minGia}" max="${maxGia}" step="1" value="${giaDen}">
        </div>
        <style>
            .khoang-gia { position: relative; height: 28px; margin: 8px 0 12px; }
            .khoang-gia::before { content: ""; position: absolute; left: 0; right: 0; top: 50%; height: 4px;
                transform: translateY(-50%); background: #ccc; border-radius: 2px; }
            .khoang-gia input[type=range] { position: absolute; left: 0; top: 0; width: 100%; height: 28px; margin: 0;
                background: none; pointer-events: none; -webkit-appearance: none; appearance: none; }
            .khoang-gia input[type=range]::-webkit-slider-runnable-track { background: transparent; height: 28px; }
            .khoang-gia input[type=range]::-moz-range-track { background: transparent; height: 28px; }
            .khoang-gia input[type=range]::-webkit-slider-thumb { pointer-events: auto; -webkit-appearance: none; appearance: none;
                width: 18px; height: 18px; border-radius: 50%; background: #1f4e79; border: 2px solid #fff; cursor: pointer; margin-top: 5px; }
            .khoang-gia input[type=range]::-moz-range-thumb { pointer-events: auto; width: 18px; height: 18px; border-radius: 50%;
                background: #1f4e79; border: 2px solid #fff; cursor: pointer; }
        </style>

        <p><strong>Sắp xếp</strong></p>
        <p>
            <select name="sap_xep" style="width:100%">
                <option value="ten_asc" ${sapXep == 'ten_asc' ? 'selected' : ''}>Tên A - Z</option>
                <option value="ten_desc" ${sapXep == 'ten_desc' ? 'selected' : ''}>Tên Z - A</option>
                <option value="gia_asc" ${sapXep == 'gia_asc' ? 'selected' : ''}>Giá từ thấp đến cao</option>
                <option value="gia_desc" ${sapXep == 'gia_desc' ? 'selected' : ''}>Giá từ cao đến thấp</option>
            </select>
        </p>
        <button type="submit">Áp dụng</button>
        <a href="${ctx}/trang-chu" style="margin-left:8px;">Xóa lọc</a>
    </form>

    <div style="flex:1; min-width:260px;">
        <c:choose>
            <c:when test="${empty dsSanPham}">
                <p>Không có sản phẩm phù hợp với bộ lọc.</p>
            </c:when>
            <c:otherwise>
                <div class="grid">
                    <c:forEach var="sp" items="${dsSanPham}">
                        <div class="card sp">
                            <img onerror="this.remove()" src="${ctx}/anh-san-pham?id=${sp.id}" alt="" style="width:100%; height:140px; object-fit:cover; border-radius:6px;">
                            <strong><c:out value="${sp.ten}"/></strong>
                            <c:if test="${not empty sp.nhan_hien_thi}">
                                <span>Nhãn: ${sp.nhan_hien_thi == 'ban_chay' ? 'Bán chạy' : (sp.nhan_hien_thi == 'hot' ? 'Hot' : 'Sale')}</span>
                            </c:if>
                            <span><c:out value="${sp.hang}"/> · <c:out value="${sp.danh_muc}"/></span>
                            <span class="gia"><fmt:formatNumber value="${sp.gia}" maxFractionDigits="0"/> đ / ${sp.don_vi}</span>
                            <span><c:choose><c:when test="${sp.con_hang && sp.ton_kho > 0}">Còn <fmt:formatNumber value="${sp.ton_kho}" maxFractionDigits="2"/> ${sp.don_vi}</c:when><c:otherwise>Hết hàng</c:otherwise></c:choose></span>
                            <a class="btn" href="${ctx}/chi-tiet?id=${sp.id}">Xem chi tiết</a>
                        </div>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</div>

<script>
    (function () {
        var tu = document.getElementById('giaTu');
        var den = document.getElementById('giaDen');
        var lbTu = document.getElementById('lbTu');
        var lbDen = document.getElementById('lbDen');
        function dinhDang(v) {
            return Number(v).toLocaleString('vi-VN');
        }
        function capNhat() {
            if (Number(tu.value) > Number(den.value)) {
                tu.value = den.value;
            }
            // Khi hai nút chồng nhau ở đầu bên phải, nút "từ" vẫn kéo được
            tu.style.zIndex = Number(tu.value) > (Number(tu.min) + Number(tu.max)) / 2 ? 5 : 3;
            den.style.zIndex = 4;
            lbTu.textContent = dinhDang(tu.value);
            lbDen.textContent = dinhDang(den.value);
        }
        tu.addEventListener('input', capNhat);
        den.addEventListener('input', capNhat);
    })();
</script>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
