package view;

import java.awt.Color;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.regex.Pattern;
import javax.swing.JOptionPane;
import static javax.swing.WindowConstants.DISPOSE_ON_CLOSE;

public class ForgotPassword extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(ForgotPassword.class.getName());

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    private static final long CODE_EXPIRY_SECONDS = 300;

    private String generatedCode;
    private String registeredEmail;
    private Instant codeExpiry;
    private boolean codeSent;

    public ForgotPassword() {
        initComponents();

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setTitle("Forgot Password");
        setSize(1360, 860);
        setResizable(false);
        setLocationRelativeTo(null);

        addPlaceholder(Enteryouremailaddress, "Enter your email address");
        addPlaceholder(code, "Code");

        Backtologin.addActionListener(e -> dispose());

        Sendresetlink.setText("Send reset code");

        jLabel10.setText(
                "<html>No longer have access to your email? "
                + "<u>Contact support</u></html>"
        );

        jLabel10.setCursor(
                new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR)
        );

        jLabel10.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                JOptionPane.showMessageDialog(
                        ForgotPassword.this,
                        "Please contact your Library Management System administrator.",
                        "Contact Support",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        });
    }

    private void addPlaceholder(
            javax.swing.JTextField field,
            String placeholder) {

        field.setForeground(Color.GRAY);
        field.setText(placeholder);

        field.addFocusListener(new java.awt.event.FocusAdapter() {

            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                if (field.getText().equals(placeholder)) {
                    field.setText("");
                    field.setForeground(Color.BLACK);
                }
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                if (field.getText().trim().isEmpty()) {
                    field.setText(placeholder);
                    field.setForeground(Color.GRAY);
                }
            }
        });
    }

    private boolean isPlaceholder(
            javax.swing.JTextField field,
            String placeholder) {

        return field.getText().trim().isEmpty()
                || field.getText().trim().equals(placeholder);
    }

    private String generateVerificationCode() {
        return String.format("%06d", SECURE_RANDOM.nextInt(1000000));
    }

    private void resetVerification() {

        generatedCode = null;
        registeredEmail = null;
        codeExpiry = null;
        codeSent = false;

        Enteryouremailaddress.setEditable(true);
        code.setEditable(true);

        Sendresetlink.setText("Send reset code");

        Enteryouremailaddress.setText("");
        Enteryouremailaddress.setForeground(Color.BLACK);

        code.setText("");
        code.setForeground(Color.BLACK);
    }

    private void sendVerificationCode() {

        String email = Enteryouremailaddress.getText().trim();

        if (isPlaceholder(
                Enteryouremailaddress,
                "Enter your email address")) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter your email address.",
                    "Missing Email",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (!EMAIL_PATTERN.matcher(email).matches()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid email address.",
                    "Invalid Email",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        registeredEmail = email;
        generatedCode = generateVerificationCode();
        codeExpiry = Instant.now().plusSeconds(CODE_EXPIRY_SECONDS);
        codeSent = true;

        Enteryouremailaddress.setEditable(false);
        Sendresetlink.setText("Verify Code");

        JOptionPane.showMessageDialog(
                this,
                "Demo verification code generated successfully.\n\n"
                + "Email: " + email
                + "\nVerification Code: " + generatedCode
                + "\n\nThis code expires in 5 minutes.\n\n"
                + "Note: Email delivery is not connected yet.",
                "Verification Code",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void verifyCode() {

        if (isPlaceholder(code, "Code")) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter the verification code.",
                    "Missing Code",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String enteredCode = code.getText().trim();

        if (!enteredCode.matches("\\d{6}")) {

            JOptionPane.showMessageDialog(
                    this,
                    "The verification code must contain exactly 6 digits.",
                    "Invalid Code",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        if (codeExpiry == null || Instant.now().isAfter(codeExpiry)) {

            JOptionPane.showMessageDialog(
                    this,
                    "Your verification code has expired. Please request a new code.",
                    "Code Expired",
                    JOptionPane.WARNING_MESSAGE
            );

            resetVerification();
            return;
        }

        if (generatedCode != null && generatedCode.equals(enteredCode)) {

            codeSent = false;

            JOptionPane.showMessageDialog(
                    this,
                    "Verification successful!\n\n"
                    + "Email: " + registeredEmail
                    + "\n\nThe password reset process can now be connected.",
                    "Verification Successful",
                    JOptionPane.INFORMATION_MESSAGE
            );

            Sendresetlink.setText("Request New Code");
            Enteryouremailaddress.setEditable(true);
            code.setEditable(false);

            generatedCode = null;
            codeExpiry = null;

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Incorrect verification code. Please try again.",
                    "Verification Failed",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void SendresetlinkActionPerformed(
            java.awt.event.ActionEvent evt) {

        if (!codeSent && generatedCode == null) {
            sendVerificationCode();
            return;
        }

        if (generatedCode != null) {
            verifyCode();
            return;
        }

        resetVerification();
    }

    //GEN-BEGIN:initComponents
    @SuppressWarnings("unchecked")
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

        getContentPane().setLayout(
                new org.netbeans.lib.awtextra.AbsoluteLayout()
        );

        jLabel7.setIcon(new javax.swing.ImageIcon(
                getClass().getResource("/images/Shield.png")
        ));
        getContentPane().add(
                jLabel7,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(
                        1150, 50, -1, -1
                )
        );

        jLabel6.setIcon(new javax.swing.ImageIcon(
                getClass().getResource("/images/Bank card.png")
        ));
        getContentPane().add(
                jLabel6,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(
                        60, 50, -1, -1
                )
        );

        jLabel8.setIcon(new javax.swing.ImageIcon(
                getClass().getResource("/images/logo no bg.png")
        ));
        getContentPane().add(
                jLabel8,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(
                        490, 40, 250, 110
                )
        );

        jLabel2.setIcon(new javax.swing.ImageIcon(
                getClass().getResource("/images/Chart.png")
        ));
        getContentPane().add(
                jLabel2,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(
                        1040, 540, 260, 250
                )
        );

        Forgotpassword.setFont(
                new java.awt.Font("Segoe UI", 1, 20)
        );
        Forgotpassword.setText("Forgot password ?");
        getContentPane().add(
                Forgotpassword,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(
                        380, 250, -1, -1
                )
        );

        jLabel9.setFont(
                new java.awt.Font("Segoe UI", 0, 14)
        );
        jLabel9.setForeground(new java.awt.Color(102, 102, 102));
        jLabel9.setText(
                "Enter your registered email address and we'll send you "
                + "a link to reset your password."
        );
        getContentPane().add(
                jLabel9,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(
                        380, 290, 610, -1
                )
        );

        Emailaddress.setFont(
                new java.awt.Font("Segoe UI", 1, 20)
        );
        Emailaddress.setText("Email address");
        getContentPane().add(
                Emailaddress,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(
                        380, 350, -1, -1
                )
        );

        Enteryouremailaddress.setFont(
                new java.awt.Font("Segoe UI", 0, 14)
        );
        Enteryouremailaddress.setForeground(
                new java.awt.Color(102, 102, 102)
        );
        Enteryouremailaddress.setText("Enter your email address");
        getContentPane().add(
                Enteryouremailaddress,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(
                        380, 400, 380, 40
                )
        );

        code.setFont(
                new java.awt.Font("Segoe UI", 0, 14)
        );
        code.setForeground(
                new java.awt.Color(102, 102, 102)
        );
        code.setText("Code");
        getContentPane().add(
                code,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(
                        380, 460, 380, 40
                )
        );

        Sendresetlink.setBackground(
                new java.awt.Color(51, 102, 255)
        );
        Sendresetlink.setFont(
                new java.awt.Font("Segoe UI", 0, 20)
        );
        Sendresetlink.setForeground(Color.WHITE);
        Sendresetlink.setText("Send reset code");
        Sendresetlink.addActionListener(
                this::SendresetlinkActionPerformed
        );
        getContentPane().add(
                Sendresetlink,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(
                        380, 540, 540, 50
                )
        );

        Backtologin.setFont(
                new java.awt.Font("Segoe UI", 1, 18)
        );
        Backtologin.setForeground(
                new java.awt.Color(51, 102, 255)
        );
        Backtologin.setText("Back to log in");
        Backtologin.setBorderPainted(false);
        Backtologin.setContentAreaFilled(false);
        getContentPane().add(
                Backtologin,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(
                        580, 610, -1, -1
                )
        );

        jLabel10.setFont(
                new java.awt.Font("Segoe UI", 0, 14)
        );
        jLabel10.setForeground(
                new java.awt.Color(102, 102, 102)
        );
        jLabel10.setText(
                "No longer have access to your email? Contact support"
        );
        getContentPane().add(
                jLabel10,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(
                        450, 690, 460, 20
                )
        );

        jLabel1.setIcon(new javax.swing.ImageIcon(
                getClass().getResource("/images/background.png")
        ));
        getContentPane().add(
                jLabel1,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(
                        40, 20, 1280, 800
                )
        );
    }
    //GEN-END:initComponents

    public static void main(String args[]) {

        try {
            for (javax.swing.UIManager.LookAndFeelInfo info :
                    javax.swing.UIManager.getInstalledLookAndFeels()) {

                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(
                            info.getClassName()
                    );
                    break;
                }
            }

        } catch (ReflectiveOperationException |
                javax.swing.UnsupportedLookAndFeelException ex) {

            logger.log(
                    java.util.logging.Level.SEVERE,
                    null,
                    ex
            );
        }

        java.awt.EventQueue.invokeLater(() ->
                new ForgotPassword().setVisible(true)
        );
    }

    //GEN-BEGIN:variables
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
    //GEN-END:variables
}