# EAMS Screen Design Guide

This guide explains how every EAMS screen is built, so that all three group members can create screens that look and behave the same. All shared settings live in one file, `BaseScreen.java`. A member should never type a color, size or font number inside their own screen. They should use the constants and helper methods described here, so that a change made once in `BaseScreen.java` updates every screen.

## 1. How a screen is built

Every screen is a class that extends `BaseScreen`. The parent class draws the window, the green header with the leaf logo, the leaf background and the footer. A new screen only adds its own form inside a white card. Each screen has its own `main` method, so it can be run alone in VS Code with the Run button, and `Main.java` starts the whole program from the Login screen.

```java
public class MyScreen extends BaseScreen {

    public MyScreen() {
        super("My Screen");                        // Window title: "EAMS - My Screen"

        JPanel card = createCard("My Screen");     // White box with heading
        addRow(card, 1, "Name:", createTextField("[A-Za-z ]{0,50}"));
        addButtons(card, 2, createButton("Save"), createLightButton("Cancel"));
        contentPanel.add(card);                    // Put the card on the screen
    }

    public static void main(String[] args) {       // Lets this screen run alone
        SwingUtilities.invokeLater(() -> new MyScreen().setVisible(true));
    }
}
```

Rows are numbered from 1 because the heading uses the top. To add something that `addRow` cannot do (a table or a hint line), use `form(card).add(component, position(column, row));`.

## 2. Dimensions

| Item | Size (width x height, pixels) | Constant |
|---|---|---|
| Window (minimum, opens maximized) | 1000 x 720 | `WINDOW_SIZE` |
| White card on every screen | 700 x 540 | `CARD_SIZE` |
| Text field, dropdown, password field | 320 x 32 | `FIELD_SIZE` |
| Label column | 200 wide | `LABEL_WIDTH` |
| Normal button | 180 x 38 | `BUTTON_SIZE` |
| Big Home menu button | 360 x 60 | `MENU_BUTTON_SIZE` |
| Popup message text width | 320 | `MESSAGE_WIDTH` |
| Space around every component | 5 top and bottom, 10 left and right | `position()` |

The card is the same size on every screen, so a user never sees the box jump around when moving from one screen to another. The card is as tall as the longest form (Signup), and all forms start directly under the heading. If your screen needs more than 540 pixels of height, tell the group before changing `CARD_SIZE`, because that changes every screen.

## 3. Colors and fonts

| Use | Color | Constant |
|---|---|---|
| Header, footer, headings | Dark green `#1B5E20` | `DARK_GREEN` |
| Main buttons, card border, table header | Medium green `#2E7D32` | `MEDIUM_GREEN` |
| Screen background | Very light green `#F1F8E9` | `LIGHT_GREEN` |
| Field borders, leaves | Soft green `#81C784` | `LEAF_GREEN` |
| Wrong input border | Red `#C62828` | `ERROR_RED` |
| Cancel, Exit, Back, Close buttons | Pale green `#C8E6C9` with dark green text | `createLightButton()` |

All text is Arial. Headings are bold 24, labels are bold 14 and field text is plain 14. A main action (Save, Submit, Join) is always a medium green button, and a leaving action (Cancel, Exit, Back) is always a light button. Read-only information (such as User ID or Date) uses a light green field, so the user can see at once that it cannot be edited.

## 4. Components to use

| Need | Method |
|---|---|
| White form box with heading | `createCard("Heading")` |
| Label with input in a row | `addRow(card, row, "Label:", input)` |
| One or more buttons side by side | `addButtons(card, row, button1, button2)` |
| Green button / light button | `createButton("Text")` / `createLightButton("Text")` |
| Text field that blocks wrong characters | `createTextField("regex")` |
| Password field (no spaces, up to 20) | `createPasswordField()` |
| Field the user cannot edit | `createReadOnlyField("value")` |
| Dropdown (user can only select) | `createComboBox("Select Something")` |

The first item of every dropdown is a "Select ..." line (for example "Select Group"). Your validation must treat index 0 as "nothing chosen".

## 5. Input validation

Validation happens in two steps. The first step stops wrong characters while the user types, using the pattern given to `createTextField`. For example `[0-9]{0,11}` accepts only digits and at most 11 of them, and `[A-Za-z ]{0,50}` accepts only letters and spaces. The second step runs when the user presses the main button. The screen checks the inputs one by one in a fixed order, and on the first mistake it shows an error message, turns that field's border red with `setBorderColor(field, ERROR_RED)`, moves the cursor into it with `requestFocusInWindow()` and stops. Only when every check passes does the screen do its work. Where a choice is fixed (gender, neighborhood, group, activity), use radio buttons or a dropdown instead of a text field, so a wrong value cannot be typed at all.

| Input | Rule used |
|---|---|
| Name, Father Name | Letters and spaces only, 3 to 50 characters |
| Email | Valid format (`name@gmail.com`), no spaces, not already registered |
| Phone | Exactly 11 digits, starting with `03` |
| Address | 10 to 150 characters |
| Password | 8 to 20 characters, at least one letter and one number, no spaces, must match Confirm Password |
| Gender, neighborhood, group, activity | Chosen from radio buttons or dropdowns; the "Select ..." line is not accepted |

## 6. Messages

Every message must be shown with the shared methods, never with a plain `JOptionPane`, so all popups have the same title, icon and width.

| Situation | Method | Title and icon |
|---|---|---|
| A mistake in the input | `showError("...")` | "Input Error", red error icon |
| An action worked | `showSuccess("...")` | "Success", information icon |
| General information or a privacy notice | `showInfo("...")` | "Information", information icon |
| Asking Yes or No before a change, Cancel or Exit | `confirm("...")` returns true for Yes | "Please Confirm", question icon |

Messages are one short sentence in plain English that tells the user what to do, for example "Please select a group." Always ask for confirmation before saving, joining, clearing or leaving a screen with entered data.

## 7. Shared data and moving between screens

`DataStore.java` holds sample users, groups and activities in memory, and `DataStore.currentUser` is the person who is logged in. A database can replace it later without changing the screens much. Data added while the program runs (a new account, a joined group) is lost when it closes. To open another screen from a screen, use `openChild(screen); screen.setVisible(true);`, which hides the current screen and brings it back when the new one is closed. To replace a screen (Login to Home), open the new one and call `dispose()` on the old one.

## 8. Who can see what

Everyone can see neighborhood names, group names and member counts. Member names are shown only to the Admin, the leader of that group and members of that group. Member IDs are shown only to the Admin and the group's leader. The Join Group button appears only for a Group Member.

## 9. Demo accounts

| Role | Email | Password |
|---|---|---|
| Admin | admin@eams.com | admin123 |
| Group Leader | leader@eams.com | leader123 |
| Group Member | member@eams.com | member123 |

## 10. Checklist before sharing a screen

The screen extends `BaseScreen` and has its own `main` method. It uses only the constants and helper methods above, with no typed color or size numbers. Every input has a typing pattern and a check on the main button. Every dropdown starts with a "Select ..." line that is rejected. Every message uses `showError`, `showSuccess`, `showInfo` or `confirm`. Cancel and Exit ask for confirmation. Every variable has a clear name and every block has a `//` comment. The screen compiles and runs alone, and also works when opened from the Home screen.
