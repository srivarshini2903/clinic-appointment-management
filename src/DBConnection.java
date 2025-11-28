import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    static final String URL = "jdbc:mysql://localhost:3306/clinic?useSSL=false&allowPublicKeyRetrieval=true";
    static final String USER = "root"; // Change your MySQL username
    static final String PASSWORD = "my_root_aksh_04"; // Change your MySQL password

    public static Connection getConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver"); // Updated Driver class
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException | SQLException e) {
            System.out.println("Exception in DBConnection.getConnection:");
            e.printStackTrace();
            return null;
        }
    }

    public static void main(String[] args) {
        // Testing connection
        Connection conn = getConnection();
        if (conn != null) {
            System.out.println("Database Connected Successfully!");
            try {
                conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        } else {
            System.out.println("Failed to connect to database.");
        }
    }
}

