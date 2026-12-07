package com.poly.sof309.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import service.LichSuMuaHang;

/**
 * Chức năng bổ sung (lịch sử mua hàng của khách). tongKet là hàm thuần nên test được trực tiếp.
 */
@DisplayName("LichSuMuaHang.tongKet: thống kê đơn của khách")
@Timeout(value = 2, unit = TimeUnit.SECONDS)
class LichSuMuaHangControllerTest {

    private static Map<String, Object> don(String trangThai, String tongTien) {
        Map<String, Object> d = new HashMap<>();
        d.put("trang_thai_don", trangThai);
        d.put("tong_tien", new BigDecimal(tongTien));
        return d;
    }

    private static void assertTien(String mongDoi, Object thucTe) {
        assertEquals(0, new BigDecimal(mongDoi).compareTo((BigDecimal) thucTe));
    }

    @Test
    @DisplayName("Danh sách rỗng: mọi số liệu bằng 0")
    void danhSachRong() {
        Map<String, Object> kq = LichSuMuaHang.tongKet(new ArrayList<>());
        assertEquals(0, kq.get("tong_so"));
        assertEquals(0, kq.get("da_giao"));
        assertEquals(0, kq.get("da_huy"));
        assertTien("0", kq.get("da_mua"));
    }

    @Test
    @DisplayName("Danh sách hỗn hợp: đếm đúng đơn đã giao, đã hủy và cộng tiền đơn đã giao")
    void danhSachHonHop() {
        List<Map<String, Object>> ds = List.of(
                don("da_giao", "100000"),
                don("da_giao", "250000"),
                don("da_huy", "999999"),
                don("chua_duyet", "500000"));
        Map<String, Object> kq = LichSuMuaHang.tongKet(ds);
        assertEquals(4, kq.get("tong_so"));
        assertEquals(2, kq.get("da_giao"));
        assertEquals(1, kq.get("da_huy"));
        assertTien("350000", kq.get("da_mua"));
    }

    @ParameterizedTest(name = "trạng thái [{0}] chỉ tính vào tổng số đơn")
    @DisplayName("Trạng thái khác da_giao / da_huy không tính vào đã giao, đã hủy, đã mua")
    @CsvSource({"chua_duyet", "da_duyet", "dang_ban_giao", "hu_hai_hoan_tra"})
    void trangThaiKhacChiTinhTongSo(String trangThai) {
        Map<String, Object> kq = LichSuMuaHang.tongKet(List.of(don(trangThai, "123456")));
        assertEquals(1, kq.get("tong_so"));
        assertEquals(0, kq.get("da_giao"));
        assertEquals(0, kq.get("da_huy"));
        assertTien("0", kq.get("da_mua"));
    }

    @Test
    @DisplayName("Đơn đã hủy không được cộng vào tiền đã mua")
    void donHuyKhongCongTien() {
        Map<String, Object> kq = LichSuMuaHang.tongKet(List.of(don("da_huy", "800000")));
        assertEquals(1, kq.get("da_huy"));
        assertTien("0", kq.get("da_mua"));
    }
}