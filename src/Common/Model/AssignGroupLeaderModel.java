
package Common.Model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AssignGroupLeaderModel {

    // ---------- Group Information ----------

    public static class GroupOption {

        public final int id;
        public final String name;
        public final String neighborhood;

        public GroupOption(int id, String name, String neighborhood) {
            this.id = id;
            this.name = name;
            this.neighborhood = neighborhood;
        }

        @Override
        public String toString() {
            return name + " - " + neighborhood;
        }
    }

    // ---------- Member Information ----------

    public static class MemberOption {

        public final int id;
        public final String name;
        public final String email;

        public MemberOption(int id, String name, String email) {
            this.id = id;
            this.name = name;
            this.email = email;
        }

        @Override
        public String toString() {
            return name + " (ID: " + id + ")";
        }
    }

    // ---------- Get All Groups ----------

    public List<GroupOption> getGroups() throws SQLException {

        List<GroupOption> groups = new ArrayList<>();

        String sql = """
            SELECT group_id, group_name, neighborhood
            FROM `groups`
            ORDER BY neighborhood, group_name
            """;

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Could not connect to the database.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    groups.add(new GroupOption(
                            rs.getInt("group_id"),
                            rs.getString("group_name"),
                            rs.getString("neighborhood")
                    ));
                }
            }
        }

        return groups;
    }

    // ---------- Get Group Members ----------

    public List<MemberOption> getGroupMembers(int groupId)
            throws SQLException {

        List<MemberOption> members = new ArrayList<>();

        String sql = """
            SELECT u.id, u.name, u.Email
            FROM users u
            INNER JOIN group_members gm
                ON u.id = gm.user_id
            WHERE gm.group_id = ?
              AND LOWER(TRIM(u.role)) = 'group member'
            ORDER BY u.name
            """;

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Could not connect to the database.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, groupId);

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {
                        members.add(new MemberOption(
                                rs.getInt("id"),
                                rs.getString("name"),
                                rs.getString("Email")
                        ));
                    }
                }
            }
        }

        return members;
    }

    // ---------- Get Current Group Leader Name ----------

    public String getCurrentLeaderName(int groupId)
            throws SQLException {

        String sql = """
            SELECT u.name
            FROM `groups` g
            LEFT JOIN users u
                ON g.team_leader_id = u.id
            WHERE g.group_id = ?
            """;

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Could not connect to the database.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, groupId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {
                        return rs.getString("name");
                    }

                    throw new SQLException("Selected group does not exist.");
                }
            }
        }
    }

    // ---------- Assign Group Leader ----------

    public void assignLeader(int groupId, int userId)
            throws SQLException {

        String getGroupSql =
                "SELECT team_leader_id FROM `groups` "
                + "WHERE group_id = ? FOR UPDATE";

        String checkMembershipSql =
                "SELECT COUNT(*) FROM group_members "
                + "WHERE group_id = ? AND user_id = ?";

        String checkRoleSql =
                "SELECT role FROM users WHERE id = ?";

        String checkOtherGroupSql =
                "SELECT COUNT(*) FROM `groups` "
                + "WHERE team_leader_id = ? AND group_id <> ?";

        String updateOldLeaderSql =
                "UPDATE users SET role = 'Group Member' WHERE id = ?";

        String updateNewLeaderSql =
                "UPDATE users SET role = 'Group Leader' WHERE id = ?";

        String updateGroupSql =
                "UPDATE `groups` SET team_leader_id = ? WHERE group_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Could not connect to the database.");
            }

            boolean previousAutoCommit = con.getAutoCommit();

            try {

                con.setAutoCommit(false);

                // 1. Get the group's existing leader.

                Integer oldLeaderId = null;

                try (PreparedStatement ps = con.prepareStatement(getGroupSql)) {

                    ps.setInt(1, groupId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException("Selected group does not exist.");
                        }

                        int value = rs.getInt("team_leader_id");

                        if (!rs.wasNull()) {
                            oldLeaderId = value;
                        }
                    }
                }

                // 2. Check group membership.

                try (PreparedStatement ps =
                             con.prepareStatement(checkMembershipSql)) {

                    ps.setInt(1, groupId);
                    ps.setInt(2, userId);

                    try (ResultSet rs = ps.executeQuery()) {

                        rs.next();

                        if (rs.getInt(1) == 0) {
                            throw new SQLException(
                                    "This member does not belong to the selected group."
                            );
                        }
                    }
                }

                // 3. Check selected user's role.

                String role;

                try (PreparedStatement ps = con.prepareStatement(checkRoleSql)) {

                    ps.setInt(1, userId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException("Selected user does not exist.");
                        }

                        role = rs.getString("role");
                    }
                }

                if (role == null ||
                        (!"Group Member".equalsIgnoreCase(role.trim())
                        && !"Group Leader".equalsIgnoreCase(role.trim()))) {

                    throw new SQLException(
                            "Only a Group Member or the current Group Leader can be assigned."
                    );
                }

                // 4. Prevent one person from leading multiple groups.

                try (PreparedStatement ps =
                             con.prepareStatement(checkOtherGroupSql)) {

                    ps.setInt(1, userId);
                    ps.setInt(2, groupId);

                    try (ResultSet rs = ps.executeQuery()) {

                        rs.next();

                        if (rs.getInt(1) > 0) {
                            throw new SQLException(
                                    "This user is already leading another group."
                            );
                        }
                    }
                }

                // 5. No changes if already the leader.

                if (oldLeaderId != null && oldLeaderId.intValue() == userId) {
                    con.commit();
                    return;
                }

                // 6. Change previous leader back to Group Member.

                if (oldLeaderId != null) {

                    try (PreparedStatement ps =
                                 con.prepareStatement(updateOldLeaderSql)) {

                        ps.setInt(1, oldLeaderId);

                        if (ps.executeUpdate() == 0) {
                            throw new SQLException(
                                    "Could not update the previous leader."
                            );
                        }
                    }
                }

                // 7. Assign Group Leader role to selected user.

                try (PreparedStatement ps =
                             con.prepareStatement(updateNewLeaderSql)) {

                    ps.setInt(1, userId);

                    if (ps.executeUpdate() == 0) {
                        throw new SQLException(
                                "Could not update the selected user's role."
                        );
                    }
                }

                // 8. Update the group's leader ID.

                try (PreparedStatement ps =
                             con.prepareStatement(updateGroupSql)) {

                    ps.setInt(1, userId);
                    ps.setInt(2, groupId);

                    if (ps.executeUpdate() == 0) {
                        throw new SQLException(
                                "Could not update the group leader."
                        );
                    }
                }

                // 9. Commit changes.

                con.commit();

            } catch (SQLException ex) {

                con.rollback();
                throw ex;

            } finally {

                con.setAutoCommit(previousAutoCommit);
            }
        }
    }
}
