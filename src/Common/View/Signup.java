package Common.View;

import javax.swing.*;
import java.awt.*;

import Common.Controller.SignupController;

// Signup screen (View)
public class Signup extends BaseScreen {

    private SignupController controller;

    // Input fields
    private JTextField nameField;
    private JTextField fatherNameField;
    private JTextField emailField;
    private JTextField phoneField;

    private JPasswordField passwordField;
    private JPasswordField confirmField;

    private JTextArea addressField;
    private JScrollPane addressScroll;

    private JRadioButton maleButton;
    private JRadioButton femaleButton;
    private ButtonGroup genderGroup;

    public Signup() {

        super("Signup");

        // Create controller
        controller = new SignupController();

        // ---------- Input Fields ----------
        nameField = createTextField("[A-Za-z ]{0,50}");
        fatherNameField = createTextField("[A-Za-z ]{0,50}");
        emailField = createTextField("\\S{0,50}");
        phoneField = createTextField("[0-9]{0,11}");

        passwordField = createPasswordField();
        confirmField = createPasswordField();

        addressField = new JTextArea(3, 20);
        addressScroll = new JScrollPane(addressField);

        // ---------- Address Box ----------
        addressField.setFont(FIELD_FONT);
        addressField.setLineWrap(true);
        addressField.setWrapStyleWord(true);

        limitInput(addressField, "[A-Za-z0-9 ,./#\\-]{0,150}");

        addressScroll.setPreferredSize(
                new Dimension(FIELD_SIZE.width, 60)
        );

        addressScroll.setBorder(
                BorderFactory.createLineBorder(LEAF_GREEN)
        );

        // ---------- Gender ----------
        maleButton = new JRadioButton("Male");
        femaleButton = new JRadioButton("Female");

        genderGroup = new ButtonGroup();

        genderGroup.add(maleButton);
        genderGroup.add(femaleButton);

        // Male is selected by default.
        maleButton.setSelected(true);

        JPanel genderPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 5, 0)
        );

        maleButton.setBackground(Color.WHITE);
        femaleButton.setBackground(Color.WHITE);

        genderPanel.add(maleButton);
        genderPanel.add(femaleButton);

        // ---------- Form ----------
        JPanel card = createCard("Create Account");

        addRow(card, 1, "Name:", nameField);
        addRow(card, 2, "Father Name:", fatherNameField);
        addRow(card, 3, "Email:", emailField);
        addRow(card, 4, "Phone (03XXXXXXXXX):", phoneField);
        addRow(card, 5, "Address:", addressScroll);
        addRow(card, 6, "Gender:", genderPanel);
        addRow(card, 7, "Password:", passwordField);
        addRow(card, 8, "Confirm Password:", confirmField);

        JLabel hint = new JLabel(
                "Password: 8 to 20 characters with a letter and a number"
        );

        hint.setForeground(MEDIUM_GREEN);

        form(card).add(hint, position(1, 9));

        // ---------- Buttons ----------
        JButton submitButton = createButton("Submit");
        JButton clearButton = createLightButton("Clear");
        JButton backButton = createLightButton("Back to Login");

        addButtons(card, 10, submitButton, clearButton, backButton);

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
        String fatherName = fatherNameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String address = addressField.getText().trim();

        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmField.getPassword());

        String gender = "";

        if (maleButton.isSelected()) {
            gender = "Male";
        } else if (femaleButton.isSelected()) {
            gender = "Female";
        }

        // Ask for confirmation
        if (!confirm("Do you want to create this account?")) {
            return;
        }

        // Send information to Controller
        SignupController.SignupResult result =
                controller.createAccount(
                        name,
                        fatherName,
                        email,
                        phone,
                        address,
                        gender,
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
                + ". Please log in."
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

            case "fatherName":
                fail(fatherNameField, fatherNameField, result.message);
                break;

            case "email":
                fail(emailField, emailField, result.message);
                break;

            case "phone":
                fail(phoneField, phoneField, result.message);
                break;

            case "address":
                fail(addressScroll, addressField, result.message);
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
                fatherNameField,
                emailField,
                phoneField,
                passwordField,
                confirmField}) {

            setBorderColor(field, LEAF_GREEN);
        }

        addressScroll.setBorder(
                BorderFactory.createLineBorder(LEAF_GREEN)
        );
    }

    // Empties all inputs
    private void clearForm() {

        nameField.setText("");
        fatherNameField.setText("");
        emailField.setText("");
        phoneField.setText("");

        addressField.setText("");

        passwordField.setText("");
        confirmField.setText("");

        // Restore Male as the default selection.
        maleButton.setSelected(true);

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