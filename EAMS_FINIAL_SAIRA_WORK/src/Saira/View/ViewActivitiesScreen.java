
package Saira.View;

import Common.View.BaseScreen;
import Saira.Controller.ViewActivitiesController;

import javax.swing.*;
import java.sql.SQLException;

// ViewActivitiesScreen (View)
// Shows the "View Environmental Activities" screen.
// All checks are done by ViewActivitiesController and
// all data comes from the database through the controller.
public class ViewActivitiesScreen extends BaseScreen {

    // The controller that provides the data and checks of this screen
    private final ViewActivitiesController controller;

    private JComboBox<String> activityBox;

    public ViewActivitiesScreen() {

        super("View Environmental Activities");

        // Create controller
        controller = new ViewActivitiesController();

        // The dropdown has only the "Select Activity" line until the data is loaded
        activityBox = createComboBox(ViewActivitiesController.SELECT_ACTIVITY);

        // Fill the dropdown with the activities of the database
        try {
            activityBox.removeAllItems();
            for (String label : controller.getActivityLabels()) {
                activityBox.addItem(label);
            }
        } catch (SQLException ex) {
            // Keep only the first line so the screen still opens
            activityBox.removeAllItems();
            activityBox.addItem(ViewActivitiesController.SELECT_ACTIVITY);
            showError("Could not load the activities.<br>" + ex.getMessage());
        }

        // ---------- Form ----------
        JPanel card = createCard("View Environmental Activities");
        addSubtitle(card, "Select an activity to see its full information");
        addRow(card, 1, "Activity:", activityBox);

        JButton viewButton = createButton("View Details");
        JButton exitButton = createLightButton("Exit");
        addButtons(card, 2, viewButton, exitButton);

        contentPanel.add(card);

        // ---------- Actions ----------
        viewButton.addActionListener(e -> viewDetails());

        exitButton.addActionListener(e -> {
            if (confirm("Do you want to exit this screen?")) {
                dispose();
            }
        });

        setVisible(true);
    }

    // Runs when the View Details button is clicked
    private void viewDetails() {

        int index = activityBox.getSelectedIndex();

        // The controller checks that a real activity is selected
        String error = controller.validateSelection(index);

        if (error != null) {
            showError(error);
            return;
        }

        // Opens the details window of the selected activity
        ActivityDetailsScreen details =
                new ActivityDetailsScreen(controller.getActivity(index));

        openChild(details);
        details.setVisible(true);
    }

    // Runs this screen independently
    public static void main(String[] args) {

        SwingUtilities.invokeLater(
                () -> new ViewActivitiesScreen()
        );
    }
}
