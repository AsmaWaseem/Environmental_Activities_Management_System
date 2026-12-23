
package Asma;

import java.util.*;

// DataStore temporarily stores groups and activities.
// Users and neighborhoods are now stored in MySQL.
public class DataStore {

    // Information about one user
    public static class User {

        public final int id;
        public final String name, email, password, role;

        public User(int id, String name, String email,
                    String password, String role) {

            this.id = id;
            this.name = name;
            this.email = email;
            this.password = password;
            this.role = role;
        }
    }

    // Information about one group
    public static class Group {

        public final String name;
        public final String neighborhood;
        public final int leaderId;

        // Stores IDs of members who joined this group
        public final Set<Integer> memberIds = new LinkedHashSet<>();

        public Group(String name, String neighborhood, int leaderId,
                     Integer... members) {

            this.name = name;
            this.neighborhood = neighborhood;
            this.leaderId = leaderId;

            memberIds.addAll(Arrays.asList(members));
        }
    }

    // Information about one environmental activity
    public static class Activity {

        public final String id;
        public final String title;
        public final String location;
        public final String date;
        public final String status;
        public final String description;

        public Activity(String id, String title, String location,
                        String date, String status, String description) {

            this.id = id;
            this.title = title;
            this.location = location;
            this.date = date;
            this.status = status;
            this.description = description;
        }
    }

    // Temporary lists for groups and activities
    public static final List<Group> groups = new ArrayList<>();
    public static final List<Activity> activities = new ArrayList<>();

    // Currently logged-in user
    public static User currentUser = null;

    // Add temporary sample groups and activities
    static {

        groups.add(new Group(
                "Tree Plantation Group", "G-10", 1002, 1002, 1026
        ));

        groups.add(new Group(
                "Clean Islamabad Group", "G-11", 0, 1025, 1026
        ));

        groups.add(new Group(
                "Recycling Awareness Group", "F-10", 0
        ));

        groups.add(new Group(
                "Green Environment Group", "F-6", 0, 1026
        ));

        activities.add(new Activity(
                "A-101",
                "Tree Plantation Drive",
                "G-10 Park",
                "15-12-2026",
                "Upcoming",
                "Volunteers will plant trees in the neighborhood park."
        ));

        activities.add(new Activity(
                "A-102",
                "Clean Islamabad Campaign",
                "G-11 Markaz",
                "20-11-2026",
                "Completed",
                "Members collected litter from streets and public places."
        ));

        activities.add(new Activity(
                "A-103",
                "Recycling Awareness Program",
                "F-10 Markaz",
                "22-12-2026",
                "Upcoming",
                "People will learn how to separate and recycle household waste."
        ));

        activities.add(new Activity(
                "A-104",
                "Environmental Awareness Seminar",
                "F-6 Community Hall",
                "10-01-2027",
                "Upcoming",
                "A seminar on protecting the environment in daily life."
        ));
    }

    // Returns the user with the given ID
    // Useful when finding group leaders or members
    public static User findById(int id) {

        if (currentUser != null && currentUser.id == id) {
            return currentUser;
        }

        return null;
    }
}
