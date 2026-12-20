package Common.Controller;

import Asma.DataStore;
import Common.Model.LoginModel;

import java.sql.SQLException;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

// Login Controller
public class LoginController {

    private final LoginModel model;

    public LoginController() {
        model = new LoginModel();
    }

    // Stores the result of login
    public static class LoginResult {

        public final boolean success;
        public final String message;
        public final DataStore.User user;

        public LoginResult(
                boolean success,
                String message,
                DataStore.User user) {

            this.success = success;
            this.message = message;
            this.user = user;
        }
    }

    // Handles login authentication
    public LoginResult login(String email, String password) {

        if (email == null || email.trim().isEmpty()
                || password == null || password.isEmpty()) {

            return new LoginResult(
                    false,
                    "Please enter your email and password.",
                    null
            );
        }

        try {

            // Find user by email
            DataStore.User user =
                    model.findUserByEmail(email.trim());

            if (user == null) {
                return new LoginResult(
                        false,
                        "Incorrect email or password.",
                        null
                );
            }

            // Verify entered password against stored hash
            String storedHash = user.password;

            if (storedHash == null
                    || !verifyPassword(password, storedHash)) {

                return new LoginResult(
                        false,
                        "Incorrect email or password.",
                        null
                );
            }

            return new LoginResult(
                    true,
                    "Login successful.",
                    user
            );

        } catch (SQLException ex) {

            ex.printStackTrace();

            return new LoginResult(
                    false,
                    "Unable to connect to the database.",
                    null
            );

        } catch (GeneralSecurityException | IllegalArgumentException ex) {

            ex.printStackTrace();

            return new LoginResult(
                    false,
                    "Password verification failed. Please contact the administrator.",
                    null
            );
        }
    }

    // Verify PBKDF2 password
    private boolean verifyPassword(
            String enteredPassword,
            String storedHash)
            throws GeneralSecurityException {

        String[] parts = storedHash.split("\\$");

        if (parts.length != 4 || !parts[0].equals("PBKDF2")) {
            return false;
        }

        int iterations = Integer.parseInt(parts[1]);

        // Accept the iteration count used by signup
        if (iterations != 210000) {
            return false;
        }

        byte[] salt = Base64.getDecoder().decode(parts[2]);
        byte[] expectedHash = Base64.getDecoder().decode(parts[3]);

        if (salt.length != 16 || expectedHash.length != 32) {
            return false;
        }

        PBEKeySpec spec = new PBEKeySpec(
                enteredPassword.toCharArray(),
                salt,
                iterations,
                256
        );

        try {

            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

            byte[] actualHash =
                    factory.generateSecret(spec).getEncoded();

            return MessageDigest.isEqual(
                    expectedHash,
                    actualHash
            );

        } finally {
            spec.clearPassword();
        }
    }
}