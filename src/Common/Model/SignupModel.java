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
            String fatherName,
            String email,
            String phone,
            String address,
            String gender,
            String password) throws SQLException {

        String query =
                "INSERT INTO users (name, father_name, Email, phone, address, gender, password) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement statement =
                    con.prepareStatement(
                            query,
                            Statement.RETURN_GENERATED_KEYS)) {

                statement.setString(1, name);
                statement.setString(2, fatherName);
                statement.setString(3, email);
                statement.setString(4, phone);
                statement.setString(5, address);
                statement.setString(6, gender);
                statement.setString(7, password);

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