package util;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.sql.SQLException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import service.QuaHan;

// Tự đổi trạng thái đơn quá 5 ngày thành "Hết hiệu lực". Chạy lúc web khởi động, rồi lặp lại mỗi 10 phút.
@WebListener
public class CapNhatHetHieuLuc implements ServletContextListener {

    private ScheduledExecutorService boLap;

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        boLap = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "cap-nhat-het-hieu-luc");
            t.setDaemon(true);
            return t;
        });
        boLap.scheduleAtFixedRate(CapNhatHetHieuLuc::chay, 0, 10, TimeUnit.MINUTES);
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        if (boLap != null) {
            boLap.shutdownNow();
        }
    }

    private static void chay() {
        try {
            QuaHan.capNhatHetHieuLuc();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
