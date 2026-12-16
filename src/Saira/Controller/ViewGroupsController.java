
package Saira.Controller;

import Asma.DataStore;
import Saira.Model.ViewGroupsModel;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// ViewGroupsController (Controller)
// Handles communication between View and Model.
// Also handles validation and privacy rules.
public class ViewGroupsController {

    public static final String ALL_NEIGHBORHOODS =
            "All Neighborhoods";

    private final ViewGroupsModel model;

    public ViewGroupsController() {
        model = new ViewGroupsModel();
    }

    // ---------- Neighborhoods ----------

    // Retrieves neighborhood names from database
    public String[] getNeighborhoods() throws SQLException {

        List<String> names = new ArrayList<>();

        names.add(ALL_NEIGHBORHOODS);
        names.addAll(model.getNeighborhoodNames());

        return names.toArray(new String[0]);
    }

    // ---------- Groups ----------

    // Retrieves groups of selected neighborhood
    // If All Neighborhoods is selected, retrieves all groups
    public List<ViewGroupsModel.Group> getGroups(
            String neighborhood) throws SQLException {

        if (neighborhood == null ||
                neighborhood.equals(ALL_NEIGHBORHOODS)) {

            return model.getGroups(null);
        }

        return model.getGroups(neighborhood);
    }

    // ---------- Validation ----------

    // Checks whether a group is selected
    public String validateRowSelected(int row) {

        if (row < 0) {
            return "Please select a group from the table.";
        }

        return null;
    }

    // ---------- Member Access ----------

    // Checks whether the current user can view group members
    public String checkMemberAccess(
            ViewGroupsModel.Group group) throws SQLException {

        DataStore.User user = DataStore.currentUser;

        if (user == null) {
            return "Please log in to view group members.";
        }

        // Check whether user is Admin
        boolean isAdmin = "Admin".equals(user.role);

        // Check whether user created the group
        boolean isLeader = group.getCreatedBy() == user.id;

        // Check whether user joined the group
        boolean isMember = !isAdmin && !isLeader
                && model.isMember(group.getId(), user.id);

        // Only Admin, Leader or Group Member can view names
        if (!isAdmin && !isLeader && !isMember) {

            return "Member details are private. "
                    + "Join this group to see member names.";
        }

        // Check whether group has members
        if (group.getMemberCount() == 0) {
            return "This group has no members yet.";
        }

        return null;
    }

    // ---------- Member List ----------

    // Retrieves and prepares the member list
    public String buildMemberList(
            ViewGroupsModel.Group group) throws SQLException {

        DataStore.User user = DataStore.currentUser;

        // Admin and Leader can see member IDs
        boolean showIds =
                "Admin".equals(user.role)
                || group.getCreatedBy() == user.id;

        StringBuilder list = new StringBuilder();

        list.append("Group: ")
                .append(group.getName())
                .append("\n\nMembers:\n");

        // Retrieve members from database
        List<ViewGroupsModel.Member> members =
                model.getMembers(group.getId());

        for (ViewGroupsModel.Member member : members) {

            if (showIds) {
                list.append("ID: ")
                        .append(member.getId())
                        .append(" - ");
            }

            list.append(member.getName())
                    .append("\n");
        }

        return list.toString();
    }
}
