
package view;

import dao.UserDao;
import model.UserData;
import javax.swing.*;
import java.awt.*;

public class SignUp extends JFrame {

    private JTextField usernameField;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;

    private JButton signupButton;
    private JButton loginButton;

    private final UserDao userDao = new UserDao();

    public SignUp() {

        setTitle("Group 6 Banking Application - Sign Up");
        setSize(450, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("CREATE ACCOUNT");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 25));
        titleLabel.setBounds(100, 30, 280, 40);
        panel.add(titleLabel);

        JLabel usernameLabel = new JLabel("Username");
        usernameLabel.setBounds(50, 100, 120, 25);
        panel.add(usernameLabel);

        usernameField = new JTextField();
        usernameField.setBounds(50, 130, 340, 35);
        panel.add(usernameField);

        JLabel emailLabel = new JLabel("Email");
        emailLabel.setBounds(50, 180, 120, 25);
        panel.add(emailLabel);

        emailField = new JTextField();
        emailField.setBounds(50, 210, 340, 35);
        panel.add(emailField);

        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setBounds(50, 260, 120, 25);
        panel.add(passwordLabel);

        passwordField = new JPasswordField();
        passwordField.setBounds(50, 290, 340, 35);
        panel.add(passwordField);

        JLabel confirmPasswordLabel =
                new JLabel("Confirm Password");
        confirmPasswordLabel.setBounds(50, 340, 150, 25);
        panel.add(confirmPasswordLabel);

        confirmPasswordField = new JPasswordField();
        confirmPasswordField.setBounds(50, 370, 340, 35);
        panel.add(confirmPasswordField);

        signupButton = new JButton("Sign Up");
        signupButton.setBounds(50, 425, 150, 40);
        panel.add(signupButton);

        loginButton = new JButton("Back to Login");
        loginButton.setBounds(220, 425, 170, 40);
        panel.add(loginButton);

        signupButton.addActionListener(e -> registerUser());

        loginButton.addActionListener(e -> {
            new Login().setVisible(true);
            dispose();
        });

        add(panel);
    }

    private void registerUser() {

        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();

        String password =
                new String(passwordField.getPassword());

        String confirmPassword =
                new String(confirmPasswordField.getPassword());

        if (username.isEmpty() || email.isEmpty()
                || password.isEmpty() || confirmPassword.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this, "Please fill in all fields.");
            return;
        }

        if (!email.matches(
                "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {

            JOptionPane.showMessageDialog(
                    this, "Please enter a valid email address.");
            return;
        }

        if (password.length() < 8) {

            JOptionPane.showMessageDialog(
                    this, "Password must contain at least 8 characters.");
            return;
        }

        if (!password.equals(confirmPassword)) {

            JOptionPane.showMessageDialog(
                    this, "Passwords do not match.");
            return;
        }

        UserData user =
                new UserData(username, email, password);

        boolean registered = userDao.registerUser(user);

        if (registered) {

            JOptionPane.showMessageDialog(
                    this, "Registration successful!");

            new Login().setVisible(true);
            dispose();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Registration failed. Email may already exist "
                    + "or database connection failed.");
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new SignUp().setVisible(true);
        });
    }
}
