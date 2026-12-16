
package Common.View;

import javax.swing.*;          // GUI components
import javax.swing.text.*;     // Controls what users can type
import java.awt.*;             // Layouts, colors, fonts

// BaseScreen is the common template used by all EAMS screens.
public class BaseScreen extends JFrame {

    // ---------- Common colors ----------
    public static final Color DARK_GREEN = new Color(27, 94, 32);
    public static final Color MEDIUM_GREEN = new Color(46, 125, 50);
    public static final Color LIGHT_GREEN = new Color(241, 248, 233);
    public static final Color LEAF_GREEN = new Color(129, 199, 132);
    public static final Color ERROR_RED = new Color(198, 40, 40);

    // ---------- Common sizes ----------
    public static final Dimension WINDOW_SIZE = new Dimension(1000, 720);
    public static final Dimension CARD_SIZE = new Dimension(700, 540);
    public static final Dimension FIELD_SIZE = new Dimension(320, 32);
    public static final Dimension BUTTON_SIZE = new Dimension(180, 38);
    public static final Dimension MENU_BUTTON_SIZE = new Dimension(360, 60);

    public static final int LABEL_WIDTH = 200;
    public static final int MESSAGE_WIDTH = 320;

    // ---------- Common fonts ----------
    public static final Font HEADING_FONT = new Font("Arial", Font.BOLD, 24);
    public static final Font LABEL_FONT = new Font("Arial", Font.BOLD, 14);
    public static final Font FIELD_FONT = new Font("Arial", Font.PLAIN, 14);

    // Applies common styling to message dialogs.
    static {
        UIManager.put("OptionPane.background", Color.WHITE);
        UIManager.put("Panel.background", Color.WHITE);
        UIManager.put("OptionPane.messageFont", FIELD_FONT);
        UIManager.put("OptionPane.buttonFont", LABEL_FONT);
    }

    // Main content area of the screen.
    protected JPanel contentPanel;

    // Stores the screen that opened the current screen.
    private BaseScreen parentScreen = null;

    // ---------- Constructor ----------
    public BaseScreen(String title) {

        setTitle("EAMS - " + title);
        setSize(WINDOW_SIZE);
        setMinimumSize(WINDOW_SIZE);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLayout(new BorderLayout());

        // Add the common header.
        add(createHeader(), BorderLayout.NORTH);

        // Create the main content area with the leaf background.
        contentPanel = new LeafPanel();
        contentPanel.setLayout(new GridBagLayout());

        // Add scrolling support to the content area.
        JScrollPane scroll = new JScrollPane(contentPanel);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        add(scroll, BorderLayout.CENTER);

        // Add the common footer.
        add(createFooter(), BorderLayout.SOUTH);

        // Return to the parent screen when this screen is closed.
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                if (parentScreen != null && parentScreen.isDisplayable()) {
                    parentScreen.setVisible(true);
                }
            }
        });
    }

    // Opens another screen and remembers the current screen as its parent.
    protected void openChild(BaseScreen child) {
        child.parentScreen = this;
        setVisible(false);
    }

    // Closes the current screen.
    protected void goBack() {
        dispose();
    }

    // ================= HEADER AND FOOTER =================

    // Creates the common header.
    private JPanel createHeader() {

        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 12));
        header.setBackground(DARK_GREEN);

        // Draw the leaf logo.
        JPanel logo = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawLeaf((Graphics2D) g, 6, 32, 42, -35, LEAF_GREEN);
            }
        };

        logo.setPreferredSize(new Dimension(50, 40));
        logo.setOpaque(false);

        // Display the system name.
        JLabel systemName = new JLabel(
                "Environmental Activities Management System");

        systemName.setFont(HEADING_FONT);
        systemName.setForeground(Color.WHITE);

        header.add(logo);
        header.add(systemName);

        return header;
    }

    // Creates the common footer.
    private JPanel createFooter() {

        JPanel footer = new JPanel();
        footer.setBackground(DARK_GREEN);

        JLabel footerText = new JLabel(
                "EAMS - Together for a greener environment");

        footerText.setForeground(Color.WHITE);

        footer.add(footerText);

        return footer;
    }

    // ================= COMMON COMPONENTS =================

    // Creates a white card with a heading and a form area.
    protected JPanel createCard(String headingText) {

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(MEDIUM_GREEN, 2));
        card.setPreferredSize(CARD_SIZE);

        // Card heading.
        JLabel heading = new JLabel(headingText, SwingConstants.CENTER);
        heading.setFont(HEADING_FONT);
        heading.setForeground(DARK_GREEN);
        heading.setBorder(BorderFactory.createEmptyBorder(22, 0, 8, 0));

        card.add(heading, BorderLayout.NORTH);

        // Form area inside the card.
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.WHITE);
        top.add(form, BorderLayout.NORTH);

        card.add(top, BorderLayout.CENTER);

        // Store the form so other methods can access it.
        card.putClientProperty("form", form);

        return card;
    }

    // Returns the form panel stored inside a card.
    protected JPanel form(JPanel card) {
        return (JPanel) card.getClientProperty("form");
    }

    // Sets the position and spacing of a component in GridBagLayout.
    protected GridBagConstraints position(int x, int y) {

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.gridx = x;
        gbc.gridy = y;
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        return gbc;
    }

    // Adds a subtitle below the card heading.
    protected void addSubtitle(JPanel card, String subtitle) {

        JLabel label = new JLabel(subtitle, SwingConstants.CENTER);
        label.setFont(FIELD_FONT);
        label.setForeground(MEDIUM_GREEN);

        GridBagConstraints gbc = position(0, 0);
        gbc.gridwidth = 2;

        form(card).add(label, gbc);
    }

    // Adds a label and its input component to a form.
    protected void addRow(JPanel card, int row, String text,
                          JComponent input) {

        JLabel label = new JLabel(text);
        label.setFont(LABEL_FONT);
        label.setPreferredSize(
                new Dimension(LABEL_WIDTH, FIELD_SIZE.height));

        form(card).add(label, position(0, row));
        form(card).add(input, position(1, row));
    }

    // Adds one or more buttons to a form.
    protected void addButtons(JPanel card, int row, JButton... buttons) {

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        panel.setBackground(Color.WHITE);

        for (JButton button : buttons) {
            panel.add(button);
        }

        GridBagConstraints gbc = position(0, row);
        gbc.gridwidth = 2;

        if (buttons.length > 0
                && buttons[0].getPreferredSize().equals(MENU_BUTTON_SIZE)) {
            gbc.insets = new Insets(8, 10, 8, 10);
        }

        form(card).add(panel, gbc);
    }

    // Creates a green button.
    protected JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setFont(LABEL_FONT);
        button.setBackground(MEDIUM_GREEN);
        button.setForeground(Color.WHITE);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(BUTTON_SIZE);

        return button;
    }

    // Creates a larger button for the home screen.
    protected JButton createMenuButton(String text) {

        JButton button = createButton(text);

        button.setFont(new Font("Arial", Font.BOLD, 16));
        button.setPreferredSize(MENU_BUTTON_SIZE);

        return button;
    }

    // Creates a light-green button.
    protected JButton createLightButton(String text) {

        JButton button = createButton(text);

        button.setBackground(new Color(200, 230, 201));
        button.setForeground(DARK_GREEN);

        return button;
    }

    // Creates a text field and applies its input restrictions.
    protected JTextField createTextField(String allowedPattern) {

        JTextField field = new JTextField();

        styleInput(field);
        limitInput(field, allowedPattern);

        return field;
    }

    // Creates a password field with a maximum of 20 non-space characters.
    protected JPasswordField createPasswordField() {

        JPasswordField field = new JPasswordField();

        styleInput(field);
        limitInput(field, "\\S{0,20}");

        return field;
    }

    // Creates a field that users can view but cannot edit.
    protected JTextField createReadOnlyField(String value) {

        JTextField field = new JTextField(value);

        styleInput(field);
        field.setEditable(false);
        field.setBackground(LIGHT_GREEN);

        return field;
    }

    // Creates a dropdown list.
    protected JComboBox<String> createComboBox(String... items) {

        JComboBox<String> box = new JComboBox<>(items);

        box.setFont(FIELD_FONT);
        box.setBackground(Color.WHITE);
        box.setPreferredSize(FIELD_SIZE);

        return box;
    }

    // Applies common styling to text fields.
    private void styleInput(JTextField field) {

        field.setFont(FIELD_FONT);
        field.setPreferredSize(FIELD_SIZE);

        setBorderColor(field, LEAF_GREEN);
    }

    // Changes the border color of an input component.
    protected void setBorderColor(JComponent input, Color color) {

        input.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color, 1),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
    }

    // Restricts the characters users can enter according to a pattern.
    protected void limitInput(JTextComponent input, String pattern) {

        ((AbstractDocument) input.getDocument()).setDocumentFilter(
                new DocumentFilter() {

            @Override
            public void replace(FilterBypass fb, int offset, int length,
                                String text, AttributeSet attrs)
                    throws BadLocationException {

                String old = fb.getDocument().getText(
                        0, fb.getDocument().getLength());

                String added = (text == null) ? "" : text;

                String result = old.substring(0, offset)
                        + added
                        + old.substring(offset + length);

                // Accept the new text only if it matches the pattern.
                if (result.matches(pattern)) {
                    super.replace(fb, offset, length, text, attrs);
                } else {
                    Toolkit.getDefaultToolkit().beep();
                }
            }
        });
    }

    // ================= COMMON MESSAGES =================

    
    // Formats messages so they do not become too wide.
    // Also handles HTML tags and line breaks safely.
    private String wrap(String message) {

        if (message == null) {
            message = "";
        }

        // Convert existing HTML line breaks into normal line breaks
        message = message.replace("<br>", "\n")
                .replace("<br/>", "\n")
                .replace("<br />", "\n");

        // Escape HTML special characters
        message = message.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");

        // Convert line breaks for HTML display
        message = message.replace("\n", "<br>");

        return "<html><body style='width:" + MESSAGE_WIDTH + "px'>"
                + message
                + "</body></html>";
    }


    // Displays an error message.
    protected void showError(String message) {

        JOptionPane.showMessageDialog(this, wrap(message), "Input Error",
                JOptionPane.ERROR_MESSAGE);
    }

    // Displays a success message.
    protected void showSuccess(String message) {

        JOptionPane.showMessageDialog(this, wrap(message), "Success",
                JOptionPane.INFORMATION_MESSAGE);
    }

    // Displays an information message.
    protected void showInfo(String message) {

        JOptionPane.showMessageDialog(this, wrap(message), "Information",
                JOptionPane.INFORMATION_MESSAGE);
    }

    // Asks the user to confirm an action.
    protected boolean confirm(String question) {

        return JOptionPane.showConfirmDialog(this, wrap(question),
                "Please Confirm", JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    // ================= LEAF DESIGN =================

    // Draws a decorative leaf.
    private static void drawLeaf(Graphics2D g, int x, int y, int length,
                                 int angle, Color color) {

        Graphics2D leaf = (Graphics2D) g.create();

        leaf.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        leaf.translate(x, y);
        leaf.rotate(Math.toRadians(angle));

        java.awt.geom.Path2D shape =
                new java.awt.geom.Path2D.Double();

        shape.moveTo(0, 0);
        shape.quadTo(length / 2.0, -length / 2.0, length, 0);
        shape.quadTo(length / 2.0, length / 2.0, 0, 0);

        leaf.setColor(color);
        leaf.fill(shape);

        leaf.setColor(DARK_GREEN);
        leaf.drawLine(0, 0, length * 3 / 4, 0);

        leaf.dispose();
    }

    // Custom panel that displays decorative leaves in the background.
    private static class LeafPanel extends JPanel {

        LeafPanel() {
            setBackground(LIGHT_GREEN);
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g;

            int w = getWidth();
            int h = getHeight();

            // Draw leaves in opposite corners.
            drawLeaf(g2, 0, 0, 150, 20, LEAF_GREEN);
            drawLeaf(g2, 0, 0, 120, 60, MEDIUM_GREEN);

            drawLeaf(g2, w, h, 180, 200, LEAF_GREEN);
            drawLeaf(g2, w, h, 130, 245, MEDIUM_GREEN);
        }
    }
}
