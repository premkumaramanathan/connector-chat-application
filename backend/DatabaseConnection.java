import java.sql.Connection;
import java.sql.DriverManager;

public class DatabaseConnection {

    public static Connection getConnection() throws Exception {

        String url = "jdbc:mysql://localhost:3306/chatapp";
        String username = "root";
        String password = "Premvsb37@";

        return DriverManager.getConnection(
                url,
                username,
                password
        );
    }

    public static void main(String[] args) {

        try {

            Connection con = getConnection();

            System.out.println("Database Connected Successfully!");

            con.close();

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}