
package Common.Controller;

import java.sql.SQLException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.regex.Pattern;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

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
            String email,
            String phone,
            String password,
            String confirmPassword) {

        // ---------- Validation ----------

        if (name == null || !name.trim().matches("[A-Za-z ]{3,50}")) {

            return new SignupResult(false,
                    "Name must contain 3 to 50 letters.",
                    "name", 0);
        }

        if (email == null || !email.matches(
                "[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}")) {

            return new SignupResult(false,
                    "Enter a valid email address.",
                    "email", 0);
        }

        // Phone is optional
        if (phone != null && !phone.trim().isEmpty()
                && !phone.matches("03[0-9]{9}")) {

            return new SignupResult(false,
                    "Phone number must have 11 digits and start with 03.",
                    "phone", 0);
        }

        if (password == null ||
                !password.matches("(?=.*[A-Za-z])(?=.*[0-9])\\S{8,20}")) {

            return new SignupResult(false,
                    "Password must have 8 to 20 characters with a letter and a number.",
                    "password", 0);
        }

        if (confirmPassword == null ||
                !password.equals(confirmPassword)) {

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

            // Hash password before storing it
            String passwordHash = hashPassword(password);

            // Insert new user
            int userId = model.insertUser(
                    name.trim(),
                    email.trim(),
                    phone == null || phone.trim().isEmpty()
                            ? null : phone.trim(),
                    passwordHash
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

        } catch (Exception ex) {

            ex.printStackTrace();

            return new SignupResult(false,
                    "Password processing failed. Please try again.",
                    "", 0);
        }
    }

    // Hash password using PBKDF2 with a unique salt
    private String hashPassword(String password) throws Exception {

        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);

        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                salt,
                210000,
                256
        );

        try {

            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

            byte[] hash = factory.generateSecret(spec).getEncoded();

            return "PBKDF2$210000$"
                    + Base64.getEncoder().encodeToString(salt)
                    + "$"
                    + Base64.getEncoder().encodeToString(hash);

        } finally {
            spec.clearPassword();
        }
    }
}