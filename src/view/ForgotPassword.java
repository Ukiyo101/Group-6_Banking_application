
package view;

import controller.ForgotPasswordController;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.*;

public class ForgotPassword extends JFrame {

    private final ForgotPasswordController controller;

    private JTextField emailField;
    private JTextField codeField;
    private JPasswordField newPasswordField;
    private JPasswordField confirmPasswordField;
    private JLabel statusLabel;

    public ForgotPassword() {
        controller = new ForgotPasswordController();

        setTitle("Forgot Password");
        setSize(550, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        createInterface();
    }

    private void createInterface() {
        setLayout(new BorderLayout(15, 15));

        JLabel heading = new JLabel(
                "Reset Your Password",
                SwingConstants.CENTER
        );
        heading.setFont(new java.awt.Font(
                "Segoe UI", java.awt.Font.BOLD, 24
        ));
        add(heading, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(0, 1, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(
                20, 35, 20, 35
        ));

        emailField = new JTextField();
        codeField = new JTextField();
        newPasswordField = new JPasswordField();
        confirmPasswordField = new JPasswordField();
        statusLabel = new JLabel("Enter your registered email address.");

        JButton sendCodeButton = new JButton("Generate Verification Code");
        JButton verifyButton = new JButton("Verify Code");
        JButton resetButton = new JButton("Reset Password");
        JButton backButton = new JButton("Back to Login");

        form.add(new JLabel("Registered Email"));
        form.add(emailField);
        form.add(sendCodeButton);

        form.add(new JLabel("Verification Code"));
        form.add(codeField);
        form.add(verifyButton);

        form.add(new JLabel("New Password"));
        form.add(newPasswordField);

        form.add(new JLabel("Confirm New Password"));
        form.add(confirmPasswordField);

        form.add(resetButton);
        form.add(statusLabel);
        form.add(backButton);

        add(form, BorderLayout.CENTER);

        // Event listeners
        sendCodeButton.addActionListener(e -> {
            String code = controller.generateVerificationCode(
                    emailField.getText()
            );

            if (code == null) {
                showError(controller.getErrorMessage());
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "DEMO MODE ONLY\n\nVerification code: "
                        + code
                        + "\n\nThis code has not been emailed.",
                        "Verification Code",
                        JOptionPane.INFORMATION_MESSAGE
                );

                statusLabel.setText("Verification code generated.");
            }
        });

        verifyButton.addActionListener(e -> {
            boolean verified = controller.verifyCode(
                    emailField.getText(),
                    codeField.getText()
            );

            if (verified) {
                statusLabel.setText("Verification successful.");
                JOptionPane.showMessageDialog(
                        this, "Verification successful."
                );
            } else {
                showError(controller.getErrorMessage());
            }
        });

        resetButton.addActionListener(e -> {
            String newPassword = new String(
                    newPasswordField.getPassword()
            );

            String confirmPassword = new String(
                    confirmPasswordField.getPassword()
            );

            boolean success = controller.resetPassword(
                    emailField.getText(),
                    codeField.getText(),
                    newPassword,
                    confirmPassword
            );

            if (success) {
                JOptionPane.showMessageDialog(
                        this,
                        "Password reset successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );

                dispose();
            } else {
                showError(controller.getErrorMessage());
            }
        });

        backButton.addActionListener(e -> dispose());
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Password Reset Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
                new ForgotPassword().setVisible(true)
        );
    }
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        Forgotpassword = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        Emailaddress = new javax.swing.JLabel();
        Enteryouremailaddress = new javax.swing.JTextField();
        code = new javax.swing.JTextField();
        Sendresetlink = new javax.swing.JButton();
        Backtologin = new javax.swing.JButton();
        jLabel10 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();

        jLabel3.setText("jLabel3");

        jLabel4.setText("jLabel4");

        jLabel5.setText("jLabel5");

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setSize(new java.awt.Dimension(1280, 800));
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel7.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/Shield.png"))); // NOI18N
        getContentPane().add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(1150, 50, -1, -1));

        jLabel6.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/Bank card.png"))); // NOI18N
        getContentPane().add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 50, -1, -1));

        jLabel8.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/logo no bg.png"))); // NOI18N
        getContentPane().add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(490, 40, 250, 110));

        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/Chart.png"))); // NOI18N
        getContentPane().add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(1040, 540, 260, 250));

        Forgotpassword.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        Forgotpassword.setText("Forgot password ?");
        getContentPane().add(Forgotpassword, new org.netbeans.lib.awtextra.AbsoluteConstraints(380, 250, -1, -1));

        jLabel9.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(102, 102, 102));
        jLabel9.setText("Enter your registered email address and \nwe'll send you a link to reset your password.");
        getContentPane().add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(380, 290, 610, -1));

        Emailaddress.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        Emailaddress.setText("Email address");
        getContentPane().add(Emailaddress, new org.netbeans.lib.awtextra.AbsoluteConstraints(380, 350, -1, -1));

        Enteryouremailaddress.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        Enteryouremailaddress.setForeground(new java.awt.Color(102, 102, 102));
        Enteryouremailaddress.setText("Enter your email address");
        getContentPane().add(Enteryouremailaddress, new org.netbeans.lib.awtextra.AbsoluteConstraints(380, 400, 380, 40));

        code.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        code.setForeground(new java.awt.Color(102, 102, 102));
        code.setText("Code");
        getContentPane().add(code, new org.netbeans.lib.awtextra.AbsoluteConstraints(380, 460, 380, 40));

<<<<<<< HEAD
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(15, 15, 15))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
=======
        Sendresetlink.setBackground(new java.awt.Color(51, 102, 255));
        Sendresetlink.setFont(new java.awt.Font("Segoe UI", 0, 20)); // NOI18N
        Sendresetlink.setForeground(new java.awt.Color(255, 255, 255));
        Sendresetlink.setText("Send reset link");
        Sendresetlink.addActionListener(this::SendresetlinkActionPerformed);
        getContentPane().add(Sendresetlink, new org.netbeans.lib.awtextra.AbsoluteConstraints(380, 540, 540, 50));

        Backtologin.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        Backtologin.setForeground(new java.awt.Color(51, 102, 255));
        Backtologin.setText("Back to log in");
        getContentPane().add(Backtologin, new org.netbeans.lib.awtextra.AbsoluteConstraints(580, 610, -1, -1));

        jLabel10.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(102, 102, 102));
        jLabel10.setText("No longer have access to your email? Contact support");
        getContentPane().add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(450, 690, 380, -1));

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/background.png"))); // NOI18N
        jLabel1.setText("jLabel1");
        getContentPane().add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 20, 1280, 800));
>>>>>>> origin/fresh-forgotpassword

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void SendresetlinkActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_SendresetlinkActionPerformed
                String email = Enteryouremailaddress.getText().trim();
        String enteredCode = code.getText().trim();

        if (!codeSent) {
            // STEP A: validate email and generate code
            if (email.isEmpty() || email.equals("Enter your email address")) {
                JOptionPane.showMessageDialog(this, "Please enter your email address.");
                return;
            }
            if (!email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
                JOptionPane.showMessageDialog(this, "Please enter a valid email address.");
                return;
            }

            generatedCode = String.format("%06d", new Random().nextInt(1000000));
            codeSent = true;
            Enteryouremailaddress.setEditable(false);
            Sendresetlink.setText("Verify code");

            JOptionPane.showMessageDialog(this,
                "A reset code was sent to " + email + "\n(Demo code: " + generatedCode + ")");
        } else {
            // STEP B: verify the code
            if (enteredCode.isEmpty() || enteredCode.equals("Code")) {
                JOptionPane.showMessageDialog(this, "Please enter the code.");
                return;
            }
            if (enteredCode.equals(generatedCode)) {
                JOptionPane.showMessageDialog(this, "Code verified!");
                // new ResetPassword(email).setVisible(true);
                // this.dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Wrong code. Try again.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }//GEN-LAST:event_SendresetlinkActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton Backtologin;
    private javax.swing.JLabel Emailaddress;
    private javax.swing.JTextField Enteryouremailaddress;
    private javax.swing.JLabel Forgotpassword;
    private javax.swing.JButton Sendresetlink;
    private javax.swing.JTextField code;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    // End of variables declaration//GEN-END:variables
}

