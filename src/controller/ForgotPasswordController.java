
package controller;

import dao.PasswordResetDao;
import java.security.SecureRandom;

public class ForgotPasswordController {

    private final PasswordResetDao passwordResetDao;
    private String errorMessage;

    public ForgotPasswordController() {
        passwordResetDao = new PasswordResetDao();
    }

    public String generateVerificationCode(String email) {
        try {
            email = validateEmail(email);

            SecureRandom random = new SecureRandom();
            String code = String.format(
                    "%06d", random.nextInt(1000000)
            );

            boolean saved = passwordResetDao.saveVerificationCode(
                    email, code
            );

            if (!saved) {
                throw new IllegalStateException(
                        "Could not save verification code."
                );
            }

            errorMessage = null;

            // Demo only: return the code for displaying in the test UI.
            // Production version must send it through an email service.
            return code;

        } catch (Exception e) {
            errorMessage = e.getMessage();
            return null;
        }
    }

    public boolean verifyCode(String email, String code) {
        try {
            email = validateEmail(email);

            if (code == null || !code.trim().matches("\\d{6}")) {
                throw new IllegalArgumentException(
                        "Enter a valid six-digit verification code."
                );
            }

            boolean valid = passwordResetDao.verifyCode(
                    email, code.trim()
            );

            if (!valid) {
                throw new IllegalArgumentException(
                        "Invalid or expired verification code."
                );
            }

            errorMessage = null;
            return true;

        } catch (Exception e) {
            errorMessage = e.getMessage();
            return false;
        }
    }

    public boolean resetPassword(
            String email,
            String code,
            String newPassword,
            String confirmPassword) {

        try {
            email = validateEmail(email);

            if (code == null || !code.trim().matches("\\d{6}")) {
                throw new IllegalArgumentException(
                        "Enter a valid six-digit verification code."
                );
            }

            if (newPassword == null || newPassword.length() < 8) {
                throw new IllegalArgumentException(
                        "Password must contain at least 8 characters."
                );
            }

            if (!newPassword.matches(".*[A-Z].*")) {
                throw new IllegalArgumentException(
                        "Password must contain at least one uppercase letter."
                );
            }

            if (!newPassword.matches(".*[a-z].*")) {
                throw new IllegalArgumentException(
                        "Password must contain at least one lowercase letter."
                );
            }

            if (!newPassword.matches(".*\\d.*")) {
                throw new IllegalArgumentException(
                        "Password must contain at least one number."
                );
            }

            if (confirmPassword == null
                    || !newPassword.equals(confirmPassword)) {
                throw new IllegalArgumentException(
                        "Passwords do not match."
                );
            }

            boolean success = passwordResetDao.resetPassword(
                    email,
                    code.trim(),
                    newPassword
            );

            if (!success) {
                throw new IllegalArgumentException(
                        "Password reset failed. The code may be invalid or expired."
                );
            }

            errorMessage = null;
            return true;

        } catch (Exception e) {
            errorMessage = e.getMessage();
            return false;
        }
    }

    private String validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Email address is required."
            );
        }

        email = email.trim();

        if (!email.matches(
                "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new IllegalArgumentException(
                    "Enter a valid email address."
            );
        }

        return email;
    }

    public String getErrorMessage() {
        return errorMessage == null
                ? "An unexpected password reset error occurred."
                : errorMessage;
    }
}
