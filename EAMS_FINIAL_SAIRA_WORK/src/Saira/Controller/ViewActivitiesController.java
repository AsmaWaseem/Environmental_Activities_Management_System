
package Saira.Controller;

import Saira.Model.ActivityModel;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// ViewActivitiesController (Controller)
// Contains the validation and logic of the "View Environmental Activities" screen.
// It asks ActivityModel for the data and never shows anything on the screen.
public class ViewActivitiesController {

    // First (not selectable) line of the dropdown
    public static final String SELECT_ACTIVITY = "Select Activity";

    private final ActivityModel model;

    // Activities loaded from the database. The dropdown position of an
    // activity is its position in this list + 1 (position 0 is "Select Activity").
    private List<ActivityModel.Activity> activities = new ArrayList<>();

    public ViewActivitiesController() {
        model = new ActivityModel();
    }

    // Loads the activities and returns the text lines of the dropdown.
    // Two activities can have the same title, so the date is added: "Title (dd-MM-yyyy)".
    public String[] getActivityLabels() throws SQLException {

        activities = model.getAll();

        String[] labels = new String[activities.size() + 1];
        labels[0] = SELECT_ACTIVITY;

        for (int i = 0; i < activities.size(); i++) {

            ActivityModel.Activity activity = activities.get(i);

            String label = activity.getTitle();
            if (!activity.getDateText().isEmpty()) {
                label += " (" + activity.getDateText() + ")";
            }
            labels[i + 1] = label;
        }

        return labels;
    }

    // Checks that a real activity is selected.
    // Returns an error message, or null if the selection is correct.
    public String validateSelection(int selectedIndex) {

        // Position 0 is "Select Activity" and -1 means nothing is selected
        if (selectedIndex <= 0 || selectedIndex > activities.size()) {
            return "Please select an activity.";
        }

        return null;
    }

    // Returns the activity at this dropdown position.
    // Call this only after validateSelection() returned null.
    public ActivityModel.Activity getActivity(int selectedIndex) {
        return activities.get(selectedIndex - 1);
    }
}
