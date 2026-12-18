package controller;

import java.time.LocalDate;
import java.util.Arrays;
import model.UserData;

/**
 * Input rules. Each method returns an error message, or null if the input is fine.
 * The two validate() methods are an example of method overloading.
 */
public final class Validator {

    private static final String EMAIL_PATTERN =
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$";

    private Validator() {
    }

    public static String checkEmail(String email) {
        if (email.isEmpty()) {
            return "Please enter your email.";
        }
        if (!email.matches(EMAIL_PATTERN)) {
            return "Please enter a valid email, for example name@example.com.";
        }
        return null;
    }

    public static String checkPassword(char[] password) {
        if (password.length == 0) {
            return "Please enter your password.";
        }

        if (password.length < 8) {
            return "Password must be at least 8 characters.";
        }
        return null;
    }

    /** New password typed twice. */
    public static String checkNewPassword(char[] password, char[] confirm) {
        String error = checkPassword(password);
        if (error != null) {
            return error;
        }
        return Arrays.equals(password, confirm) ? null : "Passwords do not match.";
    }

    /** Login form. */
    public static String validate(String email, char[] password) {
        String error = checkEmail(email);
        return error != null ? error : checkPassword(password);
    }

    /** KYC registration form. */
    public static String validate(UserData user, char[] password, char[] confirm) {
        if (user.getFullName().isEmpty() || user.getPhoneNumber().isEmpty()
                || user.getAddress().isEmpty() || user.getIdNumber().isEmpty()
                || user.getIdType() == null || user.getDateOfBirth() == null) {
            return "Please fill in all fields.";
        }
        if (user.getFullName().length() > 100 || user.getEmail().length() > 150
                || user.getAddress().length() > 255 || user.getIdNumber().length() > 50) {
            return "One of the fields is too long.";
        }

        String error = checkEmail(user.getEmail());
        if (error != null) {
            return error;
        }
        if (!user.getPhoneNumber().matches("\\+?[0-9]{7,15}")) {
            return "Phone number must be 7 to 15 digits.";
        }
        if (!user.getDateOfBirth().isBefore(LocalDate.now())) {
            return "Date of birth must be in the past.";
        }
        return checkNewPassword(password, confirm);
    }
}