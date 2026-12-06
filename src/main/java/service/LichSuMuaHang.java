package service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

// Lịch sử mua hàng của khách: thống kê trên toàn bộ đơn của khách
public final class LichSuMuaHang {

    private LichSuMuaHang() {
    }

    // Tổng số đơn, số đơn đã giao, số đơn đã hủy, và tổng tiền các đơn đã giao
    public static Map<String, Object> tongKet(List<Map<String, Object>> dsDon) {
        int daGiao = 0;
        int daHuy = 0;
        BigDecimal daMua = BigDecimal.ZERO;
        for (Map<String, Object> d : dsDon) {
            String tt = (String) d.get("trang_thai_don");
            if ("da_giao".equals(tt)) {
                daGiao++;
                daMua = daMua.add((BigDecimal) d.get("tong_tien"));
            } else if ("da_huy".equals(tt)) {
                daHuy++;
            }
        }
        return Map.of("tong_so", dsDon.size(), "da_giao", daGiao, "da_huy", daHuy, "da_mua", daMua);
    }
}
