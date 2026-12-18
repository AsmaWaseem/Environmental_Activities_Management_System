package Common.Controller;

import java.sql.SQLException;

import Common.Model.SignupModel;

// Signup Controller
public class SignupController {

    private SignupModel model;

    public SignupController() {
        model = new SignupModel();
    }

    // Stores the result of signup
    public static class SignupResult {

        public final boolean success;
        public final String message;
        public final String field;
        public final int userId;

        public SignupResult(
                boolean success,
                String message,
                String field,
                int userId) {

            this.success = success;
            this.message = message;
            this.field = field;
            this.userId = userId;
        }
    }

    // Validates inputs and creates account
    public SignupResult createAccount(
            String name,
            String fatherName,
            String email,
            String phone,
            String address,
            String gender,
            String password,
            String confirmPassword) {

        // ---------- Validation ----------

        if (name.length() < 3) {
            return new SignupResult(false,
                    "Name must have at least 3 letters.",
                    "name", 0);
        }

        if (fatherName.length() < 3) {
            return new SignupResult(false,
                    "Father Name must have at least 3 letters.",
                    "fatherName", 0);
        }

        if (!email.matches(
                "[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}")) {

            return new SignupResult(false,
                    "Enter a valid email, for example name@gmail.com",
                    "email", 0);
        }

        if (!phone.matches("03[0-9]{9}")) {
            return new SignupResult(false,
                    "Phone number must have 11 digits and start with 03.",
                    "phone", 0);
        }

        if (address.length() < 10) {
            return new SignupResult(false,
                    "Address must have at least 10 characters.",
                    "address", 0);
        }

        if (gender.isEmpty()) {
            return new SignupResult(false,
                    "Please select your gender.",
                    "gender", 0);
        }

        if (!password.matches("(?=.*[A-Za-z])(?=.*[0-9])\\S{8,20}")) {
            return new SignupResult(false,
                    "Password must have 8 to 20 characters with a letter and a number.",
                    "password", 0);
        }

        if (!password.equals(confirmPassword)) {
            return new SignupResult(false,
                    "Passwords do not match.",
                    "confirmPassword", 0);
        }

        // ---------- Model Operations ----------

        try {

            // Check whether email already exists
            if (model.emailExists(email)) {

                return new SignupResult(false,
                        "An account with this email already exists.",
                        "email", 0);
            }

            // Insert new user
            int userId = model.insertUser(
                    name,
                    fatherName,
                    email,
                    phone,
                    address,
                    gender,
                    password
            );

            if (userId > 0) {

                return new SignupResult(true,
                        "Account created successfully.",
                        "", userId);
            }

            return new SignupResult(false,
                    "Account could not be created.",
                    "", 0);

        } catch (SQLException ex) {

            ex.printStackTrace();

            return new SignupResult(false,
                    "Database error. Could not create account. Please try again.",
                    "", 0);
        }
    }
}