
package Asma.View;

import Asma.Controller.AddActivityController;
import Common.View.BaseScreen;

import javax.swing.*;
import javax.swing.text.*;
import java.awt.*;
import java.sql.SQLException;

public class AddActivityType extends BaseScreen {

    private JTextField activityNameField;
    private JTextArea activityDescriptionArea;

    private static final int DIALOG_WIDTH = 700;

    // Controller
    private final AddActivityController controller;

    public AddActivityType() {
        super("Add Activity");

        controller = new AddActivityController();

        JPanel card = createCard("Add New Activity");

        // Activity Name
        activityNameField = createTextField("[\\p{L} ]*");

        // Activity Description
        activityDescriptionArea = new JTextArea(4, 20);
        activityDescriptionArea.setFont(FIELD_FONT);
        activityDescriptionArea.setLineWrap(true);
        activityDescriptionArea.setWrapStyleWord(true);

        // Limit description to 300 characters
        activityDescriptionArea.setDocument(new PlainDocument() {
            @Override
            public void insertString(int offset, String text,
                                     AttributeSet attributes)
                    throws BadLocationException {

                if (text != null &&
                        getLength() + text.length() <= 300) {

                    super.insertString(offset, text, attributes);
                }
            }
        });

        JScrollPane descriptionScroll =
                new JScrollPane(activityDescriptionArea);

        descriptionScroll.setPreferredSize(
                new Dimension(FIELD_SIZE.width, 100)
        );

        descriptionScroll.setBorder(
                BorderFactory.createLineBorder(
                        new Color(145, 190, 145)
                )
        );

        // Add fields to card
        addRow(card, 0, "Activity Name:", activityNameField);
        addRow(card, 1, "Description:", descriptionScroll);

        // Buttons
        JButton submitButton = createButton("Submit");
        JButton cancelButton = createLightButton("Cancel");

        addButtons(card, 2, submitButton, cancelButton);

        submitButton.addActionListener(e -> submitActivity());

        cancelButton.addActionListener(e -> dispose());

        contentPanel.add(card);

        setVisible(true);
    }

    // Handles activity submission
    private void submitActivity() {

        String activityName = activityNameField.getText().trim();

        String activityDescription =
                activityDescriptionArea.getText().trim();

        // Controller validates the information
        String error = controller.validateActivity(
                activityName,
                activityDescription
        );

        if (error != null) {
            showError(error);
            return;
        }

        // Confirmation dialog
        int choice = showConfirmationDialog(
                activityName,
                activityDescription
        );

        if (choice == 0) {
            // Edit Activity
            return;
        }

        if (choice == 1) {

            try {
                // Save activity through Controller
                int activityId = controller.saveActivity(
                        activityName,
                        activityDescription
                );

                showSuccess(
                        "Activity Saved Successfully!\n"
                        + "Activity ID: " + activityId
                );

                dispose();

            } catch (SQLException ex) {

                showError(
                        "Could not save activity.\n"
                        + ex.getMessage()
                );
            }
        }
    }

    // Displays activity information for confirmation
    private int showConfirmationDialog(
            String activityName,
            String activityDescription) {

        JPanel confirmationPanel = new JPanel();

        confirmationPanel.setLayout(
                new BoxLayout(
                        confirmationPanel,
                        BoxLayout.Y_AXIS
                )
        );

        confirmationPanel.setBackground(Color.WHITE);

        confirmationPanel.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        // Heading
        JPanel headingPanel = new JPanel(new BorderLayout());
        headingPanel.setBackground(Color.WHITE);

        JLabel heading =
                new JLabel("Please Confirm Activity Details");

        heading.setFont(new Font("Arial", Font.BOLD, 20));
        heading.setHorizontalAlignment(SwingConstants.LEFT);

        headingPanel.add(heading, BorderLayout.WEST);

        headingPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Make heading panel use the available width
        headingPanel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE,
                        headingPanel.getPreferredSize().height)
        );

        confirmationPanel.add(headingPanel);
        confirmationPanel.add(Box.createVerticalStrut(20));

        // Details panel
        JPanel detailsPanel = new JPanel(new GridBagLayout());
        detailsPanel.setBackground(Color.WHITE);

        detailsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.insets = new Insets(7, 5, 7, 5);
        gbc.anchor = GridBagConstraints.NORTHWEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Activity Name
        addConfirmationRow(
                detailsPanel, gbc, 0,
                "Activity Name:", activityName
        );

        // Description label
        JLabel descriptionLabel = new JLabel("Description:");
        descriptionLabel.setFont(LABEL_FONT);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;

        detailsPanel.add(descriptionLabel, gbc);

        // Description text
        JTextArea descriptionText =
                new JTextArea(activityDescription);

        descriptionText.setFont(FIELD_FONT);
        descriptionText.setForeground(Color.DARK_GRAY);
        descriptionText.setBackground(Color.WHITE);
        descriptionText.setEditable(false);
        descriptionText.setLineWrap(true);
        descriptionText.setWrapStyleWord(true);
        descriptionText.setBorder(null);

        int descriptionWidth = 400;

        descriptionText.setSize(
                new Dimension(descriptionWidth, Short.MAX_VALUE)
        );

        int descriptionHeight =
                descriptionText.getPreferredSize().height;

        descriptionText.setPreferredSize(
                new Dimension(descriptionWidth, descriptionHeight)
        );

        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        detailsPanel.add(descriptionText, gbc);

        confirmationPanel.add(detailsPanel);

        // Dialog buttons
        String[] options = {
                "Edit Activity",
                "Save and Exit"
        };

        JOptionPane optionPane = new JOptionPane(
                confirmationPanel,
                JOptionPane.PLAIN_MESSAGE,
                JOptionPane.DEFAULT_OPTION,
                null,
                options,
                options[0]
        );

        JDialog dialog = optionPane.createDialog(
                this,
                "Confirm Activity"
        );

        dialog.setSize(
                DIALOG_WIDTH,
                Math.max(320, descriptionHeight + 230)
        );

        dialog.setResizable(false);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);

        Object selectedOption = optionPane.getValue();

        if (selectedOption == null) {
            return -1;
        }

        if (selectedOption.equals(options[0])) {
            return 0;
        }

        if (selectedOption.equals(options[1])) {
            return 1;
        }

        return -1;
    }

    // Adds a label and its value to the confirmation dialog
    private void addConfirmationRow(
            JPanel panel,
            GridBagConstraints gbc,
            int row,
            String labelText,
            String valueText) {

        JLabel label = new JLabel(labelText);
        label.setFont(LABEL_FONT);

        // Display activity name as normal text
        JLabel value = new JLabel(valueText);

        value.setFont(FIELD_FONT);
        value.setForeground(Color.DARK_GRAY);

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;

        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        panel.add(value, gbc);
    }

    // Runs this screen independently
    public static void main(String[] args) {

        SwingUtilities.invokeLater(
                () -> new AddActivityType()
        );
    }
}
