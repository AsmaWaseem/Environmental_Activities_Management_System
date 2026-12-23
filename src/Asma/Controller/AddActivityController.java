
package Asma.Controller;

import Asma.DataStore;
import Asma.Model.AddActivityModel;
import java.sql.SQLException;

// Handles validation and communication between View and Model
public class AddActivityController {

    private final AddActivityModel model;

    public AddActivityController() {
        model = new AddActivityModel();
    }

    // Validates activity information
    public String validateActivity(String activityName,
                                   String activityDescription) {

        if (activityName.isEmpty()) {
            return "Please enter the activity name.";
        }

        if (!activityName.matches("[\\p{L} ]+")) {
            return "Activity name can only contain letters and spaces.";
        }

        if (activityName.length() > 100) {
            return "Activity name cannot exceed 100 characters.";
        }

        if (activityDescription.isEmpty()) {
            return "Please enter the activity description.";
        }

        if (activityDescription.length() > 300) {
            return "Description cannot exceed 300 characters.";
        }

        return null;
    }

    // Saves activity through the Model
    public int saveActivity(String activityName,
                            String activityDescription)
                            throws SQLException {

        int createdBy = DataStore.currentUser.id;

        return model.saveActivity(
                activityName,
                activityDescription,
                createdBy
        );
    }
        public int saveType(String name, String description)
            throws SQLException {

        return model.saveType(name, description, DataStore.currentUser.id);
    }
}
