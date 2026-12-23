
package Common.Controller;

import Common.Model.AssignGroupLeaderModel;

import java.sql.SQLException;
import java.util.List;

public class AssignGroupLeaderController {

    private final AssignGroupLeaderModel model;

    public AssignGroupLeaderController() {
        model = new AssignGroupLeaderModel();
    }

    // ---------- Get Groups ----------

    public List<AssignGroupLeaderModel.GroupOption> getGroups()
            throws SQLException {

        return model.getGroups();
    }

    // ---------- Get Group Members ----------

    public List<AssignGroupLeaderModel.MemberOption> getGroupMembers(
            int groupId) throws SQLException {

        if (groupId <= 0) {
            throw new SQLException("Please select a valid group.");
        }

        return model.getGroupMembers(groupId);
    }

    // ---------- Get Current Leader ----------

    public String getCurrentLeaderName(int groupId)
            throws SQLException {

        if (groupId <= 0) {
            throw new SQLException("Please select a valid group.");
        }

        return model.getCurrentLeaderName(groupId);
    }

    // ---------- Assign Leader ----------

    public void assignLeader(int groupId, int userId)
            throws SQLException {

        if (groupId <= 0 || userId <= 0) {
            throw new SQLException(
                    "Please select a group and a member."
            );
        }

        model.assignLeader(groupId, userId);
    }
}
