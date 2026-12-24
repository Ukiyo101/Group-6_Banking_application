package controller;

import dao.TransactionDAO;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import model.Transaction;
import model.UserData;
import util.Format;
import util.StatementPdf;
import view.Dashboard;
import view.MiniStatement;

/** Handles everything the user does on the Mini Statement page. */
public class MiniStatementController {

    private static final int LATEST_COUNT = 10;
    private static final int RECENT_DAYS = 30;
    private static final int MISSING_TABLE = 1146;          // MySQL error code: table does not exist
    private static final String[] COMING_SOON = {
        "Bills", "QR Pay", "Deposits", "Cards", "Fraud Alert", "Security", "Notification", "Support", "Locator"};

    private enum Filter { LAST_10, LAST_30_DAYS, CUSTOM }

    private final MiniStatement view;
    private final UserData user;            // the logged-in user, passed in from the Dashboard
    private final Dashboard dashboard;      // shown again by "profile" and closed by "Log Out"
    private final TransactionDAO dao = new TransactionDAO();

    private Filter filter = Filter.LAST_10;
    private LocalDate customFrom = LocalDate.now().minusDays(RECENT_DAYS);
    private LocalDate customTo = LocalDate.now();
    private List<Transaction> shown = new ArrayList<>();     // what the table shows right now (also goes into the PDF)
    private String period = "";
    private int requestNumber = 0;          // lets us ignore a slow answer when the user already clicked something else

    public MiniStatementController(MiniStatement view, UserData user, Dashboard dashboard) {
        this.view = view;
        this.user = user;
        this.dashboard = dashboard;

        view.setUserName(user.getFullName());

        view.onLast10(() -> load(Filter.LAST_10));
        view.onLast30Days(() -> load(Filter.LAST_30_DAYS));
        view.onCustom(this::chooseCustomRange);
        view.onDownloadPdf(this::downloadPdf);
        view.onShareReceipt(this::shareReceipt);
        view.onSidebar("Statements", () -> load(filter));
        view.onSidebar("Auto-Pay", () -> NavigationController.openInstructions(view, dashboard, user));
        for (String item : COMING_SOON) {
            view.onSidebar(item, () -> view.showMessage(item + " is not available yet. It will be added in a later update.",
                    item, JOptionPane.INFORMATION_MESSAGE));
        }
        view.onProfile(() -> NavigationController.backToDashboard(view, dashboard));
        view.onLogOut(() -> NavigationController.logout(view, dashboard));

        load(Filter.LAST_10);
    }

    // ------------------------------------------------------------------
    // Filters
    // ------------------------------------------------------------------

    private void chooseCustomRange() {
        while (true) {
            LocalDate[] range = view.askDateRange(customFrom, customTo);
            if (range == null) {
                return;                                    // cancelled: keep what is shown
            }
            if (range[0].isAfter(range[1])) {
                view.showMessage("The start date (" + Format.date(range[0]) + ") must not be after the end date ("
                        + Format.date(range[1]) + ").", "Invalid date range", JOptionPane.WARNING_MESSAGE);
                customFrom = range[0];
                customTo = range[1];
                continue;                                  // ask again
            }
            customFrom = range[0];
            customTo = range[1];
            load(Filter.CUSTOM);
            return;
        }
    }

    /** Reads the transactions in the background so the window never freezes. */
    private void load(Filter wanted) {
        filter = wanted;
        final int thisRequest = ++requestNumber;
        final LocalDate today = LocalDate.now();
        final LocalDate from = wanted == Filter.LAST_30_DAYS ? today.minusDays(RECENT_DAYS) : customFrom;
        final LocalDate to = wanted == Filter.LAST_30_DAYS ? today : customTo;

        switch (wanted) {
            case LAST_10:
                period = "Latest " + LATEST_COUNT + " transactions";
                break;
            case LAST_30_DAYS:
                period = Format.date(from) + " - " + Format.date(to) + " (last " + RECENT_DAYS + " days)";
                break;
            default:
                period = Format.date(from) + " - " + Format.date(to);
        }
        view.setActiveFilter(wanted.ordinal());
        view.showLoading();

        new SwingWorker<List<Transaction>, Void>() {
            @Override
            protected List<Transaction> doInBackground() throws Exception {
                if (wanted == Filter.LAST_10) {
                    return dao.findLatest(user.getUserId(), LATEST_COUNT);
                }
                return dao.findBetween(user.getUserId(), from, to);
            }

            @Override
            protected void done() {
                if (thisRequest != requestNumber) {
                    return;                                // an older request; a newer one is on its way
                }
                try {
                    shown = get();
                    String note = shown.size() == TransactionDAO.MAX_ROWS ? " (newest " + TransactionDAO.MAX_ROWS + " shown)" : "";
                    String count = shown.size() + (shown.size() == 1 ? " transaction" : " transactions");
                    view.showTransactions(shown, emptyMessage(wanted, from, to),
                            wanted == Filter.LAST_10 ? "Your latest " + count : period + " - " + count + note);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    shown = new ArrayList<>();
                    view.showTransactions(shown, "Could not load transactions.", period);
                    databaseError(ex.getCause());
                }
            }
        }.execute();
    }

    private String emptyMessage(Filter wanted, LocalDate from, LocalDate to) {
        switch (wanted) {
            case LAST_10:
                return "You have no transactions yet.";
            case LAST_30_DAYS:
                return "No transactions in the last " + RECENT_DAYS + " days.";
            default:
                return "No transactions between " + Format.date(from) + " and " + Format.date(to) + ".";
        }
    }

    // ------------------------------------------------------------------
    // Download PDF / Share receipt
    // ------------------------------------------------------------------

    private void downloadPdf() {
        if (shown.isEmpty()) {
            view.showMessage("There are no transactions to put in a statement.\nChoose a period that has transactions first.",
                    "Download PDF", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String safeName = user.getFullName().replaceAll("[^A-Za-z0-9]+", "_");
        File file = view.chooseSaveFile("Mini_Statement_" + safeName + "_" + LocalDate.now() + ".pdf");
        if (file == null) {
            return;                                        // the user cancelled
        }
        try {
            StatementPdf.write(file, user, period, shown, LocalDateTime.now());
            view.showMessage("Your mini statement was saved:\n" + file.getAbsolutePath(), "PDF saved",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException | RuntimeException ex) {
            view.showMessage("The PDF could not be created.\n\nDetails: " + ex.getMessage(), "PDF error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /** "Share receipt": puts the receipt of the selected transaction on the clipboard as text. */
    private void shareReceipt() {
        Transaction t = view.getSelectedTransaction();
        if (t == null) {
            view.showMessage("Select a transaction first.", "Share receipt", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String text = "Unity - Transaction receipt\n"
                + "Customer: " + user.getFullName() + "\n"
                + "Description: " + t.getDescription() + "\n"
                + "Type: " + Format.capitalize(t.getTransactionType()) + "\n"
                + "Amount: Rs." + Format.money(t.getAmount()) + "\n"
                + "Fee: Rs." + Format.money(t.getFee()) + "\n"
                + "Date: " + Format.dateTime(t.getTransactionDate()) + "\n"
                + "Reference: " + t.getReferenceNo() + "\n"
                + "Status: " + Format.capitalize(t.getStatus()) + "\n"
                + "Balance after: Rs." + Format.money(t.getBalanceAfter());
        try {
            view.copyToClipboard(text);
            view.showMessage("The receipt was copied. Paste it into a message to share it.", "Share receipt",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalStateException ex) {
            view.showMessage("The clipboard is not available right now. Please try again.", "Share receipt",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // ------------------------------------------------------------------

    private void databaseError(Throwable cause) {
        if (cause instanceof SQLException && ((SQLException) cause).getErrorCode() == MISSING_TABLE) {
            view.showMessage("The transactions table does not exist yet.\nRun transactions_schema.sql in MySQL Workbench, then open this page again.",
                    "Missing table", JOptionPane.ERROR_MESSAGE);
        } else {
            view.showMessage("Could not load your transactions. Check that MySQL is running and that the settings in "
                    + "MySqlConnection.java are right.\n\nDetails: " + (cause == null ? "unknown error" : cause.getMessage()),
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
