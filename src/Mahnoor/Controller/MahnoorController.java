package Mahnoor.Controller;

import Asma.Model.NeighborhoodModel;
import Mahnoor.Model.ActivityResult;
import Mahnoor.Model.ScheduleActivityModel;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public class MahnoorController {

    private final ScheduleActivityModel activityModel =
            new ScheduleActivityModel();

    private final NeighborhoodModel neighborhoodModel =
            new NeighborhoodModel();

    private ActivityResult activityResult;

    // Loads existing activities for the dropdown.
    public List<ScheduleActivityModel.ActivityOption>
            getAvailableActivities() throws SQLException {

        return activityModel.getAvailableActivities();
    }

    // Loads neighborhoods from the database for the location dropdown.
    public List<NeighborhoodModel.Neighborhood>
            getAvailableNeighborhoods() {

        return neighborhoodModel.getAll();
    }

    // Validates and schedules the selected existing activity.
    public String validateAndScheduleActivity(
            ScheduleActivityModel.ActivityOption selectedActivity,
            String type,
            String location,
            LocalDate date,
            String hour,
            String minute,
            String description) {

        if (selectedActivity == null
                || selectedActivity.getActivityId() <= 0) {

            return "Please select an activity.";
        }

        if (type == null || type.equals("-- Select Type --")) {
            return "Please select an activity type.";
        }

        if (location == null || location.trim().isEmpty()) {
            return "Please select a neighborhood.";
        }

        if (date == null) {
            return "Please select a date.";
        }

        if (hour == null || minute == null
                || hour.equals("HH") || minute.equals("MM")) {

            return "Please select the activity time.";
        }

        if (description != null && description.length() > 200) {
            return "Description cannot exceed 200 characters.";
        }

        if (date.isBefore(LocalDate.now())) {
            return "Date cannot be in the past.";
        }

        LocalTime time;

        try {
            time = LocalTime.of(
                    Integer.parseInt(hour),
                    Integer.parseInt(minute)
            );

        } catch (Exception e) {
            return "Please select a valid activity time.";
        }

        if (LocalDateTime.of(date, time).isBefore(LocalDateTime.now())) {
            return "The selected time has already passed.";
        }

        try {

            activityModel.scheduleActivity(
                    selectedActivity.getActivityId(),
                    type,
                    date,
                    time,
                    location,
                    description
            );

            System.out.println(
                    "Activity scheduled. Existing Activity ID: "
                    + selectedActivity.getActivityId()
            );

            return null;

        } catch (SQLException ex) {

            ex.printStackTrace();

            return "Could not schedule activity: " + ex.getMessage();
        }
    }

    // ================= RECORD ACTIVITY RESULT =================
        public List<ScheduleActivityModel.ScheduledOption>
            getScheduledActivities() throws SQLException {

        return activityModel.getScheduledActivities();
    }

    public String validateActivityResult(
            String activityId,
            LocalDate completionDate,
            String summary) {

        if (activityId == null || activityId.trim().isEmpty()) {
            return "Please select an activity.";
        }

        if (completionDate == null) {
            return "Please enter the completion date.";
        }

        if (summary == null || summary.trim().isEmpty()) {
            return "Please enter the activity summary.";
        }

        if (completionDate.isAfter(LocalDate.now())) {
            return "Completion date cannot be in the future.";
        }

        if (summary.length() > 500) {
            return "Activity summary cannot exceed 500 characters.";
        }

        activityResult = new ActivityResult(
                activityId,
                completionDate,
                summary
        );

        System.out.println("Activity Result Recorded");
        System.out.println("Activity ID: " + activityResult.getActivityId());
        System.out.println("Completion Date: " + activityResult.getCompletionDate());
        System.out.println("Summary: " + activityResult.getSummary());
        
        try {
            activityModel.saveResult(
                    Integer.parseInt(activityId),
                    completionDate,
                    summary);
        } catch (SQLException ex) {
            ex.printStackTrace();
            return "Could not save the result: " + ex.getMessage();
        }
        return null;
    }
        public String[] getActivityTypes() {

        List<String> types = new java.util.ArrayList<>();
        types.add("-- Select Type --");

        try {
            types.addAll(activityModel.getTypeNames());
        } catch (SQLException ex) {
            ex.printStackTrace();
        }

        return types.toArray(new String[0]);
    }
}