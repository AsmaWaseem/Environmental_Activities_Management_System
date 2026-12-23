
package Asma.Model;

import Common.Model.DBConnection;
import java.sql.*;

public class AddActivityModel {

    // Saves activity information in the database
    public int saveActivity(String activityName,
                            String description,
                            int createdBy) throws SQLException {

        String query = "INSERT INTO activities "
                + "(activity_name, description, created_by) "
                + "VALUES (?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement pst = con.prepareStatement(
                    query, Statement.RETURN_GENERATED_KEYS)) {

                pst.setString(1, activityName);
                pst.setString(2, description);
                pst.setInt(3, createdBy);

                pst.executeUpdate();

                // Get automatically generated activity ID
                try (ResultSet rs = pst.getGeneratedKeys()) {

                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }
        }

        throw new SQLException("Activity could not be saved.");
    }
        public int saveType(String name, String description,
                        int createdBy) throws SQLException {

        String query = "INSERT INTO activity_types "
                + "(type_name, description, created_by) VALUES (?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement pst = con.prepareStatement(
                    query, Statement.RETURN_GENERATED_KEYS)) {

                pst.setString(1, name);
                pst.setString(2, description);
                pst.setInt(3, createdBy);
                pst.executeUpdate();

                try (ResultSet rs = pst.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }
        }

        throw new SQLException("Activity type could not be saved.");
    }
}
