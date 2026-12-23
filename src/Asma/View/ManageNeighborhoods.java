
package Asma.View;

import Asma.Controller.ManageNeighborhoodsController;
import Common.View.BaseScreen;

import javax.swing.*;

// Manage Neighborhoods screen (View)
public class ManageNeighborhoods extends BaseScreen {

    private final ManageNeighborhoodsController controller;

    public ManageNeighborhoods() {

        super("Manage Neighborhoods");

        // Create controller
        controller = new ManageNeighborhoodsController();

        // Form
        JPanel card = createCard("Manage Neighborhoods");

        // Buttons
        JButton addButton = createMenuButton("Add Neighborhood");
        JButton removeButton = createMenuButton("Remove Neighborhood");
        JButton updateButton = createMenuButton("Update Neighborhood");
        JButton backButton = createMenuButton("Back to Home");

        // Add buttons
        addButtons(card, 1, addButton);
        addButtons(card, 2, removeButton);
        addButtons(card, 3, updateButton);
        addButtons(card, 4, backButton);

        contentPanel.add(card);

        // Button Actions

        // Add Neighborhood
        addButton.addActionListener(e -> {
            AddNeighborhood screen =
                    controller.openAddNeighborhood();

            openChild(screen);
            screen.setVisible(true);
        });

        // Remove Neighborhood
        removeButton.addActionListener(e -> {
            RemoveNeighborhood screen =
                    controller.openRemoveNeighborhood();

            openChild(screen);
            screen.setVisible(true);
        });

        // Update Neighborhood
        updateButton.addActionListener(e -> {
            UpdateNeighborhood screen =
                    controller.openUpdateNeighborhood();

            openChild(screen);
            screen.setVisible(true);
        });

        // Back to Home
        backButton.addActionListener(e -> goBack());
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(
                () -> new ManageNeighborhoods().setVisible(true)
        );
    }
}
