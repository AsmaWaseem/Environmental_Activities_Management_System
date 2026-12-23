package Mahnoor;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.FontUIResource;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// MainFrame class creates the Schedule New Activity window
public class MainFrame extends JFrame {

    // ---------- 1. STYLE AND CONSTANTS ----------

    private static final Color FIELD_BG = new Color(245, 246, 250);
    private static final Color FIELD_BORDER = new Color(220, 224, 232);
    private static final Color SUBMIT_BG = new Color(38, 100, 150);
    private static final Color CANCEL_BG = new Color(220, 224, 230);

    private static final Font LABEL_FONT = new Font("Arial", Font.BOLD, 14);
    private static final Font FIELD_FONT = new Font("Arial", Font.PLAIN, 14);

    private static final DateTimeFormatter DISPLAY_DATE_FMT =
            DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private static final String NAME_REGEX = "^[A-Za-z0-9 ]{3,50}$";
    private static final int MAX_DESCRIPTION = 200;

    // Dropdown placeholders
    private static final String SELECT_TYPE = "-- Select Type --";
    private static final String SELECT_LOCATION = "-- Select Location --";
    private static final String HOUR_PLACEHOLDER = "HH";
    private static final String MINUTE_PLACEHOLDER = "MM";

    // Activity types
    private static final String[] TYPES = {
            SELECT_TYPE,
            "Tree Plantation", "Clean-up Drive",
            "Awareness Campaign", "Recycling Drive"
    };

    // Activity locations
    private static final String[] LOCATIONS = {
            SELECT_LOCATION,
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

    private static final String[] HOURS =
            numberList(HOUR_PLACEHOLDER, 24);

    private static final String[] MINUTES =
            numberList(MINUTE_PLACEHOLDER, 60);

    // Automatically generated Activity ID
    private static int nextActivityId = 100;


    // ---------- 2. VARIABLES AND COMPONENTS ----------

    private LocalDate selectedDate = null;

    // Text fields
    private final JTextField activityIdField = new JTextField();
    private final JTextField nameField = new JTextField();
    private final JTextField dateField = new JTextField();

    // Dropdowns
    private final JComboBox<String> typeBox = new JComboBox<>(TYPES);
    private final JComboBox<String> locationBox = new JComboBox<>(LOCATIONS);
    private final JComboBox<String> hourBox =
            new JComboBox<>(HOURS);
    private final JComboBox<String> minuteBox =
            new JComboBox<>(MINUTES);

    // Other components
    private final JButton calendarButton = new JButton("Calendar");
    private final JTextArea descriptionArea = new JTextArea(3, 20);

    // Form buttons
    private final JButton submitButton = new JButton("Submit");
    private final JButton cancelButton = new JButton("Cancel");


    // ---------- 3. CONSTRUCTOR ----------

    public MainFrame() {

        // Apply message box styling
        applyDialogStyle();


        // ---------- 4. WINDOW SETTINGS ----------

        setTitle("Schedule New Activity");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Color.WHITE);


        // ---------- 5. CREATE MAIN PANEL ----------

        // Heading
        JLabel heading = new JLabel(
                "Schedule New Activity", SwingConstants.CENTER);

        heading.setFont(new Font("Arial", Font.BOLD, 26));
        heading.setForeground(new Color(40, 70, 100));
        heading.setOpaque(true);
        heading.setBackground(Color.WHITE);
        heading.setBorder(new EmptyBorder(25, 0, 10, 0));

        add(heading, BorderLayout.NORTH);


        // Main form panel
        JPanel formPanel = new JPanel(new GridBagLayout());

        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(new EmptyBorder(5, 100, 5, 100));


        // ---------- 6. PREPARE AND STYLE COMPONENTS ----------

        // Activity ID is generated automatically
        activityIdField.setText(String.valueOf(nextActivityId));
        activityIdField.setEditable(false);

        // Description text area
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);

        JScrollPane descriptionScroll =
                new JScrollPane(descriptionArea);

        descriptionScroll.setBorder(new LineBorder(FIELD_BORDER));

        // Style text fields
        styleField(activityIdField);
        styleField(nameField);
        styleField(dateField);

        // Style dropdowns
        styleCombo(typeBox);
        styleCombo(locationBox);
        styleCombo(hourBox);
        styleCombo(minuteBox);

        hourBox.setMaximumRowCount(8);
        minuteBox.setMaximumRowCount(8);

        // Style description
        descriptionArea.setFont(FIELD_FONT);
        descriptionArea.setBackground(FIELD_BG);
        descriptionArea.setBorder(new EmptyBorder(4, 8, 4, 8));


        // Date field and Calendar button
        dateField.setEditable(false);
        dateField.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        dateField.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                openCalendar();
            }
        });

        calendarButton.setFont(new Font("Arial", Font.BOLD, 13));
        calendarButton.setBackground(CANCEL_BG);
        calendarButton.setForeground(new Color(40, 40, 40));
        calendarButton.setOpaque(true);
        calendarButton.setFocusPainted(false);
        calendarButton.setPreferredSize(new Dimension(95, 34));

        calendarButton.addActionListener(e -> openCalendar());

        JPanel datePanel = new JPanel(new BorderLayout(8, 0));
        datePanel.setBackground(Color.WHITE);
        datePanel.add(dateField, BorderLayout.CENTER);
        datePanel.add(calendarButton, BorderLayout.EAST);


        // Time panel
        JLabel colon = new JLabel(":", SwingConstants.CENTER);
        colon.setFont(new Font("Arial", Font.BOLD, 16));

        JPanel timePanel = new JPanel(new GridBagLayout());
        timePanel.setBackground(Color.WHITE);

        GridBagConstraints tc = new GridBagConstraints();

        tc.fill = GridBagConstraints.HORIZONTAL;
        tc.gridx = 0;
        tc.weightx = 1;
        timePanel.add(hourBox, tc);

        tc.gridx = 1;
        tc.weightx = 0;
        tc.insets = new Insets(0, 8, 0, 8);
        timePanel.add(colon, tc);

        tc.gridx = 2;
        tc.weightx = 1;
        tc.insets = new Insets(0, 0, 0, 0);
        timePanel.add(minuteBox, tc);


        // ---------- 7. ADD COMPONENTS TO MAIN PANEL ----------

        // Each row contains a label and its input component

        addRow(formPanel, 0, "Activity ID:", activityIdField);
        addRow(formPanel, 1, "Activity Name:", nameField);
        addRow(formPanel, 2, "Activity Type:", typeBox);
        addRow(formPanel, 3, "Location:", locationBox);
        addRow(formPanel, 4, "Date:", datePanel);
        addRow(formPanel, 5, "Time (24-hour):", timePanel);
        addRow(formPanel, 6, "Description:", descriptionScroll);

        // Add form panel to the center of window
        add(formPanel, BorderLayout.CENTER);


        // ---------- 8. CREATE AND ADD BUTTONS ----------

        submitButton.setFont(new Font("Arial", Font.BOLD, 14));
        cancelButton.setFont(new Font("Arial", Font.BOLD, 14));

        styleButton(submitButton, SUBMIT_BG, Color.WHITE);
        styleButton(cancelButton, CANCEL_BG, new Color(40, 40, 40));

        JPanel buttonPanel =
                new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 15));

        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(new EmptyBorder(0, 0, 20, 0));

        buttonPanel.add(submitButton);
        buttonPanel.add(cancelButton);

        add(buttonPanel, BorderLayout.SOUTH);


        // ---------- 9. BUTTON ACTIONS AND VALIDATION ----------

        submitButton.addActionListener(e -> onSubmit());

        cancelButton.addActionListener(e -> dispose());

        getRootPane().setDefaultButton(submitButton);


        // ---------- 10. DISPLAY WINDOW ----------

        setVisible(true);
    }


    // ---------- CALENDAR FUNCTION ----------

    private void openCalendar() {

        CalendarDialog dialog =
                new CalendarDialog(this, selectedDate);

        dialog.setVisible(true);

        LocalDate picked = dialog.getSelectedDate();

        if (picked != null) {
            selectedDate = picked;
            dateField.setText(picked.format(DISPLAY_DATE_FMT));
        }
    }


    // ---------- SUBMIT AND VALIDATION FUNCTION ----------

    private void onSubmit() {

        String name = nameField.getText().trim();
        String type = (String) typeBox.getSelectedItem();
        String location = (String) locationBox.getSelectedItem();
        String hour = (String) hourBox.getSelectedItem();
        String minute = (String) minuteBox.getSelectedItem();

        String description = descriptionArea.getText().trim();

        boolean timeMissing =
                HOUR_PLACEHOLDER.equals(hour)
                || MINUTE_PLACEHOLDER.equals(minute);


        // 1. Check missing fields

        List<String> missing = new ArrayList<>();

        if (name.isEmpty()) missing.add("Activity Name");
        if (SELECT_TYPE.equals(type)) missing.add("Activity Type");
        if (SELECT_LOCATION.equals(location)) missing.add("Location");
        if (selectedDate == null) missing.add("Date");
        if (timeMissing) missing.add("Time");

        if (!missing.isEmpty()) {

            showMessage(
                    "Please fill in the required field(s):\n- "
                    + String.join("\n- ", missing));

            if (name.isEmpty()) nameField.requestFocus();
            else if (SELECT_TYPE.equals(type)) typeBox.requestFocus();
            else if (SELECT_LOCATION.equals(location)) locationBox.requestFocus();
            else if (selectedDate == null) calendarButton.requestFocus();
            else hourBox.requestFocus();

            return;
        }


        // 2. Check invalid details

        List<String> errors = new ArrayList<>();

        LocalTime time = LocalTime.of(
                Integer.parseInt(hour),
                Integer.parseInt(minute));

        if (!name.matches(NAME_REGEX)) {
            errors.add(
                    "Activity Name must be 3-50 characters "
                    + "(letters, digits, spaces only).");
        }

        if (selectedDate.isBefore(LocalDate.now())) {
            errors.add("Date cannot be in the past.");
        } else if (LocalDateTime.of(selectedDate, time)
                .isBefore(LocalDateTime.now())) {

            errors.add("The selected time has already passed today.");
        }

        if (description.length() > MAX_DESCRIPTION) {
            errors.add(
                    "Description cannot exceed "
                    + MAX_DESCRIPTION + " characters.");
        }

        if (!errors.isEmpty()) {

            showMessage(
                    "Invalid details:\n- "
                    + String.join("\n- ", errors));

            return;
        }


        // 3. Successful submission

        int id = nextActivityId;

        scheduleActivity(
                id, name, type, selectedDate,
                time, location, description);

        notifyGroupMembers(id, name);

        nextActivityId++;

        showMessage(
                "Activity scheduled successfully.\n"
                + "Group members have been notified.");

        dispose();
    }


    // ---------- SCHEDULE ACTIVITY FUNCTION ----------

    private void scheduleActivity(
            int id, String name, String type,
            LocalDate date, LocalTime time,
            String location, String description) {

        System.out.printf(
                "Scheduled [%d] %s | %s | %s %s | %s | %s%n",
                id, name, type, date, time, location, description);
    }


    // ---------- NOTIFICATION FUNCTION ----------

    private void notifyGroupMembers(int id, String name) {

        System.out.println(
                "Notification sent to group members: new activity \""
                + name + "\"");
    }


    // ---------- MESSAGE BOX FUNCTIONS ----------

    private void applyDialogStyle() {

        Font boldFont = new FontUIResource(
                new Font("Arial", Font.BOLD, 14));

        UIManager.put("OptionPane.messageFont", boldFont);
        UIManager.put("OptionPane.buttonFont", boldFont);
        UIManager.put(
                "OptionPane.messageForeground",
                new Color(51, 51, 51));
    }


    private void showMessage(String message) {

        JOptionPane.showMessageDialog(this, message);
    }


    // ---------- CALENDAR DIALOG CLASS ----------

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


        // Calendar constructor

        CalendarDialog(Frame owner, LocalDate current) {

            super(owner, "Select Date", true);

            this.selected = current;

            this.shown = YearMonth.from(
                    current != null ? current : today);

            setSize(340, 360);
            setResizable(false);
            setLocationRelativeTo(owner);
            setLayout(new BorderLayout());

            getContentPane().setBackground(Color.WHITE);


            // Calendar heading

            monthLabel.setFont(
                    new Font("Arial", Font.BOLD, 16));

            monthLabel.setForeground(new Color(40, 70, 100));

            styleNavButton(prevButton);
            styleNavButton(nextButton);


            // Previous and next month actions

            prevButton.addActionListener(e -> {
                shown = shown.minusMonths(1);
                refresh();
            });

            nextButton.addActionListener(e -> {
                shown = shown.plusMonths(1);
                refresh();
            });


            // Calendar header panel

            JPanel header = new JPanel(new BorderLayout());

            header.setBackground(Color.WHITE);
            header.setBorder(new EmptyBorder(12, 12, 6, 12));

            header.add(prevButton, BorderLayout.WEST);
            header.add(monthLabel, BorderLayout.CENTER);
            header.add(nextButton, BorderLayout.EAST);

            add(header, BorderLayout.NORTH);


            // Days panel

            daysPanel.setBackground(Color.WHITE);
            daysPanel.setBorder(new EmptyBorder(6, 12, 12, 12));

            add(daysPanel, BorderLayout.CENTER);

            refresh();
        }


        // Return selected date

        LocalDate getSelectedDate() {

            return result;
        }


        // Refresh calendar

        private void refresh() {

            monthLabel.setText(
                    shown.getMonth().getDisplayName(
                            TextStyle.FULL, Locale.ENGLISH)
                    + " " + shown.getYear());

            prevButton.setEnabled(
                    shown.isAfter(YearMonth.from(today)));

            daysPanel.removeAll();


            // Weekday names

            String[] names = {
                    "Mon", "Tue", "Wed", "Thu",
                    "Fri", "Sat", "Sun"
            };

            for (String n : names) {

                JLabel l = new JLabel(n, SwingConstants.CENTER);

                l.setFont(new Font("Arial", Font.BOLD, 12));
                l.setForeground(new Color(90, 90, 90));

                daysPanel.add(l);
            }


            // Empty spaces before first day

            int blanks =
                    shown.atDay(1).getDayOfWeek().getValue() - 1;

            for (int i = 0; i < blanks; i++) {
                daysPanel.add(new JLabel(""));
            }


            // Create date buttons

            for (int d = 1; d <= shown.lengthOfMonth(); d++) {

                final LocalDate date = shown.atDay(d);

                JButton b = new JButton(String.valueOf(d));

                b.setFont(new Font("Arial", Font.PLAIN, 13));
                b.setFocusPainted(false);
                b.setMargin(new Insets(0, 0, 0, 0));
                b.setOpaque(true);

                b.setBackground(FIELD_BG);
                b.setForeground(new Color(40, 40, 40));
                b.setBorder(new LineBorder(FIELD_BORDER));


                // Disable past dates

                if (date.isBefore(today)) {

                    b.setEnabled(false);
                    b.setBackground(Color.WHITE);
                    b.setBorder(new LineBorder(Color.WHITE));

                } else {

                    if (date.equals(today)) {
                        b.setBorder(new LineBorder(SUBMIT_BG, 2));
                    }

                    if (date.equals(selected)) {
                        b.setBackground(SUBMIT_BG);
                        b.setForeground(Color.WHITE);
                    }

                    // Select date

                    b.addActionListener(e -> {
                        result = date;
                        dispose();
                    });
                }

                daysPanel.add(b);
            }

            daysPanel.revalidate();
            daysPanel.repaint();
        }


        // Style calendar navigation buttons

        private void styleNavButton(JButton b) {

            b.setFont(new Font("Arial", Font.BOLD, 14));
            b.setBackground(CANCEL_BG);
            b.setForeground(new Color(40, 40, 40));

            b.setOpaque(true);
            b.setFocusPainted(false);

            b.setPreferredSize(new Dimension(42, 30));
        }
    }


    // ---------- UI HELPER FUNCTIONS ----------

    // Generate hour and minute dropdown values

    private static String[] numberList(
            String placeholder, int count) {

        String[] items = new String[count + 1];

        items[0] = placeholder;

        for (int i = 0; i < count; i++) {
            items[i + 1] = String.format("%02d", i);
        }

        return items;
    }


    // Add label and field to a particular row

    private void addRow(
            JPanel panel, int row,
            String labelText, JComponent field) {

        JLabel label = new JLabel(labelText);

        label.setFont(LABEL_FONT);
        label.setForeground(new Color(40, 40, 40));

        GridBagConstraints c = new GridBagConstraints();

        c.gridy = row;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0;
        c.weightx = 0.4;
        c.insets = new Insets(7, 0, 7, 10);

        panel.add(label, c);

        c.gridx = 1;
        c.weightx = 0.6;
        c.insets = new Insets(7, 0, 7, 0);

        if (field instanceof JScrollPane) {
            c.ipady = 25;
        }

        panel.add(field, c);
    }


    // Style text fields

    private void styleField(JTextField field) {

        field.setFont(FIELD_FONT);
        field.setBackground(FIELD_BG);

        field.setPreferredSize(new Dimension(150, 34));

        field.setBorder(
                new CompoundBorder(
                        new LineBorder(FIELD_BORDER),
                        new EmptyBorder(2, 8, 2, 8)));
    }


    // Style dropdowns

    private void styleCombo(JComboBox<String> box) {

        box.setFont(FIELD_FONT);
        box.setBackground(FIELD_BG);

        box.setPreferredSize(new Dimension(100, 34));
        box.setMaximumRowCount(10);
    }


    // Style buttons

    private void styleButton(
            JButton button, Color bg, Color fg) {

        button.setBackground(bg);
        button.setForeground(fg);

        button.setOpaque(true);
        button.setFocusPainted(false);

        button.setPreferredSize(new Dimension(130, 42));
    }
}
