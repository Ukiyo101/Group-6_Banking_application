package controller;

import dao.LoanDAO;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import model.Loan;
import model.LoanCalculator;
import model.LoanCalculator.Installment;
import model.UserData;
import view.Dashboard;
import view.Loans;

/** Handles everything the user does on the Loans page. */
public class LoansController {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("MMM d, yyyy");
    private static final String[] SCHEDULE_COLUMNS = {
        "Installment", "Due date", "EMI (NPR)", "Principal (NPR)", "Interest (NPR)", "Balance (NPR)", "Status"};

    private final Loans view;
    private final UserData user;           // the logged-in user, passed in from the Dashboard
    private final Dashboard dashboard;     // reopened by "Back to home"
    private final LoanDAO loanDAO = new LoanDAO();
    private boolean submitting = false;    // stops a second click while saving

    public LoansController(Loans view, UserData user, Dashboard dashboard) {
        this.view = view;
        this.user = user;
        this.dashboard = dashboard;

        String[] nameParts = user.getFullName().split(" ");
        view.setGreeting(nameParts[0]);

        view.addLoanTypeListener(e -> updateEstimate());
        view.addTenureListener(e -> updateEstimate());
        view.addAmountListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { updateEstimate(); }
            @Override
            public void removeUpdate(DocumentEvent e) { updateEstimate(); }
            @Override
            public void changedUpdate(DocumentEvent e) { updateEstimate(); }
        });
        view.addSubmitListener(e -> submit());
        view.addCancelListener(e -> cancel());
        view.addScheduleListener(e -> showSchedule());
        view.addBackListener(e -> backToHome());

        updateEstimate();
        refreshLoanInfo();
    }

    // ------------------------------------------------------------------
    // EMI estimate (runs whenever the type, tenure or amount changes)
    // ------------------------------------------------------------------

    private void updateEstimate() {
        BigDecimal rate = LoanCalculator.rateFor(view.getLoanType());
        String rateText = rate.toPlainString() + " % p.a";
        BigDecimal amount = parseAmount(view.getAmountText());
        if (amount == null || amount.signum() <= 0) {
            view.showEstimate(rateText, "NPR " + money(BigDecimal.ZERO), "NPR " + money(BigDecimal.ZERO));
            return;
        }
        int months = LoanCalculator.monthsFor(view.getTenureText());
        List<Installment> schedule = LoanCalculator.schedule(amount, rate, months);
        view.showEstimate(rateText, "NPR " + money(LoanCalculator.emi(amount, rate, months)),
                "NPR " + money(LoanCalculator.totalPayable(schedule)));
    }

    // ------------------------------------------------------------------
    // Submit Application
    // ------------------------------------------------------------------

    private void submit() {
        if (submitting) {
            return;
        }
        String purpose = view.getPurpose();
        if (purpose.isEmpty()) {
            warn("Please enter the purpose of the loan.");
            return;
        }
        if (purpose.length() > 255) {
            warn("The purpose is too long (255 characters at most).");
            return;
        }
        String amountText = view.getAmountText();
        if (amountText.isEmpty()) {
            warn("Please enter the loan amount.");
            return;
        }
        if (amountText.startsWith("-")) {
            warn("The amount cannot be negative.");
            return;
        }
        BigDecimal amount = parseAmount(amountText);
        if (amount == null) {
            warn("Please enter the amount as a number, for example 50000.");
            return;
        }
        if (amount.signum() == 0) {
            warn("The amount must be more than zero.");
            return;
        }
        if (amount.compareTo(LoanCalculator.LOAN_LIMIT) > 0) {
            warn("The loan limit is NPR " + money(LoanCalculator.LOAN_LIMIT) + ". Please enter a smaller amount.");
            return;
        }

        submitting = true;
        view.setSubmitEnabled(false);
        try {
            BigDecimal left = LoanCalculator.LOAN_LIMIT.subtract(loanDAO.sumLimitUsed(user.getUserId()));
            if (amount.compareTo(left) > 0) {
                warn("Your pending and active loans already use part of your limit.\n"
                        + "You can still borrow up to NPR " + money(left.max(BigDecimal.ZERO)) + ".");
                return;
            }

            Loan loan = new Loan();
            loan.setUserId(user.getUserId());
            loan.setLoanType(view.getLoanType());
            loan.setPurpose(purpose);
            loan.setAmount(amount);
            loan.setTenureMonths(LoanCalculator.monthsFor(view.getTenureText()));
            loan.setInterestRate(LoanCalculator.rateFor(loan.getLoanType()));
            loan.setEmi(LoanCalculator.emi(amount, loan.getInterestRate(), loan.getTenureMonths()));
            loan.setTotalPayable(LoanCalculator.totalPayable(
                    LoanCalculator.schedule(amount, loan.getInterestRate(), loan.getTenureMonths())));

            String summary = "Please confirm your loan application:\n\n"
                    + "Loan type:  " + loan.getLoanType() + "\n"
                    + "Purpose:  " + loan.getPurpose() + "\n"
                    + "Amount:  NPR " + money(loan.getAmount()) + "\n"
                    + "Tenure:  " + view.getTenureText() + "\n"
                    + "Interest rate:  " + loan.getInterestRate().toPlainString() + " % p.a\n"
                    + "Monthly EMI:  NPR " + money(loan.getEmi()) + "\n"
                    + "Total payable:  NPR " + money(loan.getTotalPayable()) + "\n\n"
                    + "Submit this application?";
            if (!view.confirm(summary, "Confirm application")) {
                return;
            }

            loanDAO.save(loan);
            view.showMessage("Your application has been submitted.\nReference number: " + loan.getLoanId()
                    + "\nStatus: PENDING (waiting for approval)", "Application submitted",
                    JOptionPane.INFORMATION_MESSAGE);
            view.resetForm();
            updateEstimate();
            refreshLoanInfo();
        } catch (SQLException ex) {
            databaseError(ex);
        } finally {
            submitting = false;
            view.setSubmitEnabled(true);
        }
    }

    // ------------------------------------------------------------------
    // Cancel, Back to home
    // ------------------------------------------------------------------

    /** Clears the form. Nothing is saved. */
    private void cancel() {
        view.resetForm();
        updateEstimate();
    }

    private void backToHome() {
        NavigationController.backToDashboard(view, dashboard);
    }

    // ------------------------------------------------------------------
    // Loan Limit bar + Active Loans card
    // ------------------------------------------------------------------

    private void refreshLoanInfo() {
        try {
            int used = loanDAO.sumLimitUsed(user.getUserId()).intValue();
            view.showLimitUsed(used, LoanCalculator.LOAN_LIMIT.intValue());
            showActiveLoans(loanDAO.findActiveByUser(user.getUserId()));
        } catch (SQLException ex) {
            view.showNoActiveLoans();
            databaseError(ex);
        }
    }

    private void showActiveLoans(List<Loan> loans) {
        if (loans.isEmpty()) {
            view.showNoActiveLoans();
            return;
        }
        // The card has room for two loans. The schedule button lists all of them.
        for (int row = 0; row < 2; row++) {
            if (row >= loans.size()) {
                view.hideActiveLoan(row);
                continue;
            }
            Loan loan = loans.get(row);
            int percent = loan.getInstallmentsPaid() * 100 / loan.getTenureMonths();
            view.showActiveLoan(row, loan.getLoanType(), "NPR " + money(loan.getEmi()) + "/ mo", percent,
                    loan.getInstallmentsPaid() + " of " + loan.getTenureMonths() + " installments paid");
        }

        // Next EMI due = the earliest unpaid installment of all active loans
        Loan nextLoan = null;
        LocalDate nextDate = null;
        for (Loan loan : loans) {
            if (loan.getInstallmentsPaid() >= loan.getTenureMonths() || loan.getApprovedDate() == null) {
                continue;
            }
            LocalDate due = dueDate(loan, loan.getInstallmentsPaid() + 1);
            if (nextDate == null || due.isBefore(nextDate)) {
                nextDate = due;
                nextLoan = loan;
            }
        }
        if (nextLoan == null) {
            view.showNextDue("-", "");
        } else {
            view.showNextDue(nextDate.format(DATE_FORMAT), "NPR " + money(nextLoan.getEmi()));
        }
    }

    // ------------------------------------------------------------------
    // View Repayment Schedule
    // ------------------------------------------------------------------

    private void showSchedule() {
        try {
            List<Loan> loans = loanDAO.findActiveByUser(user.getUserId());
            if (loans.isEmpty()) {
                view.showMessage("You have no active loans, so there is no repayment schedule yet.\n"
                        + "A schedule appears here after a pending application is approved.",
                        "Repayment schedule", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            Loan loan = loans.get(0);
            if (loans.size() > 1) {
                String[] choices = new String[loans.size()];
                for (int i = 0; i < choices.length; i++) {
                    Loan l = loans.get(i);
                    choices[i] = "#" + l.getLoanId() + "  " + l.getLoanType() + "  -  NPR " + money(l.getAmount());
                }
                int picked = view.askWhichLoan(choices);
                if (picked < 0) {
                    return;
                }
                loan = loans.get(picked);
            }
            showScheduleFor(loan);
        } catch (SQLException ex) {
            databaseError(ex);
        }
    }

    private void showScheduleFor(Loan loan) {
        List<Installment> schedule = LoanCalculator.schedule(loan.getAmount(), loan.getInterestRate(),
                loan.getTenureMonths());
        LocalDate today = LocalDate.now();
        Object[][] rows = new Object[schedule.size()][];
        for (int i = 0; i < rows.length; i++) {
            Installment item = schedule.get(i);
            LocalDate due = dueDate(loan, item.number);
            String status;
            if (item.number <= loan.getInstallmentsPaid()) {
                status = "PAID";
            } else if (due.isBefore(today)) {
                status = "OVERDUE";
            } else if (item.number == loan.getInstallmentsPaid() + 1) {
                status = "NEXT DUE";
            } else {
                status = "UPCOMING";
            }
            rows[i] = new Object[]{item.number, due.format(DATE_FORMAT), money(item.emi),
                money(item.principal), money(item.interest), money(item.balance), status};
        }
        view.showScheduleDialog("Repayment schedule - " + loan.getLoanType() + " (NPR " + money(loan.getAmount())
                + ", " + loan.getInterestRate().toPlainString() + " % p.a)", SCHEDULE_COLUMNS, rows);
    }

    /** Installment 1 is due one month after approval, installment 2 two months after, and so on. */
    private LocalDate dueDate(Loan loan, int installmentNumber) {
        return loan.getApprovedDate().plusMonths(installmentNumber);
    }

    // ------------------------------------------------------------------
    // Small helpers
    // ------------------------------------------------------------------

    /** Returns the amount, or null if the text is not a plain number with at most 2 decimals. */
    private BigDecimal parseAmount(String text) {
        String cleaned = text.replace(",", "").trim();
        if (!cleaned.matches("\\d+(\\.\\d{1,2})?")) {
            return null;
        }
        return new BigDecimal(cleaned);
    }

    /** 1234.5 -> "1,234.50" */
    private String money(BigDecimal value) {
        return new DecimalFormat("#,##0.00").format(value);
    }

    private void warn(String message) {
        view.showMessage(message, "Check your input", JOptionPane.WARNING_MESSAGE);
    }

    private void databaseError(SQLException ex) {
        view.showMessage("Could not reach the database. Check that MySQL is running, that you ran "
                + "loans_schema.sql, and that the settings in MySqlConnection.java are right.\n\nDetails: "
                + ex.getMessage(), "Database error", JOptionPane.ERROR_MESSAGE);
    }
}
