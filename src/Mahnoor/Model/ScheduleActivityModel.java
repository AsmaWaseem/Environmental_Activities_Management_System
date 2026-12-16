
package Mahnoor.Model;

import Common.Model.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalTime;

public class ScheduleActivityModel {

    public int scheduleActivity(
            String name,
            String type,
            LocalDate date,
            LocalTime time,
            String location,
            String description,
            int createdBy
    ) throws SQLException {

        String activityQuery =
                "INSERT INTO activities (activity_name, description, created_by) "
                + "VALUES (?, ?, ?)";

        String scheduleQuery =
                "INSERT INTO schedule_activities "
                + "(activity_id, activity_type, location, activity_date, activity_time, description) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            con.setAutoCommit(false);

            try {
                int activityId;

                // Insert general activity information
                try (PreparedStatement pst = con.prepareStatement(
                        activityQuery, Statement.RETURN_GENERATED_KEYS)) {

                    pst.setString(1, name);
                    pst.setString(2, description);
                    pst.setInt(3, createdBy);

                    pst.executeUpdate();

                    try (ResultSet keys = pst.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Could not generate activity ID.");
                        }
                        activityId = keys.getInt(1);
                    }
                }

                // Insert scheduling information using the same ID
                try (PreparedStatement pst = con.prepareStatement(scheduleQuery)) {

                    pst.setInt(1, activityId);
                    pst.setString(2, type);
                    pst.setString(3, location);
                    pst.setDate(4, java.sql.Date.valueOf(date));
                    pst.setTime(5, java.sql.Time.valueOf(time));
                    pst.setString(6, description);

                    pst.executeUpdate();
                }

                con.commit();
                return activityId;

            } catch (SQLException ex) {
                con.rollback();
                throw ex;

            } finally {
                con.setAutoCommit(true);
            }
        }
    }
}
