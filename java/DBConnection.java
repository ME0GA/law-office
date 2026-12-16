package law_office;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Properties;

public class DBConnection {

    private static final String URL  = "jdbc:oracle:thin:@localhost:1521/XEPDB1";
    private static final String USER = "law_office";
    private static final String PASS = "1234";

    public static String currentUser = "";

    public static void logActivity(String action, String details) {
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO activity_log (username, action, details) VALUES (?, ?, ?)")) {
            ps.setString(1, currentUser);
            ps.setString(2, action);
            ps.setString(3, details);
            ps.executeUpdate();
        } catch (SQLException ignored) {
        }
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
        } catch (ClassNotFoundException e) {
            throw new SQLException(Lang.t("درايفر Oracle مش موجود في المكتبات (ojdbc8.jar)"), e);
        }
        DriverManager.setLoginTimeout(5);
        Properties props = new Properties();
        props.setProperty("user", USER);
        props.setProperty("password", PASS);
        props.setProperty("oracle.net.CONNECT_TIMEOUT", "5000");
        props.setProperty("oracle.jdbc.ReadTimeout", "10000");
        return DriverManager.getConnection(URL, props);
    }
}
