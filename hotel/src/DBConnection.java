import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/hotel_db";
    private static final String USER = "root";
    private static final String PASSWORD = "nivi2004"; // change this

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver"); // for MySQL 8+
        } catch (ClassNotFoundException e) {
            System.out.println("MySQL JDBC Driver not found. Add the connector JAR to classpath.");
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
