package com.poly.sof309.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import service.QuanLyNguoiDung;

/**
 * Test case liên quan: TC_USR_01 (phần biên), TC_USR_02, TC_USR_03, TC_USR_05.
 * themNhanVien kiểm tra theo thứ tự: họ tên, email, SĐT, mật khẩu, vai trò, rồi mới hỏi DB (email đã dùng).
 * Mỗi test "biên hợp lệ" cố tình cho lỗi ở bước SAU để chứng minh bước đang kiểm tra đã được chấp nhận,
 * nhờ vậy không cần kết nối DB.
 * TC_USR_01 đầy đủ (thêm thành công) và TC_USR_04 (sửa thành công) cần DB nên để cho kiểm thử tích hợp.
 */
@DisplayName("QuanLyNguoiDung: thêm / sửa nhân viên")
@Timeout(value = 2, unit = TimeUnit.SECONDS)
class NhanVienControllerTest {

    private static final String MSG_TEN = "Họ tên bắt buộc, tối đa 100 ký tự";
    private static final String MSG_EMAIL = "Email không hợp lệ";
    private static final String MSG_SDT = "Số điện thoại phải gồm 10 hoặc 11 chữ số, bắt đầu bằng 0";
    private static final String MSG_MAT_KHAU = "Mật khẩu tối thiểu 6 ký tự";
    private static final String MSG_VAI_TRO = "Vai trò phải là nhân viên hoặc admin";
    private static final String MSG_MAT_KHAU_MOI = "Mật khẩu mới tối thiểu 6 ký tự";

    private static final String TEN_100 = "a".repeat(100);
    private static final String EMAIL_OK = "nv01@demo.local";

    private static void dungLoi(String thongBao, Executable hanhDong) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, hanhDong);
        assertEquals(thongBao, ex.getMessage());
    }

    static Stream<String> tenKhongHopLe() {
        return Stream.of(null, "", "   ", "a".repeat(101), " " + "a".repeat(101) + " ");
    }

    static Stream<String> emailKhongHopLe() {
        return Stream.of(null, "", "   ", "abc.com", "a@b", "a b@c.com", "a".repeat(147) + "@b.c");
    }

    // ===== themNhanVien: họ tên =====

    @ParameterizedTest
    @DisplayName("Họ tên null, rỗng, toàn khoảng trắng hoặc dài hơn 100 ký tự bị từ chối")
    @MethodSource("tenKhongHopLe")
    void themTenKhongHopLe(String ten) {
        dungLoi(MSG_TEN, () -> QuanLyNguoiDung.themNhanVien(ten, EMAIL_OK, "123456", null, "quan_ly"));
    }

    @Test
    @DisplayName("Họ tên đúng 100 ký tự được chấp nhận (lỗi xuất hiện ở bước email)")
    void themTen100KyTuDuocChapNhan() {
        dungLoi(MSG_EMAIL, () -> QuanLyNguoiDung.themNhanVien(TEN_100, "abc.com", "123456", null, "quan_ly"));
    }

    @Test
    @DisplayName("Họ tên được trim trước khi đếm: 100 ký tự kèm khoảng trắng hai đầu vẫn hợp lệ")
    void themTenDuocTrim() {
        dungLoi(MSG_EMAIL, () -> QuanLyNguoiDung.themNhanVien("  " + TEN_100 + "  ", "abc.com", "123456", null, "quan_ly"));
    }

    // ===== themNhanVien: email =====

    @ParameterizedTest
    @DisplayName("Email null, rỗng, sai định dạng hoặc 151 ký tự bị từ chối")
    @MethodSource("emailKhongHopLe")
    void themEmailKhongHopLe(String email) {
        dungLoi(MSG_EMAIL, () -> QuanLyNguoiDung.themNhanVien("An", email, "123456", null, "quan_ly"));
    }

    // ===== themNhanVien: số điện thoại =====

    @ParameterizedTest(name = "SĐT sai: [{0}]")
    @DisplayName("SĐT khác rỗng nhưng sai định dạng bị từ chối")
    @ValueSource(strings = {"012345678", "012345678901", "1234567890", "090123456a"})
    void themSdtSai(String sdt) {
        dungLoi(MSG_SDT, () -> QuanLyNguoiDung.themNhanVien("An", EMAIL_OK, "123456", sdt, "quan_ly"));
    }

    @ParameterizedTest(name = "SĐT bỏ trống: [{0}]")
    @DisplayName("SĐT null, rỗng hoặc toàn khoảng trắng là hợp lệ (lỗi xuất hiện ở bước mật khẩu)")
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void themSdtBoTrongDuocChapNhan(String sdt) {
        dungLoi(MSG_MAT_KHAU, () -> QuanLyNguoiDung.themNhanVien("An", EMAIL_OK, "12345", sdt, "quan_ly"));
    }

    // ===== themNhanVien: mật khẩu =====

    @ParameterizedTest(name = "mật khẩu ngắn: [{0}]")
    @DisplayName("Mật khẩu null, rỗng hoặc 5 ký tự bị từ chối")
    @NullAndEmptySource
    @ValueSource(strings = {"1", "12345"})
    void themMatKhauQuaNgan(String matKhau) {
        dungLoi(MSG_MAT_KHAU, () -> QuanLyNguoiDung.themNhanVien("An", EMAIL_OK, matKhau, null, "quan_ly"));
    }

    @Test
    @DisplayName("Mật khẩu đúng 6 ký tự được chấp nhận (lỗi xuất hiện ở bước vai trò)")
    void themMatKhau6KyTuDuocChapNhan() {
        dungLoi(MSG_VAI_TRO, () -> QuanLyNguoiDung.themNhanVien("An", EMAIL_OK, "123456", null, "khach_hang"));
    }

    // ===== themNhanVien: vai trò =====

    @ParameterizedTest(name = "vai trò sai: [{0}]")
    @DisplayName("Vai trò không thuộc quan_ly / admin bị từ chối (phân biệt hoa thường)")
    @ValueSource(strings = {"khach_hang", "", "ADMIN", "Admin", "nhan_vien"})
    void themVaiTroSai(String vaiTro) {
        dungLoi(MSG_VAI_TRO, () -> QuanLyNguoiDung.themNhanVien("An", EMAIL_OK, "123456", null, vaiTro));
    }

    /*
     * BUG-001: VAI_TRO_NHAN_VIEN tạo bằng List.of(...), và List.of(...).contains(null) ném NullPointerException.
     * Test ghi nhận hành vi HIỆN TẠI. Sau khi sửa code thì đổi sang dungLoi(MSG_VAI_TRO, ...).
     */
    @Test
    @DisplayName("BUG-001: vaiTro null làm themNhanVien ném NullPointerException")
    void bug001VaiTroNull() {
        assertThrows(NullPointerException.class,
                () -> QuanLyNguoiDung.themNhanVien("An", EMAIL_OK, "123456", null, null));
    }

    @Test
    @DisplayName("Danh sách vai trò nhân viên đúng như đặc tả")
    void hangSoVaiTroNhanVien() {
        assertEquals(List.of("quan_ly", "admin"), QuanLyNguoiDung.VAI_TRO_NHAN_VIEN);
    }

    // ===== suaNhanVien: các lỗi xảy ra trước khi hỏi DB =====

    @ParameterizedTest
    @DisplayName("Sửa nhân viên: họ tên null, rỗng hoặc 101 ký tự bị từ chối")
    @MethodSource("tenKhongHopLe")
    void suaTenKhongHopLe(String ten) {
        dungLoi(MSG_TEN, () -> QuanLyNguoiDung.suaNhanVien(1, ten, null, null));
    }

    @ParameterizedTest(name = "SĐT sai: [{0}]")
    @DisplayName("Sửa nhân viên: SĐT sai định dạng bị từ chối")
    @ValueSource(strings = {"012345678", "1234567890", "abc"})
    void suaSdtSai(String sdt) {
        dungLoi(MSG_SDT, () -> QuanLyNguoiDung.suaNhanVien(1, "An", sdt, null));
    }

    @ParameterizedTest(name = "mật khẩu mới ngắn: [{0}]")
    @DisplayName("Sửa nhân viên: mật khẩu mới có từ 1 đến 5 ký tự bị từ chối")
    @ValueSource(strings = {"1", "123", "12345"})
    void suaMatKhauMoiQuaNgan(String matKhauMoi) {
        dungLoi(MSG_MAT_KHAU_MOI, () -> QuanLyNguoiDung.suaNhanVien(1, "An", null, matKhauMoi));
    }
}