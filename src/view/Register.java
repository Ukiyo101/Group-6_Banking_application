package view;

import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/** KYC registration form. */
public class Register extends JDialog {

    private final JTextField fullName = new JTextField(22);
    private final JTextField email = new JTextField();
    private final JTextField phone = new JTextField();
    private final JTextField address = new JTextField();
    private final JTextField dateOfBirth = new JTextField();
    private final JComboBox<String> idType = new JComboBox<>(new String[]{
        "Select...", "Citizenship", "Passport", "National ID", "Driving Licence"});
    private final JTextField idNumber = new JTextField();
    private final JPasswordField password = new JPasswordField();
    private final JPasswordField confirmPassword = new JPasswordField();
    private final JButton registerButton = new JButton("Register");
    private final JButton cancelButton = new JButton("Cancel");

    public Register(Frame owner) {
        super(owner, "Register with KYC", true);
        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        add(panel, "Full name", fullName);
        add(panel, "Email", email);
        add(panel, "Phone number", phone);
        add(panel, "Address", address);
        add(panel, "Date of birth (YYYY-MM-DD)", dateOfBirth);
        add(panel, "ID type", idType);
        add(panel, "ID number", idNumber);
        add(panel, "Password (8+ characters)", password);
        add(panel, "Confirm password", confirmPassword);
        panel.add(cancelButton);
        panel.add(registerButton);
        setContentPane(panel);
        getRootPane().setDefaultButton(registerButton);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        pack();
        setLocationRelativeTo(owner);
    }

    private void add(JPanel panel, String text, java.awt.Component field) {
        panel.add(new JLabel(text));
        panel.add(field);
    }

    public String getFullName() { return fullName.getText().trim(); }
    public String getEmail() { return email.getText().trim(); }
    public String getPhone() { return phone.getText().trim(); }
    public String getAddress() { return address.getText().trim(); }
    public String getDateOfBirth() { return dateOfBirth.getText().trim(); }
    public String getIdNumber() { return idNumber.getText().trim(); }
    public char[] getPassword() { return password.getPassword(); }
    public char[] getConfirmPassword() { return confirmPassword.getPassword(); }

    /** Returns null while "Select..." is chosen. */
    public String getIdType() {
        return idType.getSelectedIndex() == 0 ? null : (String) idType.getSelectedItem();
    }

    public void addRegisterListener(ActionListener listener) { registerButton.addActionListener(listener); }
    public void addCancelListener(ActionListener listener) { cancelButton.addActionListener(listener); }
}