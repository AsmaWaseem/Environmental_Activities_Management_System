package Saira.Model;

import Common.Model.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;




/**
 * Loads the SCHEDULED environmental activities.
 * Each row of schedule_activities is one scheduled activity. Its name comes
 * from the activities table (joined by activity_id); the type, location,
 * date, time and note come from schedule_activities.
 */
public class ActivityModel {

    public static class Activity {

        private final int id;
        private final String title;
        private final String type;
        private final String location;
        private final LocalDate date;
        private final LocalTime time;
        private final String status;
        private final String description;

        public Activity(int id, String title, String type, String location,
                        LocalDate date, LocalTime time,
                        String status, String description) {
            this.id = id;
            this.title = title;
            this.type = type;
            this.location = location;
            this.date = date;
            this.time = time;
            this.status = status;
            this.description = description;
        }

        // Older constructor (without type and time), kept so existing code
        // such as ActivityDetailsScreen.main() still compiles.
        public Activity(int id, String title, String location,
                        LocalDate date, String status, String description) {
            this(id, title, null, location, date, null, status, description);
        }

        public int getId() { return id; }
        public String getTitle() { return title; }
        public String getType() { return type; }
        public String getLocation() { return location; }
        public LocalDate getDate() { return date; }
        public LocalTime getTime() { return time; }
        public String getStatus() { return status; }
        public String getDescription() { return description; }

        public String getDateText() {
            if (date == null) return "";
            return date.format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
        }

        public String getTimeText() {
            if (time == null) return "";
            return time.format(DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH));
        }
    }

    /** Loads all scheduled activities, earliest first. */
    public List<Activity> getAll() throws SQLException {

        List<Activity> activities = new ArrayList<>();

        // The description of the schedule is used when it was written,
        // otherwise the general description of the activity is used.
        String query =
                "SELECT a.activity_id, a.activity_name, s.activity_type, "
                + "s.location, s.activity_date, s.activity_time, "
                + "CONCAT(COALESCE(NULLIF(TRIM(s.description), ''), a.description, ''), "
                + "IFNULL(CONCAT('\\n\\nRESULT (completed ', "
                + "DATE_FORMAT(r.completion_date, '%d-%m-%Y'), '): ', r.summary), '')) "
                + "AS description "
                + "FROM schedule_activities s "
                + "INNER JOIN activities a ON a.activity_id = s.activity_id "
                + "LEFT JOIN activity_results r ON r.schedule_id = s.schedule_id "
                + "ORDER BY s.activity_date, s.activity_time, s.schedule_id";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed. Check Common.Model.DBConnection.");
            }

            try (PreparedStatement pst = con.prepareStatement(query);
                 ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {

                    java.sql.Date sqlDate = rs.getDate("activity_date");
                    java.sql.Time sqlTime = rs.getTime("activity_time");

                    LocalDate date = sqlDate == null ? null : sqlDate.toLocalDate();
                    LocalTime time = sqlTime == null ? null : sqlTime.toLocalTime();

                    activities.add(new Activity(
                            rs.getInt("activity_id"),
                            rs.getString("activity_name"),
                            rs.getString("activity_type"),
                            rs.getString("location"),
                            date,
                            time,
                            findStatus(date, time),
                            rs.getString("description")
                    ));
                }
            }
        }

        return activities;
    }

    // The database has no status column, so the status is worked out
    // from the scheduled date and time.
    private String findStatus(LocalDate date, LocalTime time) {

        if (date == null) {
            return null;
        }

        LocalDateTime when = LocalDateTime.of(date, time == null ? LocalTime.MIDNIGHT : time);

        return when.isBefore(LocalDateTime.now()) ? "Completed" : "Upcoming";
    }
}
