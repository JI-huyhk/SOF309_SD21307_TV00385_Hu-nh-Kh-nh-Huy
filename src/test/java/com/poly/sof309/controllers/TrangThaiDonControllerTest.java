package com.poly.sof309.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EmptySource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import service.TrangThaiDon;

/**
 * Test case liên quan: TC_ORD_* (phần kiểm tra đầu vào, chạy trước khi chạm DB).
 * Các luồng chuyển trạng thái thật (cọc, thứ tự trạng thái, hoàn tiền hư hại) cần DB nên để cho kiểm thử tích hợp.
 */
@DisplayName("TrangThaiDon: chuyển trạng thái và ghi nhận hư hại")
@Timeout(value = 2, unit = TimeUnit.SECONDS)
class TrangThaiDonControllerTest {

    private static final String MSG_TRANG_THAI = "Trạng thái không hợp lệ";
    private static final String MSG_LY_DO_TRONG = "Vui lòng nhập lý do hư hại";
    private static final String MSG_LY_DO_DAI = "Lý do tối đa 500 ký tự";
    private static final String MSG_THIEU_ANH = "Vui lòng đính kèm ảnh chứng minh hàng hư";

    private static final Map<Integer, BigDecimal> SL_HONG = Map.of(1, BigDecimal.ONE);

    private static void dungLoi(String thongBao, Executable hanhDong) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, hanhDong);
        assertEquals(thongBao, ex.getMessage());
    }

    // ===== chuyenDen =====

    @ParameterizedTest(name = "đích [{0}] bị từ chối")
    @DisplayName("Trạng thái đích ngoài da_duyet / dang_ban_giao / da_giao bị từ chối")
    @EmptySource
    @ValueSource(strings = {"chua_duyet", "da_huy", "hu_hai_hoan_tra", "x", "DA_DUYET"})
    void chuyenDenDichKhongHopLe(String dich) {
        dungLoi(MSG_TRANG_THAI, () -> TrangThaiDon.chuyenDen(1, 1, dich));
    }

    /*
     * BUG-001: MUC_CHON là List.of(...), contains(null) ném NullPointerException thay vì "Trạng thái không hợp lệ".
     * Test ghi nhận hành vi HIỆN TẠI; sau khi sửa code thì đổi sang dungLoi(MSG_TRANG_THAI, ...).
     */
    @Test
    @DisplayName("BUG-001: đích null làm chuyenDen ném NullPointerException")
    void bug001DichNull() {
        assertThrows(NullPointerException.class, () -> TrangThaiDon.chuyenDen(1, 1, null));
    }

    // ===== huHaiTheoDong =====

    @ParameterizedTest(name = "lý do [{0}] bị từ chối")
    @DisplayName("Lý do null, rỗng hoặc toàn khoảng trắng bị từ chối")
    @NullAndEmptySource
    @ValueSource(strings = {" ", "     "})
    void huHaiLyDoTrong(String lyDo) {
        dungLoi(MSG_LY_DO_TRONG, () -> TrangThaiDon.huHaiTheoDong(1, 1, SL_HONG, lyDo, "anh.jpg"));
    }

    @Test
    @DisplayName("Lý do 501 ký tự bị từ chối")
    void huHaiLyDo501() {
        dungLoi(MSG_LY_DO_DAI, () -> TrangThaiDon.huHaiTheoDong(1, 1, SL_HONG, "a".repeat(501), "anh.jpg"));
    }

    @Test
    @DisplayName("Lý do đúng 500 ký tự được chấp nhận (lỗi xuất hiện ở bước ảnh)")
    void huHaiLyDo500DuocChapNhan() {
        dungLoi(MSG_THIEU_ANH, () -> TrangThaiDon.huHaiTheoDong(1, 1, SL_HONG, "a".repeat(500), null));
    }

    @Test
    @DisplayName("Lý do hợp lệ nhưng thiếu ảnh chứng minh bị từ chối")
    void huHaiThieuAnh() {
        dungLoi(MSG_THIEU_ANH, () -> TrangThaiDon.huHaiTheoDong(1, 1, SL_HONG, "Vỡ khi vận chuyển", null));
    }
}