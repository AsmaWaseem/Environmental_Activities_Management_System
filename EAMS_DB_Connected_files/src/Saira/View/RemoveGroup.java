
package Saira.View;

import Saira.Controller.RemoveGroupController;
import Saira.Model.ViewGroupsModel;
import Common.View.BaseScreen;

import javax.swing.*;
import java.sql.SQLException;
import java.util.List;

public class RemoveGroup extends BaseScreen {

    private JComboBox<ViewGroupsModel.Group> groupCombo;
    private JTextField idField;

    private final RemoveGroupController controller;

    public RemoveGroup() {

        super("Remove Group");

        controller = new RemoveGroupController();

        JPanel card = createCard("Remove Group");

        // Group selection dropdown
        groupCombo = new JComboBox<>();

        // Group ID field (read-only)
        idField = createTextField("[0-9]{0,10}");
        idField.setEditable(false);

        // Form fields
        addRow(card, 1, "Select Group:", groupCombo);
        addRow(card, 2, "Group ID:", idField);

        // Buttons
        JButton removeButton = createButton("Remove");
        JButton cancelButton = createLightButton("Cancel");

        addButtons(card, 3, removeButton, cancelButton);

        contentPanel.add(card);

        // Button actions
        groupCombo.addActionListener(e -> showDetails());

        removeButton.addActionListener(e -> removeGroup());

        cancelButton.addActionListener(e -> goBack());

        // Load groups from database
        loadGroups();
    }

    // ---------- Load Groups ----------

    private void loadGroups() {

        try {

            List<ViewGroupsModel.Group> groups =
                    controller.getGroups();

            for (ViewGroupsModel.Group group : groups) {
                groupCombo.addItem(group);
            }

            if (groups.isEmpty()) {
                showInfo("There are no groups available to remove.");
            }

            showDetails();

        } catch (SQLException ex) {

            showError("Could not load groups. Please try again.");
            ex.printStackTrace();
        }
    }

    // ---------- Show Selected Group ID ----------

    private void showDetails() {

        ViewGroupsModel.Group selected =
                (ViewGroupsModel.Group) groupCombo.getSelectedItem();

        if (selected == null) {
            idField.setText("");
            return;
        }

        idField.setText(String.valueOf(selected.getId()));
    }

    // ---------- Remove Group ----------

    private void removeGroup() {

        ViewGroupsModel.Group selected =
                (ViewGroupsModel.Group) groupCombo.getSelectedItem();

        if (selected == null) {
            showError("Please select a group to remove.");
            return;
        }

        if (confirm("Are you sure you want to remove the group "
                + selected.getName() + "?")) {

            try {

                controller.removeGroup(selected.getId());

                showSuccess("Group removed successfully!");

                goBack();

            } catch (SQLException ex) {

                ex.printStackTrace();

                showError("Could not remove group. "
                        + "It may be linked to other records.");
            }
        }
    }

    // ---------- Main ----------

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() ->
                new RemoveGroup().setVisible(true)
        );
    }
}
