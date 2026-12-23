package Mahnoor;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class MainMenu extends JFrame {

    // Same colours and fonts used by the other screens
    private static final Color SUBMIT_BG = new Color(38, 100, 150);
    private static final Color CANCEL_BG = new Color(220, 224, 230);
    private static final Font BUTTON_FONT = new Font("Arial", Font.BOLD, 16);

    private final JButton scheduleButton = new JButton("Schedule New Activity");
    private final JButton createAccountButton = new JButton("Create Account");
    private final JButton recordResultButton = new JButton("Record Activity Result");

    public MainMenu() {
        setTitle("Environmental Activities Management System");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Color.WHITE);

        // ----- Heading -----
        JLabel heading = new JLabel(
                "Environmental Activities Management System",
                SwingConstants.CENTER
        );
        heading.setFont(new Font("Arial", Font.BOLD, 24));
        heading.setForeground(new Color(40, 70, 100));
        heading.setBorder(new EmptyBorder(45, 20, 15, 20));
        add(heading, BorderLayout.NORTH);

        // ----- Short instruction -----
        JLabel instruction = new JLabel(
                "Select a screen to continue",
                SwingConstants.CENTER
        );
        instruction.setFont(new Font("Arial", Font.PLAIN, 16));
        instruction.setForeground(new Color(90, 90, 90));

        // ----- Navigation buttons -----
        JPanel buttonPanel = new JPanel(new GridLayout(3, 1, 0, 22));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(new EmptyBorder(35, 180, 45, 180));

        styleButton(scheduleButton, SUBMIT_BG, Color.WHITE);
        styleButton(createAccountButton, CANCEL_BG, new Color(40, 40, 40));
        styleButton(recordResultButton, SUBMIT_BG, Color.WHITE);

        buttonPanel.add(scheduleButton);
        buttonPanel.add(createAccountButton);
        buttonPanel.add(recordResultButton);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(Color.WHITE);
        centerPanel.add(instruction, BorderLayout.NORTH);
        centerPanel.add(buttonPanel, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        // ----- Button actions -----
        scheduleButton.addActionListener(e -> new MainFrame());
        createAccountButton.addActionListener(e -> new CreateAccount());
        recordResultButton.addActionListener(e -> new RecordActivityResult());

        setVisible(true);
    }

    private void styleButton(JButton button, Color background, Color foreground) {
        button.setFont(BUTTON_FONT);
        button.setBackground(background);
        button.setForeground(foreground);
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(300, 55));
    }
}
