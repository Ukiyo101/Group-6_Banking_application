
package controller;

import dao.AccountDao;
import javax.swing.JOptionPane;

public class AccountController {

    private final AccountDao accountDao = new AccountDao();

    public void createAccount(int userId, String accountType) {

        if (userId <= 0) {
            JOptionPane.showMessageDialog(
                    null, "Invalid user account.");
            return;
        }

        if (!accountType.equals("Savings")
                && !accountType.equals("Current")) {
            JOptionPane.showMessageDialog(
                    null, "Please select a valid account type.");
            return;
        }

        boolean created = accountDao.createAccount(
                userId, accountType);

        if (created) {
            JOptionPane.showMessageDialog(
                    null,
                    accountType + " account created successfully!"
            );
        } else {
            JOptionPane.showMessageDialog(
                    null,
                    "Account creation failed. Please try again."
            );
        }
    }
}
