package controller;

import model.UserData;
import view.Dashboard;
import view.ForgotPasswordDialog;
import view.Loans;
import view.Login;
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
}