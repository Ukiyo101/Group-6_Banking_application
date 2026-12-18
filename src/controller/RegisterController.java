package controller;

import dao.UserDAO;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import javax.swing.JOptionPane;
import model.PasswordUtil;
import model.UserData;
import view.Login;
import view.Register;

/** Validates the KYC form and saves the new customer. */
public class RegisterController {

    private final Register view;
    private final Login login;
    private final UserDAO userDAO = new UserDAO();

    public RegisterController(Register view, Login login) {
        this.view = view;
        this.login = login;
        view.addRegisterListener(e -> register());
        view.addCancelListener(e -> view.dispose());
    }

    private void register() {
        UserData user = new UserData(view.getFullName(), view.getEmail().toLowerCase(), view.getPhone(),
                view.getAddress(), view.getIdType(), view.getIdNumber());
        if (!view.getDateOfBirth().isEmpty()) {
            try {
                user.setDateOfBirth(LocalDate.parse(view.getDateOfBirth()));
            } catch (DateTimeParseException ex) {
                warn("Date of birth must be a real date in the form YYYY-MM-DD.");
                return;
            }
        }
        char[] password = view.getPassword();
        char[] confirm = view.getConfirmPassword();
        try {
            String error = Validator.validate(user, password, confirm);
            if (error != null) {
                warn(error);
                return;
            }
            if (userDAO.emailExists(user.getEmail())) {
                warn("This email is already registered.");
                return;
            }
            user.setPasswordHash(PasswordUtil.hash(password));
            userDAO.registerUser(user);
            JOptionPane.showMessageDialog(view, "Registration successful. You can now log in.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            login.setEmailText(user.getEmail());
            view.dispose();
        } catch (SQLIntegrityConstraintViolationException ex) {
            warn("This email is already registered.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(view, "Database error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            Arrays.fill(password, '\0');
            Arrays.fill(confirm, '\0');
        }
    }

    private void warn(String message) {
        JOptionPane.showMessageDialog(view, message, "Check your input", JOptionPane.WARNING_MESSAGE);
    }
}