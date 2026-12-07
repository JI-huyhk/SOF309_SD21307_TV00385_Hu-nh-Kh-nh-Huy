package com.poly.sof309.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import service.Accounts;

/**
 * Test case liên quan: TC_AUTH_02, TC_AUTH_03 (phần email rỗng), TC_AUTH_05.
 * Chỉ test các nhánh trả về / ném lỗi TRƯỚC khi chạm DB.
 * TC_AUTH_01 và TC_AUTH_04 cần CSDL thật (BCrypt + bảng NGUOI_DUNG) nên để cho kiểm thử tích hợp.
 */
@DisplayName("Accounts: đăng nhập và cập nhật vai trò / trạng thái")
@Timeout(value = 2, unit = TimeUnit.SECONDS)
class AccountsControllerTest {

    private static final String MSG_VAI_TRO_TRANG_THAI = "Vai trò hoặc trạng thái không hợp lệ";

    @ParameterizedTest(name = "dangNhap(email = [{0}]) trả về null")
    @DisplayName("Đăng nhập với email null, rỗng hoặc toàn khoảng trắng trả về null")
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   "})
    void dangNhapEmailTrongTraVeNull(String email) throws Exception {
        assertNull(Accounts.dangNhap(email, "123456"));
    }

    @Test
    @DisplayName("Đăng nhập với mật khẩu null trả về null")
    void dangNhapMatKhauNullTraVeNull() throws Exception {
        assertNull(Accounts.dangNhap("admin@demo.local", null));
    }

    @ParameterizedTest(name = "capNhat(vaiTro = {0}, trangThai = {1}) ném lỗi")
    @DisplayName("Cập nhật vai trò / trạng thái ngoài danh sách cho phép ném IllegalArgumentException")
    @CsvSource({
            "nhan_vien, hoat_dong",
            "admin, tam_khoa",
            "'', ''",
            "KHACH_HANG, hoat_dong",
            "khach_hang, HOAT_DONG",
            "sai, sai"
    })
    void capNhatGiaTriSaiNemLoi(String vaiTro, String trangThai) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> Accounts.capNhat(1, vaiTro, trangThai));
        assertEquals(MSG_VAI_TRO_TRANG_THAI, ex.getMessage());
    }

    @Test
    @DisplayName("Vai trò sai và trạng thái null: vẫn ném IllegalArgumentException (do toán tử || dừng sớm)")
    void capNhatVaiTroSaiTrangThaiNull() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> Accounts.capNhat(1, "sai", null));
        assertEquals(MSG_VAI_TRO_TRANG_THAI, ex.getMessage());
    }

    /*
     * BUG-001: VAI_TRO và TRANG_THAI tạo bằng List.of(...). List.of(...).contains(null) ném NullPointerException
     * thay vì trả về false, nên capNhat(id, null, ...) không ném IllegalArgumentException như các giá trị sai khác.
     * Hai test dưới ghi nhận hành vi HIỆN TẠI. Sau khi sửa code (thêm kiểm tra null) thì đổi sang
     * assertThrows(IllegalArgumentException.class, ...).
     */
    @Test
    @DisplayName("BUG-001: vaiTro null làm capNhat ném NullPointerException")
    void bug001VaiTroNull() {
        assertThrows(NullPointerException.class, () -> Accounts.capNhat(1, null, "hoat_dong"));
    }

    @Test
    @DisplayName("BUG-001: trangThai null (vai trò hợp lệ) làm capNhat ném NullPointerException")
    void bug001TrangThaiNull() {
        assertThrows(NullPointerException.class, () -> Accounts.capNhat(1, "admin", null));
    }

    @Test
    @DisplayName("Danh sách vai trò và trạng thái đúng như đặc tả, không sửa được")
    void hangSoVaiTroTrangThai() {
        assertEquals(List.of("khach_hang", "quan_ly", "admin"), Accounts.VAI_TRO);
        assertEquals(List.of("hoat_dong", "nghi_viec", "bi_xoa_mem"), Accounts.TRANG_THAI);
        assertThrows(UnsupportedOperationException.class, () -> Accounts.VAI_TRO.add("hacker"));
    }
}