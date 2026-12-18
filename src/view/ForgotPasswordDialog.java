package view;

import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/** Password recovery window. */
public class ForgotPasswordDialog extends JDialog {

    private final JTextField email = new JTextField(22);
    private final JButton findButton = new JButton("Find account");
    private final JTextField phone = new JTextField();
    private final JTextField idNumber = new JTextField();
    private final JPasswordField newPassword = new JPasswordField();
    private final JPasswordField confirmPassword = new JPasswordField();
    private final JButton resetButton = new JButton("Reset password");

    public ForgotPasswordDialog(Frame owner, String startEmail) {
        super(owner, "Forgot password", true);
        email.setText(startEmail);
        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.add(new JLabel("Registered email"));
        panel.add(email);
        panel.add(new JLabel("No email is sent."));

        panel.add(findButton);
        panel.add(new JLabel("Registered phone number"));
        panel.add(phone);
        panel.add(new JLabel("ID number used for KYC"));
        panel.add(idNumber);
        panel.add(new JLabel("New password"));
        panel.add(newPassword);
        panel.add(new JLabel("Confirm new password"));
        panel.add(confirmPassword);
        panel.add(new JLabel());
        panel.add(resetButton);
        setContentPane(panel);
        setResetEnabled(false);
        getRootPane().setDefaultButton(findButton);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        pack();
        setLocationRelativeTo(owner);
    }

    /** Called after the email is found. */
    public void showResetFields() {
        email.setEditable(false);
        findButton.setEnabled(false);
        setResetEnabled(true);
        getRootPane().setDefaultButton(resetButton);
        phone.requestFocusInWindow();
    }

    private void setResetEnabled(boolean enabled) {
        phone.setEnabled(enabled);
        idNumber.setEnabled(enabled);
        newPassword.setEnabled(enabled);

        confirmPassword.setEnabled(enabled);
        resetButton.setEnabled(enabled);
    }

    public String getEmail() { return email.getText().trim(); }
    public String getPhone() { return phone.getText().trim(); }
    public String getIdNumber() { return idNumber.getText().trim(); }
    public char[] getNewPassword() { return newPassword.getPassword(); }
    public char[] getConfirmPassword() { return confirmPassword.getPassword(); }

    public void addFindListener(ActionListener listener) { findButton.addActionListener(listener); }
    public void addResetListener(ActionListener listener) { resetButton.addActionListener(listener); }
}