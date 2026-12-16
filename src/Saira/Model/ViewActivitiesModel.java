package Saira.Model;

import Common.Model.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

// ViewActivitiesModel (Model)
// Database work of the View Environmental Activities screen.
// The Activity Details screen has no Model: it only shows an Activity
// that was already loaded here.
public class ViewActivitiesModel {

    // One environmental activity
    public static class Activity {

        private final int id;
        private final String title;
        private final String location;
        private final LocalDate date;
        private final String status;
        private final String description;

        public Activity(int id, String title, String location,
                        LocalDate date, String status, String description) {
            this.id = id;
            this.title = title;
            this.location = location;
            this.date = date;
            this.status = status;
            this.description = description;
        }

        public int getId() { return id; }
        public String getTitle() { return title; }
        public String getLocation() { return location; }
        public String getStatus() { return status; }
        public String getDescription() { return description; }

        // Date as dd-MM-yyyy, or an empty text if there is no date
        public String getDateText() {
            if (date == null) {
                return "";
            }
            return date.format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
        }
    }

    // Returns all activities.
    // The table always has id, activity_name and description.
    // location, activity_date and status are read only if the table has them
    // (they are added by the Schedule Activity use case).
    public List<Activity> getAll() throws SQLException {

        List<Activity> activities = new ArrayList<>();

        String query = "SELECT * FROM activities ORDER BY id";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement pst = con.prepareStatement(query);
                 ResultSet rs = pst.executeQuery()) {

                boolean hasLocation = hasColumn(rs, "location");
                boolean hasDate = hasColumn(rs, "activity_date");
                boolean hasStatus = hasColumn(rs, "status");

                while (rs.next()) {

                    LocalDate date = null;
                    if (hasDate && rs.getDate("activity_date") != null) {
                        date = rs.getDate("activity_date").toLocalDate();
                    }

                    activities.add(new Activity(
                            rs.getInt("id"),
                            rs.getString("activity_name"),
                            hasLocation ? rs.getString("location") : null,
                            date,
                            hasStatus ? rs.getString("status") : null,
                            rs.getString("description")
                    ));
                }
            }
        }

        return activities;
    }

    // Checks whether the result has a column with this name
    private boolean hasColumn(ResultSet rs, String column) {

        try {
            rs.findColumn(column);
            return true;
        } catch (SQLException ex) {
            return false;
        }
    }
}
