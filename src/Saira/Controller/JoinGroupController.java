
package Saira.Controller;

import Asma.DataStore;
import Saira.Model.JoinGroupModel;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

// JoinGroupController (Controller)
// Handles validation and logic for the Join Group screen.
public class JoinGroupController {

    public static final String SELECT_NEIGHBORHOOD =
            "Select Neighborhood";

    public static final String SELECT_GROUP =
            "Select Group";

    private final JoinGroupModel model;

    private final DataStore.User user;

    public JoinGroupController() {

        model = new JoinGroupModel();

        user = DataStore.currentUser;
    }

    // ---------- User Information ----------

    public String getUserId() {

        return user == null ? "" : String.valueOf(user.id);
    }

    public String getUserName() {

        return user == null ? "" : user.name;
    }

    // Returns today's date
    public String getTodayDate() {

        return LocalDate.now().format(
                DateTimeFormatter.ofPattern("dd-MM-yyyy")
        );
    }

    // ---------- Dropdown Information ----------

    // Returns neighborhoods from the database
    public String[] getNeighborhoods() throws SQLException {

        List<String> names = new ArrayList<>();

        names.add(SELECT_NEIGHBORHOOD);

        names.addAll(model.getNeighborhoodNames());

        return names.toArray(new String[0]);
    }

    // Returns groups belonging to the selected neighborhood
    public List<String> getGroupNames(String neighborhood)
            throws SQLException {

        return model.getGroupNames(neighborhood);
    }

    // Checks whether the logged-in user has already joined
    public boolean isAlreadyJoined(
            String neighborhood,
            String groupName
    ) throws SQLException {

        if (user == null ||
                !isRealSelection(neighborhood, groupName)) {

            return false;
        }

        int groupId = model.findGroupId(
                neighborhood, groupName
        );

        return groupId != 0 &&
                model.isMember(groupId, user.id);
    }

    // ---------- Validation ----------

    // Returns an error message if validation fails
    public String validateJoin(
            String neighborhood,
            String groupName
    ) {

        if (user == null) {
            return "Please log in first.";
        }

        if (!"Group Member".equals(user.role)) {
            return "Only a Group Member can join a group.";
        }

        if (neighborhood == null ||
                neighborhood.equals(SELECT_NEIGHBORHOOD)) {

            return "Please select a neighborhood.";
        }

        if (groupName == null ||
                groupName.equals(SELECT_GROUP)) {

            return "Please select a group.";
        }

        return null;
    }

    // ---------- Joining ----------

    // Adds the logged-in user to the selected group
    public String joinGroup(
            String neighborhood,
            String groupName
    ) throws SQLException {

        int groupId = model.findGroupId(
                neighborhood, groupName
        );

        if (groupId == 0) {
            return "This group no longer exists. Please select another group.";
        }

        if (model.isMember(groupId, user.id)) {
            return "You have already joined this group.";
        }

        model.addMember(groupId, user.id);

        return null;
    }

    // Checks whether both dropdowns have actual selections
    private boolean isRealSelection(
            String neighborhood,
            String groupName
    ) {

        return neighborhood != null
                && !neighborhood.equals(SELECT_NEIGHBORHOOD)
                && groupName != null
                && !groupName.equals(SELECT_GROUP);
    }
}
