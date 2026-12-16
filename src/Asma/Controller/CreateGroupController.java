
package Asma.Controller;

import Asma.DataStore;
import Asma.Model.NeighborhoodModel;
import Asma.Model.CreateGroupModel;

import java.sql.SQLException;

public class CreateGroupController {

    private final CreateGroupModel model;
    private final NeighborhoodModel neighborhoodModel;

    public CreateGroupController() {
        model = new CreateGroupModel();
        neighborhoodModel = new NeighborhoodModel();
    }

    // Return all available neighborhoods
    public String[] getNeighborhoods() {

        var allNeighborhoods = neighborhoodModel.getAll();

        String[] neighborhoods = new String[allNeighborhoods.size() + 1];

        neighborhoods[0] = "Select Neighborhood";

        for (int i = 0; i < allNeighborhoods.size(); i++) {
            neighborhoods[i + 1] = allNeighborhoods.get(i).getName();
        }

        return neighborhoods;
    }

    // Validate group details
    public String validateGroup(String groupName,
                                String neighborhood) {

        if (groupName == null || groupName.trim().isEmpty()) {
            return "Please enter a Group Name.";
        }

        groupName = groupName.trim();

        if (!groupName.matches("[\\p{L} ]+")) {
            return "Group Name must contain only alphabets and spaces.";
        }

        if (groupName.length() > 100) {
            return "Group Name cannot exceed 100 characters.";
        }

        if (neighborhood == null ||
                neighborhood.equals("Select Neighborhood")) {
            return "Please select a Neighborhood.";
        }

        return null;
    }

    // Save group through Model
    public int saveGroup(String groupName,
                         String neighborhood) throws SQLException {

        // Remove unnecessary spaces
        groupName = groupName.trim();

        // CHECK FOR DUPLICATE GROUP
        if (model.groupExists(groupName, neighborhood)) {
            throw new SQLException(
                    "A group with this name already exists "
                    + "in this neighborhood."
            );
        }

        // Get logged-in user's ID
        int createdBy = DataStore.currentUser.id;

        // Save only if duplicate does not exist
        return model.saveGroup(
                groupName,
                neighborhood,
                createdBy
        );
    }
}
