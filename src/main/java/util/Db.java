package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Kết nối và truy vấn SQL Server. Có thể đổi cấu hình bằng biến môi trường hoặc sửa giá trị mặc định.
public final class Db {

    private static final String URL = env("DB_URL",
            "jdbc:sqlserver://localhost:1433;databaseName=QuanLyDienVatLieu;encrypt=false;trustServerCertificate=true");
    private static final String USER = env("DB_USER", "sa");
    private static final String PASSWORD = env("DB_PASSWORD", "097a8z50");

    static {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("Thiếu thư viện mssql-jdbc", e);
        }
    }

    private Db() {
    }

    private static String env(String key, String def) {
        String v = System.getenv(key);
        return v == null || v.isBlank() ? def : v;
    }

    public interface Work<T> {
        T run(Connection c) throws SQLException;
    }

    public static Connection conn() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // Nhiều thao tác trong một giao dịch: có lỗi thì rollback toàn bộ
    public static <T> T tx(Work<T> work) throws SQLException {
        try (Connection c = conn()) {
            c.setAutoCommit(false);
            try {
                T result = work.run(c);
                c.commit();
                return result;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public static List<Map<String, Object>> rows(String sql, Object... params) throws SQLException {
        try (Connection c = conn()) {
            return rows(c, sql, params);
        }
    }

    public static List<Map<String, Object>> rows(Connection c, String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                List<Map<String, Object>> list = new ArrayList<>();
                ResultSetMetaData md = rs.getMetaData();
                int n = md.getColumnCount();
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    for (int i = 1; i <= n; i++) {
                        row.put(md.getColumnLabel(i), rs.getObject(i));
                    }
                    list.add(row);
                }
                return list;
            }
        }
    }

    // Dòng đầu tiên, hoặc null nếu không có
    public static Map<String, Object> one(String sql, Object... params) throws SQLException {
        List<Map<String, Object>> rows = rows(sql, params);
        return rows.isEmpty() ? null : rows.get(0);
    }

    public static Map<String, Object> one(Connection c, String sql, Object... params) throws SQLException {
        List<Map<String, Object>> rows = rows(c, sql, params);
        return rows.isEmpty() ? null : rows.get(0);
    }

    public static int exec(String sql, Object... params) throws SQLException {
        try (Connection c = conn()) {
            return exec(c, sql, params);
        }
    }

    public static int exec(Connection c, String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            return ps.executeUpdate();
        }
    }

    // Chuẩn bị câu lệnh có tham số (dùng trong DAO: try-with-resources trên Connection và PreparedStatement)
    public static PreparedStatement prep(Connection c, String sql, Object... params) throws SQLException {
        PreparedStatement ps = c.prepareStatement(sql);
        bind(ps, params);
        return ps;
    }

    private static void bind(PreparedStatement ps, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            if (params[i] == null) {
                ps.setNull(i + 1, Types.NVARCHAR);
            } else {
                ps.setObject(i + 1, params[i]);
            }
        }
    }
}
