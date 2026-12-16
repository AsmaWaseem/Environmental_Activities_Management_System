
package Mahnoor.Controller;

import Mahnoor.Model.ScheduleActivityModel;
import Mahnoor.Model.ActivityResult;
import Asma.DataStore;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class MahnoorController {

    private final ScheduleActivityModel activityModel =
            new ScheduleActivityModel();

    private ActivityResult activityResult;

    // ================= SCHEDULE ACTIVITY =================

    public String validateAndScheduleActivity(
            String name, String type, String location,
            LocalDate date, String hour, String minute,
            String description) {

        if (name == null || name.trim().isEmpty()) {
            return "Please enter the activity name.";
        }

        if (type == null || type.equals("-- Select Type --")) {
            return "Please select an activity type.";
        }

        if (location == null || location.equals("-- Select Location --")) {
            return "Please select a location.";
        }

        if (date == null) {
            return "Please select a date.";
        }

        if (hour == null || minute == null
                || hour.equals("HH") || minute.equals("MM")) {
            return "Please select the activity time.";
        }

        if (!name.matches("^[A-Za-z0-9 ]{3,50}$")) {
            return "Activity Name must contain 3-50 letters, digits and spaces only.";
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

        // Check logged-in user
        if (DataStore.currentUser == null) {
            return "No logged-in user found. Please log in again.";
        }

        try {

            int createdBy = DataStore.currentUser.id;

            int id = activityModel.scheduleActivity(
                    name,
                    type,
                    date,
                    time,
                    location,
                    description,
                    createdBy
            );

            System.out.println("Activity saved successfully. ID: " + id);

            return null;

        } catch (SQLException ex) {

            ex.printStackTrace();

            return "Could not save activity: " + ex.getMessage();
        }
    }

    // ================= RECORD ACTIVITY RESULT =================

    public String validateActivityResult(
            String activityId,
            LocalDate completionDate,
            String summary) {

        if (activityId == null || activityId.isEmpty()) {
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

        return null;
    }
}
