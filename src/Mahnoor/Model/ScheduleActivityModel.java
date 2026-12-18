package Mahnoor.Model;

import Common.Model.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class ScheduleActivityModel {

    // Represents one activity in the dropdown.
    public static class ActivityOption {

        private final int activityId;
        private final String activityName;

        public ActivityOption(int activityId, String activityName) {
            this.activityId = activityId;
            this.activityName = activityName;
        }

        public int getActivityId() {
            return activityId;
        }

        public String getActivityName() {
            return activityName;
        }

        @Override
        public String toString() {
            if (activityId == 0) {
                return activityName;
            }

            return activityId + " - " + activityName;
        }
    }

    // Fetches activities already added through Add Activity.
    public List<ActivityOption> getAvailableActivities()
            throws SQLException {

        List<ActivityOption> activities = new ArrayList<>();

        String query =
                "SELECT activity_id, activity_name "
                + "FROM activities "
                + "ORDER BY activity_id DESC";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement pst = con.prepareStatement(query);
                 ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {

                    int id = rs.getInt("activity_id");
                    String name = rs.getString("activity_name");

                    activities.add(new ActivityOption(id, name));
                }
            }
        }

        return activities;
    }

    // Schedules an already-existing activity.
    public void scheduleActivity(
            int activityId,
            String type,
            LocalDate date,
            LocalTime time,
            String location,
            String description
    ) throws SQLException {

        String query =
                "INSERT INTO schedule_activities "
                + "(activity_id, activity_type, location, "
                + "activity_date, activity_time, description) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement pst = con.prepareStatement(query)) {

                pst.setInt(1, activityId);
                pst.setString(2, type);
                pst.setString(3, location);
                pst.setDate(4, java.sql.Date.valueOf(date));
                pst.setTime(5, java.sql.Time.valueOf(time));
                pst.setString(6, description);

                pst.executeUpdate();
            }
        }
    }
}