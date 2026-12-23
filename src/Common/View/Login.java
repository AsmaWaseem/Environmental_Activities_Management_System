
package Common.View;

import Common.Controller.LoginController;
import Asma.DataStore;

import javax.swing.*;

public class Login extends BaseScreen {

    private LoginController controller;

    private JTextField emailField;
    private JPasswordField passwordField;

    public Login() {

        super("Login");

        controller = new LoginController();

        // ---------- Form ----------
        JPanel card = createCard("Login");

        emailField = createTextField("\\S{0,50}");
        addRow(card, 1, "Email:", emailField);

        passwordField = createPasswordField();
        addRow(card, 2, "Password:", passwordField);

        // ---------- Buttons ----------
        JButton loginButton = createButton("Login");
        JButton signupButton = createButton("Create Account");
        JButton exitButton = createLightButton("Exit");

        addButtons(card, 3, loginButton, signupButton);
        addButtons(card, 4, exitButton);

        contentPanel.add(card);

        // ---------- Actions ----------
        loginButton.addActionListener(e -> login());

        signupButton.addActionListener(e -> {
            new Signup().setVisible(true);
            dispose();
        });

        exitButton.addActionListener(e -> {
            if (confirm("Do you want to exit the application?")) {
                dispose();
            }
        });

        getRootPane().setDefaultButton(loginButton);
    }

    // ---------- Login ----------
    private void login() {

        setBorderColor(emailField, LEAF_GREEN);
        setBorderColor(passwordField, LEAF_GREEN);

        String email = emailField.getText().trim();

        String password =
                new String(passwordField.getPassword());

        if (email.isEmpty()) {
            fail(emailField, "Please enter your email.");
            return;
        }

        if (password.isEmpty()) {
            fail(passwordField, "Please enter your password.");
            return;
        }

        LoginController.LoginResult result =
                controller.login(email, password);

        if (result.success) {

            // Store authenticated user
            DataStore.currentUser = result.user;

            // Open the correct dashboard according to role
            DashboardRouter.openDashboard();

            // Close login screen
            dispose();

        } else {

            passwordField.setText("");

            fail(passwordField, result.message);
        }
    }

    // ---------- Error Handling ----------
    private void fail(JComponent field, String message) {

        setBorderColor(field, ERROR_RED);

        showError(message);

        field.requestFocusInWindow();
    }

    // ---------- Main ----------
    public static void main(String[] args) {

        SwingUtilities.invokeLater(
                () -> new Login().setVisible(true)
        );
    }
}
