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
    
    // One scheduled activity shown in the Record Result dropdown.
    public static class ScheduledOption {

        private final int scheduleId;
        private final String label;
        private final LocalDate date;

        public ScheduledOption(int scheduleId, String label, LocalDate date) {
            this.scheduleId = scheduleId;
            this.label = label;
            this.date = date;
        }

        public int getScheduleId() { return scheduleId; }

        public LocalDate getDate() { return date; }

        @Override
        public String toString() { return label; }
    }

    // Loads scheduled activities that have no result yet.
    public List<ScheduledOption> getScheduledActivities() throws SQLException {

        List<ScheduledOption> list = new ArrayList<>();

        String query =
                "SELECT s.schedule_id, a.activity_name, s.location, s.activity_date "
                + "FROM schedule_activities s "
                + "JOIN activities a ON a.activity_id = s.activity_id "
                + "LEFT JOIN activity_results r ON r.schedule_id = s.schedule_id "
                + "WHERE r.schedule_id IS NULL "
                + "ORDER BY s.activity_date, s.activity_time";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement pst = con.prepareStatement(query);
                 ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {
                    LocalDate date = rs.getDate("activity_date").toLocalDate();
                    String label = rs.getString("activity_name")
                            + " | " + rs.getString("location")
                            + " | " + date;

                    list.add(new ScheduledOption(
                            rs.getInt("schedule_id"), label, date));
                }
            }
        }

        return list;
    }

    // Saves the result of one scheduled activity.
    public void saveResult(int scheduleId, LocalDate completionDate,
                           String summary) throws SQLException {

        String query = "INSERT INTO activity_results "
                + "(schedule_id, completion_date, summary) VALUES (?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement pst = con.prepareStatement(query)) {
                pst.setInt(1, scheduleId);
                pst.setDate(2, java.sql.Date.valueOf(completionDate));
                pst.setString(3, summary);
                pst.executeUpdate();
            }
        }
    }
        public List<String> getTypeNames() throws SQLException {

        List<String> names = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(
                     "SELECT type_name FROM activity_types ORDER BY type_name");
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                names.add(rs.getString("type_name"));
            }
        }

        return names;
    }
}
