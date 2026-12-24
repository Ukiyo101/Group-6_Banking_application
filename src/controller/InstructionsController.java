package controller;

import dao.StandingInstructionDAO;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import javax.swing.JOptionPane;
import model.StandingInstruction;
import model.UserData;
import util.Format;
import view.Dashboard;
import view.Instructions;

/** Handles everything the user does on the Standing Instructions page. */
public class InstructionsController {

    private static final BigDecimal MAX_AMOUNT = new BigDecimal("9999999999.99");   // fits DECIMAL(12,2)
    private static final int MAX_PAYEE_LENGTH = 100;
    private static final int MISSING_TABLE = 1146;          // MySQL error code: table does not exist
    private static final String[] COMING_SOON = {
        "Bills", "QR Pay", "Deposits", "Cards", "Fraud Alerts", "Security", "Notifications", "Support", "Locator"};

    private final Instructions view;
    private final UserData user;           // the logged-in user
    private final Dashboard dashboard;     // shown again by the close button
    private final StandingInstructionDAO dao = new StandingInstructionDAO();

    private List<StandingInstruction> instructions = new ArrayList<>();
    private int firstShown = 0;            // which instruction is in the top row (mouse wheel scrolls)
    private boolean submitting = false;    // stops a second click while saving

    public InstructionsController(Instructions view, UserData user, Dashboard dashboard) {
        this.view = view;
        this.user = user;
        this.dashboard = dashboard;

        view.setUserName(user.getFullName());

        view.onSave(this::save);
        view.onToggle(this::toggle);
        view.onScroll(this::scroll);
        view.onClose(() -> NavigationController.backToDashboard(view, dashboard));
        view.onSidebar("Log out", () -> NavigationController.logout(view, dashboard));
        view.onSidebar("Statements", () -> NavigationController.openMiniStatement(view, dashboard, user));
        view.onSidebar("Auto-Pay", this::refresh);
        for (String item : COMING_SOON) {
            view.onSidebar(item, () -> view.showMessage(item + " is not available yet. It will be added in a later update.",
                    item, JOptionPane.INFORMATION_MESSAGE));
        }

        refresh();
    }

    // ------------------------------------------------------------------
    // Active Instructions section
    // ------------------------------------------------------------------

    private void refresh() {
        try {
            instructions = dao.findByUser(user.getUserId());
            showPayees();
            showRows();
        } catch (SQLException ex) {
            instructions = new ArrayList<>();
            view.showNoRows("Could not load instructions", "");
            databaseError(ex);
        }
    }

    /** The drop-down offers the payees this user has saved before. */
    private void showPayees() {
        Set<String> payees = new LinkedHashSet<>();
        for (StandingInstruction instruction : instructions) {
            payees.add(instruction.getPayee());
        }
        view.setPayees(payees.toArray(new String[0]));
    }

    private void showRows() {
        if (instructions.isEmpty()) {
            view.showNoRows("No instructions yet", "Use the form on the right to add one.");
            return;
        }
        int lastPossible = Math.max(0, instructions.size() - Instructions.ROWS);
        firstShown = Math.max(0, Math.min(firstShown, lastPossible));

        LocalDate today = LocalDate.now();
        for (int row = 0; row < Instructions.ROWS; row++) {
            if (firstShown + row >= instructions.size()) {
                view.hideRow(row);
                continue;
            }
            StandingInstruction instruction = instructions.get(firstShown + row);
            LocalDate next = instruction.nextPaymentDate(today);
            String status;
            if (next == null) {
                status = "ended";
            } else if (!instruction.isActive()) {
                status = "off";
            } else {
                status = "next " + Format.rowDate(next.atStartOfDay());
            }
            view.showRow(row, instruction.getPayee(),
                    Format.capitalize(instruction.getFrequency()) + " \u00B7 " + status,
                    "NPR " + Format.compactMoney(instruction.getAmount()),
                    instruction.isActive() && next != null);
        }
    }

    private void scroll(int steps) {
        firstShown += steps;
        if (!instructions.isEmpty()) {
            showRows();
        }
    }

    // ------------------------------------------------------------------
    // ON / OFF toggle
    // ------------------------------------------------------------------

    private void toggle(int row) {
        int index = firstShown + row;
        if (index >= instructions.size()) {
            return;
        }
        StandingInstruction instruction = instructions.get(index);
        if (instruction.nextPaymentDate(LocalDate.now()) == null) {
            view.showMessage("This instruction passed its end date, so it cannot be turned on again.",
                    "Instruction ended", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        try {
            dao.setActive(instruction.getInstructionId(), user.getUserId(), !instruction.isActive());
            refresh();                     // shows what is really in the database
        } catch (SQLException ex) {
            databaseError(ex);
        }
    }

    // ------------------------------------------------------------------
    // Save Instruction
    // ------------------------------------------------------------------

    private void save() {
        if (submitting) {
            return;
        }
        String payee = view.getPayee();
        if (payee.isEmpty()) {
            warn("Please select a payee from the list, or type a new payee name.");
            return;
        }
        if (payee.length() > MAX_PAYEE_LENGTH) {
            warn("The payee name is too long (" + MAX_PAYEE_LENGTH + " characters at most).");
            return;
        }

        String amountText = view.getAmountText().replace(",", "");
        if (amountText.isEmpty()) {
            warn("Please enter the amount in NPR.");
            return;
        }
        if (amountText.startsWith("-")) {
            warn("The amount cannot be negative.");
            return;
        }
        if (!amountText.matches("\\d+(\\.\\d{1,2})?")) {
            warn("Please enter the amount as a number with at most 2 decimals, for example 1500.");
            return;
        }
        BigDecimal amount = new BigDecimal(amountText);
        if (amount.signum() == 0) {
            warn("The amount must be more than zero.");
            return;
        }
        if (amount.compareTo(MAX_AMOUNT) > 0) {
            warn("The amount is too large.");
            return;
        }

        String frequency = view.getFrequency();
        if (!frequency.equals("WEEKLY") && !frequency.equals("MONTHLY") && !frequency.equals("YEARLY")) {
            warn("Please choose Weekly, Monthly or Yearly.");
            return;
        }

        if (view.getStartDateText().isEmpty()) {
            warn("Please enter the start date (YYYY-MM-DD).");
            return;
        }
        LocalDate start = parseDate(view.getStartDateText());
        if (start == null) {
            warn("The start date is not a real date. Use YYYY-MM-DD, for example " + LocalDate.now() + ".");
            return;
        }
        if (start.isBefore(LocalDate.now())) {
            warn("The start date cannot be in the past.");
            return;
        }

        LocalDate end = null;
        if (!view.getEndDateText().isEmpty()) {
            end = parseDate(view.getEndDateText());
            if (end == null) {
                warn("The end date is not a real date. Use YYYY-MM-DD, or leave it empty.");
                return;
            }
            if (!end.isAfter(start)) {
                warn("The end date must be later than the start date.");
                return;
            }
        }

        StandingInstruction instruction = new StandingInstruction();
        instruction.setUserId(user.getUserId());
        instruction.setPayee(payee);
        instruction.setAmount(amount);
        instruction.setFrequency(frequency);
        instruction.setStartDate(start);
        instruction.setEndDate(end);

        submitting = true;
        view.setSaveEnabled(false);
        try {
            dao.save(instruction);
            view.resetForm();              // cleared first, so a repeated click cannot save it twice
            firstShown = Integer.MAX_VALUE - Instructions.ROWS;   // scroll to the end, where the new one is
            refresh();
            view.showMessage("Your standing instruction has been saved.", "Instruction saved",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            databaseError(ex);             // the form keeps what was typed
        } finally {
            submitting = false;
            view.setSaveEnabled(true);
        }
    }

    // ------------------------------------------------------------------
    // Small helpers
    // ------------------------------------------------------------------

    /** Returns the date, or null if the text is not a real date written as YYYY-MM-DD. */
    private LocalDate parseDate(String text) {
        if (!text.matches("\\d{4}-\\d{2}-\\d{2}")) {
            return null;
        }
        try {
            return LocalDate.parse(text);      // rejects dates like 2027-02-30
        } catch (DateTimeParseException ex) {
            return null;
        }
    }

    private void warn(String message) {
        view.showMessage(message, "Check your input", JOptionPane.WARNING_MESSAGE);
    }

    private void databaseError(SQLException ex) {
        String help = ex.getErrorCode() == MISSING_TABLE
                ? "The standing_instructions table is missing. Run standing_instructions.sql in MySQL Workbench."
                : "Check that MySQL is running and the settings in MySqlConnection.java are right.";
        view.showMessage(help + "\n\nDetails: " + ex.getMessage(), "Database error", JOptionPane.ERROR_MESSAGE);
    }
}
