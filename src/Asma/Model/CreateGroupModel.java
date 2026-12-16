
package Asma.Model;

import Common.Model.DBConnection;
import java.sql.*;

public class CreateGroupModel {

    // Check if a group with the same name exists
    // in the selected neighborhood
    public boolean groupExists(String groupName,
                               String neighborhood) throws SQLException {

        String query = "SELECT 1 FROM `groups` "
                + "WHERE LOWER(TRIM(group_name)) = LOWER(TRIM(?)) "
                + "AND LOWER(TRIM(neighborhood)) = LOWER(TRIM(?))";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement pst = con.prepareStatement(query)) {

                pst.setString(1, groupName);
                pst.setString(2, neighborhood);

                try (ResultSet rs = pst.executeQuery()) {
                    return rs.next();
                }
            }
        }
    }

    // Saves group information in the database
    public int saveGroup(String groupName,
                         String neighborhood,
                         int createdBy) throws SQLException {

        String query = "INSERT INTO `groups` "
                + "(group_name, neighborhood, created_by) "
                + "VALUES (?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement pst = con.prepareStatement(
                    query, Statement.RETURN_GENERATED_KEYS)) {

                pst.setString(1, groupName);
                pst.setString(2, neighborhood);
                pst.setInt(3, createdBy);

                pst.executeUpdate();

                // Get automatically generated group ID
                try (ResultSet rs = pst.getGeneratedKeys()) {

                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }
        }

        throw new SQLException("Group could not be saved.");
    }
}
