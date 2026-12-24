package controller;

import model.UserData;
import view.Dashboard;
import view.ForgotPasswordDialog;
import view.Instructions;
import view.Loans;
import view.Login;
import view.MiniStatement;
import view.Register;

/** Opens and closes screens. */
public final class NavigationController {

    private NavigationController() {
    }

    /** Register and ForgotPasswordDialog are modal, so a second copy cannot be opened. */
    public static void openRegister(Login login) {
        Register register = new Register(login);
        new RegisterController(register, login);
        register.setVisible(true);
    }

    public static void openForgotPassword(Login login) {
        ForgotPasswordDialog screen = new ForgotPasswordDialog(login, login.getEmailText());
        new ForgotPasswordController(screen);
        screen.setVisible(true);
    }

    public static void openDashboard(Login login, UserData user) {
        Dashboard dashboard = new Dashboard(user);
        dashboard.addLogoutListener(e -> {
            new Login().setVisible(true);
            dashboard.dispose();

        });
        dashboard.addLoansListener(e -> openLoans(dashboard, user));
        dashboard.addMiniStatementListener(e -> openMiniStatement(dashboard, user));
        dashboard.setVisible(true);
        login.dispose();
    }

    /** Opens the Loans page for this user. The Dashboard is only hidden, so Back to home can show it again. */
    public static void openLoans(Dashboard dashboard, UserData user) {
        Loans loans = new Loans();
        new LoansController(loans, user, dashboard);
        loans.setVisible(true);
        dashboard.setVisible(false);
    }

    /** Back to home: closes Loans and shows the same Dashboard (no second Dashboard is created). */
    public static void backToDashboard(Loans loans, Dashboard dashboard) {
        dashboard.setVisible(true);
        loans.dispose();
    }

    /** Opens the Mini Statement page for this user. The Dashboard is only hidden, so it can be shown again. */
    public static void openMiniStatement(Dashboard dashboard, UserData user) {
        MiniStatement statement = new MiniStatement();
        new MiniStatementController(statement, user, dashboard);
        statement.setVisible(true);
        dashboard.setVisible(false);
    }

    /** Back to the profile / dashboard: closes Mini Statement and shows the same Dashboard. */
    public static void backToDashboard(MiniStatement statement, Dashboard dashboard) {
        dashboard.setVisible(true);
        statement.dispose();
    }

    /** Log Out from Mini Statement: closes it and the hidden Dashboard, then shows the login page. */
    public static void logout(MiniStatement statement, Dashboard dashboard) {
        new Login().setVisible(true);
        statement.dispose();
        dashboard.dispose();
    }

    /** Auto-Pay: opens Standing Instructions for this user. The Dashboard stays hidden. */
    public static void openInstructions(MiniStatement statement, Dashboard dashboard, UserData user) {
        Instructions instructions = new Instructions();
        new InstructionsController(instructions, user, dashboard);
        instructions.setVisible(true);
        statement.dispose();
    }

    /** Close button on Standing Instructions: shows the same Dashboard again. */
    public static void backToDashboard(Instructions instructions, Dashboard dashboard) {
        dashboard.setVisible(true);
        instructions.dispose();
    }

    /** Statements in the Standing Instructions sidebar. */
    public static void openMiniStatement(Instructions instructions, Dashboard dashboard, UserData user) {
        openMiniStatement(dashboard, user);
        instructions.dispose();
    }

    /** Log out from Standing Instructions. */
    public static void logout(Instructions instructions, Dashboard dashboard) {
        new Login().setVisible(true);
        instructions.dispose();
        dashboard.dispose();
    }
}
