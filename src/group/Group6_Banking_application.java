
package Group6_Banking_application;

import controller.AuthController;
import database.DatabaseInitializer;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {

        boolean initialized = DatabaseInitializer.initialize();

        if (!initialized) {
            JOptionPane.showMessageDialog(
                    null,
                    "Database connection failed. Check MySQL settings."
            );
            return;
        }

        SwingUtilities.invokeLater(() -> {
            AuthController controller = new AuthController();
            controller.showLogin();
        });
    }
}
