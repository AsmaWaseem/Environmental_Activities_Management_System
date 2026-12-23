package Common.Model;

import java.sql.*;

public class SignupModel {

    // Check whether email already exists
    public boolean emailExists(String email) throws SQLException {

        String query = "SELECT id FROM users WHERE Email = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement statement =
                    con.prepareStatement(query)) {

                statement.setString(1, email);

                try (ResultSet rs = statement.executeQuery()) {
                    return rs.next();
                }
            }
        }
    }

    // Insert new user into database
    public int insertUser(
            String name,
            String email,
            String phone,
            String passwordHash) throws SQLException {

        String query =
                "INSERT INTO users (name, Email, phone, password, role) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement statement =
                    con.prepareStatement(
                            query,
                            Statement.RETURN_GENERATED_KEYS)) {

                statement.setString(1, name);
                statement.setString(2, email);

                // Phone is optional
                if (phone == null || phone.trim().isEmpty()) {
                    statement.setNull(3, Types.VARCHAR);
                } else {
                    statement.setString(3, phone);
                }

                statement.setString(4, passwordHash);

                // Default role for new registrations
                statement.setString(5, "Group Member");

                int rows = statement.executeUpdate();

                if (rows > 0) {

                    try (ResultSet keys = statement.getGeneratedKeys()) {

                        if (keys.next()) {
                            return keys.getInt(1);
                        }
                    }
                }

                throw new SQLException(
                        "User ID could not be retrieved."
                );
            }
        }
    }
}