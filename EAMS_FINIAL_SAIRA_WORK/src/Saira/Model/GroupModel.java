
package Saira.Model;

import Common.Model.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// GroupModel (Model)
// Reads groups and their members, and adds a member to a group.
// It is used by the "Join Group" and "View Neighborhoods and Groups" use cases.
//
// Tables used:
//   neighborhoods  (id, name, description)
//   groups         (id, group_name, neighborhood, created_by)   <- created by Create Group
//   group_members  (id, group_id, user_id, joined_on)           <- created by SQL/saira_tables.sql
//   users          (id, name, ...)
public class GroupModel {

    // ---------- SQL queries (change the names here if your tables differ) ----------

    // Names of all neighborhoods, in the order they were added
    private static final String SELECT_NEIGHBORHOODS =
            "SELECT name FROM neighborhoods ORDER BY id";

    // All groups with their number of members.
    // LEFT JOIN keeps groups that have no members yet (their count is 0).
    private static final String SELECT_GROUPS =
            "SELECT g.id, g.group_name, g.neighborhood, g.created_by, "
          + "COUNT(m.user_id) AS member_count "
          + "FROM `groups` g "
          + "LEFT JOIN group_members m ON m.group_id = g.id "
          + "GROUP BY g.id, g.group_name, g.neighborhood, g.created_by "
          + "ORDER BY g.neighborhood, g.group_name";

    // The same query, but only for the groups of one neighborhood
    private static final String SELECT_GROUPS_OF_NEIGHBORHOOD =
            "SELECT g.id, g.group_name, g.neighborhood, g.created_by, "
          + "COUNT(m.user_id) AS member_count "
          + "FROM `groups` g "
          + "LEFT JOIN group_members m ON m.group_id = g.id "
          + "WHERE g.neighborhood = ? "
          + "GROUP BY g.id, g.group_name, g.neighborhood, g.created_by "
          + "ORDER BY g.group_name";

    // ID of the group with this name in this neighborhood
    private static final String SELECT_GROUP_ID =
            "SELECT id FROM `groups` WHERE neighborhood = ? AND group_name = ?";

    // Returns a row only if the user is already a member of the group
    private static final String SELECT_MEMBERSHIP =
            "SELECT id FROM group_members WHERE group_id = ? AND user_id = ?";

    // Adds a user to a group
    private static final String INSERT_MEMBER =
            "INSERT INTO group_members (group_id, user_id, joined_on) VALUES (?, ?, ?)";

    // Names and IDs of the members of one group
    private static final String SELECT_MEMBERS =
            "SELECT u.id, u.name "
          + "FROM group_members m "
          + "JOIN users u ON u.id = m.user_id "
          + "WHERE m.group_id = ? "
          + "ORDER BY u.name";

    // ---------- Small classes that hold one row of data ----------

    // One group (one row of the groups table plus its member count)
    public static class Group {

        private final int id;
        private final String name;
        private final String neighborhood;
        private final int createdBy;      // ID of the user who created the group (its leader)
        private final int memberCount;

        public Group(int id, String name, String neighborhood,
                     int createdBy, int memberCount) {
            this.id = id;
            this.name = name;
            this.neighborhood = neighborhood;
            this.createdBy = createdBy;
            this.memberCount = memberCount;
        }

        public int getId() { return id; }
        public String getName() { return name; }
        public String getNeighborhood() { return neighborhood; }
        public int getCreatedBy() { return createdBy; }
        public int getMemberCount() { return memberCount; }
    }

    // One member of a group (ID and name of a user)
    public static class Member {

        private final int id;
        private final String name;

        public Member(int id, String name) {
            this.id = id;
            this.name = name;
        }

        public int getId() { return id; }
        public String getName() { return name; }
    }

    // ---------- Methods used by the controllers ----------

    // Returns the names of all neighborhoods
    public List<String> getNeighborhoodNames() throws SQLException {

        List<String> names = new ArrayList<>();

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement pst = con.prepareStatement(SELECT_NEIGHBORHOODS);
                 ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {
                    names.add(rs.getString("name"));
                }
            }
        }

        return names;
    }

    // Returns the groups of one neighborhood.
    // If the neighborhood is null, the groups of ALL neighborhoods are returned.
    public List<Group> getGroups(String neighborhood) throws SQLException {

        List<Group> groups = new ArrayList<>();

        String query = (neighborhood == null)
                ? SELECT_GROUPS
                : SELECT_GROUPS_OF_NEIGHBORHOOD;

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
                        groups.add(new Group(
                                rs.getInt("id"),
                                rs.getString("group_name"),
                                rs.getString("neighborhood"),
                                rs.getInt("created_by"),
                                rs.getInt("member_count")
                        ));
                    }
                }
            }
        }

        return groups;
    }

    // Returns the ID of a group, or 0 if no such group exists
    public int findGroupId(String neighborhood, String groupName) throws SQLException {

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement pst = con.prepareStatement(SELECT_GROUP_ID)) {

                pst.setString(1, neighborhood);
                pst.setString(2, groupName);

                try (ResultSet rs = pst.executeQuery()) {

                    if (rs.next()) {
                        return rs.getInt("id");
                    }
                }
            }
        }

        return 0;
    }

    // Returns true if the user is already a member of the group
    public boolean isMember(int groupId, int userId) throws SQLException {

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement pst = con.prepareStatement(SELECT_MEMBERSHIP)) {

                pst.setInt(1, groupId);
                pst.setInt(2, userId);

                try (ResultSet rs = pst.executeQuery()) {
                    return rs.next();
                }
            }
        }
    }

    // Adds the user to the group. The date of joining is today.
    public void addMember(int groupId, int userId) throws SQLException {

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement pst = con.prepareStatement(INSERT_MEMBER)) {

                pst.setInt(1, groupId);
                pst.setInt(2, userId);
                pst.setDate(3, Date.valueOf(LocalDate.now()));

                pst.executeUpdate();
            }
        }
    }

    // Returns the members (ID and name) of one group
    public List<Member> getMembers(int groupId) throws SQLException {

        List<Member> members = new ArrayList<>();

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement pst = con.prepareStatement(SELECT_MEMBERS)) {

                pst.setInt(1, groupId);

                try (ResultSet rs = pst.executeQuery()) {

                    while (rs.next()) {
                        members.add(new Member(
                                rs.getInt("id"),
                                rs.getString("name")
                        ));
                    }
                }
            }
        }

        return members;
    }
}
