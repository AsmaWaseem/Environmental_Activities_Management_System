package Mahnoor;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.FontUIResource;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class RecordActivityResult extends JFrame {

    // ---------- Same style as MainFrame ----------
    private static final Color FIELD_BG = new Color(245, 246, 250);
    private static final Color FIELD_BORDER = new Color(220, 224, 232);
    private static final Color SUBMIT_BG = new Color(38, 100, 150);
    private static final Color CANCEL_BG = new Color(220, 224, 230);
    private static final Font LABEL_FONT = new Font("Arial", Font.BOLD, 14);
    private static final Font FIELD_FONT = new Font("Arial", Font.PLAIN, 14);

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private static final String SELECT_ACTIVITY = "-- Select Activity --";

    // Sample activities due for recording; replace with activities loaded from your database.
    private static final String[] ACTIVITIES = {
            SELECT_ACTIVITY,
            "ACT-100 | Tree Plantation Drive",
            "ACT-101 | Clean-up Drive",
            "ACT-102 | Recycling Awareness Campaign"
    };

    private final JComboBox<String> activityBox = new JComboBox<>(ACTIVITIES);
    private final JTextField completionDateField = new JTextField();
    private final JTextArea summaryArea = new JTextArea(5, 20);

    private final JButton submitButton = new JButton("Submit Result");
    private final JButton cancelButton = new JButton("Cancel");

    public RecordActivityResult() {
        applyDialogStyle();

        setTitle("Record Activity Result");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Color.WHITE);

        // ----- Heading -----
        JLabel heading = new JLabel("Record Activity Result", SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 26));
        heading.setForeground(new Color(40, 70, 100));
        heading.setOpaque(true);
        heading.setBackground(Color.WHITE);
        heading.setBorder(new EmptyBorder(25, 0, 10, 0));
        add(heading, BorderLayout.NORTH);

        // ----- Form -----
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(new EmptyBorder(20, 100, 20, 100));

        styleCombo(activityBox);
        styleField(completionDateField);

        completionDateField.setToolTipText("Enter date in dd-MM-yyyy format");

        summaryArea.setFont(FIELD_FONT);
        summaryArea.setBackground(FIELD_BG);
        summaryArea.setLineWrap(true);
        summaryArea.setWrapStyleWord(true);
        summaryArea.setBorder(new EmptyBorder(5, 8, 5, 8));

        JScrollPane summaryScroll = new JScrollPane(summaryArea);
        summaryScroll.setBorder(new LineBorder(FIELD_BORDER));

        addRow(formPanel, 0, "Activity:", activityBox);
        addRow(formPanel, 1, "Completion Date:", completionDateField);
        addRow(formPanel, 2, "Activity Summary:", summaryScroll);

        add(formPanel, BorderLayout.CENTER);

        // ----- Buttons -----
        styleButton(submitButton, SUBMIT_BG, Color.WHITE);
        styleButton(cancelButton, CANCEL_BG, new Color(40, 40, 40));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 15));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(new EmptyBorder(0, 0, 20, 0));
        buttonPanel.add(submitButton);
        buttonPanel.add(cancelButton);
        add(buttonPanel, BorderLayout.SOUTH);
         // ----- Actions -----
        submitButton.addActionListener(e -> onSubmit());
        cancelButton.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(submitButton);

        setVisible(true);
    }

    // ================= Submit + validation =================
    private void onSubmit() {
        String activity = (String) activityBox.getSelectedItem();
        String completionDateText = completionDateField.getText().trim();
        String summary = summaryArea.getText().trim();

        // 1) Missing field check
        List<String> missing = new ArrayList<>();

        if (activity == null || SELECT_ACTIVITY.equals(activity)) {
            missing.add("Activity");
        }
        if (completionDateText.isEmpty()) {
            missing.add("Completion Date");
        }
        if (summary.isEmpty()) {
            missing.add("Activity Summary");
        }

        if (!missing.isEmpty()) {
            showMessage("Please fill in the required field(s):\n- "
                    + String.join("\n- ", missing), JOptionPane.WARNING_MESSAGE);

            if (activity == null || SELECT_ACTIVITY.equals(activity)) {
                activityBox.requestFocus();
            } else if (completionDateText.isEmpty()) {
                completionDateField.requestFocus();
            } else {
                summaryArea.requestFocus();
            }
            return;
        }
         // 2) Date format and date validity checks
        LocalDate completionDate;

        try {
            completionDate = LocalDate.parse(completionDateText, DATE_FORMAT);
        } catch (DateTimeParseException ex) {
            showMessage("Invalid completion date. Use the format dd-MM-yyyy, "
                    + "for example 05-12-2026.", JOptionPane.ERROR_MESSAGE);
            completionDateField.requestFocus();
            return;
        }

        if (completionDate.isAfter(LocalDate.now())) {
            showMessage("Completion date cannot be in the future.",
                    JOptionPane.ERROR_MESSAGE);
            completionDateField.requestFocus();
            return;
        }

        // 3) Summary check
        if (summary.length() > 500) {
            showMessage("Activity summary cannot exceed 500 characters.",
                    JOptionPane.ERROR_MESSAGE);
            summaryArea.requestFocus();
            return;
        }

        // 4) Save result (demo method; connect this to your database/controller)
        String activityId = activity.split("\\|")[0].trim();
        saveActivityResult(activityId, completionDate, summary);

        showMessage("Activity result has been recorded successfully.",
                JOptionPane.INFORMATION_MESSAGE);
        dispose();
    }

    // Connect this method to your database/controller in the complete system.
    private void saveActivityResult(String activityId, LocalDate completionDate,
                                    String summary) {
        System.out.println("Activity Result Recorded");
        System.out.println("Activity ID: " + activityId);
        System.out.println("Completion Date: " + completionDate);
        System.out.println("Summary: " + summary);
    }

    // ================= Message boxes =================
    private void applyDialogStyle() {
        Font boldFont = new FontUIResource(new Font("Arial", Font.BOLD, 14));
        UIManager.put("OptionPane.messageFont", boldFont);
        UIManager.put("OptionPane.buttonFont", boldFont);
        UIManager.put("OptionPane.messageForeground", new Color(51, 51, 51));
    }

    private void showMessage(String message, int type) {
        JOptionPane.showMessageDialog(this, message, "Record Activity Result", type);
    }

    // ================= UI helpers =================
    private void addRow(JPanel panel, int row, String labelText, JComponent field) {
        JLabel label = new JLabel(labelText);
        label.setFont(LABEL_FONT);
        label.setForeground(new Color(40, 40, 40));

        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0;
        c.weightx = 0.4;
        c.insets = new Insets(12, 0, 12, 10);
        panel.add(label, c);

        c.gridx = 1;
        c.weightx = 0.6;
        c.insets = new Insets(12, 0, 12, 0);
        if (field instanceof JScrollPane) {
            c.ipady = 45;
        }
        panel.add(field, c);
    }
     private void styleField(JTextField field) {
        field.setFont(FIELD_FONT);
        field.setBackground(FIELD_BG);
        field.setPreferredSize(new Dimension(150, 36));
        field.setBorder(new CompoundBorder(
                new LineBorder(FIELD_BORDER), new EmptyBorder(2, 8, 2, 8)));
    }

    private void styleCombo(JComboBox<String> box) {
        box.setFont(FIELD_FONT);
        box.setBackground(FIELD_BG);
        box.setPreferredSize(new Dimension(100, 36));
        box.setMaximumRowCount(10);
    }

    private void styleButton(JButton button, Color bg, Color fg) {
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBackground(bg);
        button.setForeground(fg);
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(155, 42));
    }

    // Run this screen alone for testing.
    public static void main(String[] args) {
        SwingUtilities.invokeLater(RecordActivityResult::new);
    }
}
