package util;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

// Gửi email qua SMTP. Cấu hình lấy theo thứ tự: biến môi trường trước, sau đó file properties.
// File mặc định: <thư mục user>/webshop/mail.properties (đặt ngoài dự án để không lộ mật khẩu khi nộp bài).
// Có thể đổi đường dẫn bằng biến môi trường MAIL_CONFIG.
//   MAIL_HOST   (ví dụ smtp.gmail.com)            bắt buộc
//   MAIL_USER   (địa chỉ gửi đi)                  bắt buộc
//   MAIL_PASS   (với Gmail là mật khẩu ứng dụng)  bắt buộc
//   MAIL_PORT   (mặc định 587)
//   MAIL_FROM   (mặc định bằng MAIL_USER)
// Chưa cấu hình thì không gửi thật: nội dung được ghi ra console của Tomcat để test.
public final class Mail {

    private Mail() {
    }

    public static boolean daCauHinh() {
        return coChu(cau("MAIL_HOST")) && coChu(cau("MAIL_USER")) && coChu(cau("MAIL_PASS"));
    }

    public static void gui(String toEmail, String tieuDe, String noiDung) throws Exception {
        if (!daCauHinh()) {
            System.out.println("[MAIL CHUA CAU HINH] Gui toi " + toEmail + " | " + tieuDe + "\n" + noiDung);
            return;
        }
        String host = cau("MAIL_HOST");
        String port = coChu(cau("MAIL_PORT")) ? cau("MAIL_PORT") : "587";
        String user = cau("MAIL_USER");
        String pass = cau("MAIL_PASS");
        String from = coChu(cau("MAIL_FROM")) ? cau("MAIL_FROM") : user;

        Properties p = new Properties();
        p.put("mail.smtp.host", host);
        p.put("mail.smtp.port", port);
        p.put("mail.smtp.auth", "true");
        p.put("mail.smtp.starttls.enable", "true");
        p.put("mail.smtp.connectiontimeout", "10000");
        p.put("mail.smtp.timeout", "10000");

        Session session = Session.getInstance(p, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(user, pass);
            }
        });
        MimeMessage msg = new MimeMessage(session);
        msg.setFrom(new InternetAddress(from));
        msg.addRecipient(Message.RecipientType.TO, new InternetAddress(toEmail));
        msg.setSubject(tieuDe, "UTF-8");
        msg.setText(noiDung, "UTF-8");
        Transport.send(msg);
    }

    // Giá trị cấu hình: biến môi trường nếu có, không thì lấy từ file properties
    private static String cau(String khoa) {
        String env = System.getenv(khoa);
        if (coChu(env)) {
            return env.trim();
        }
        String giaTri = docFile().getProperty(khoa);
        return giaTri == null ? null : giaTri.trim();
    }

    private static Properties docFile() {
        Properties p = new Properties();
        try {
            String duongDan = System.getenv("MAIL_CONFIG");
            Path file = coChu(duongDan) ? Path.of(duongDan)
                    : Path.of(System.getProperty("user.home"), "webshop", "mail.properties");
            if (Files.exists(file)) {
                try (InputStream in = Files.newInputStream(file)) {
                    p.load(in);
                }
            }
        } catch (Exception e) {
            System.out.println("[MAIL] Không đọc được file cấu hình: " + e.getMessage());
        }
        return p;
    }

    private static boolean coChu(String s) {
        return s != null && !s.isBlank();
    }
}
