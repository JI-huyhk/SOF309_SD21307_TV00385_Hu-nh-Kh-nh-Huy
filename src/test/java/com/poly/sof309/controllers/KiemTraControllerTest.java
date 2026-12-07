package com.poly.sof309.controllers;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import util.KiemTra;

/**
 * Test case liên quan: TC_UTL_01, TC_UTL_02, TC_USR_03 (phần regex email / SĐT).
 * Lớp KiemTra là hàm thuần, không cần DB.
 */
@DisplayName("KiemTra: định dạng email và số điện thoại")
@Timeout(value = 2, unit = TimeUnit.SECONDS)
class KiemTraControllerTest {

    // ===== EMAIL =====

    @ParameterizedTest(name = "email hợp lệ: [{0}]")
    @DisplayName("Email đúng định dạng trả về true")
    @ValueSource(strings = {"a@b.c", "admin@demo.local", "nv01@demo.local", "ten.ho+tag@mail.example.com"})
    void emailHopLe(String email) {
        assertTrue(KiemTra.email(email));
    }

    @ParameterizedTest(name = "email sai: [{0}]")
    @DisplayName("Email sai định dạng trả về false")
    @ValueSource(strings = {"", " ", "abc.com", "a@b", "a b@c.com", "a@@b.com", "@b.c", "a@b.c "})
    void emailSaiDinhDang(String email) {
        assertFalse(KiemTra.email(email));
    }

    @ParameterizedTest
    @DisplayName("Email null trả về false")
    @NullSource
    void emailNull(String email) {
        assertFalse(KiemTra.email(email));
    }

    @ParameterizedTest(name = "phần trước @ dài {0} ký tự (tổng {0} + 4) -> {1}")
    @DisplayName("Biên độ dài email: 149 và 150 hợp lệ, 151 không hợp lệ")
    @CsvSource({
            "145, true",
            "146, true",
            "147, false"
    })
    void emailBienDoDai(int doDaiPhanTruoc, boolean mongDoi) {
        String email = "a".repeat(doDaiPhanTruoc) + "@b.c";
        assertTrue(mongDoi == KiemTra.email(email), "Email dài " + email.length() + " ký tự");
    }

    @Test
    @DisplayName("Email rất dài được từ chối nhanh, không bị treo")
    @Timeout(value = 500, unit = TimeUnit.MILLISECONDS)
    void emailRatDaiKhongBiTreo() {
        String dai = "a".repeat(100_000) + "@" + "b".repeat(100_000) + ".c";
        assertFalse(KiemTra.email(dai));
    }

    // ===== SỐ ĐIỆN THOẠI =====

    @ParameterizedTest(name = "sdt hợp lệ: [{0}]")
    @DisplayName("SĐT 10 hoặc 11 chữ số, bắt đầu bằng 0, trả về true")
    @ValueSource(strings = {"0332130342", "0901234567", "01234567890"})
    void sdtHopLe(String sdt) {
        assertTrue(KiemTra.sdt(sdt));
    }

    @ParameterizedTest(name = "sdt sai: [{0}]")
    @DisplayName("SĐT sai độ dài, sai đầu số hoặc có ký tự lạ trả về false")
    @ValueSource(strings = {"", " ", "012345678", "012345678901", "1332130342", "090123456a", " 0901234567", "09012 34567"})
    void sdtSai(String sdt) {
        assertFalse(KiemTra.sdt(sdt));
    }

    @ParameterizedTest
    @DisplayName("SĐT null trả về false")
    @NullSource
    void sdtNull(String sdt) {
        assertFalse(KiemTra.sdt(sdt));
    }

    @ParameterizedTest(name = "sdt có {0} chữ số (đầu 0) -> {1}")
    @DisplayName("Biên độ dài SĐT: 9 và 12 không hợp lệ, 10 và 11 hợp lệ")
    @CsvSource({
            "9, false",
            "10, true",
            "11, true",
            "12, false"
    })
    void sdtBienDoDai(int tongSoChuSo, boolean mongDoi) {
        String sdt = "0" + "1".repeat(tongSoChuSo - 1);
        assertTrue(mongDoi == KiemTra.sdt(sdt), "SĐT " + sdt);
    }
}