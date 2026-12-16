
package Saira.View;

import Asma.DataStore;
import Common.Model.LoginModel;
import Common.View.BaseScreen;
import Saira.Controller.ViewGroupsController;
import Saira.Model.ViewGroupsModel;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// ViewGroupsScreen (View)
// Shows neighborhoods and groups retrieved from the database.
public class ViewGroupsScreen extends BaseScreen {

    private final ViewGroupsController controller;

    private JComboBox<String> neighborhoodBox;
    private JTable table;

    // Groups displayed in the table
    private final List<ViewGroupsModel.Group> shownGroups =
            new ArrayList<>();

    // Table cells cannot be edited
    private final DefaultTableModel tableModel =
            new DefaultTableModel(
                    new String[]{
                            "Neighborhood",
                            "Group Name",
                            "Members"
                    }, 0) {

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public ViewGroupsScreen() {

        super("View Neighborhoods and Groups");

        controller = new ViewGroupsController();

        // ---------- Neighborhood Dropdown ----------

        neighborhoodBox = createComboBox(
                new String[]{ViewGroupsController.ALL_NEIGHBORHOODS}
        );

        try {

            neighborhoodBox.removeAllItems();

            for (String neighborhood : controller.getNeighborhoods()) {
                neighborhoodBox.addItem(neighborhood);
            }

        } catch (SQLException ex) {

            neighborhoodBox.removeAllItems();

            neighborhoodBox.addItem(
                    ViewGroupsController.ALL_NEIGHBORHOODS
            );

            showError(
                    "Could not load neighborhoods.\n"
                    + ex.getMessage()
            );
        }

        // ---------- Table Design ----------

        table = new JTable(tableModel);

        table.setFont(FIELD_FONT);
        table.setRowHeight(28);

        table.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        table.setSelectionBackground(LEAF_GREEN);

        table.getTableHeader().setFont(LABEL_FONT);
        table.getTableHeader().setBackground(MEDIUM_GREEN);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setReorderingAllowed(false);

        table.getColumnModel()
                .getColumn(1)
                .setPreferredWidth(250);

        JScrollPane tableScroll = new JScrollPane(table);

        tableScroll.setPreferredSize(
                new Dimension(600, 200)
        );

        tableScroll.getViewport().setBackground(Color.WHITE);

        // ---------- Form ----------

        JPanel card = createCard("Neighborhoods and Groups");

        addSubtitle(
                card,
                "Select a neighborhood, then a group to view its members"
        );

        addRow(card, 1, "Neighborhood:", neighborhoodBox);

        GridBagConstraints gbc = position(0, 2);
        gbc.gridwidth = 2;

        form(card).add(tableScroll, gbc);

        // ---------- Buttons ----------

        JButton membersButton = createButton("View Members");
        JButton exitButton = createLightButton("Exit");

        addButtons(card, 3, membersButton, exitButton);

        contentPanel.add(card);

        // ---------- Actions ----------

        neighborhoodBox.addActionListener(e -> loadTable());

        membersButton.addActionListener(e -> viewMembers());

        exitButton.addActionListener(e -> {

            if (confirm("Do you want to exit this screen?")) {
                dispose();
            }
        });

        // Load all groups initially
        loadTable();

        setVisible(true);
    }

    // Loads groups according to the selected neighborhood
    private void loadTable() {

        tableModel.setRowCount(0);
        shownGroups.clear();

        try {

            String selectedNeighborhood =
                    (String) neighborhoodBox.getSelectedItem();

            shownGroups.addAll(
                    controller.getGroups(selectedNeighborhood)
            );

            for (ViewGroupsModel.Group group : shownGroups) {

                tableModel.addRow(new Object[]{
                        group.getNeighborhood(),
                        group.getName(),
                        group.getMemberCount()
                });
            }

        } catch (SQLException ex) {

            showError(
                    "Could not load groups.\n"
                    + ex.getMessage()
            );
        }
    }

    // Opens the member list of the selected group
    private void viewMembers() {

        // Check whether a row is selected
        String error = controller.validateRowSelected(
                table.getSelectedRow()
        );

        if (error != null) {
            showError(error);
            return;
        }

        // Get selected group
        ViewGroupsModel.Group group =
                shownGroups.get(table.getSelectedRow());

        try {

            // Check access permission
            String access = controller.checkMemberAccess(group);

            if (access != null) {
                showInfo(access);
                return;
            }

            // Display member list as plain text
            showInfo(controller.buildMemberList(group));

        } catch (SQLException ex) {

            showError(
                    "Could not load members.\n"
                    + ex.getMessage()
            );
        }
    }

    // Runs this screen independently
    public static void main(String[] args) {

        // Testing only: login a demo member if nobody is logged in
        if (DataStore.currentUser == null) {

            try {

                DataStore.currentUser =
                        new LoginModel().authenticate(
                                "member@eams.com",
                                "member123"
                        );

            } catch (SQLException ex) {

                ex.printStackTrace();
            }
        }

        SwingUtilities.invokeLater(
                () -> new ViewGroupsScreen()
        );
    }
}
