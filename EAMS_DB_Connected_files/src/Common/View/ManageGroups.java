
package Common.View;

import Asma.View.CreateGroup;
import Saira.View.RemoveGroup;
import Common.Controller.ManageGroupsController;

import javax.swing.*;

public class ManageGroups extends BaseScreen {

    private final ManageGroupsController controller;

    public ManageGroups() {

        super("Manage Groups");

        // Create controller
        controller = new ManageGroupsController();

        // Form
        JPanel card = createCard("Manage Groups");

        // Buttons
        JButton addButton = createMenuButton("Add Group");
        JButton removeButton = createMenuButton("Remove Group");
        JButton backButton = createMenuButton("Back to Home");

        // Add buttons
        addButtons(card, 1, addButton);
        addButtons(card, 2, removeButton);
        addButtons(card, 3, backButton);

        contentPanel.add(card);

        // Button Actions

        // Add Group
        addButton.addActionListener(e -> {

            CreateGroup screen = controller.openAddGroup();

            openChild(screen);
            screen.setVisible(true);
        });

        // Remove Group
        removeButton.addActionListener(e -> {

            RemoveGroup screen = controller.openRemoveGroup();

            openChild(screen);
            screen.setVisible(true);
        });

        // Back to Home
        backButton.addActionListener(e -> goBack());
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(
                () -> new ManageGroups().setVisible(true)
        );
    }
}
