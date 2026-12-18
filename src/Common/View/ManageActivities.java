package Common.View;

import Asma.View.AddActivity;
import Mahnoor.View.ScheduleActivityView;
import Mahnoor.View.RecordActivityResultView;

import javax.swing.*;
import java.awt.*;

public class ManageActivities extends BaseScreen {

    public ManageActivities() {

        super("Manage Activities");

        // ---------- Main Card ----------
        JPanel card = createCard("Manage Environmental Activities");

        // ---------- Activity Buttons ----------
        JButton addActivityButton = createMenuButton("Add Environmental Activity");

        JButton scheduleActivityButton = createMenuButton("Schedule New Activity");

        JButton recordResultButton = createMenuButton("Record Activity Result");

        // ---------- Back to Home Button ----------
        JButton backButton = createMenuButton("Back to Home");

        // ---------- Button Panel ----------
        JPanel menuPanel = new JPanel(
                new GridLayout(4, 1, 15, 15));

        menuPanel.setOpaque(false);

        menuPanel.add(addActivityButton);
        menuPanel.add(scheduleActivityButton);
        menuPanel.add(recordResultButton);
        menuPanel.add(backButton);

        // Add buttons to card
        GridBagConstraints gbc = position(0, 0);

        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(20, 20, 20, 20);

        form(card).add(menuPanel, gbc);

        // Add card to screen
        contentPanel.add(card);

        // ---------- Button Actions ----------

        // Add Environmental Activity
        addActivityButton.addActionListener(e -> {

            AddActivity screen = new AddActivity();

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

        backButton.addActionListener(e -> {

            AdminDashboard home = new AdminDashboard();

            home.setVisible(true);

            this.dispose();
        });
    }

    // ---------- Main Method ----------
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> new ManageActivities().setVisible(true));
    }
}