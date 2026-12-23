
package Common.View;

import Asma.DataStore;

import Saira.View.ViewGroupsScreen;

import Mahnoor.View.ScheduleActivityView;
import Mahnoor.View.RecordActivityResultView;

import javax.swing.*;
import java.awt.*;

public class GroupLeaderDashboard extends BaseScreen {

    public GroupLeaderDashboard() {

        super("Group Leader Dashboard");

        // Check Group Leader access
        if (DataStore.currentUser == null ||
                !"Group Leader".equals(DataStore.currentUser.role)) {

            showError("Access denied. Group Leader login required.");
            dispose();
            return;
        }

        // ---------- Welcome ----------
        JPanel card = createCard("Group Leader Dashboard");

        JLabel welcome = new JLabel(
                "Welcome, " + DataStore.currentUser.name
                        + " (Group Leader)",
                SwingConstants.CENTER
        );

        welcome.setFont(HEADING_FONT);
        welcome.setForeground(DARK_GREEN);

        GridBagConstraints gbc = position(0, 0);
        gbc.gridwidth = 2;
        gbc.insets = new Insets(10, 10, 25, 10);

        form(card).add(welcome, gbc);

        // ---------- Buttons ----------
        JButton viewGroupsButton =
                createMenuButton("View Groups");

        JButton scheduleButton =
                createMenuButton("Schedule Activity");

        JButton recordResultButton =
                createMenuButton("Record Activity Result");

        JButton logoutButton =
                createLightButton("Logout");

        // ---------- Menu Layout ----------
        JPanel menu = new JPanel(
                new GridLayout(2, 2, 15, 15)
        );

        menu.setOpaque(false);

        menu.add(viewGroupsButton);
        menu.add(scheduleButton);
        menu.add(recordResultButton);
        menu.add(logoutButton);

        gbc = position(0, 1);
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(15, 20, 20, 20);

        form(card).add(menu, gbc);

        contentPanel.add(card);

        // ---------- Actions ----------

        viewGroupsButton.addActionListener(e ->
                openScreen(new ViewGroupsScreen()));

        scheduleButton.addActionListener(e ->
                openScreen(new ScheduleActivityView()));

        recordResultButton.addActionListener(e ->
                openScreen(new RecordActivityResultView()));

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

        SwingUtilities.invokeLater(() ->
                new GroupLeaderDashboard().setVisible(true)
        );
    }
}
