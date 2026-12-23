package Mahnoor;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.FontUIResource;
import java.awt.*;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

public class CreateAccount extends JFrame {

    // ---------- Same style as MainFrame ----------
    private static final Color FIELD_BG = new Color(245, 246, 250);
    private static final Color FIELD_BORDER = new Color(220, 224, 232);
    private static final Color SUBMIT_BG = new Color(38, 100, 150);
    private static final Color CANCEL_BG = new Color(220, 224, 230);
    private static final Font LABEL_FONT = new Font("Arial", Font.BOLD, 14);
    private static final Font FIELD_FONT = new Font("Arial", Font.PLAIN, 14);

    // Validation rules
    private static final Pattern NAME_PATTERN =
            Pattern.compile("^[A-Za-z ]{2,50}$");
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    // Demo-only duplicate check. Replace with a database check in the complete system.
    private static final Set<String> registeredEmails = new HashSet<>();

    private final JTextField nameField = new JTextField();
    private final JTextField emailField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JPasswordField confirmPasswordField = new JPasswordField();

    private final JButton createButton = new JButton("Create Account");
    private final JButton cancelButton = new JButton("Cancel");

    public CreateAccount() {
        applyDialogStyle();

        setTitle("Create Account");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Color.WHITE);

        // ----- Heading -----
        JLabel heading = new JLabel("Create Account", SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 26));
        heading.setForeground(new Color(40, 70, 100));
        heading.setOpaque(true);
        heading.setBackground(Color.WHITE);
        heading.setBorder(new EmptyBorder(25, 0, 10, 0));
        add(heading, BorderLayout.NORTH);

        // ----- Form -----
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(new EmptyBorder(25, 100, 25, 100));

        styleField(nameField);
        styleField(emailField);
        styleField(passwordField);
        styleField(confirmPasswordField);

        addRow(formPanel, 0, "Full Name:", nameField);
        addRow(formPanel, 1, "Email Address:", emailField);
        addRow(formPanel, 2, "Password:", passwordField);
        addRow(formPanel, 3, "Confirm Password:", confirmPasswordField);

        add(formPanel, BorderLayout.CENTER);

        // ----- Buttons -----
        styleButton(createButton, SUBMIT_BG, Color.WHITE);
        styleButton(cancelButton, CANCEL_BG, new Color(40, 40, 40));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 15));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(new EmptyBorder(0, 0, 20, 0));
        buttonPanel.add(createButton);
        buttonPanel.add(cancelButton);
        add(buttonPanel, BorderLayout.SOUTH);

        // ----- Actions -----
        createButton.addActionListener(e -> onCreateAccount());
        cancelButton.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(createButton);

        setVisible(true);
    }

    // ================= Registration + validation =================
    private void onCreateAccount() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim().toLowerCase();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());

        // 1) Missing field check
        java.util.List<String> missing = new java.util.ArrayList<>();

        if (name.isEmpty()) missing.add("Full Name");
        if (email.isEmpty()) missing.add("Email Address");
        if (password.isEmpty()) missing.add("Password");
        if (confirmPassword.isEmpty()) missing.add("Confirm Password");

        if (!missing.isEmpty()) {
            showMessage("Please fill in the required field(s):\n- "
                    + String.join("\n- ", missing), JOptionPane.WARNING_MESSAGE);
            if (name.isEmpty()) nameField.requestFocus();
            else if (email.isEmpty()) emailField.requestFocus();
            else if (password.isEmpty()) passwordField.requestFocus();
            else confirmPasswordField.requestFocus();
            return;
        }

        // 2) Invalid details check
        java.util.List<String> errors = new java.util.ArrayList<>();

        if (!NAME_PATTERN.matcher(name).matches()) {
            errors.add("Name must contain 2-50 letters and spaces only.");
        }

        if (!EMAIL_PATTERN.matcher(email).matches()) {
            errors.add("Enter a valid email address, for example name@example.com.");
        }

        if (password.length() < 8
                || !password.matches(".*[A-Z].*")
                || !password.matches(".*[a-z].*")
                || !password.matches(".*\\d.*")
                || !password.matches(".*[^A-Za-z0-9].*")) {
            errors.add("Password must be at least 8 characters and include uppercase, "
                    + "lowercase, a number, and a special character.");
        }

        if (!password.equals(confirmPassword)) {
            errors.add("Password and Confirm Password do not match.");
        }

        if (registeredEmails.contains(email)) {
            errors.add("This email is already registered. Please use another email.");
        }

        if (!errors.isEmpty()) {
            showMessage("Please correct the following:\n- "
                    + String.join("\n- ", errors), JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 3) Verification step (simulated for this standalone GUI)
        String verificationCode = String.format("%06d",
                new java.security.SecureRandom().nextInt(1000000));

        JOptionPane.showMessageDialog(this,
                "A verification code has been sent to:\n" + email
                        + "\n\nDEMO MODE: Your verification code is " + verificationCode
                        + "\n\nIn the complete system, this code would be sent by email.",
                "Email Verification", JOptionPane.INFORMATION_MESSAGE);

        String enteredCode = JOptionPane.showInputDialog(
                this, "Enter the 6-digit verification code:");

        if (enteredCode == null) {
            showMessage("Account creation was cancelled. Email verification is still required.",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!enteredCode.trim().equals(verificationCode)) {
            showMessage("Invalid verification code. The account was not created.",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 4) Account created only after successful verification
        registeredEmails.add(email);

        showMessage("Email verified successfully.\nYour account has been created.",
                JOptionPane.INFORMATION_MESSAGE);
        dispose();
    }

    // ================= Message boxes =================
    private void applyDialogStyle() {
        Font boldFont = new FontUIResource(new Font("Arial", Font.BOLD, 14));
        UIManager.put("OptionPane.messageFont", boldFont);
        UIManager.put("OptionPane.buttonFont", boldFont);
        UIManager.put("OptionPane.messageForeground", new Color(51, 51, 51));
    }

    private void showMessage(String message, int type) {
        JOptionPane.showMessageDialog(this, message, "Create Account", type);
    }

    // ================= UI helpers =================
    private void addRow(JPanel panel, int row, String labelText, JComponent field) {
        JLabel label = new JLabel(labelText);
        label.setFont(LABEL_FONT);
        label.setForeground(new Color(40, 40, 40));

        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0;
        c.weightx = 0.4;
        c.insets = new Insets(12, 0, 12, 10);
        panel.add(label, c);

        c.gridx = 1;
        c.weightx = 0.6;
        c.insets = new Insets(12, 0, 12, 0);
        panel.add(field, c);
    }

    private void styleField(JTextField field) {
        field.setFont(FIELD_FONT);
        field.setBackground(FIELD_BG);
        field.setPreferredSize(new Dimension(150, 36));
        field.setBorder(new CompoundBorder(
                new LineBorder(FIELD_BORDER), new EmptyBorder(2, 8, 2, 8)));
    }

    private void styleButton(JButton button, Color bg, Color fg) {
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBackground(bg);
        button.setForeground(fg);
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(155, 42));
    }

    // Run this screen alone for testing.
    public static void main(String[] args) {
        SwingUtilities.invokeLater(CreateAccount::new);
    }
}
