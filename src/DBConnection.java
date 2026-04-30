import java.sql.*;

public class DBConnection {

    // useSSL=false aur serverTimezone add karo — MySQL 8 ke liye zaroori hai
    private static final String URL  = "jdbc:mysql://localhost:3306/bloodlink?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASS = "raghav"; // <-- apna password yahan likhein

    // Har call pe fresh connection — singleton mat use karo
    // try-with-resources singleton ko close kar deta tha, isliye 0 insert ho raha tha
    public static Connection getConnection() throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(URL, USER, PASS);
    }

    public static boolean testConnection() {
        try (Connection con = getConnection()) {
            return con != null && !con.isClosed();
        } catch (Exception e) {
            System.err.println("DB Test failed: " + e.getMessage());
            return false;
        }
    }

    public static void initSchema() {
        String sql = """
            CREATE TABLE IF NOT EXISTS donors (
                id      INT AUTO_INCREMENT PRIMARY KEY,
                name    VARCHAR(100) NOT NULL,
                age     INT,
                blood   VARCHAR(5)  NOT NULL,
                contact VARCHAR(15),
                city    VARCHAR(100),
                units   INT DEFAULT 1,
                date    DATE
            )
        """;
        try (Connection con = getConnection();
             Statement st = con.createStatement()) {
            st.execute(sql);
            System.out.println("Schema ready.");
        } catch (Exception e) {
            System.err.println("Schema init failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}