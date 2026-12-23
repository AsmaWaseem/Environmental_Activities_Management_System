
package Common.View;

import javax.swing.*;
import Common.Controller.SignupController;

// Signup screen (View)
public class Signup extends BaseScreen {

    private SignupController controller;

    // Input fields
    private JTextField nameField;
    private JTextField emailField;
    private JTextField phoneField;

    private JPasswordField passwordField;
    private JPasswordField confirmField;

    public Signup() {

        super("Signup");

        // Create controller
        controller = new SignupController();

        // ---------- Input Fields ----------
        nameField = createTextField("[A-Za-z ]{0,50}");
        emailField = createTextField("\\S{0,50}");
        phoneField = createTextField("[0-9]{0,11}");

        passwordField = createPasswordField();
        confirmField = createPasswordField();

        // ---------- Form ----------
        JPanel card = createCard("Create Account");

        addRow(card, 1, "Name:", nameField);
        addRow(card, 2, "Email:", emailField);
        addRow(card, 3, "Phone (03XXXXXXXXX):", phoneField);
        addRow(card, 4, "Password:", passwordField);
        addRow(card, 5, "Confirm Password:", confirmField);

        JLabel hint = new JLabel(
                "Password: 8 to 20 characters with a letter and a number"
        );

        hint.setForeground(MEDIUM_GREEN);

        form(card).add(hint, position(1, 6));

        // ---------- Buttons ----------
        JButton submitButton = createButton("Submit");
        JButton clearButton = createLightButton("Clear");
        JButton backButton = createLightButton("Back to Login");

        addButtons(card, 7, submitButton, clearButton, backButton);

        contentPanel.add(card);

        // ---------- Button Actions ----------
        submitButton.addActionListener(e -> submit());

        clearButton.addActionListener(e -> {

            if (confirm("Do you want to clear all fields?")) {
                clearForm();
            }
        });

        backButton.addActionListener(e -> {

            if (confirm(
                    "Go back to Login? Entered information will be lost.")) {

                openLogin();
            }
        });

        getRootPane().setDefaultButton(submitButton);
    }

    // Handles signup submission
    private void submit() {

        resetBorders();

        // Get values from input fields
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();

        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmField.getPassword());

        // Ask for confirmation
        if (!confirm("Do you want to create this account?")) {
            return;
        }

        // Send information to Controller
        SignupController.SignupResult result =
                controller.createAccount(
                        name,
                        email,
                        phone,
                        password,
                        confirmPassword
                );

        // Check result
        if (!result.success) {
            handleError(result);
            return;
        }

        // Show success message
        showSuccess(
                "Account created for " + name
                + ". Your User ID is " + result.userId
                + ". Your role is Group Member."
                + " Please log in."
        );

        openLogin();
    }

    // Displays errors returned by Controller
    private void handleError(SignupController.SignupResult result) {

        String field = result.field;

        switch (field) {

            case "name":
                fail(nameField, nameField, result.message);
                break;

            case "email":
                fail(emailField, emailField, result.message);
                break;

            case "phone":
                fail(phoneField, phoneField, result.message);
                break;

            case "password":
                fail(passwordField, passwordField, result.message);
                break;

            case "confirmPassword":
                fail(confirmField, confirmField, result.message);
                break;

            default:
                showError(result.message);
                break;
        }
    }

    // Marks incorrect field in red
    private void fail(
            JComponent box,
            JComponent focus,
            String message) {

        setBorderColor(box, ERROR_RED);

        showError(message);

        focus.requestFocusInWindow();
    }

    // Changes borders back to green
    private void resetBorders() {

        for (JComponent field : new JComponent[]{
                nameField,
                emailField,
                phoneField,
                passwordField,
                confirmField}) {

            setBorderColor(field, LEAF_GREEN);
        }
    }

    // Empties all inputs
    private void clearForm() {

        nameField.setText("");
        emailField.setText("");
        phoneField.setText("");

        passwordField.setText("");
        confirmField.setText("");

        resetBorders();
    }

    // Opens Login screen
    private void openLogin() {

        new Login().setVisible(true);

        dispose();
    }

    // Runs this screen independently
    public static void main(String[] args) {

        SwingUtilities.invokeLater(
                () -> new Signup().setVisible(true)
        );
    }
}
