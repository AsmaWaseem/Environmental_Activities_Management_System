
package Mahnoor.View;

import Common.View.BaseScreen;
import Mahnoor.Controller.MahnoorController;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.YearMonth;
// import java.time.LocalDateTime;
// import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Locale;

public class ScheduleActivityView extends BaseScreen {

    private static final String[] TYPES = {
            "-- Select Type --",
            "Tree Plantation",
            "Clean-up Drive",
            "Awareness Campaign",
            "Recycling Drive"
    };

    private static final String[] LOCATIONS = {
            "-- Select Location --",
            "Blue Area (Islamabad)", "F-6 (Islamabad)",
            "F-7 (Islamabad)", "F-8 (Islamabad)",
            "F-10 (Islamabad)", "G-6 (Islamabad)",
            "G-9 (Islamabad)", "G-10 (Islamabad)",
            "G-11 (Islamabad)", "H-8 (Islamabad)",
            "I-8 (Islamabad)", "I-10 (Islamabad)",
            "E-11 (Islamabad)", "Bahria Town (Islamabad)",
            "DHA (Islamabad)", "Gulberg Greens (Islamabad)",
            "Bani Gala (Islamabad)", "Saidpur Village (Islamabad)",
            "Saddar (Rawalpindi)", "Committee Chowk (Rawalpindi)",
            "Raja Bazaar (Rawalpindi)", "Satellite Town (Rawalpindi)",
            "Chaklala Scheme III (Rawalpindi)",
            "Westridge (Rawalpindi)", "Gulzar-e-Quaid (Rawalpindi)",
            "Murree Road (Rawalpindi)", "Peshawar Road (Rawalpindi)",
            "Adiala Road (Rawalpindi)", "Bahria Town (Rawalpindi)",
            "DHA (Rawalpindi)"
    };

    private static final String[] HOURS = createTimeList("HH", 24);
    private static final String[] MINUTES = createTimeList("MM", 60);

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-yyyy");

    // Controller
    private final MahnoorController controller;

    // Selected calendar date
    private LocalDate selectedDate = null;

    // Form fields
    private JTextField activityIdField;
    private JTextField nameField;
    private JTextField dateField;

    private JComboBox<String> typeBox;
    private JComboBox<String> locationBox;
    private JComboBox<String> hourBox;
    private JComboBox<String> minuteBox;

    private JTextArea descriptionArea;

    private JButton calendarButton;

    public ScheduleActivityView() {

        super("Schedule Activity");

        controller = new MahnoorController();

        JPanel card = createCard("Schedule New Activity");

        // Activity ID
        activityIdField = createReadOnlyField(
                "Generated automatically"
        );

        // Activity Name
        nameField = createTextField("[A-Za-z0-9 ]{0,50}");

        // Activity Type
        typeBox = createComboBox(TYPES);

        // Location
        locationBox = createComboBox(LOCATIONS);

        // Date
        dateField = createReadOnlyField("");

        calendarButton = createLightButton("Calendar");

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

        // Limit description to 200 characters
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
        addRow(card, 0, "Activity ID:", activityIdField);
        addRow(card, 1, "Activity Name:", nameField);
        addRow(card, 2, "Activity Type:", typeBox);
        addRow(card, 3, "Location:", locationBox);
        addRow(card, 4, "Date:", datePanel);
        addRow(card, 5, "Time (24-hour):", timePanel);
        addRow(card, 6, "Description:", descriptionScroll);

        // Buttons
        JButton submitButton = createButton("Submit");
        JButton cancelButton = createLightButton("Cancel");

        addButtons(card, 7, submitButton, cancelButton);

        submitButton.addActionListener(e -> submitActivity());
        cancelButton.addActionListener(e -> dispose());

        contentPanel.add(card);

        setVisible(true);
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

        String name = nameField.getText().trim();

        String type = (String) typeBox.getSelectedItem();

        String location = (String) locationBox.getSelectedItem();

        String hour = (String) hourBox.getSelectedItem();

        String minute = (String) minuteBox.getSelectedItem();

        String description = descriptionArea.getText().trim();

        // Controller validates and schedules activity
        String error = controller.validateAndScheduleActivity(
                name,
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
                + "Group members have been notified."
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

            // Weekday names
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

            // Empty spaces before first day
            int blanks =
                    shown.atDay(1).getDayOfWeek().getValue() - 1;

            for (int i = 0; i < blanks; i++) {
                daysPanel.add(new JLabel(""));
            }

            // Date buttons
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

                // Disable past dates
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

