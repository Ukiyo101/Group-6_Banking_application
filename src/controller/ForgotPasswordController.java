
package controller;

import dao.PasswordResetDao;
import java.security.SecureRandom;
import java.util.regex.Pattern;

public class ForgotPasswordController {

    private final PasswordResetDao resetDao = new PasswordResetDao();

    private String errorMessage = "";

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    private final SecureRandom random = new SecureRandom();

    public String generateVerificationCode() {
        int code = random.nextInt(1000000);
        return String.format("%06d", code);
    }

    public boolean isValidEmail(String email) {

        return email != null
                && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    // Call this after generating a code and before sending it by email.
    public boolean saveVerificationCode(String email, String code) {

        errorMessage = "";

        if (!isValidEmail(email)) {
            errorMessage = "Please enter a valid email address.";
            return false;
        }

        if (code == null || !code.matches("[0-9]{6}")) {
            errorMessage = "Invalid verification code.";
            return false;
        }

        boolean saved = resetDao.saveVerificationCode(
                email.trim().toLowerCase(),
                code
        );

        if (!saved) {
            errorMessage = "Could not save verification code.";
        }

        return saved;
    }

    public boolean verifyCode(String email, String code) {

        errorMessage = "";

        if (!isValidEmail(email)) {
            errorMessage = "Please enter a valid email address.";
            return false;
        }

        if (code == null || !code.matches("[0-9]{6}")) {
            errorMessage = "Enter the six-digit verification code.";
            return false;
        }

        boolean verified = resetDao.verifyCode(
                email.trim().toLowerCase(),
                code.trim()
        );

        if (!verified) {
            errorMessage = "Incorrect or expired verification code.";
        }

        return verified;
    }

    public boolean resetPassword(String email,
            String code,
            String newPassword,
            String confirmPassword) {

        errorMessage = "";

        if (!isValidEmail(email)) {
            errorMessage = "Please enter a valid email address.";
            return false;
        }

        if (code == null || !code.matches("[0-9]{6}")) {
            errorMessage = "Enter the six-digit verification code.";
            return false;
        }

        if (newPassword == null || newPassword.length() < 8) {
            errorMessage = "Password must contain at least 8 characters.";
            return false;
        }

        if (!newPassword.matches(".*[A-Z].*")
                || !newPassword.matches(".*[a-z].*")
                || !newPassword.matches(".*[0-9].*")) {
            errorMessage = "Password must contain uppercase, lowercase "
                    + "and numeric characters.";
            return false;
        }

        if (confirmPassword == null
                || !newPassword.equals(confirmPassword)) {
            errorMessage = "Passwords do not match.";
            return false;
        }

        boolean success = resetDao.resetPassword(
                email.trim().toLowerCase(),
                code.trim(),
                newPassword
        );

        if (!success) {
            errorMessage = "Password reset failed. Check your code or try again.";
        }

        return success;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}
