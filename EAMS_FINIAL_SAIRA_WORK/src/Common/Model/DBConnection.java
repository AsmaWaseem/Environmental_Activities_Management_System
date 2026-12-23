package Common.Model;
import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {

    public static Connection getConnection() {

        try {
            String url = "jdbc:mysql://localhost:3306/EAMS database";
            String username = "root";
            String password = "";

            Connection con = DriverManager.getConnection(
                url, username, password
            );

            System.out.println("Database Connected!");
            return con;

        } catch (Exception e) {
            System.out.println("Connection Failed: " + e.getMessage());
            return null;
        }
    }
    public static void main(String[] args) {
    getConnection();
}
}