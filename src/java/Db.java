import java.sql.Connection;
import java.sql.SQLException;

/** Opens connections to the se_project MySQL database (see db/schema.sql). */
final class Db {

    private static final String URL = "jdbc:mysql://localhost:3306/se_project";
    private static final String USER = "root";
    private static final String PASSWORD = "iiits123";

    private Db() {
    }

    static Connection connect() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC driver not found in WEB-INF/lib", e);
        }
        return java.sql.DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
