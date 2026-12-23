
package Saira.View;

import Asma.DataStore;
import Common.Model.LoginModel;
import Common.View.BaseScreen;
import Saira.Controller.JoinGroupController;

import javax.swing.*;
import java.sql.SQLException;

// JoinGroupScreen (View)
public class JoinGroupScreen extends BaseScreen {

    private final JoinGroupController controller;

    private JComboBox<String> neighborhoodBox;
    private JComboBox<String> groupBox;
    private JButton joinButton;

    public JoinGroupScreen() {

        super("Join Group");

        controller = new JoinGroupController();

        // ---------- Neighborhood Dropdown ----------
        neighborhoodBox = createComboBox(
                JoinGroupController.SELECT_NEIGHBORHOOD);

        try {
            neighborhoodBox.removeAllItems();

            for (String neighborhood : controller.getNeighborhoods()) {
                neighborhoodBox.addItem(neighborhood);
            }

        } catch (SQLException ex) {
            showError("Could not load neighborhoods.\n" + ex.getMessage());
        }

        // ---------- Group Dropdown ----------
        groupBox = createComboBox(JoinGroupController.SELECT_GROUP);
        groupBox.setEnabled(false);

        // ---------- Form ----------
        JPanel card = createCard("Join Environmental Group");

        addSubtitle(
                card,
                "Select your neighborhood and then the group you want to join");

        addRow(card, 1, "User ID:",
                createReadOnlyField(controller.getUserId()));

        addRow(card, 2, "User Name:",
                createReadOnlyField(controller.getUserName()));

        addRow(card, 3, "Date:",
                createReadOnlyField(controller.getTodayDate()));

        addRow(card, 4, "Neighborhood:", neighborhoodBox);
        addRow(card, 5, "Select Group:", groupBox);

        joinButton = createButton("Join Group");
        JButton cancelButton = createLightButton("Cancel");

        addButtons(card, 6, joinButton, cancelButton);

        contentPanel.add(card);

        // ---------- Actions ----------
        neighborhoodBox.addActionListener(e -> loadGroups());

        groupBox.addActionListener(e -> updateJoinButton());

        joinButton.addActionListener(e -> joinGroup());

        cancelButton.addActionListener(e -> {
            if (confirm("Do you want to cancel?")) {
                dispose();
            }
        });

        setVisible(true);
    }

    // Loads groups belonging to the selected neighborhood
    private void loadGroups() {

        groupBox.removeAllItems();
        groupBox.addItem(JoinGroupController.SELECT_GROUP);

        if (neighborhoodBox.getSelectedIndex() > 0) {

            try {
                String neighborhood = (String) neighborhoodBox.getSelectedItem();

                for (String groupName : controller.getGroupNames(neighborhood)) {

                    groupBox.addItem(groupName);
                }

            } catch (SQLException ex) {
                showError("Could not load groups.\n" + ex.getMessage());
            }
        }

        groupBox.setEnabled(neighborhoodBox.getSelectedIndex() > 0);

        updateJoinButton();
    }

    // Checks whether the user has already joined the selected group
    private void updateJoinButton() {

        boolean joined = false;

        try {
            joined = controller.isAlreadyJoined(
                    (String) neighborhoodBox.getSelectedItem(),
                    (String) groupBox.getSelectedItem());

        } catch (SQLException ex) {
            showError("Could not check membership.\n" + ex.getMessage());
        }

        joinButton.setText(joined ? "Joined" : "Join Group");
        joinButton.setEnabled(!joined);
    }

    // Joins the selected group
    private void joinGroup() {

        String neighborhood = (String) neighborhoodBox.getSelectedItem();

        String groupName = (String) groupBox.getSelectedItem();

        String error = controller.validateJoin(
                neighborhood, groupName);

        if (error != null) {
            showError(error);
            return;
        }

        if (!confirm("Do you want to join the " + groupName + "?")) {
            return;
        }

        try {
            String joinError = controller.joinGroup(
                    neighborhood, groupName);

            if (joinError != null) {
                showError(joinError);
            } else {
                showSuccess("You have successfully joined the group!");
            }

            updateJoinButton();

        } catch (SQLException ex) {
            showError("Could not join the group.\n" + ex.getMessage());
        }
    }

    // Runs this screen independently for testing

    public static void main(String[] args) {

        // Testing only: login a demo member if nobody is logged in
        if (DataStore.currentUser == null) {

            try {

                LoginModel loginModel = new LoginModel();

                DataStore.User user = loginModel.findUserByEmail(
                        "member@eams.com");

                if (user == null) {
                    System.out.println("Demo user not found.");
                    return;
                }

                DataStore.currentUser = user;

            } catch (SQLException ex) {

                ex.printStackTrace();
                return;
            }
        }

        SwingUtilities.invokeLater(
                () -> new JoinGroupScreen());
    }

}
