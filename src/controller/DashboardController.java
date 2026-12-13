
package controller;

import view.Dashboardforusers;
import view.FundTransfer;
import javax.swing.JOptionPane;
import javax.swing.RowFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

public class DashboardController {

    private final Dashboardforusers view;
    private boolean balanceVisible = false;
    private final double balance = 50000.00;

    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter;

    public DashboardController(Dashboardforusers view) {

        this.view = view;

        setupTransactionTable();
        updateBalance();
    }

    private void setupTransactionTable() {

        tableModel = new DefaultTableModel(
                new Object[]{"Transaction Name", "Amount"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        view.getTableleval().setModel(tableModel);

        tableModel.addRow(new Object[]{"Salary Received", "Rs. 50000"});
        tableModel.addRow(new Object[]{"Mobile Recharge", "Rs. 200"});
        tableModel.addRow(new Object[]{"Shopping", "Rs. 1500"});

        sorter = new TableRowSorter<>(tableModel);
        view.getTableleval().setRowSorter(sorter);
    }

    public void toggleBalance() {

        balanceVisible = !balanceVisible;
        updateBalance();
    }

    private void updateBalance() {

        if (balanceVisible) {
            view.getAmountleavel().setText(
                    String.format("Rs. %.2f", balance)
            );
        } else {
            view.getAmountleavel().setText("*************");
        }
    }

    public void openFundTransfer() {

        FundTransfer transfer = new FundTransfer();
        transfer.setLocationRelativeTo(view);
        transfer.setVisible(true);
    }

    public void openLoan() {

        JOptionPane.showMessageDialog(
                view,
                "Loan feature selected."
        );
    }

    public void showCategories() {

        JOptionPane.showMessageDialog(
                view,
                "Transaction Categories:\n\n"
                + "1. Salary\n"
                + "2. Shopping\n"
                + "3. Mobile Recharge\n"
                + "4. Bills\n"
                + "5. Other Expenses"
        );
    }

    public void showAllTransactions() {

        sorter.setRowFilter(null);
    }

    public void searchTransaction() {

        String search = JOptionPane.showInputDialog(
                view,
                "Enter transaction name or amount:"
        );

        if (search == null) {
            return;
        }

        search = search.trim();

        if (search.isEmpty()) {
            sorter.setRowFilter(null);
            return;
        }

        sorter.setRowFilter(
                RowFilter.regexFilter(
                        "(?i)" + java.util.regex.Pattern.quote(search)
                )
        );

        if (view.getTableleval().getRowCount() == 0) {
            JOptionPane.showMessageDialog(
                    view,
                    "No matching transaction found."
            );
        }
    }

    public void showNotifications() {

        JOptionPane.showMessageDialog(
                view,
                "You have no new notifications."
        );
    }

    public void scan() {

        JOptionPane.showMessageDialog(
                view,
                "Scan feature selected."
        );
    }
}
