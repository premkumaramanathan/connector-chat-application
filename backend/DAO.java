import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class DAO {

    // =========================================
    // CREATE USER
    // =========================================

    public static boolean createuser(
            String firstname,
            String lastname,
            String email,
            String password
    ) {

        String sql =
                "INSERT INTO users " +
                "(firstname, lastname, email, userspassword) " +
                "VALUES (?, ?, ?, ?)";

        try (
            Connection con =
                    DatabaseConnection.getConnection();

            PreparedStatement ps =
                    con.prepareStatement(sql)
        ) {

            ps.setString(1, firstname);
            ps.setString(2, lastname);
            ps.setString(3, email);
            ps.setString(4, password);

            int rows =
                    ps.executeUpdate();

            return rows > 0;

        } catch (Exception e) {

            e.printStackTrace();

            return false;
        }
    }


    // =========================================
    // LOGIN USER
    // =========================================

    public static boolean loginUser(
            String email,
            String password
    ) {

        String sql =
                "SELECT * FROM users " +
                "WHERE email = ? " +
                "AND userspassword = ?";

        try (
            Connection con =
                    DatabaseConnection.getConnection();

            PreparedStatement ps =
                    con.prepareStatement(sql)
        ) {

            ps.setString(1, email);
            ps.setString(2, password);

            ResultSet rs =
                    ps.executeQuery();


            if (rs.next()) {

                return true;

            } else {

                return false;
            }

        } catch (Exception e) {

            e.printStackTrace();

            return false;
        }
    }
}