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

    public String[] getNeighborhoods() throws SQLException {

        List<String> names = new ArrayList<>();

        names.add(ALL_NEIGHBORHOODS);
        names.addAll(model.getNeighborhoodNames());

        return names.toArray(new String[0]);
    }

    // ---------- Groups ----------

    public List<ViewGroupsModel.Group> getGroups(
            String neighborhood) throws SQLException {

        if (neighborhood == null ||
                neighborhood.equals(ALL_NEIGHBORHOODS)) {

            return model.getGroups(null);
        }

        return model.getGroups(neighborhood);
    }

    // ---------- Validation ----------

    public String validateRowSelected(int row) {

        if (row < 0) {
            return "Please select a group from the table.";
        }

        return null;
    }

    // ---------- Member Access ----------

    public String checkMemberAccess(
            ViewGroupsModel.Group group) throws SQLException {

        DataStore.User user = DataStore.currentUser;

        if (user == null) {
            return "Please log in to view group members.";
        }

        // Normalize role
        String role = user.role == null
                ? ""
                : user.role.trim();

        // Check Admin access
        boolean isAdmin =
                "Admin".equalsIgnoreCase(role);

        // Admin can view members of ALL groups
        if (isAdmin) {

            if (group.getMemberCount() == 0) {
                return "This group has no members yet.";
            }

            return null;
        }

        // Check whether user created the group
        boolean isLeader =
                group.getCreatedBy() == user.id;

        // Check whether user joined the group
        boolean isMember =
                !isLeader &&
                model.isMember(group.getId(), user.id);

        // Only Group Leader or Group Member can view names
        if (!isLeader && !isMember) {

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

    public String buildMemberList(
            ViewGroupsModel.Group group) throws SQLException {

        DataStore.User user = DataStore.currentUser;

        if (user == null) {
            return "Please log in to view group members.";
        }

        String role = user.role == null
                ? ""
                : user.role.trim();

        // Admin and Group Leader can see member IDs
        boolean showIds =
                "Admin".equalsIgnoreCase(role)
                || group.getCreatedBy() == user.id;

        StringBuilder list = new StringBuilder();

        list.append("Group: ")
                .append(group.getName())
                .append("\n\nMembers:\n");

        // Retrieve members from database
        List<ViewGroupsModel.Member> members =
                model.getMembers(group.getId());

        if (members.isEmpty()) {
            list.append("No members found.");
            return list.toString();
        }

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