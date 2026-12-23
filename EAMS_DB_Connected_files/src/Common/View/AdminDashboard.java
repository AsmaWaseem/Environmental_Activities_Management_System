package Common.View;

import Asma.DataStore;
import Asma.View.ManageNeighborhoods;
import Asma.View.AddActivityType;

import Saira.View.ViewGroupsScreen;

import javax.swing.*;
import java.awt.*;

public class AdminDashboard extends BaseScreen {

    public AdminDashboard() {

        super("Admin Dashboard");

        // ---------- Check Admin Access ----------

        if (DataStore.currentUser == null ||
                DataStore.currentUser.role == null ||
                !"Admin".equalsIgnoreCase(
                        DataStore.currentUser.role.trim())) {

            JOptionPane.showMessageDialog(
                    this,
                    "Access denied. Admin login required.",
                    "Access Denied",
                    JOptionPane.ERROR_MESSAGE);

            // Clear unauthorized user
            DataStore.currentUser = null;

            // Close Admin Dashboard
            dispose();

            // Open Login screen
            new Login().setVisible(true);

            return;
        }

        // ---------- Welcome ----------

        JPanel card = createCard("Admin Dashboard");

        JLabel welcome = new JLabel(
                "Welcome, " + DataStore.currentUser.name + " (Admin)",
                SwingConstants.CENTER);

        welcome.setFont(HEADING_FONT);
        welcome.setForeground(DARK_GREEN);

        GridBagConstraints gbc = position(0, 0);
        gbc.gridwidth = 2;
        gbc.insets = new Insets(10, 10, 25, 10);

        form(card).add(welcome, gbc);

        // ---------- Buttons ----------

        JButton neighborhoodButton =
                createMenuButton("Manage Neighborhoods");

        JButton manageGroupsButton =
                createMenuButton("Manage Groups");

        JButton viewGroupsButton =
                createMenuButton("View Groups");

        JButton assignLeaderButton =
                createMenuButton("Assign Group Leader");

        JButton addActivityButton =
                createMenuButton("Add New Activity Type");

        JButton logoutButton =
                createLightButton("Logout");

        // ---------- Menu Layout ----------

        JPanel menu = new JPanel(
                new GridLayout(3, 2, 15, 15));

        menu.setOpaque(false);

        menu.add(neighborhoodButton);
        menu.add(manageGroupsButton);
        menu.add(viewGroupsButton);
        menu.add(assignLeaderButton);
        menu.add(addActivityButton);
        menu.add(logoutButton);

        gbc = position(0, 1);
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(15, 20, 20, 20);

        form(card).add(menu, gbc);

        contentPanel.add(card);

        // ---------- Actions ----------

        neighborhoodButton.addActionListener(e ->
                openScreen(new ManageNeighborhoods()));

        manageGroupsButton.addActionListener(e ->
                openScreen(new ManageGroups()));

        viewGroupsButton.addActionListener(e ->
                openScreen(new ViewGroupsScreen()));

        assignLeaderButton.addActionListener(e -> {

            AssignGroupLeaderView screen =
                    new AssignGroupLeaderView();

            openScreen(screen);
        });

        // Open Add New Activity Type directly
        addActivityButton.addActionListener(e ->
                openScreen(new AddActivityType()));

        logoutButton.addActionListener(e -> logout());
    }

    // ---------- Open Child Screen ----------

    private void openScreen(BaseScreen screen) {

        openChild(screen);
        screen.setVisible(true);
    }

    // ---------- Logout ----------

    private void logout() {

        if (confirm("Do you want to log out?")) {

            DataStore.currentUser = null;

            new Login().setVisible(true);

            dispose();
        }
    }

    // ---------- Main ----------

    public static void main(String[] args) {

        SwingUtilities.invokeLater(
                () -> new AdminDashboard().setVisible(true));
    }
}