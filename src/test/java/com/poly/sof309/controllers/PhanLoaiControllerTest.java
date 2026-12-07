package com.poly.sof309.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import service.QuanLyPhanLoai;

/**
 * Test case liên quan: TC_CAT_01 (phần biên), TC_CAT_03.
 * luuHang kiểm tra tên rồi mô tả TRƯỚC khi hỏi DB; luuDanhMuc kiểm tra tên, mô tả, chaId == id trước khi hỏi DB.
 * TC_CAT_02 (khôi phục hãng xóa mềm) và TC_CAT_04 (xóa khi còn sản phẩm) cần DB nên để cho kiểm thử tích hợp.
 */
@DisplayName("QuanLyPhanLoai: hãng và danh mục")
@Timeout(value = 2, unit = TimeUnit.SECONDS)
class PhanLoaiControllerTest {

    private static final String MSG_TEN_HANG = "Tên hãng bắt buộc, tối đa 100 ký tự";
    private static final String MSG_TEN_DANH_MUC = "Tên danh mục bắt buộc, tối đa 100 ký tự";
    private static final String MSG_MO_TA = "Mô tả tối đa 255 ký tự";
    private static final String MSG_CHA_LA_CHINH_NO = "Danh mục cha không thể là chính nó";

    private static final String TEN_100 = "a".repeat(100);
    private static final String MO_TA_256 = "b".repeat(256);

    private static void dungLoi(String thongBao, Executable hanhDong) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, hanhDong);
        assertEquals(thongBao, ex.getMessage());
    }

    static Stream<String> tenKhongHopLe() {
        return Stream.of(null, "", "   ", "a".repeat(101));
    }

    // ===== Hãng =====

    @ParameterizedTest
    @DisplayName("Tên hãng null, rỗng, toàn khoảng trắng hoặc 101 ký tự bị từ chối")
    @MethodSource("tenKhongHopLe")
    void hangTenKhongHopLe(String ten) {
        dungLoi(MSG_TEN_HANG, () -> QuanLyPhanLoai.luuHang(0, ten, null));
    }

    @Test
    @DisplayName("Tên hãng đúng 100 ký tự được chấp nhận (lỗi xuất hiện ở bước mô tả)")
    void hangTen100KyTuDuocChapNhan() {
        dungLoi(MSG_MO_TA, () -> QuanLyPhanLoai.luuHang(0, TEN_100, MO_TA_256));
    }

    @Test
    @DisplayName("Mô tả hãng 256 ký tự bị từ chối")
    void hangMoTaQuaDai() {
        dungLoi(MSG_MO_TA, () -> QuanLyPhanLoai.luuHang(0, "Hãng Test", MO_TA_256));
    }

    // ===== Danh mục =====

    @ParameterizedTest
    @DisplayName("Tên danh mục null, rỗng, toàn khoảng trắng hoặc 101 ký tự bị từ chối")
    @MethodSource("tenKhongHopLe")
    void danhMucTenKhongHopLe(String ten) {
        dungLoi(MSG_TEN_DANH_MUC, () -> QuanLyPhanLoai.luuDanhMuc(1, ten, null, null));
    }

    @Test
    @DisplayName("Tên danh mục đúng 100 ký tự được chấp nhận (lỗi xuất hiện ở bước mô tả)")
    void danhMucTen100KyTuDuocChapNhan() {
        dungLoi(MSG_MO_TA, () -> QuanLyPhanLoai.luuDanhMuc(1, TEN_100, MO_TA_256, null));
    }

    @Test
    @DisplayName("Mô tả danh mục 256 ký tự bị từ chối")
    void danhMucMoTaQuaDai() {
        dungLoi(MSG_MO_TA, () -> QuanLyPhanLoai.luuDanhMuc(1, "Dây điện", MO_TA_256, null));
    }

    @Test
    @DisplayName("Danh mục không thể chọn chính nó làm danh mục cha")
    void danhMucChaLaChinhNo() {
        dungLoi(MSG_CHA_LA_CHINH_NO, () -> QuanLyPhanLoai.luuDanhMuc(5, "Dây điện", null, 5));
    }
}