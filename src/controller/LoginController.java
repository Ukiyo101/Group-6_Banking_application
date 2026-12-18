package controller;

import dao.UserDAO;
import java.sql.SQLException;
import java.util.Arrays;
import javax.swing.JOptionPane;
import model.UserData;
import view.Login;

/** Handles everything the user does on the login page. */
public class LoginController {

    private final Login view;
    private final UserDAO userDAO = new UserDAO();

    public LoginController(Login view) {
        this.view = view;
    }

    public void login() {
        String email = view.getEmailText().toLowerCase();
        char[] password = view.getPasswordChars();
        try {
            String error = Validator.validate(email, password);
            if (error != null) {
                show(error, "Check your input", JOptionPane.WARNING_MESSAGE);
                return;
            }
            UserData user = userDAO.authenticate(email, password);
            if (user == null) {
                view.clearPassword();
                show("Incorrect email or password.", "Login failed", JOptionPane.ERROR_MESSAGE);
                return;
            }
            show("Login successful. Welcome, " + user.getFullName() + "!", "Success",
                    JOptionPane.INFORMATION_MESSAGE);
            NavigationController.openDashboard(view, user);
        } catch (SQLException ex) {
            view.clearPassword();
            show("Could not reach the database. Check that MySQL is running and the settings in "
                    + "MySqlConnection.java are right.\n\nDetails: " + ex.getMessage(),
                    "Database error", JOptionPane.ERROR_MESSAGE);
        } finally {
            Arrays.fill(password, '\0');
        }
    }

    /** Enter in the email field. */
    public void emailEntered() {
        view.focusPassword();
    }

    public void register() {
        NavigationController.openRegister(view);
    }

    public void forgotPassword() {
        NavigationController.openForgotPassword(view);
    }

    private void show(String message, String title, int type) {
        JOptionPane.showMessageDialog(view, message, title, type);
    }
}