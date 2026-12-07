package com.poly.sof309.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.Field;
import java.util.Properties;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import util.CuaHang;

/**
 * Test case liên quan: TC_UTL_03.
 * CuaHang đọc cuahang.properties vào một Properties tĩnh (private). Test dùng reflection để đặt giá trị,
 * nên không phụ thuộc file cấu hình thật, và khôi phục lại sau mỗi test.
 */
@DisplayName("CuaHang: chuẩn hóa thông tin cửa hàng")
@Timeout(value = 2, unit = TimeUnit.SECONDS)
class CuaHangControllerTest {

    private Properties luuTam;

    private static Properties props() throws Exception {
        Field f = CuaHang.class.getDeclaredField("P");
        f.setAccessible(true);
        return (Properties) f.get(null);
    }

    @BeforeEach
    void luuCauHinhGoc() throws Exception {
        luuTam = new Properties();
        luuTam.putAll(props());
    }

    @AfterEach
    void khoiPhucCauHinhGoc() throws Exception {
        props().clear();
        props().putAll(luuTam);
    }

    @ParameterizedTest(name = "url [{0}] -> [{1}]")
    @DisplayName("urlCongKhai bỏ khoảng trắng và đúng một dấu / ở cuối")
    @CsvSource({
            "'https://abc.example.com/', 'https://abc.example.com'",
            "'  https://abc.example.com/  ', 'https://abc.example.com'",
            "'https://abc.example.com', 'https://abc.example.com'",
            "'https://abc.example.com/duong-dan/', 'https://abc.example.com/duong-dan'",
            "'/', ''",
            "'', ''"
    })
    void urlCongKhaiChuanHoa(String dauVao, String mongDoi) throws Exception {
        props().setProperty("url_cong_khai", dauVao);
        assertEquals(mongDoi, CuaHang.urlCongKhai());
    }

    @Test
    @DisplayName("urlCongKhai chỉ bỏ MỘT dấu / ở cuối (ghi nhận hành vi hiện tại)")
    void urlCongKhaiChiBoMotDauGach() throws Exception {
        props().setProperty("url_cong_khai", "https://a.com//");
        assertEquals("https://a.com/", CuaHang.urlCongKhai());
    }

    @Test
    @DisplayName("Không có khóa trong file cấu hình thì trả về chuỗi rỗng")
    void thieuKhoaTraVeRong() throws Exception {
        props().remove("so_dien_thoai");
        props().remove("zalo");
        props().remove("url_cong_khai");
        assertEquals("", CuaHang.soDienThoai());
        assertEquals("", CuaHang.zalo());
        assertEquals("", CuaHang.urlCongKhai());
    }

    @Test
    @DisplayName("Có khóa trong file cấu hình thì trả về đúng giá trị")
    void coKhoaTraVeGiaTri() throws Exception {
        props().setProperty("so_dien_thoai", "0901234567");
        props().setProperty("zalo", "0912345678");
        assertEquals("0901234567", CuaHang.soDienThoai());
        assertEquals("0912345678", CuaHang.zalo());
    }
}