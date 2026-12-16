
package Saira.Controller;

import Saira.Model.ActivityModel;

// ActivityDetailsController (Controller)
// Gives the Activity Details screen the information of one activity.
// This screen has no input, so there is nothing to validate.
public class ActivityDetailsController {

    // Shown when the database has no value for a field
    private static final String NOT_PROVIDED = "Not provided";

    private final ActivityModel.Activity activity; // The activity to be shown

    public ActivityDetailsController(ActivityModel.Activity activity) {
        this.activity = activity;
    }

    public String getId() {
        return String.valueOf(activity.getId());
    }

    public String getTitle() {
        return orNotProvided(activity.getTitle());
    }

    public String getType() {
        return orNotProvided(activity.getType());
    }

    public String getTime() {
        return orNotProvided(activity.getTimeText());
    }

    public String getLocation() {
        return orNotProvided(activity.getLocation());
    }

    public String getDate() {
        return orNotProvided(activity.getDateText());
    }

    public String getStatus() {
        return orNotProvided(activity.getStatus());
    }

    public String getDescription() {
        return orNotProvided(activity.getDescription());
    }

    // Returns the text, or "Not provided" if it is empty
    private String orNotProvided(String text) {
        if (text == null || text.trim().isEmpty()) {
            return NOT_PROVIDED;
        }
        return text;
    }
}
