
package controller;

import dao.AccountDao;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.List;
import java.util.regex.Pattern;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import view.Dashboardforusers;
import view.FundTransfer;
import view.transactionpin;
import model.AccountData;

public class DashboardController {

    private final Dashboardforusers view;
    private final AccountDao accountDao;
    private final int userId;

    private boolean balanceVisible = true;
    private BigDecimal currentBalance = BigDecimal.ZERO;

    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter;

    public DashboardController(Dashboardforusers view, int userId) {

        this.view = view;
        this.userId = userId;
        this.accountDao = new AccountDao();

        setupTransactionTable();
        loadAccountBalance();
        loadTransactionHistory();
        setupTransactionPinButton();
    }

    private void setupTransactionTable() {

        tableModel = new DefaultTableModel(
                new Object[]{
                    "Transaction Type",
                    "Amount",
                    "Description",
                    "Date"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        view.getTableleval().setModel(tableModel);

        sorter = new TableRowSorter<>(tableModel);
        view.getTableleval().setRowSorter(sorter);
    }

    private void loadAccountBalance() {

        if (userId <= 0) {
            currentBalance = BigDecimal.ZERO;
            updateBalance();
            return;
        }

        AccountData account = accountDao.getAccount(userId);

        if (account != null && account.getBalance() != null) {
            currentBalance = account.getBalance();
        } else {
            currentBalance = BigDecimal.ZERO;
        }

        updateBalance();
    }

    private void updateBalance() {

        if (balanceVisible) {
            view.getAmountleavel().setText(
                    "NPR " + currentBalance.toPlainString()
            );
        } else {
            view.getAmountleavel().setText("*************");
        }
    }

    private void loadTransactionHistory() {

        tableModel.setRowCount(0);

        if (userId <= 0) {
            return;
        }

        List<Object[]> transactions =
                accountDao.getTransactionHistory(userId);

        for (Object[] transaction : transactions) {
            tableModel.addRow(transaction);
        }
    }

    public void toggleBalance() {

        balanceVisible = !balanceVisible;
        updateBalance();
    }

    public void openFundTransfer() {

        FundTransfer transfer = new FundTransfer();
        transfer.setLocationRelativeTo(view);
        transfer.setVisible(true);
    }

    public void openTransactionPin() {

        if (userId <= 0) {
            JOptionPane.showMessageDialog(
                    view,
                    "Unable to open Transaction PIN. User account was not found."
            );
            return;
        }

        transactionpin pinView = new transactionpin();

        new TransactionPinController(pinView, userId);

        pinView.setDefaultCloseOperation(
                transactionpin.DISPOSE_ON_CLOSE
        );

        pinView.setLocationRelativeTo(view);

        pinView.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                view.setVisible(true);
            }
        });

        view.setVisible(false);
        pinView.setVisible(true);
    }

    private void setupTransactionPinButton() {

        String[] possibleButtonNames = {
            "transactionpinbutton",
            "transactionPinButton",
            "transactionPINButton",
            "securitybutton",
            "pinbutton"
        };

        for (String buttonName : possibleButtonNames) {

            try {
                Field field = view.getClass().getDeclaredField(buttonName);
                field.setAccessible(true);

                Object component = field.get(view);

                if (component instanceof JButton) {
                    JButton button = (JButton) component;

                    button.addActionListener(e -> openTransactionPin());
                    return;
                }

            } catch (NoSuchFieldException e) {
            } catch (IllegalAccessException e) {
                JOptionPane.showMessageDialog(
                        view,
                        "Unable to connect the Transaction PIN button."
                );
                return;
            }
        }
    }

    public void openLoan() {

        JOptionPane.showMessageDialog(
                view,
                "Loan feature is coming soon."
        );
    }

    public void showCategories() {

        JOptionPane.showMessageDialog(
                view,
                "Transaction categorization feature is coming soon."
        );
    }

    public void showAllTransactions() {

        sorter.setRowFilter(null);
        loadTransactionHistory();
    }

    public void searchTransaction() {

        String search = JOptionPane.showInputDialog(
                view,
                "Enter transaction name or description:"
        );

        if (search == null) {
            return;
        }

        search = search.trim();

        if (search.isEmpty()) {
            sorter.setRowFilter(null);
            return;
        }

        try {
            sorter.setRowFilter(
                    javax.swing.RowFilter.regexFilter(
                            "(?i)" + Pattern.quote(search)
                    )
            );

            if (view.getTableleval().getRowCount() == 0) {
                JOptionPane.showMessageDialog(
                        view,
                        "No matching transactions found."
                );
            }

        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(
                    view,
                    "Invalid search."
            );
        }
    }

    public void showNotifications() {

        JOptionPane.showMessageDialog(
                view,
                "No new notifications."
        );
    }

    public void scan() {

        JOptionPane.showMessageDialog(
                view,
                "QR scanner feature is coming soon."
        );
    }
}
