
package Common.View;

import Common.Controller.AssignGroupLeaderController;
import Common.Model.AssignGroupLeaderModel;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class AssignGroupLeaderView extends BaseScreen {

    private final AssignGroupLeaderController controller;

    private JComboBox<AssignGroupLeaderModel.GroupOption> groupBox;
    private JComboBox<AssignGroupLeaderModel.MemberOption> memberBox;

    private JButton assignButton;

    private JLabel statusLabel;
    private JLabel currentLeaderLabel;

    public AssignGroupLeaderView() {

        super("Assign Group Leader");

        controller = new AssignGroupLeaderController();

        buildScreen();
        loadGroups();
    }

    private void buildScreen() {

        JPanel card = createCard("Assign Group Leader");

        addSubtitle(
                card,
                "Select a group and choose one of its members as the group leader."
        );

        groupBox = new JComboBox<>();
        memberBox = new JComboBox<>();

        groupBox.setFont(FIELD_FONT);
        memberBox.setFont(FIELD_FONT);

        groupBox.setBackground(Color.WHITE);
        memberBox.setBackground(Color.WHITE);

        groupBox.setPreferredSize(FIELD_SIZE);
        memberBox.setPreferredSize(FIELD_SIZE);

        memberBox.setEnabled(false);

        // Group and member selection
        addRow(card, 1, "Select Group:", groupBox);
        addRow(card, 2, "Select Member:", memberBox);

        // Current group leader display
        currentLeaderLabel = new JLabel(
                "Current Group Leader: Group Leader Not Assigned"
        );

        currentLeaderLabel.setFont(
                new Font("Arial", Font.BOLD, 14)
        );

        currentLeaderLabel.setForeground(DARK_GREEN);

        GridBagConstraints leaderGbc = position(0, 3);
        leaderGbc.gridwidth = 2;

        form(card).add(currentLeaderLabel, leaderGbc);

        // Status message
        statusLabel = new JLabel(
                "Choose a group to see its members."
        );

        statusLabel.setFont(
                new Font("Segoe UI", Font.PLAIN, 13)
        );

        statusLabel.setForeground(Color.GRAY);

        GridBagConstraints statusGbc = position(0, 4);
        statusGbc.gridwidth = 2;

        form(card).add(statusLabel, statusGbc);

        // Buttons
        assignButton = createButton("Assign Leader");
        assignButton.setEnabled(false);

        JButton refreshButton = createLightButton("Refresh");
        JButton backButton = createLightButton("Back");

        addButtons(
                card,
                5,
                assignButton,
                refreshButton,
                backButton
        );

        contentPanel.add(card, position(0, 0));

        // Load data when group selection changes.
        groupBox.addActionListener(e ->
                loadSelectedGroup()
        );

        memberBox.addActionListener(e -> {

            assignButton.setEnabled(
                    groupBox.getSelectedItem() != null
                    && memberBox.getSelectedItem() != null
            );
        });

        assignButton.addActionListener(e ->
                assignLeader()
        );

        refreshButton.addActionListener(e -> {
            loadGroups();
        });

        backButton.addActionListener(e ->
                dispose()
        );
    }

    // ---------- Load Groups ----------

    private void loadGroups() {

        groupBox.removeAllItems();

        memberBox.removeAllItems();
        memberBox.setEnabled(false);

        assignButton.setEnabled(false);

        currentLeaderLabel.setText(
                "Current Group Leader: Group Leader Not Assigned"
        );

        statusLabel.setText("Loading groups...");

        try {

            List<AssignGroupLeaderModel.GroupOption> groups =
                    controller.getGroups();

            for (AssignGroupLeaderModel.GroupOption group : groups) {
                groupBox.addItem(group);
            }

            if (groups.isEmpty()) {

                statusLabel.setText("No groups are available.");

            } else {

                statusLabel.setText(
                        groups.size() + " group(s) loaded."
                );

                // Display information for the initially selected group.
                loadSelectedGroup();
            }

        } catch (SQLException ex) {

            ex.printStackTrace();

            statusLabel.setText("Unable to load groups.");

            showError(
                    "Unable to load groups:\n" + ex.getMessage()
            );
        }
    }

    // ---------- Load Selected Group Information ----------

    private void loadSelectedGroup() {

        AssignGroupLeaderModel.GroupOption selectedGroup =
                (AssignGroupLeaderModel.GroupOption)
                        groupBox.getSelectedItem();

        memberBox.removeAllItems();
        memberBox.setEnabled(false);

        assignButton.setEnabled(false);

        if (selectedGroup == null) {

            currentLeaderLabel.setText(
                    "Current Group Leader: Group Leader Not Assigned"
            );

            statusLabel.setText("Please select a group.");

            return;
        }

        // Load current leader and members separately.
        loadCurrentLeader(selectedGroup.id);
        loadSelectedGroupMembers(selectedGroup);
    }

    // ---------- Load Current Leader Name ----------

    private void loadCurrentLeader(int groupId) {

        try {

            String leaderName =
                    controller.getCurrentLeaderName(groupId);

            if (leaderName == null || leaderName.trim().isEmpty()) {

                currentLeaderLabel.setText(
                        "Current Group Leader: Group Leader Not Assigned"
                );

            } else {

                currentLeaderLabel.setText(
                        "Current Group Leader: " + leaderName
                );
            }

        } catch (SQLException ex) {

            ex.printStackTrace();

            currentLeaderLabel.setText(
                    "Current Group Leader: Unable to load"
            );

            showError(
                    "Unable to load current group leader:\n"
                    + ex.getMessage()
            );
        }
    }

    // ---------- Load Selected Group Members ----------

    private void loadSelectedGroupMembers(
            AssignGroupLeaderModel.GroupOption selectedGroup) {

        try {

            List<AssignGroupLeaderModel.MemberOption> members =
                    controller.getGroupMembers(selectedGroup.id);

            for (AssignGroupLeaderModel.MemberOption member : members) {
                memberBox.addItem(member);
            }

            if (members.isEmpty()) {

                statusLabel.setText(
                        "No available group members found for "
                        + selectedGroup.name + "."
                );

            } else {

                memberBox.setEnabled(true);

                statusLabel.setText(
                        members.size()
                        + " available member(s) found."
                );
            }

        } catch (SQLException ex) {

            ex.printStackTrace();

            showError(
                    "Unable to load group members:\n"
                    + ex.getMessage()
            );

            statusLabel.setText("Could not load members.");
        }
    }

    // ---------- Assign Leader ----------

    private void assignLeader() {

    AssignGroupLeaderModel.GroupOption selectedGroup =
            (AssignGroupLeaderModel.GroupOption)
                    groupBox.getSelectedItem();

    AssignGroupLeaderModel.MemberOption selectedMember =
            (AssignGroupLeaderModel.MemberOption)
                    memberBox.getSelectedItem();

    if (selectedGroup == null || selectedMember == null) {
        showError("Please select both a group and a member.");
        return;
    }

    try {

        // Get the name of the previous group leader.
        String previousLeader =
                controller.getCurrentLeaderName(selectedGroup.id);

        String message;

        if (previousLeader == null ||
                previousLeader.trim().isEmpty()) {

            // First time assigning a group leader.
            message = "No group leader is currently assigned to "
                    + selectedGroup.name + ".\n\n"
                    + "Do you want to assign "
                    + selectedMember.name
                    + " as the new Group Leader?";

        } else {

            // Replacing the existing group leader.
            message = "The current leader of "
                    + selectedGroup.name + " is "
                    + previousLeader + ".\n\n"
                    + "Do you want to replace "
                    + previousLeader + " with "
                    + selectedMember.name
                    + " as the new Group Leader?";
        }

        // Ask admin for confirmation.
        boolean confirmed = confirm(message);

        if (!confirmed) {
            return;
        }

        assignButton.setEnabled(false);

        // Perform the assignment.
        controller.assignLeader(
                selectedGroup.id,
                selectedMember.id
        );

        showSuccess(
                selectedMember.name
                + " has been assigned as leader of "
                + selectedGroup.name + "."
        );

        // Refresh current leader and member dropdown.
        loadSelectedGroup();

    } catch (SQLException ex) {

        ex.printStackTrace();

        showError(
                "Unable to assign group leader:\n"
                + ex.getMessage()
        );

        assignButton.setEnabled(
                groupBox.getSelectedItem() != null
                && memberBox.getSelectedItem() != null
        );
    }
}

    // ---------- Main Method ----------

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new AssignGroupLeaderView().setVisible(true);
        });
    }
}
