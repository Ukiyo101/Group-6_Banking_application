package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import model.UserData;

/** Main page shown after a successful login. */
public class Dashboard extends JFrame {

    private final JButton miniStatementButton = new JButton("Mini Statement");
    private final JButton loansButton = new JButton("Loans");
    private final JButton logoutButton = new JButton("Logout");

    public Dashboard(UserData user) {
        super("Unity - Dashboard");
        JPanel panel = new JPanel(new BorderLayout(0, 20));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        JLabel heading = new JLabel("Welcome, " + user.getFullName());
        heading.setFont(new Font("Plus Jakarta Sans ExtraBold", Font.PLAIN, 28));
        heading.setForeground(new Color(31, 79, 216));
        // Stops a name starting with <html> from being treated as HTML
        heading.putClientProperty("html.disable", Boolean.TRUE);
        panel.add(heading, BorderLayout.NORTH);

        JPanel details = new JPanel(new GridLayout(0, 2, 10, 12));

        addRow(details, "Email", user.getEmail());
        addRow(details, "Phone", user.getPhoneNumber());
        addRow(details, "Address", user.getAddress());
        addRow(details, "Date of birth", String.valueOf(user.getDateOfBirth()));
        addRow(details, "ID type", user.getIdType());
        addRow(details, "Registered on", String.valueOf(user.getRegistrationDate().toLocalDate()));
        panel.add(details, BorderLayout.CENTER);
        JPanel buttons = new JPanel(new GridLayout(1, 0, 10, 0));
        buttons.add(miniStatementButton);
        buttons.add(loansButton);
        buttons.add(logoutButton);
        panel.add(buttons, BorderLayout.SOUTH);

        setContentPane(panel);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(560, 420);
        setLocationRelativeTo(null);
    }

    private void addRow(JPanel panel, String name, String value) {
        JLabel valueLabel = new JLabel();
        valueLabel.putClientProperty("html.disable", Boolean.TRUE);
        valueLabel.setText(value);
        panel.add(new JLabel(name));
        panel.add(valueLabel);
    }

    public void addMiniStatementListener(ActionListener listener) { miniStatementButton.addActionListener(listener); }
    public void addLoansListener(ActionListener listener) { loansButton.addActionListener(listener); }
    public void addLogoutListener(ActionListener listener) { logoutButton.addActionListener(listener); }
}