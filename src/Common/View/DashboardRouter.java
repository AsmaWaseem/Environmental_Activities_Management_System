
package Common.View;

import Asma.DataStore;

import javax.swing.*;

public class DashboardRouter {

    public static void openDashboard() {

        // Check logged-in user
        if (DataStore.currentUser == null) {

            new Login().setVisible(true);
            return;
        }

        String role = DataStore.currentUser.role;

        if (role == null) {

            JOptionPane.showMessageDialog(
                    null,
                    "User role is missing.",
                    "Login Error",
                    JOptionPane.ERROR_MESSAGE
            );

            DataStore.currentUser = null;
            new Login().setVisible(true);
            return;
        }

        role = role.trim();

        // ---------- Role-Based Navigation ----------

        if ("Admin".equalsIgnoreCase(role)) {

            new AdminDashboard().setVisible(true);

        } else if ("Group Leader".equalsIgnoreCase(role)) {

            new GroupLeaderDashboard().setVisible(true);

        } else if ("Group Member".equalsIgnoreCase(role)) {

            new GroupMemberDashboard().setVisible(true);

        } else {

            JOptionPane.showMessageDialog(
                    null,
                    "Unknown user role: " + role,
                    "Access Denied",
                    JOptionPane.ERROR_MESSAGE
            );

            DataStore.currentUser = null;
            new Login().setVisible(true);
        }
    }
}
