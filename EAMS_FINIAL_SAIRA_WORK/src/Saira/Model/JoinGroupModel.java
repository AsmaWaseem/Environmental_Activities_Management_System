
package Saira.Model;

import Common.Model.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// JoinGroupModel (Model)
// Handles all database operations for joining groups.
public class JoinGroupModel {

    // Returns all neighborhood names
    public List<String> getNeighborhoodNames() throws SQLException {

        List<String> names = new ArrayList<>();

        String query =
                "SELECT name FROM neighborhoods ORDER BY name";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement pst = con.prepareStatement(query);
                 ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {
                    names.add(rs.getString("name"));
                }
            }
        }

        return names;
    }

    // Returns group names belonging to a selected neighborhood
    public List<String> getGroupNames(String neighborhood)
            throws SQLException {

        List<String> names = new ArrayList<>();

        String query =
                "SELECT group_name FROM `groups` "
                + "WHERE neighborhood = ? "
                + "ORDER BY group_name";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement pst = con.prepareStatement(query)) {

                pst.setString(1, neighborhood);

                try (ResultSet rs = pst.executeQuery()) {

                    while (rs.next()) {
                        names.add(rs.getString("group_name"));
                    }
                }
            }
        }

        return names;
    }

    // Finds the group ID using its name and neighborhood
    // Returns 0 if the group does not exist
    public int findGroupId(String neighborhood, String groupName)
            throws SQLException {

        String query =
                "SELECT group_id FROM `groups` "
                + "WHERE neighborhood = ? AND group_name = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement pst = con.prepareStatement(query)) {

                pst.setString(1, neighborhood);
                pst.setString(2, groupName);

                try (ResultSet rs = pst.executeQuery()) {

                    if (rs.next()) {
                        return rs.getInt("group_id");
                    }
                }
            }
        }

        return 0;
    }

    // Checks whether a user has already joined a group
    public boolean isMember(int groupId, int userId)
            throws SQLException {

        String query =
                "SELECT 1 FROM group_members "
                + "WHERE group_id = ? AND user_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement pst = con.prepareStatement(query)) {

                pst.setInt(1, groupId);
                pst.setInt(2, userId);

                try (ResultSet rs = pst.executeQuery()) {
                    return rs.next();
                }
            }
        }
    }

    // Saves a user's membership in the database
    public void addMember(int groupId, int userId)
            throws SQLException {

        String query =
                "INSERT INTO group_members (group_id, user_id) "
                + "VALUES (?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement pst = con.prepareStatement(query)) {

                pst.setInt(1, groupId);
                pst.setInt(2, userId);

                pst.executeUpdate();
            }
        }
    }
}
