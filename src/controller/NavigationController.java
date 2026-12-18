package controller;

import model.UserData;
import view.Dashboard;
import view.ForgotPasswordDialog;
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
        dashboard.setVisible(true);
        login.dispose();
    }
}