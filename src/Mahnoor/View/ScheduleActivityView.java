package Mahnoor.View;

import Asma.Model.NeighborhoodModel;
import Common.View.BaseScreen;
import Mahnoor.Controller.MahnoorController;
import Mahnoor.Model.ScheduleActivityModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

public class ScheduleActivityView extends BaseScreen {

        private static final String[] HOURS = createTimeList("HH", 24);
    private static final String[] MINUTES = createTimeList("MM", 60);

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private final MahnoorController controller;

    private LocalDate selectedDate = null;

    // Form fields
    private JComboBox<ScheduleActivityModel.ActivityOption> activityBox;

    private JTextField dateField;

    private JComboBox<String> typeBox;

    private JComboBox<NeighborhoodModel.Neighborhood> locationBox;

    private JComboBox<String> hourBox;
    private JComboBox<String> minuteBox;

    private JTextArea descriptionArea;

    private JButton calendarButton;

    public ScheduleActivityView() {

        super("Schedule Activity");

        controller = new MahnoorController();

        JPanel card = createCard("Schedule New Activity");

        // Existing activities dropdown
        activityBox = new JComboBox<>();
        activityBox.setMaximumRowCount(8);

        loadActivities();

        // Activity Type
        typeBox = createComboBox(controller.getActivityTypes());

        // Location: load neighborhoods from database
        locationBox = new JComboBox<>();
        locationBox.setMaximumRowCount(8);

        loadNeighborhoods();

        // Date
        dateField = createReadOnlyField("");

        calendarButton = createLightButton("Calendar");
        dateField.setPreferredSize(new Dimension(190, FIELD_SIZE.height));
        calendarButton.setPreferredSize(new Dimension(120, FIELD_SIZE.height));

        JPanel datePanel = new JPanel(new BorderLayout(8, 0));
        
        datePanel.setBackground(Color.WHITE);
        datePanel.add(dateField, BorderLayout.CENTER);
        datePanel.add(calendarButton, BorderLayout.EAST);

        calendarButton.addActionListener(e -> openCalendar());

        // Time
        hourBox = createComboBox(HOURS);
        minuteBox = createComboBox(MINUTES);

        hourBox.setMaximumRowCount(8);
        minuteBox.setMaximumRowCount(8);
        hourBox.setPreferredSize(new Dimension(90, FIELD_SIZE.height));
        minuteBox.setPreferredSize(new Dimension(90, FIELD_SIZE.height));

        JPanel timePanel = new JPanel(new GridLayout(1, 3, 8, 0));
        timePanel.setBackground(Color.WHITE);

        JLabel colon = new JLabel(":", SwingConstants.CENTER);
        colon.setFont(HEADING_FONT);

        timePanel.add(hourBox);
        timePanel.add(colon);
        timePanel.add(minuteBox);

        // Description
        descriptionArea = new JTextArea(3, 20);
        descriptionArea.setFont(FIELD_FONT);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setBackground(Color.WHITE);

        limitInput(descriptionArea, "(?s).{0,200}");

        JScrollPane descriptionScroll =
                new JScrollPane(descriptionArea);

        descriptionScroll.setPreferredSize(
                new Dimension(FIELD_SIZE.width, 85)
        );

        descriptionScroll.setBorder(
                BorderFactory.createLineBorder(LEAF_GREEN)
        );

        // Add rows
        addRow(card, 0, "Select Activity:", activityBox);
        addRow(card, 1, "Activity Type:", typeBox);
        addRow(card, 2, "Location:", locationBox);
        addRow(card, 3, "Date:", datePanel);
        addRow(card, 4, "Time (24-hour):", timePanel);
        addRow(card, 5, "Description:", descriptionScroll);

        // Buttons
        JButton submitButton = createButton("Submit");
        JButton cancelButton = createLightButton("Cancel");

        addButtons(card, 6, submitButton, cancelButton);

        submitButton.addActionListener(e -> submitActivity());
        cancelButton.addActionListener(e -> dispose());

        contentPanel.add(card);

        setVisible(true);
    }

    // Fetches existing activities from the database.
    private void loadActivities() {

        activityBox.removeAllItems();

        activityBox.addItem(
                new ScheduleActivityModel.ActivityOption(
                        0, "-- Select Activity --"
                )
        );

        try {

            List<ScheduleActivityModel.ActivityOption> activities =
                    controller.getAvailableActivities();

            for (ScheduleActivityModel.ActivityOption activity : activities) {
                activityBox.addItem(activity);
            }

            if (activities.isEmpty()) {
                showError(
                        "No activities found. Please add an activity first."
                );
            }

        } catch (SQLException ex) {

            ex.printStackTrace();

            showError(
                    "Could not load activities from the database.\n"
                    + ex.getMessage()
            );
        }
    }

    // Fetches neighborhoods from the database.
    private void loadNeighborhoods() {

        locationBox.removeAllItems();

        // Placeholder item
        locationBox.addItem(
                new NeighborhoodModel.Neighborhood(
                        0,
                        "-- Select Neighborhood --",
                        ""
                )
        );

        try {

            List<NeighborhoodModel.Neighborhood> neighborhoods =
                    controller.getAvailableNeighborhoods();

            for (NeighborhoodModel.Neighborhood neighborhood : neighborhoods) {
                locationBox.addItem(neighborhood);
            }

            if (neighborhoods.isEmpty()) {
                showError(
                        "No neighborhoods found. Please add a neighborhood first."
                );
            }

        } catch (RuntimeException ex) {

            ex.printStackTrace();

            showError(
                    "Could not load neighborhoods from the database.\n"
                    + ex.getMessage()
            );
        }
    }

    // Opens calendar
    private void openCalendar() {

        CalendarDialog dialog =
                new CalendarDialog(this, selectedDate);

        dialog.setVisible(true);

        LocalDate picked = dialog.getSelectedDate();

        if (picked != null) {
            selectedDate = picked;
            dateField.setText(picked.format(DATE_FORMAT));
        }
    }

    // Handles activity submission
    private void submitActivity() {

        ScheduleActivityModel.ActivityOption selectedActivity =
                (ScheduleActivityModel.ActivityOption)
                        activityBox.getSelectedItem();

        String type = (String) typeBox.getSelectedItem();

        NeighborhoodModel.Neighborhood selectedNeighborhood =
                (NeighborhoodModel.Neighborhood)
                        locationBox.getSelectedItem();

        // Do not accept the placeholder as a valid location.
        String location = null;

        if (selectedNeighborhood != null
                && selectedNeighborhood.getId() > 0) {

            location = selectedNeighborhood.getName();
        }

        String hour = (String) hourBox.getSelectedItem();

        String minute = (String) minuteBox.getSelectedItem();

        String description = descriptionArea.getText().trim();

        String error = controller.validateAndScheduleActivity(
                selectedActivity,
                type,
                location,
                selectedDate,
                hour,
                minute,
                description
        );

        if (error != null) {
            showError(error);
            return;
        }

        showSuccess(
                "Activity scheduled successfully!\n"
                + "Selected Activity ID: "
                + selectedActivity.getActivityId()
                + "\nGroup members have been notified."
        );

        dispose();
    }

    // Generates hour and minute dropdown values
    private static String[] createTimeList(
            String placeholder, int count) {

        String[] items = new String[count + 1];

        items[0] = placeholder;

        for (int i = 0; i < count; i++) {
            items[i + 1] = String.format("%02d", i);
        }

        return items;
    }

    // ================= CALENDAR DIALOG =================

    private static class CalendarDialog extends JDialog {

        private final LocalDate today = LocalDate.now();

        private YearMonth shown;

        private final LocalDate selected;

        private LocalDate result = null;

        private final JLabel monthLabel =
                new JLabel("", SwingConstants.CENTER);

        private final JButton prevButton = new JButton("<");
        private final JButton nextButton = new JButton(">");

        private final JPanel daysPanel =
                new JPanel(new GridLayout(0, 7, 5, 5));

        CalendarDialog(Frame owner, LocalDate current) {

            super(owner, "Select Date", true);

            selected = current;

            shown = YearMonth.from(
                    current != null ? current : today
            );

            setSize(340, 360);
            setResizable(false);
            setLocationRelativeTo(owner);
            setLayout(new BorderLayout());

            getContentPane().setBackground(Color.WHITE);

            monthLabel.setFont(
                    new Font("Arial", Font.BOLD, 16)
            );

            monthLabel.setForeground(DARK_GREEN);

            styleNavButton(prevButton);
            styleNavButton(nextButton);

            prevButton.addActionListener(e -> {
                shown = shown.minusMonths(1);
                refresh();
            });

            nextButton.addActionListener(e -> {
                shown = shown.plusMonths(1);
                refresh();
            });

            JPanel header = new JPanel(new BorderLayout());

            header.setBackground(Color.WHITE);
            header.setBorder(
                    new EmptyBorder(12, 12, 6, 12)
            );

            header.add(prevButton, BorderLayout.WEST);
            header.add(monthLabel, BorderLayout.CENTER);
            header.add(nextButton, BorderLayout.EAST);

            add(header, BorderLayout.NORTH);

            daysPanel.setBackground(Color.WHITE);
            daysPanel.setBorder(
                    new EmptyBorder(6, 12, 12, 12)
            );

            add(daysPanel, BorderLayout.CENTER);

            refresh();
        }

        LocalDate getSelectedDate() {
            return result;
        }

        // Refreshes calendar
        private void refresh() {

            monthLabel.setText(
                    shown.getMonth().getDisplayName(
                            TextStyle.FULL, Locale.ENGLISH
                    ) + " " + shown.getYear()
            );

            prevButton.setEnabled(
                    shown.isAfter(YearMonth.from(today))
            );

            daysPanel.removeAll();

            String[] names = {
                    "Mon", "Tue", "Wed", "Thu",
                    "Fri", "Sat", "Sun"
            };

            for (String name : names) {

                JLabel label = new JLabel(
                        name, SwingConstants.CENTER
                );

                label.setFont(
                        new Font("Arial", Font.BOLD, 12)
                );

                daysPanel.add(label);
            }

            int blanks =
                    shown.atDay(1).getDayOfWeek().getValue() - 1;

            for (int i = 0; i < blanks; i++) {
                daysPanel.add(new JLabel(""));
            }

            for (int d = 1; d <= shown.lengthOfMonth(); d++) {

                final LocalDate date = shown.atDay(d);

                JButton button = new JButton(
                        String.valueOf(d)
                );

                button.setFont(FIELD_FONT);
                button.setFocusPainted(false);
                button.setMargin(new Insets(0, 0, 0, 0));
                button.setOpaque(true);

                button.setBackground(LIGHT_GREEN);
                button.setBorder(
                        new LineBorder(LEAF_GREEN)
                );

                if (date.isBefore(today)) {

                    button.setEnabled(false);
                    button.setBackground(Color.WHITE);

                } else {

                    if (date.equals(today)) {
                        button.setBorder(
                                new LineBorder(MEDIUM_GREEN, 2)
                        );
                    }

                    if (date.equals(selected)) {
                        button.setBackground(MEDIUM_GREEN);
                        button.setForeground(Color.WHITE);
                    }

                    button.addActionListener(e -> {
                        result = date;
                        dispose();
                    });
                }

                daysPanel.add(button);
            }

            daysPanel.revalidate();
            daysPanel.repaint();
        }

        private void styleNavButton(JButton button) {

            button.setFont(
                    new Font("Arial", Font.BOLD, 14)
            );

            button.setBackground(LIGHT_GREEN);
            button.setForeground(DARK_GREEN);
            button.setOpaque(true);
            button.setFocusPainted(false);

            button.setPreferredSize(
                    new Dimension(42, 30)
            );
        }
    }

    // Runs this screen independently
    public static void main(String[] args) {

        SwingUtilities.invokeLater(
                () -> new ScheduleActivityView()
        );
    }
}