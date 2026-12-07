package com.poly.sof309.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import service.QuanLySanPham;

/**
 * Test case liên quan: TC_PRD_01 (phần biên), TC_PRD_02.
 * QuanLySanPham.gia(String) là hàm package-private nên được gọi bằng reflection.
 * QuanLySanPham.luu kiểm tra tên, mô tả, đơn vị, giá TRƯỚC khi hỏi DB (danh mục, hãng),
 * nên các nhánh lỗi test được mà không cần kết nối DB.
 * TC_PRD_03 (xóa sản phẩm đã có đơn) và TC_PRD_04 (CHECK của bảng) cần DB nên để cho kiểm thử tích hợp.
 */
@DisplayName("QuanLySanPham: thêm / sửa sản phẩm và kiểm tra giá")
@Timeout(value = 2, unit = TimeUnit.SECONDS)
class SanPhamControllerTest {

    private static final String MSG_TEN = "Tên sản phẩm bắt buộc, tối đa 200 ký tự";
    private static final String MSG_MO_TA = "Mô tả tối đa 500 ký tự";
    private static final String MSG_DON_VI = "Đơn vị không hợp lệ";
    private static final String MSG_GIA_SAI = "Giá không hợp lệ";
    private static final String MSG_GIA_KHONG_DUONG = "Giá phải lớn hơn 0";

    // Gọi QuanLySanPham.gia(String) và trả lại đúng ngoại lệ gốc (không bị bọc trong InvocationTargetException)
    private static BigDecimal gia(String s) throws Throwable {
        Method m = QuanLySanPham.class.getDeclaredMethod("gia", String.class);
        m.setAccessible(true);
        try {
            return (BigDecimal) m.invoke(null, s);
        } catch (InvocationTargetException e) {
            throw e.getCause();
        }
    }

    private static void dungLoi(String thongBao, Executable hanhDong) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, hanhDong);
        assertEquals(thongBao, ex.getMessage());
    }

    private static void luuVoiTen(String ten) throws Exception {
        QuanLySanPham.luu(0, ten, null, "m", "1000", true, 1, 1);
    }

    static Stream<String> tenKhongHopLe() {
        return Stream.of(null, "", "   ", "a".repeat(201));
    }

    // ===== gia(): giá hợp lệ =====

    @ParameterizedTest(name = "gia(\"{0}\") = {1}")
    @DisplayName("Giá hợp lệ được trim và làm tròn về số nguyên (HALF_UP)")
    @CsvSource({
            "1, 1",
            "100000, 100000",
            "' 500 ', 500",
            "999999999999999, 999999999999999",
            "1.4, 1",
            "1.5, 2",
            "2.5, 3"
    })
    void giaHopLe(String dauVao, String mongDoi) throws Throwable {
        assertEquals(0, new BigDecimal(mongDoi).compareTo(gia(dauVao)), "Giá: " + dauVao);
    }

    // ===== gia(): giá không hợp lệ =====

    @ParameterizedTest(name = "gia(\"{0}\") không đọc được thành số")
    @DisplayName("Giá null, rỗng, chữ hoặc dùng dấu phẩy bị từ chối: Giá không hợp lệ")
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "abc", "1,5", "12abc"})
    void giaKhongPhaiSo(String dauVao) {
        dungLoi(MSG_GIA_SAI, () -> gia(dauVao));
    }

    @ParameterizedTest(name = "gia(\"{0}\") không dương")
    @DisplayName("Giá bằng 0 hoặc âm bị từ chối: Giá phải lớn hơn 0")
    @ValueSource(strings = {"0", "0.0", "-1", "-0.5", "-500"})
    void giaKhongDuong(String dauVao) {
        dungLoi(MSG_GIA_KHONG_DUONG, () -> gia(dauVao));
    }

    @ParameterizedTest(name = "gia(\"{0}\") vượt biên trên")
    @DisplayName("Giá lớn hơn 999999999999999 bị từ chối: Giá không hợp lệ")
    @ValueSource(strings = {"1000000000000000", "999999999999999.4", "99999999999999999999"})
    void giaVuotBienTren(String dauVao) {
        dungLoi(MSG_GIA_SAI, () -> gia(dauVao));
    }

    /*
     * BUG-002: gia() kiểm tra "lớn hơn 0" TRƯỚC khi làm tròn, nên giá từ 0.01 đến 0.49 vượt qua kiểm tra
     * rồi bị làm tròn thành 0. Kết quả là giá 0 lọt qua, trái với quy tắc "giá phải lớn hơn 0".
     * Test ghi nhận hành vi HIỆN TẠI. Sau khi sửa code (làm tròn trước rồi mới kiểm tra) thì đổi sang
     * dungLoi(MSG_GIA_KHONG_DUONG, () -> gia("0.4")).
     */
    @Test
    @DisplayName("BUG-002: giá 0.4 vượt qua kiểm tra nhưng bị làm tròn thành 0")
    void bug002GiaNhoHon05BiLamTronThanh0() throws Throwable {
        assertEquals(0, gia("0.4").signum());
    }

    // ===== luu(): tên =====

    @ParameterizedTest
    @DisplayName("Tên sản phẩm null, rỗng, toàn khoảng trắng hoặc 201 ký tự bị từ chối")
    @MethodSource("tenKhongHopLe")
    void luuTenKhongHopLe(String ten) {
        dungLoi(MSG_TEN, () -> luuVoiTen(ten));
    }

    @Test
    @DisplayName("Tên đúng 200 ký tự được chấp nhận (lỗi xuất hiện ở bước đơn vị)")
    void luuTen200KyTuDuocChapNhan() {
        dungLoi(MSG_DON_VI, () -> QuanLySanPham.luu(0, "a".repeat(200), null, "kg", "1000", true, 1, 1));
    }

    // ===== luu(): mô tả =====

    @Test
    @DisplayName("Mô tả 501 ký tự bị từ chối")
    void luuMoTaQuaDai() {
        dungLoi(MSG_MO_TA, () -> QuanLySanPham.luu(0, "Dây test", "b".repeat(501), "m", "1000", true, 1, 1));
    }

    @ParameterizedTest(name = "mô tả [{0}] được chấp nhận")
    @DisplayName("Mô tả null, toàn khoảng trắng hoặc đúng 500 ký tự được chấp nhận (lỗi xuất hiện ở bước đơn vị)")
    @MethodSource("moTaHopLe")
    void luuMoTaHopLe(String moTa) {
        dungLoi(MSG_DON_VI, () -> QuanLySanPham.luu(0, "Dây test", moTa, "kg", "1000", true, 1, 1));
    }

    static Stream<String> moTaHopLe() {
        return Stream.of(null, "", "   ", "b".repeat(500));
    }

    // ===== luu(): đơn vị =====

    @ParameterizedTest(name = "đơn vị sai: [{0}]")
    @DisplayName("Đơn vị không thuộc m / cuon / cai bị từ chối (phân biệt hoa thường)")
    @NullAndEmptySource
    @ValueSource(strings = {"kg", "hop", "M", "Cuon"})
    void luuDonViSai(String donVi) {
        dungLoi(MSG_DON_VI, () -> QuanLySanPham.luu(0, "Dây test", null, donVi, "1000", true, 1, 1));
    }

    @ParameterizedTest(name = "đơn vị hợp lệ: [{0}]")
    @DisplayName("Đơn vị m, cuon, cai được chấp nhận (lỗi xuất hiện ở bước giá)")
    @ValueSource(strings = {"m", "cuon", "cai"})
    void luuDonViHopLe(String donVi) {
        dungLoi(MSG_GIA_SAI, () -> QuanLySanPham.luu(0, "Dây test", null, donVi, "abc", true, 1, 1));
    }

    // ===== luu(): giá =====

    @ParameterizedTest(name = "giá [{0}] -> [{1}]")
    @DisplayName("luu() từ chối giá sai trước khi hỏi DB")
    @CsvSource({
            "abc, Giá không hợp lệ",
            "0, Giá phải lớn hơn 0",
            "-1, Giá phải lớn hơn 0",
            "1000000000000000, Giá không hợp lệ"
    })
    void luuGiaSai(String giaText, String thongBao) {
        dungLoi(thongBao, () -> QuanLySanPham.luu(0, "Dây test", null, "cuon", giaText, true, 1, 1));
    }

    @Test
    @DisplayName("Danh sách đơn vị đúng như đặc tả")
    void hangSoDonVi() {
        assertEquals(List.of("m", "cuon", "cai"), QuanLySanPham.DON_VI);
    }
}