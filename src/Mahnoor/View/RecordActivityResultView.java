
package Mahnoor.View;

import Common.View.BaseScreen;
import Mahnoor.Controller.MahnoorController;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class RecordActivityResultView extends BaseScreen {

    private final MahnoorController controller = new MahnoorController();

    private static final String SELECT_ACTIVITY = "-- Select Activity --";

    private final JComboBox<String> activityBox = new JComboBox<>(
            new String[]{
                SELECT_ACTIVITY,
                "ACT-100 | Tree Plantation Drive",
                "ACT-101 | Clean-up Drive",
                "ACT-102 | Recycling Awareness Campaign"
            }
    );

    private final JTextField completionDateField = new JTextField();
    private final JTextArea summaryArea = new JTextArea(5, 20);

    private final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-yyyy");

    public RecordActivityResultView() {
        super("Record Activity Result");

        JPanel card = createCard("Record Activity Result");

        JLabel heading = new JLabel("Record Activity Result");
        heading.setFont(new Font("Arial", Font.BOLD, 22));
        heading.setForeground(DARK_GREEN);

        addSubtitle(card, "Select the completed activity and enter its result.");

        styleField(completionDateField);
        styleCombo(activityBox);

        summaryArea.setFont(FIELD_FONT);
        summaryArea.setLineWrap(true);
        summaryArea.setWrapStyleWord(true);
        summaryArea.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JScrollPane summaryScroll = new JScrollPane(summaryArea);

        addRow(card, 0, "Activity:", activityBox);
        addRow(card, 1, "Completion Date:", completionDateField);
        addRow(card, 2, "Activity Summary:", summaryScroll);

        JButton submitButton = createButton("Submit Result");
        JButton cancelButton = createLightButton("Cancel");

        submitButton.addActionListener(e -> onSubmit());
        cancelButton.addActionListener(e -> goBack());

        addButtons(card, 20, submitButton, cancelButton);

        contentPanel.add(card);
        setVisible(true);
    }

    private void onSubmit() {

        String activity = (String) activityBox.getSelectedItem();
        String dateText = completionDateField.getText().trim();
        String summary = summaryArea.getText().trim();

        if (activity == null || SELECT_ACTIVITY.equals(activity)) {
            showError("Please select an activity.");
            activityBox.requestFocus();
            return;
        }

        if (dateText.isEmpty()) {
            showError("Please enter the completion date.");
            completionDateField.requestFocus();
            return;
        }

        if (summary.isEmpty()) {
            showError("Please enter the activity summary.");
            summaryArea.requestFocus();
            return;
        }

        LocalDate completionDate;

        try {
            completionDate = LocalDate.parse(dateText, DATE_FORMAT);
        } catch (DateTimeParseException ex) {
            showError("Invalid date. Use dd-MM-yyyy, for example 05-12-2026.");
            completionDateField.requestFocus();
            return;
        }

        if (completionDate.isAfter(LocalDate.now())) {
            showError("Completion date cannot be in the future.");
            completionDateField.requestFocus();
            return;
        }

        if (summary.length() > 500) {
            showError("Activity summary cannot exceed 500 characters.");
            summaryArea.requestFocus();
            return;
        }

        String activityId = activity.split("\\|")[0].trim();

        // Controller handles the result validation/recording.
        String error = controller.validateActivityResult(
        activityId, completionDate, summary
);

if (error != null) {
    showError(error);
    return;
}

showSuccess("Activity result has been recorded successfully.");
goBack();
    }

    private void styleField(JTextField field) {
        field.setFont(FIELD_FONT);
        field.setPreferredSize(FIELD_SIZE);
    }

    private void styleCombo(JComboBox<String> box) {
        box.setFont(FIELD_FONT);
        box.setPreferredSize(FIELD_SIZE);
    }
    public static void main(String[] args) {
    SwingUtilities.invokeLater(RecordActivityResultView::new);
}
}

