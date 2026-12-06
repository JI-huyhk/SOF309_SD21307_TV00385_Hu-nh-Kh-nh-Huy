package service;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import util.Db;

// Lịch sử nghỉ: mọi ca có trạng thái nghỉ (chờ duyệt, nghỉ phép, vắng mặt), chưa bị xóa, mới nhất trước
public final class LichSuNghi {

    private LichSuNghi() {
    }

    public static List<Map<String, Object>> danhSach() throws SQLException {
        return Db.rows("""
                SELECT c.id, c.ngay, c.ca, c.trang_thai_ngay, c.ghi_chu, nd.ho_ten
                FROM CHAM_CONG_NGAY c
                JOIN NGUOI_DUNG nd ON nd.id = c.nguoi_dung_id
                WHERE c.trang_thai_ngay IN ('xin_nghi', 'nghi_phep', 'vang_mat') AND c.ngay_xoa IS NULL
                ORDER BY c.ngay DESC, c.ca, nd.ho_ten
                """);
    }
}
