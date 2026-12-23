
package Asma.View;

import Asma.Controller.UpdateNeighborhoodController;
import Asma.Model.NeighborhoodModel;
import Common.View.BaseScreen;

import javax.swing.*;

public class UpdateNeighborhood extends BaseScreen {

    private JComboBox<NeighborhoodModel.Neighborhood> neighborhoodCombo;
    private JTextField idField;
    private JTextField nameField;
    private JTextArea descriptionArea;

    private final UpdateNeighborhoodController controller =
            new UpdateNeighborhoodController();

    public UpdateNeighborhood() {
        super("Update Neighborhood");

        // ---------- Form ----------
        JPanel card = createCard("Update Neighborhood");

        neighborhoodCombo = new JComboBox<>();

        for (NeighborhoodModel.Neighborhood n : controller.getNeighborhoods()) {
            neighborhoodCombo.addItem(n);
        }

        neighborhoodCombo.setFont(FIELD_FONT);
        neighborhoodCombo.setPreferredSize(FIELD_SIZE);

        idField = createTextField("[0-9]{0,10}");
        idField.setEditable(false);

        nameField = createTextField("[\\p{L}0-9 -]{0,50}");

        descriptionArea = new JTextArea();
        descriptionArea.setFont(FIELD_FONT);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);

        // Limit description to 150 characters
        limitInput(descriptionArea, "[\\s\\S]{0,150}");

        JScrollPane descriptionScroll = new JScrollPane(descriptionArea);
        descriptionScroll.setPreferredSize(
                new java.awt.Dimension(FIELD_SIZE.width, 100)
        );

        addRow(card, 1, "Select Neighborhood:", neighborhoodCombo);
        addRow(card, 2, "Neighborhood ID:", idField);
        addRow(card, 3, "Neighborhood Name:", nameField);
        addRow(card, 4, "Description:", descriptionScroll);

        // ---------- Buttons ----------
        JButton updateButton = createButton("Update");
        JButton cancelButton = createLightButton("Cancel");

        addButtons(card, 5, updateButton, cancelButton);

        contentPanel.add(card);

        // ---------- Actions ----------
        neighborhoodCombo.addActionListener(e -> showDetails());

        updateButton.addActionListener(e -> updateNeighborhood());

        cancelButton.addActionListener(e -> goBack());

        showDetails();
    }

    // Display details of the selected neighborhood
    private void showDetails() {

        NeighborhoodModel.Neighborhood selected =
                (NeighborhoodModel.Neighborhood)
                        neighborhoodCombo.getSelectedItem();

        if (selected == null) {
            idField.setText("");
            nameField.setText("");
            descriptionArea.setText("");
            return;
        }

        idField.setText(String.valueOf(selected.getId()));
        nameField.setText(selected.getName());
        descriptionArea.setText(selected.getDescription());
    }

    // Update the selected neighborhood
    private void updateNeighborhood() {

        NeighborhoodModel.Neighborhood selected =
                (NeighborhoodModel.Neighborhood)
                        neighborhoodCombo.getSelectedItem();

        if (selected == null) {
            showError("There are no neighborhoods available to update.");
            return;
        }

        String newName = nameField.getText().trim();
        String newDescription = descriptionArea.getText().trim();

        // ---------- Validation ----------
        String error = controller.validateNeighborhood(
                selected.getId(),
                newName,
                newDescription
        );

        if (error != null) {

            if (newName.isEmpty()
                    || !newName.matches("[\\p{L}0-9 -]+")
                    || newName.length() > 50
                    || error.equals("Another neighborhood already has this name.")) {

                nameField.requestFocusInWindow();

            } else {
                descriptionArea.requestFocusInWindow();
            }

            showError(error);
            return;
        }

        String message =
                "Neighborhood ID: " + selected.getId()
                + "\nNew Name: " + newName
                + "\nNew Description: " + newDescription
                + "\n\nDo you want to save these changes?";

        if (confirm(message)) {

            try {

                controller.updateNeighborhood(
                        selected.getId(),
                        newName,
                        newDescription
                );

                showSuccess("Neighborhood updated successfully!");

                goBack();

            } catch (RuntimeException ex) {
                ex.printStackTrace();
                showError("Could not update neighborhood. Please try again.");
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
                new UpdateNeighborhood().setVisible(true)
        );
    }
}
