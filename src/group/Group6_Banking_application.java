package group;

import database.DatabaseInitializer;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import view.Login;

public class Group6_Banking_application {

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
            Login login = new Login();
            login.setLocationRelativeTo(null);
            login.setVisible(true);
        });
    }
}
