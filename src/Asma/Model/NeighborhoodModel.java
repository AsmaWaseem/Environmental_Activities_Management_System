
package Asma.Model;

import Common.Model.DBConnection;
import java.sql.*;
import java.util.ArrayList;

public class NeighborhoodModel {

    // Neighborhood data structure
    public static class Neighborhood {

        private int id;
        private String name;
        private String description;

        public Neighborhood(int id, String name, String description) {
            this.id = id;
            this.name = name;
            this.description = description;
        }

        public int getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public String getDescription() {
            return description;
        }

        public void setName(String name) {
            this.name = name;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    // Retrieve all neighborhoods
    public ArrayList<Neighborhood> getAll() {

        ArrayList<Neighborhood> neighborhoods = new ArrayList<>();

        String sql = "SELECT * FROM neighborhoods";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Neighborhood n = new Neighborhood(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("description")
                    );

                    neighborhoods.add(n);
                }
            }

        } catch (SQLException ex) {
            throw new RuntimeException("Could not load neighborhoods.", ex);
        }

        return neighborhoods;
    }

    // Find neighborhood by name
    public Neighborhood findByName(String name) {

        String sql = "SELECT * FROM neighborhoods WHERE name = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, name);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        return new Neighborhood(
                                rs.getInt("id"),
                                rs.getString("name"),
                                rs.getString("description")
                        );
                    }
                }
            }

        } catch (SQLException ex) {
            throw new RuntimeException("Could not find neighborhood.", ex);
        }

        return null;
    }

    // Add neighborhood
    public void addNeighborhood(String name, String description) {

        String sql = "INSERT INTO neighborhoods (name, description) VALUES (?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, name);
                ps.setString(2, description);

                ps.executeUpdate();
            }

        } catch (SQLException ex) {
            throw new RuntimeException("Could not add neighborhood.", ex);
        }
    }

    // Update neighborhood
    public void updateNeighborhood(int id, String name, String description) {

        String sql = "UPDATE neighborhoods SET name = ?, description = ? WHERE id = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, name);
                ps.setString(2, description);
                ps.setInt(3, id);

                ps.executeUpdate();
            }

        } catch (SQLException ex) {
            throw new RuntimeException("Could not update neighborhood.", ex);
        }
    }

    // Remove neighborhood
    public void removeNeighborhood(int id) {

        String sql = "DELETE FROM neighborhoods WHERE id = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection failed.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, id);

                ps.executeUpdate();
            }

        } catch (SQLException ex) {
            throw new RuntimeException("Could not remove neighborhood.", ex);
        }
    }
}
