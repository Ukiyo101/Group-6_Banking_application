package controller;

import dao.UserDAO;
import java.sql.SQLException;
import java.util.Arrays;
import javax.swing.JOptionPane;
import model.PasswordUtil;
import model.UserData;
import view.ForgotPasswordDialog;

/**
 * Password recovery without email:
 * 1. Find the account by email.
 * 2. Check the phone number and ID number given during KYC.
 * 3. Save a new password.
 */
public class ForgotPasswordController {

    private final ForgotPasswordDialog view;
    private final UserDAO userDAO = new UserDAO();
    private UserData account;

    public ForgotPasswordController(ForgotPasswordDialog view) {
        this.view = view;
        view.addFindListener(e -> findAccount());
        view.addResetListener(e -> resetPassword());
    }

    private void findAccount() {
        String email = view.getEmail();
        String error = Validator.checkEmail(email);
        if (error != null) {
            show(error, JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            account = userDAO.findByEmail(email);
            if (account == null) {
                show("No account is registered with this email.", JOptionPane.ERROR_MESSAGE);
                return;
            }
            view.showResetFields();
        } catch (SQLException ex) {
            show("Database error: " + ex.getMessage(), JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetPassword() {
        if (account == null) {
            return;
        }
        char[] password = view.getNewPassword();
        char[] confirm = view.getConfirmPassword();
        try {
            if (!account.getPhoneNumber().equals(view.getPhone())
                    || !account.getIdNumber().equalsIgnoreCase(view.getIdNumber())) {
                show("Phone number or ID number does not match our records.", JOptionPane.ERROR_MESSAGE);
                return;
            }
            String error = Validator.checkNewPassword(password, confirm);
            if (error != null) {
                show(error, JOptionPane.WARNING_MESSAGE);
                return;
            }
            userDAO.updatePassword(account.getEmail(), PasswordUtil.hash(password));
            show("Password changed. Please log in with your new password.", JOptionPane.INFORMATION_MESSAGE);
            view.dispose();
        } catch (SQLException ex) {
            show("Database error: " + ex.getMessage(), JOptionPane.ERROR_MESSAGE);
        } finally {
            Arrays.fill(password, '\0');
            Arrays.fill(confirm, '\0');
        }
    }

    private void show(String message, int type) {
        JOptionPane.showMessageDialog(view, message, "Password recovery", type);
    }
}