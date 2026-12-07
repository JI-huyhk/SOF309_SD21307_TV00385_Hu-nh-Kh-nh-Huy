package com.poly.sof309.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import service.ThanhToan;

/**
 * Chức năng bổ sung ngoài 33 test case của Tuần 1 (nhóm thanh toán).
 * ThanhToan.soTienPhai là hàm thuần (không gọi DB) nên test được trực tiếp.
 */
@DisplayName("ThanhToan.soTienPhai: số tiền khách phải trả")
@Timeout(value = 2, unit = TimeUnit.SECONDS)
class ThanhToanControllerTest {

    private static Map<String, Object> don(String tongTien, String tienDaTra) {
        Map<String, Object> d = new HashMap<>();
        d.put("tong_tien", new BigDecimal(tongTien));
        d.put("tien_da_tra", new BigDecimal(tienDaTra));
        return d;
    }

    private static void assertTien(String mongDoi, BigDecimal thucTe) {
        assertEquals(0, new BigDecimal(mongDoi).compareTo(thucTe), "Mong đợi " + mongDoi + " nhưng được " + thucTe);
    }

    @ParameterizedTest(name = "tổng {0} đặt cọc -> {1}")
    @DisplayName("Đặt cọc bằng 30% tổng tiền, làm tròn HALF_UP về số nguyên")
    @CsvSource({
            "1000000, 300000",
            "100001, 30000",
            "100005, 30002",
            "3, 1",
            "1, 0",
            "0, 0"
    })
    void datCocBang30PhanTram(String tongTien, String mongDoi) {
        assertTien(mongDoi, ThanhToan.soTienPhai(don(tongTien, "0"), "coc"));
    }

    @ParameterizedTest(name = "tổng {0}, đã trả {1} -> còn phải trả {2}")
    @DisplayName("Trả hết: số tiền phải trả là phần chưa trả, không bao giờ âm")
    @CsvSource({
            "1000000, 0, 1000000",
            "1000000, 300000, 700000",
            "1000000, 1000000, 0",
            "1000000, 1500000, 0"
    })
    void traHetLaPhanConLai(String tongTien, String daTra, String mongDoi) {
        assertTien(mongDoi, ThanhToan.soTienPhai(don(tongTien, daTra), "het"));
    }

    @ParameterizedTest(name = "kiểu [{0}] được xử lý như trả hết")
    @DisplayName("Kiểu thanh toán khác \"coc\" (kể cả null hoặc viết hoa) được tính như phần còn lại")
    @NullSource
    @ValueSource(strings = {"COC", "het", "", "abc"})
    void kieuKhacCocTinhPhanConLai(String kieu) {
        assertTien("700000", ThanhToan.soTienPhai(don("1000000", "300000"), kieu));
    }
}