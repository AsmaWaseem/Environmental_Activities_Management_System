
package Asma.View;

import Asma.Controller.RemoveNeighborhoodController;
import Asma.Model.NeighborhoodModel;
import Common.View.BaseScreen;

import javax.swing.*;

// Remove Neighborhood screen (View)
public class RemoveNeighborhood extends BaseScreen {

    private JComboBox<NeighborhoodModel.Neighborhood> neighborhoodCombo;
    private JTextField idField;
    private JTextArea descriptionArea;
    private JScrollPane descriptionScroll;

    private final RemoveNeighborhoodController controller =
            new RemoveNeighborhoodController();

    public RemoveNeighborhood() {
        super("Remove Neighborhood");

        // ---------- Form ----------
        JPanel card = createCard("Remove Neighborhood");

        neighborhoodCombo = new JComboBox<>();

        for (NeighborhoodModel.Neighborhood n : controller.getNeighborhoods()) {
            neighborhoodCombo.addItem(n);
        }

        neighborhoodCombo.setFont(FIELD_FONT);
        neighborhoodCombo.setPreferredSize(FIELD_SIZE);

        idField = createTextField("[0-9]{0,10}");
        idField.setEditable(false);

        descriptionArea = new JTextArea();
        descriptionArea.setFont(FIELD_FONT);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setEditable(false);

        descriptionScroll = new JScrollPane(descriptionArea);
        descriptionScroll.setPreferredSize(
                new java.awt.Dimension(FIELD_SIZE.width, 100)
        );

        addRow(card, 1, "Select Neighborhood:", neighborhoodCombo);
        addRow(card, 2, "Neighborhood ID:", idField);
        addRow(card, 3, "Description:", descriptionScroll);

        // ---------- Buttons ----------
        JButton removeButton = createButton("Remove");
        JButton cancelButton = createLightButton("Cancel");

        addButtons(card, 4, removeButton, cancelButton);

        contentPanel.add(card);

        // ---------- Actions ----------
        neighborhoodCombo.addActionListener(e -> showDetails());

        removeButton.addActionListener(e -> removeNeighborhood());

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
            descriptionArea.setText("");
            return;
        }

        idField.setText(String.valueOf(selected.getId()));
        descriptionArea.setText(selected.getDescription());
    }

    // Remove the selected neighborhood
    private void removeNeighborhood() {

        NeighborhoodModel.Neighborhood selected =
                (NeighborhoodModel.Neighborhood)
                        neighborhoodCombo.getSelectedItem();

        if (selected == null) {
            showError("There are no neighborhoods available to remove.");
            return;
        }

        if (confirm("Are you sure you want to remove "
                + selected.getName() + "?")) {

            try {

                controller.removeNeighborhood(selected.getId());

                showSuccess("Neighborhood removed successfully!");

                goBack();

            } catch (RuntimeException ex) {
                ex.printStackTrace();
                showError("Could not remove neighborhood. Please try again.");
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
                new RemoveNeighborhood().setVisible(true)
        );
    }
}
