
package Common.Model;

import Asma.DataStore;

import java.sql.*;

// Login Model
public class LoginModel {

    // Find user using email only
    public DataStore.User findUserByEmail(String email)
            throws SQLException {

        String sql = "SELECT id, name, Email, password, role "
                   + "FROM users WHERE Email = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, email);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        return new DataStore.User(
                                rs.getInt("id"),
                                rs.getString("name"),
                                rs.getString("Email"),
                                rs.getString("password"),
                                rs.getString("role")
                        );
                    }
                }
            }
        }

        return null;
    }
}