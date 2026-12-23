package Asma.View;

import Asma.Controller.CreateGroupController;
import Common.View.BaseScreen;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class CreateGroup extends BaseScreen {

    private final CreateGroupController controller;

    private JTextField groupNameField;
    private JComboBox<String> neighborhoodBox;

    public CreateGroup() {

        super("Create New Group");

        // Create controller
        controller = new CreateGroupController();

        // Create common card
        JPanel card = createCard("Create New Group");

        // Group Name
        groupNameField = createTextField("[\\p{L} ]*");

        // Neighborhood
        neighborhoodBox = createComboBox(
                controller.getNeighborhoods());

        // Add form rows
        addRow(card, 0, "Group Name:", groupNameField);
        addRow(card, 1, "Neighborhood:", neighborhoodBox);

        // Buttons
        JButton submitButton = createButton("Submit");
        JButton cancelButton = createLightButton("Cancel");

        addButtons(card, 2, submitButton, cancelButton);

        // Submit button
        submitButton.addActionListener(e -> submitGroup());

        // Cancel button
        cancelButton.addActionListener(e -> dispose());

        // Add card to center of screen
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;

        contentPanel.add(card, gbc);

        setVisible(true);
    }

    // Handles group submission
    private void submitGroup() {

        String groupName = groupNameField.getText().trim();

        String neighborhood = neighborhoodBox.getSelectedItem().toString();

        // Validate group details using controller
        String error = controller.validateGroup(
                groupName,
                neighborhood);

        if (error != null) {
            showError(error);
            return;
        }

        // Confirmation message
        String message = "Please confirm your group details:\n\n"
                + "Group Name: " + groupName + "\n"
                + "Neighborhood: " + neighborhood;

        String[] options = {
                "Edit Group",
                "Save and Exit"
        };

        int choice = JOptionPane.showOptionDialog(
                this,
                message,
                "Confirm Group Details",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                options,
                options[0]);

        if (choice == 0) {
            // Keep form open for editing
        }

        else if (choice == 1) {

            try {

                // Save group through Controller
                int groupId = controller.saveGroup(
                        groupName,
                        neighborhood);

                showSuccess(
                        "Group Saved Successfully!\n"
                                + "Group ID: " + groupId);

                dispose();

            } catch (SQLException ex) {

                showError(ex.getMessage());
            }
            ;
        }
    }

    // Runs this screen independently
    public static void main(String[] args) {

        SwingUtilities.invokeLater(
                () -> new CreateGroup());
    }
}
