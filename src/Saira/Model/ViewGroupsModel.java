
package Saira.Model;

import Common.Model.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// ViewGroupsModel (Model)
// Handles database operations for neighborhoods and groups.
public class ViewGroupsModel {

    // Represents one group
    public static class Group {

        private final int id;
        private final String name;
        private final String neighborhood;
        private final int createdBy;
        private final int memberCount;

        public Group(int id, String name, String neighborhood,
                     int createdBy, int memberCount) {

            this.id = id;
            this.name = name;
            this.neighborhood = neighborhood;
            this.createdBy = createdBy;
            this.memberCount = memberCount;
        }

        public int getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public String getNeighborhood() {
            return neighborhood;
        }

        public int getCreatedBy() {
            return createdBy;
        }

        public int getMemberCount() {
            return memberCount;
        }

        // NEW CODE: Display group name and neighborhood in dropdown
        @Override
        public String toString() {
            return name + " - " + neighborhood;
        }
    }

    // Represents one group member
    public static class Member {

        private final int id;
        private final String name;

        public Member(int id, String name) {
            this.id = id;
            this.name = name;
        }

        public int getId() {
            return id;
        }

        public String getName() {
            return name;
        }
    }

    // Retrieves all neighborhood names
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

    // Retrieves groups from database.
    // If neighborhood is null, retrieves all groups.
    public List<Group> getGroups(String neighborhood)
            throws SQLException {

        List<Group> groups = new ArrayList<>();

        String query =
                "SELECT g.group_id, g.group_name, g.neighborhood, "
                + "g.created_by, COUNT(DISTINCT m.user_id) AS member_count "
                + "FROM `groups` g "
                + "LEFT JOIN group_members m "
                + "ON m.group_id = g.group_id "
                + (neighborhood == null ? "" :
                   "WHERE g.neighborhood = ? ")
                + "GROUP BY g.group_id, g.group_name, "
                + "g.neighborhood, g.created_by "
                + "ORDER BY g.neighborhood, g.group_name";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement pst = con.prepareStatement(query)) {

                if (neighborhood != null) {
                    pst.setString(1, neighborhood);
                }

                try (ResultSet rs = pst.executeQuery()) {

                    while (rs.next()) {

                        Group group = new Group(
                                rs.getInt("group_id"),
                                rs.getString("group_name"),
                                rs.getString("neighborhood"),
                                rs.getInt("created_by"),
                                rs.getInt("member_count")
                        );

                        groups.add(group);
                    }
                }
            }
        }

        return groups;
    }

    // Checks whether a user belongs to a particular group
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

    // NEW CODE: Remove a group from database
    public void removeGroup(int groupId) throws SQLException {

        String deleteMembers =
                "DELETE FROM group_members WHERE group_id = ?";

        String deleteGroup =
                "DELETE FROM `groups` WHERE group_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            try {
                con.setAutoCommit(false);

                // First remove group membership records
                try (PreparedStatement pst =
                             con.prepareStatement(deleteMembers)) {

                    pst.setInt(1, groupId);
                    pst.executeUpdate();
                }

                // Then remove the group itself
                try (PreparedStatement pst =
                             con.prepareStatement(deleteGroup)) {

                    pst.setInt(1, groupId);

                    int rows = pst.executeUpdate();

                    if (rows == 0) {
                        throw new SQLException("Group not found.");
                    }
                }

                con.commit();

            } catch (SQLException ex) {

                con.rollback();
                throw ex;

            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    // Retrieves members of a particular group
    public List<Member> getMembers(int groupId)
            throws SQLException {

        List<Member> members = new ArrayList<>();

        String query =
                "SELECT u.id, u.name "
                + "FROM group_members m "
                + "JOIN users u ON u.id = m.user_id "
                + "WHERE m.group_id = ? "
                + "ORDER BY u.name";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement pst = con.prepareStatement(query)) {

                pst.setInt(1, groupId);

                try (ResultSet rs = pst.executeQuery()) {

                    while (rs.next()) {

                        Member member = new Member(
                                rs.getInt("id"),
                                rs.getString("name")
                        );

                        members.add(member);
                    }
                }
            }
        }

        return members;
    }
}
