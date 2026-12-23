// package Common.View;

// import Asma.DataStore;
// import Asma.View.CreateGroup;
// import Asma.View.ManageNeighborhoods;

// import Saira.View.ViewGroupsScreen;
// import Saira.View.JoinGroupScreen;
// import Saira.View.ViewActivitiesScreen;

// import javax.swing.*;
// import java.awt.*;

// public class HomeScreen extends BaseScreen {

//     public HomeScreen() {

//         super("Home");

//         // ---------- Current User ----------
//         DataStore.User user = DataStore.currentUser;

//         // Check whether a user is logged in
//         if (user == null) {

//             JOptionPane.showMessageDialog(
//                     this,
//                     "Please log in first.",
//                     "Login Required",
//                     JOptionPane.WARNING_MESSAGE
//             );

//             new Login().setVisible(true);
//             dispose();
//             return;
//         }

//         // ---------- Welcome Card ----------
//         JPanel card = createCard("Welcome, " + user.name);

//         JLabel roleLabel = new JLabel(
//                 "Logged in as " + user.role + "   |   ID: " + user.id,
//                 SwingConstants.CENTER
//         );

//         roleLabel.setFont(FIELD_FONT);
//         roleLabel.setForeground(MEDIUM_GREEN);

//         GridBagConstraints gbc = position(0, 0);
//         gbc.gridwidth = 2;
//         gbc.insets = new Insets(0, 10, 25, 10);

//         form(card).add(roleLabel, gbc);

//         // ---------- Create Buttons ----------

//         JButton manageActivitiesButton =
//                 createMenuButton("Manage Activities");

//         JButton groupButton =
//                 createMenuButton("Create Group");

//         JButton neighborhoodButton =
//                 createMenuButton("Manage Neighborhoods");

//         JButton viewGroupsButton =
//                 createMenuButton("View Neighborhoods and Groups");

//         JButton joinGroupButton =
//                 createMenuButton("Join Group");

//         JButton viewActivitiesButton =
//                 createMenuButton("View Environmental Activities");

//         JButton logoutButton =
//                 createMenuButton("Logout");

//         logoutButton.setBackground(new Color(200, 230, 201));
//         logoutButton.setForeground(DARK_GREEN);

//         // ---------- Menu Layout ----------

//         JPanel menuPanel = new JPanel(
//                 new GridLayout(2, 3, 20, 20)
//         );

//         menuPanel.setOpaque(false);

//         menuPanel.add(manageActivitiesButton);
//         menuPanel.add(groupButton);

//         menuPanel.add(neighborhoodButton);
//         menuPanel.add(viewGroupsButton);

//         menuPanel.add(joinGroupButton);
//         menuPanel.add(viewActivitiesButton);

//         // Add menu to card
//         gbc = position(0, 1);
//         gbc.gridwidth = 2;
//         gbc.fill = GridBagConstraints.HORIZONTAL;
//         gbc.weightx = 1.0;
//         gbc.insets = new Insets(20, 20, 20, 20);

//         form(card).add(menuPanel, gbc);

//         // ---------- Logout Button ----------

//         gbc = position(0, 2);
//         gbc.gridwidth = 2;
//         gbc.fill = GridBagConstraints.HORIZONTAL;
//         gbc.insets = new Insets(10, 20, 20, 20);

//         form(card).add(logoutButton, gbc);

//         contentPanel.add(card);

//         // ---------- Button Actions ----------

//         // Manage Activities
//         manageActivitiesButton.addActionListener(e -> {

//             ManageActivities screen = new ManageActivities();

//             openChild(screen);

//             screen.setVisible(true);
//         });

//         // Create Group
//         groupButton.addActionListener(e -> {

//             CreateGroup screen = new CreateGroup();

//             openChild(screen);

//             screen.setVisible(true);
//         });

//         // Manage Neighborhoods
//         neighborhoodButton.addActionListener(e -> {

//             ManageNeighborhoods screen = new ManageNeighborhoods();

//             openChild(screen);

//             screen.setVisible(true);
//         });

//         // View Neighborhoods and Groups
//         viewGroupsButton.addActionListener(e -> {

//             ViewGroupsScreen screen = new ViewGroupsScreen();

//             openChild(screen);

//             screen.setVisible(true);
//         });

//         // Join Group
//         joinGroupButton.addActionListener(e -> {

//             JoinGroupScreen screen = new JoinGroupScreen();

//             openChild(screen);

//             screen.setVisible(true);
//         });

//         // View Environmental Activities
//         viewActivitiesButton.addActionListener(e -> {

//             ViewActivitiesScreen screen = new ViewActivitiesScreen();

//             openChild(screen);

//             screen.setVisible(true);
//         });

//         // Logout
//         logoutButton.addActionListener(e -> {

//             if (confirm("Do you want to log out?")) {

//                 DataStore.currentUser = null;

//                 new Login().setVisible(true);

//                 dispose();
//             }
//         });
//     }

//     // ---------- Main Method ----------
//     public static void main(String[] args) {

//         SwingUtilities.invokeLater(() ->
//                 new HomeScreen().setVisible(true)
//         );
//     }
// }