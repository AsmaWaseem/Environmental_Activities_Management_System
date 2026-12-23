
package Asma.View;

import Asma.Controller.AddNeighborhoodController;
import Common.View.BaseScreen;

import javax.swing.*;
import java.awt.*;

// AddNeighborhoodScreen (View)
public class AddNeighborhood extends BaseScreen {

    private final JTextField idField =
            createTextField("[A-Za-z ]{0,30}");

    private final JTextField nameField =
            createTextField("[\\p{L}0-9 -]{0,50}");

    private final JTextArea descriptionArea = new JTextArea(4, 20);
    private final JScrollPane descriptionScroll =
            new JScrollPane(descriptionArea);

    private final AddNeighborhoodController controller =
            new AddNeighborhoodController();

    public AddNeighborhood() {

        super("Add Neighborhood");

        idField.setText("Auto-generated");
        idField.setEditable(false);

        descriptionArea.setFont(FIELD_FONT);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);

        limitInput(descriptionArea, "[\\s\\S]{0,150}");

        descriptionScroll.setPreferredSize(
                new Dimension(FIELD_SIZE.width, 100));

        descriptionScroll.setBorder(
                BorderFactory.createLineBorder(LEAF_GREEN));

        JPanel card = createCard("Add Neighborhood");

        addRow(card, 1, "Neighborhood ID:", idField);
        addRow(card, 2, "Neighborhood Name:", nameField);
        addRow(card, 3, "Description:", descriptionScroll);

        JButton submitButton = createButton("Submit");
        JButton cancelButton = createLightButton("Cancel");

        addButtons(card, 4, submitButton, cancelButton);

        contentPanel.add(card);

        submitButton.addActionListener(e -> submitNeighborhood());

        cancelButton.addActionListener(e -> {
            if (confirm("Do you want to cancel?")) {
                goBack();
            }
        });
    }

    private void submitNeighborhood() {

        String name = nameField.getText().trim();
        String description = descriptionArea.getText().trim();

        setBorderColor(nameField, LEAF_GREEN);
        descriptionScroll.setBorder(
                BorderFactory.createLineBorder(LEAF_GREEN));

        String error = controller.validateNeighborhood(
                name, description);

        if (error != null) {

            if (name.isEmpty()
                    || !name.matches("[\\p{L}0-9 -]+")
                    || name.length() > 50
                    || error.equals("This neighborhood already exists.")) {

                fail(nameField, error);

            } else {
                fail(descriptionScroll, error);
            }

            return;
        }

        if (confirm("Neighborhood Name: " + name
                + "\nDescription: " + description
                + "\n\nDo you want to save this neighborhood?")) {

            try {

                controller.saveNeighborhood(name, description);

                showSuccess("Neighborhood added successfully!");

                goBack();

            } catch (RuntimeException ex) {

                showError("Could not add neighborhood. Please try again.");
                ex.printStackTrace();
            }
        }
    }

    private void fail(JComponent field, String message) {

        setBorderColor(field, ERROR_RED);
        showError(message);
        field.requestFocusInWindow();
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(
                () -> new AddNeighborhood().setVisible(true));
    }
}
