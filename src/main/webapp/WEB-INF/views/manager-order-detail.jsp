<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<%@ include file="/WEB-INF/views/common/header-nhanvien.jspf" %>

<p><a href="${ctx}/manager/don-hang">← Danh sách đơn</a></p>

<c:if test="${not empty don}">
    <h2>Đơn <c:out value="${don.ma_don}"/></h2>

    <%-- 1. Thông tin đơn --%>
    <div class="card">
        <p>Khách: <c:out value="${don.ten_khach}"/></p>
        <p>SĐT liên hệ: <strong><c:out value="${don.sdt_lien_he}"/></strong></p>
        <p>Địa chỉ giao: <strong><c:out value="${empty don.dia_chi_giao ? '(không giao tới nhà)' : don.dia_chi_giao}"/></strong></p>
        <p>Ngày đặt: <fmt:formatDate value="${don.ngay_dat}" pattern="dd/MM/yyyy HH:mm"/></p>
        <p>Ngày nhận dự kiến: <fmt:formatDate value="${don.ngay_nhan_du_kien}" pattern="dd/MM/yyyy"/></p>
        <p>Hình thức: ${don.hinh_thuc_ten}</p>
        <c:if test="${don.hinh_thuc_giao == 'tu_thue_xe'}">
            <p>Biển số: <c:out value="${don.bien_so}"/> · Tài xế: <c:out value="${don.ten_tai_xe}"/> · SĐT: <c:out value="${don.sdt_tai_xe}"/></p>
        </c:if>
        <c:if test="${don.hinh_thuc_giao == 'cua_hang_giao'}">
            <p>Loại xe: ${don.loai_xe} · Km: ${don.khoang_cach_km} · Kg: ${don.khoi_luong_kg}</p>
        </c:if>
        <p>Trạng thái: <strong>${don.trang_thai_ten}</strong></p>
        <p>Thanh toán: ${don.thanh_toan_ten} (đã trả <fmt:formatNumber value="${don.tien_da_tra}" maxFractionDigits="0"/> / <fmt:formatNumber value="${don.tong_tien}" maxFractionDigits="0"/> đ)</p>
        <p>Kho chịu trách nhiệm: <strong><c:out value="${empty don.kho_phu_trach ? '(chưa chọn)' : don.kho_phu_trach}"/></strong></p>
        <c:if test="${don.trang_thai_don != 'da_huy'}">
            <form method="post" action="${ctx}/manager/don-hang" class="gom">
                <input type="hidden" name="action" value="kho">
                <input type="hidden" name="don_id" value="${don.id}">
                <label>Chọn kho
                    <select name="kho">
                        <option value="">-- Chọn kho --</option>
                        <c:forEach var="k" items="${dsKho}">
                            <option value="${k}" ${don.kho_phu_trach == k ? 'selected' : ''}>Kho ${k}</option>
                        </c:forEach>
                    </select>
                </label>
                <button type="submit">Lưu kho</button>
            </form>
        </c:if>
    </div>

    <%-- 2. Việc chính: chuyển trạng thái --%>
    <div class="card">
        <h3>Xử lý đơn</h3>
        <c:if test="${not empty tiep}">
            <form method="post" action="${ctx}/manager/don-hang" class="gom">
                <input type="hidden" name="action" value="chuyen">
                <input type="hidden" name="don_id" value="${don.id}">
                <button type="submit">Chuyển sang: <c:out value="${tiepTen}"/></button>
            </form>
        </c:if>
        <c:choose>
            <c:when test="${not empty luaChon}">
                <form method="post" action="${ctx}/manager/don-hang" class="gom">
                    <input type="hidden" name="action" value="chuyen_den">
                    <input type="hidden" name="don_id" value="${don.id}">
                    <select name="trang_thai">
                        <c:forEach var="t" items="${luaChon}">
                            <option value="${t.ma}"><c:out value="${t.ten}"/></option>
                        </c:forEach>
                    </select>
                    <button type="submit">Cập nhật trạng thái</button>
                </form>
            </c:when>
            <c:otherwise>
                <p>Đơn không còn bước chuyển trạng thái.</p>
            </c:otherwise>
        </c:choose>
    </div>

    <%-- 3. Sản phẩm --%>
    <div class="card">
        <h3>Sản phẩm</h3>
        <table>
            <tr>
                <th>Sản phẩm</th>
                <th>Số lượng</th>
                <th>Đơn giá</th>
                <th>Thành tiền</th>
            </tr>
            <c:forEach var="ct" items="${chiTiet}">
                <tr>
                    <td><c:out value="${ct.ten}"/></td>
                    <td><c:out value="${ct.so_luong}"/> ${ct.don_vi}</td>
                    <td><fmt:formatNumber value="${ct.don_gia}" maxFractionDigits="0"/> đ</td>
                    <td><fmt:formatNumber value="${ct.thanh_tien}" maxFractionDigits="0"/> đ</td>
                </tr>
            </c:forEach>
        </table>
    </div>

    <%-- 4. Ghi chú nội bộ --%>
    <div class="card">
        <h3>Ghi chú nội bộ (chỉ nhân viên và admin thấy)</h3>
        <c:forEach var="g" items="${ghiChu}">
            <p>
                <strong><c:out value="${g.ho_ten}"/></strong>
                · <fmt:formatDate value="${g.ngay_tao}" pattern="dd/MM/yyyy HH:mm"/>:
                <c:out value="${g.noi_dung}"/>
            </p>
        </c:forEach>
        <c:if test="${empty ghiChu}">
            <p>Chưa có ghi chú.</p>
        </c:if>
        <form method="post" action="${ctx}/manager/don-hang">
            <input type="hidden" name="action" value="ghichu">
            <input type="hidden" name="don_id" value="${don.id}">
            <textarea name="noi_dung" rows="3" required style="width:100%"></textarea>
            <button type="submit">Thêm ghi chú</button>
        </form>
    </div>

    <%-- 5. Thao tác ít dùng: bấm để mở --%>
    <details class="card">
        <summary><strong>Thao tác khác</strong> (hư hại, thu tiền, dời ngày, hủy đơn, giao lại)</summary>

        <c:if test="${don.trang_thai_don == 'dang_ban_giao' || don.trang_thai_don == 'da_giao'}">
            <h3>Hàng hư</h3>
            <form method="post" action="${ctx}/manager/don-hang" enctype="multipart/form-data" class="gom" onsubmit="return confirm('Ghi nhận hàng hư và hoàn tiền? Thao tác này không hoàn tác được.')">
                <input type="hidden" name="action" value="hu_hai">
                <input type="hidden" name="don_id" value="${don.id}">
                <table>
                    <tr><th>Sản phẩm</th><th>Đã mua</th><th>Đã hư</th><th>Hư lần này</th></tr>
                    <c:forEach var="ct" items="${chiTiet}">
                        <c:if test="${ct.so_luong > ct.so_luong_hong}">
                            <tr>
                                <td><c:out value="${ct.ten}"/></td>
                                <td><c:out value="${ct.so_luong}"/> ${ct.don_vi}</td>
                                <td><c:out value="${ct.so_luong_hong}"/></td>
                                <td><input type="number" name="sl_hong_${ct.ct_id}" min="0" max="${ct.so_luong - ct.so_luong_hong}" step="any" placeholder="0"></td>
                            </tr>
                        </c:if>
                    </c:forEach>
                </table>
                <label>Lý do hư hại:</label>
                <input name="ly_do" required style="min-width:260px">
                <label>Ảnh minh chứng:</label>
                <input type="file" name="anh" accept="image/*" required>
                <button type="submit" class="btn-phu">Ghi nhận hàng hư và hoàn tiền</button>
            </form>
            <p>Tiền hàng hư được trừ vào tổng đơn. Nếu khách đã trả nhiều hơn tổng đơn mới, phần chênh được hoàn tiền mặt. Hàng hư đưa vào tồn "đã hỏng", không bán lại được.</p>
        </c:if>

        <c:if test="${(don.trang_thai_don == 'dang_ban_giao' || don.trang_thai_don == 'da_giao') && don.tien_da_tra < don.tong_tien}">
            <h3>Thu tiền khi giao</h3>
            <form method="post" action="${ctx}/manager/don-hang" class="gom">
                <input type="hidden" name="action" value="thu_du">
                <input type="hidden" name="don_id" value="${don.id}">
                <button type="submit">Ghi nhận thu đủ phần còn lại khi giao</button>
            </form>
        </c:if>

        <c:if test="${don.trang_thai_don != 'da_giao' && don.trang_thai_don != 'da_huy' && don.trang_thai_don != 'hu_hai_hoan_tra'}">
            <h3>Dời ngày nhận</h3>
            <c:choose>
                <c:when test="${don.so_lan_doi_ngay >= 1}">
                    <p>Đơn này đã dời ngày nhận 1 lần, không dời thêm được.</p>
                </c:when>
                <c:otherwise>
                    <form method="post" action="${ctx}/manager/don-hang" class="gom" onsubmit="return confirm('Dời ngày nhận sang ngày mới? Chỉ được dời 1 lần.')">
                        <input type="hidden" name="action" value="doi_ngay">
                        <input type="hidden" name="don_id" value="${don.id}">
                        <input type="date" name="ngay_moi" required>
                        <button type="submit">Cập nhật ngày nhận</button>
                    </form>
                    <p>Ngày mới phải từ 5 đến 30 ngày kể từ hôm nay. Chỉ được dời 1 lần. Đơn hết hiệu lực được dời sẽ hoạt động lại. Sau khi dời, nếu khách hủy thì sẽ mất cọc.</p>
                </c:otherwise>
            </c:choose>
        </c:if>

        <c:if test="${don.trang_thai_don != 'da_giao' && don.trang_thai_don != 'da_huy'}">
            <h3>Hủy đơn</h3>
            <form method="post" action="${ctx}/manager/don-hang" class="gom" onsubmit="return confirm('Hủy đơn này? Thao tác này không hoàn tác được.')">
                <input type="hidden" name="action" value="huy">
                <input type="hidden" name="don_id" value="${don.id}">
                <select name="loai_huy">
                    <option value="khach_yeu_cau">Khách yêu cầu hủy</option>
                    <option value="khong_lien_lac">Không liên lạc được</option>
                    <option value="kho_het_hang">Kho hết hàng</option>
                    <option value="doi_ngay">Dời ngày nhận</option>
                </select>
                <input name="ly_do" placeholder="Lý do chi tiết" style="min-width:240px">
                <button type="submit" class="btn-phu">Hủy đơn</button>
            </form>
        </c:if>

        <c:if test="${don.trang_thai_don == 'da_giao' || don.trang_thai_don == 'hu_hai_hoan_tra'}">
            <h3>Giao lại cho khách (miễn phí)</h3>
            <c:choose>
                <c:when test="${coGiaoLai}">
                    <p>Đơn này đã có đơn giao lại.</p>
                </c:when>
                <c:otherwise>
                    <p>Tạo đơn mới với cùng sản phẩm và giá. Không tính phí vận chuyển, khách không trả thêm tiền. Ngày nhận từ 5 đến 30 ngày kể từ hôm nay.</p>
                    <form method="post" action="${ctx}/manager/don-hang" class="gom">
                        <input type="hidden" name="action" value="giao_lai">
                        <input type="hidden" name="don_id" value="${don.id}">
                        <input type="date" name="ngay_moi" required>
                        <button type="submit">Tạo đơn giao lại</button>
                    </form>
                </c:otherwise>
            </c:choose>
        </c:if>
    </details>
</c:if>

<c:if test="${empty don}">
    <p>Không tìm thấy đơn hàng.</p>
</c:if>

</main>
</body>
</html>
