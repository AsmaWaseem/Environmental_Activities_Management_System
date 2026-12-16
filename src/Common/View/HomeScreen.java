
package Common.View;

import Asma.DataStore;
import Asma.View.AddActivity;
import Asma.View.CreateGroup;
import Asma.View.ManageNeighborhoods;

import Saira.View.ViewGroupsScreen;
import Saira.View.JoinGroupScreen;
import Saira.View.ViewActivitiesScreen;

import Mahnoor.View.ScheduleActivityView;
import Mahnoor.View.RecordActivityResultView;

import javax.swing.*;
import java.awt.*;

public class HomeScreen extends BaseScreen {

    public HomeScreen() {

        super("Home");

        // ---------- Current User ----------
        DataStore.User user = DataStore.currentUser;

        // Check whether a user is logged in
        if (user == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please log in first.",
                    "Login Required",
                    JOptionPane.WARNING_MESSAGE
            );

            new Login().setVisible(true);
            dispose();
            return;
        }

        // ---------- Welcome Card ----------
        JPanel card = createCard("Welcome, " + user.name);

        JLabel roleLabel = new JLabel(
                "Logged in as " + user.role + "   |   ID: " + user.id,
                SwingConstants.CENTER
        );

        roleLabel.setFont(FIELD_FONT);
        roleLabel.setForeground(MEDIUM_GREEN);

        GridBagConstraints gbc = position(0, 0);
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 10, 25, 10);

        form(card).add(roleLabel, gbc);

        // ---------- Create Buttons ----------
        JButton activityButton =
                createMenuButton("Add Environmental Activity");

        JButton groupButton =
                createMenuButton("Create Group");

        JButton neighborhoodButton =
                createMenuButton("Manage Neighborhoods");

        JButton viewGroupsButton =
                createMenuButton("View Neighborhoods and Groups");

        JButton joinGroupButton =
                createMenuButton("Join Group");

        JButton viewActivitiesButton =
                createMenuButton("View Environmental Activities");
        JButton scheduleActivityButton =
                createMenuButton("Schedule New Activity");

        JButton recordResultButton =
                createMenuButton("Record Activity Result");

        JButton logoutButton =
                createMenuButton("Logout");

        logoutButton.setBackground(new Color(200, 230, 201));
        logoutButton.setForeground(DARK_GREEN);

        // ---------- Two Column Menu ----------
        JPanel menuPanel = new JPanel(new GridLayout(3, 3, 20, 20));
        menuPanel.setOpaque(false);

        menuPanel.add(activityButton);
        menuPanel.add(groupButton);

        menuPanel.add(neighborhoodButton);
        menuPanel.add(viewGroupsButton);

        menuPanel.add(joinGroupButton);
        menuPanel.add(viewActivitiesButton);
        menuPanel.add(scheduleActivityButton);
        menuPanel.add(recordResultButton);
        // Add menu to card
        gbc = position(0, 1);
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(20, 20, 20, 20);

        form(card).add(menuPanel, gbc);

        // ---------- Logout Button ----------
        gbc = position(0, 2);
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 20, 20, 20);

        form(card).add(logoutButton, gbc);

        contentPanel.add(card);

        // ---------- Button Actions ----------

        // Add Environmental Activity
        activityButton.addActionListener(e -> {
            AddActivity screen = new AddActivity();
            openChild(screen);
            screen.setVisible(true);
        });

        // Create Group
        groupButton.addActionListener(e -> {
            CreateGroup screen = new CreateGroup();
            openChild(screen);
            screen.setVisible(true);
        });

        // Manage Neighborhoods
        neighborhoodButton.addActionListener(e -> {
            ManageNeighborhoods screen = new ManageNeighborhoods();
            openChild(screen);
            screen.setVisible(true);
        });

        // View Neighborhoods and Groups
        viewGroupsButton.addActionListener(e -> {
            ViewGroupsScreen screen = new ViewGroupsScreen();
            openChild(screen);
            screen.setVisible(true);
        });

        // Join Group
        joinGroupButton.addActionListener(e -> {
            JoinGroupScreen screen = new JoinGroupScreen();
            openChild(screen);
            screen.setVisible(true);
        });

        // View Environmental Activities
        viewActivitiesButton.addActionListener(e -> {
            ViewActivitiesScreen screen = new ViewActivitiesScreen();
            openChild(screen);
            screen.setVisible(true);
        });
                // Schedule New Activity
        scheduleActivityButton.addActionListener(e -> {
            ScheduleActivityView screen = new ScheduleActivityView();
            openChild(screen);
            screen.setVisible(true);
        });

        // Record Activity Result
        recordResultButton.addActionListener(e -> {
            RecordActivityResultView screen = new RecordActivityResultView();
            openChild(screen);
            screen.setVisible(true);
        });

        // Logout
        logoutButton.addActionListener(e -> {

            if (confirm("Do you want to log out?")) {

                DataStore.currentUser = null;

                new Login().setVisible(true);

                dispose();
            }
        });
    }

    // ---------- Main Method ----------
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() ->
                new HomeScreen().setVisible(true)
        );
    }
}
