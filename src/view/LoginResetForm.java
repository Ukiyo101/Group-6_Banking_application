/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package view;

/**
 *
 * @author PRASANNA
 */
public class LoginResetForm extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(LoginResetForm.class.getName());

    /**
     * Creates new form LoginResetForm
     */
     public LoginResetForm() {
                initComponents();
        setupFields();
        applyStyles();
        setupTabs();
        loadDemoUsers();
        setMode(false);
        updateEcho();
        getContentPane().setBackground(new java.awt.Color(214, 217, 223));
    pack();
    setLocationRelativeTo(null);
}
   
       private boolean pinMode = false;

    private void setupFields() {
        usernameField.setText("");
        securityQuestionField.setText("");
        securityAnswerField.setText("");
        newPasswordField.setText("");
        confirmPasswordField.setText("");

        securityQuestionField.setEditable(false);

        usernameField.putClientProperty("JTextField.placeholderText", "Enter your username");
        securityQuestionField.putClientProperty("JTextField.placeholderText", "Enter your username first");
        securityAnswerField.putClientProperty("JTextField.placeholderText", "Enter your security answer");
    }

    private void setMode(boolean pin) {
        pinMode = pin;

        passwordTabButton.setSelected(!pin);
        pinTabButton.setSelected(pin);

        // Selected tab: white background, blue text. Other tab: flat grey-blue, grey text.
        passwordTabButton.setBackground(pin ? new java.awt.Color(234, 241, 250) : java.awt.Color.WHITE);
        passwordTabButton.setForeground(pin ? new java.awt.Color(153, 153, 153) : new java.awt.Color(51, 51, 255));
        pinTabButton.setBackground(pin ? java.awt.Color.WHITE : new java.awt.Color(234, 241, 250));
        pinTabButton.setForeground(pin ? new java.awt.Color(51, 51, 255) : new java.awt.Color(153, 153, 153));

        if (pin) {
            newPasswordLabel.setText("New PIN");
            confirmPasswordLabel.setText("Confirm PIN");
            resetPasswordButton.setText("Reset PIN");
            showPasswordCheckBox.setText("Show PIN");
            lengthRuleLabel.setText("● Exactly 4 digits");
            symbolRuleLabel.setText("● Numbers only");
            newPasswordField.putClientProperty("JTextField.placeholderText", "Enter a 4-digit PIN");
            confirmPasswordField.putClientProperty("JTextField.placeholderText", "Re-enter your PIN");
        } else {
            newPasswordLabel.setText("New password");
            confirmPasswordLabel.setText("Confirm password");
            resetPasswordButton.setText("Reset password");
            showPasswordCheckBox.setText("Show password");
            lengthRuleLabel.setText("● At least 8 characters");
            symbolRuleLabel.setText("● Include a number and symbol");
            newPasswordField.putClientProperty("JTextField.placeholderText", "Create a strong password");
            confirmPasswordField.putClientProperty("JTextField.placeholderText", "Re-enter your password");
        }

        newPasswordField.setText("");
        confirmPasswordField.setText("");
        formPanel.repaint();
    }
        private java.util.HashMap<String, String> demoQuestions = new java.util.HashMap<>();
    private java.util.HashMap<String, String> demoAnswers = new java.util.HashMap<>();

    private void loadDemoUsers() {
        demoQuestions.put("prasanna", "What is your favourite colour?");
        demoAnswers.put("prasanna", "blue");

        demoQuestions.put("rohit", "What was your first school called?");
        demoAnswers.put("rohit", "greenfield");

        demoQuestions.put("demo", "What city were you born in?");
        demoAnswers.put("demo", "kathmandu");
    }

    private void showSecurityQuestion() {
        String username = usernameField.getText().trim().toLowerCase();

        if (username.isEmpty()) {
            securityQuestionField.setText("");
        } else if (demoQuestions.containsKey(username)) {
            securityQuestionField.setText(demoQuestions.get(username));
        } else {
            securityQuestionField.setText("No account found for this username");
        }
    }
        private void updateEcho() {
        char echo = showPasswordCheckBox.isSelected() ? (char) 0 : '\u2022';
        ((javax.swing.JPasswordField) newPasswordField).setEchoChar(echo);
        ((javax.swing.JPasswordField) confirmPasswordField).setEchoChar(echo);
    }

    private void showError(String message) {
        javax.swing.JOptionPane.showMessageDialog(this, message, "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
    }

    private void resetForm() {
        setupFields();
        setMode(pinMode);
        updateEcho();
    }

    private void doReset() {
        String username = usernameField.getText().trim().toLowerCase();
        String answer = securityAnswerField.getText().trim().toLowerCase();
        String newValue = newPasswordField.getText();
        String confirmValue = confirmPasswordField.getText();
        String what = pinMode ? "PIN" : "password";

        if (username.isEmpty() || answer.isEmpty() || newValue.isEmpty() || confirmValue.isEmpty()) {
            showError("Please fill in all fields.");
            return;
        }
        if (!demoQuestions.containsKey(username)) {
            showError("No account found for this username.");
            return;
        }
        if (!answer.equals(demoAnswers.get(username))) {
            showError("Your security answer is incorrect.");
            return;
        }
        if (!newValue.equals(confirmValue)) {
            showError("The " + what + "s do not match.");
            return;
        }

        if (pinMode) {
            if (!newValue.matches("\\d{4}")) {
                showError("Your PIN must be exactly 4 digits (numbers only).");
                return;
            }
        } else {
            if (newValue.length() < 8) {
                showError("Your password must be at least 8 characters.");
                return;
            }
            if (!newValue.matches(".*\\d.*") || !newValue.matches(".*[^A-Za-z0-9].*")) {
                showError("Your password must include a number and a symbol.");
                return;
            }
        }

        javax.swing.JOptionPane.showMessageDialog(this,
                "Your " + what + " has been reset. (Demo mode: nothing is saved yet.)",
                "Success", javax.swing.JOptionPane.INFORMATION_MESSAGE);
        resetForm();
    }
        private void applyStyles() {
        java.awt.Color lineColor = new java.awt.Color(213, 224, 238);
        java.awt.Color fieldBg = new java.awt.Color(234, 240, 246);
        java.awt.Color navy = new java.awt.Color(18, 48, 95);
        java.awt.Color blue = new java.awt.Color(30, 64, 175);

     
        formPanel.setBorder(javax.swing.BorderFactory.createLineBorder(lineColor, 1));
        tabsPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder());

    
        javax.swing.border.Border fieldBorder = javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(lineColor, 1),
                javax.swing.BorderFactory.createEmptyBorder(0, 10, 0, 10));
        javax.swing.JTextField[] fields = {
            usernameField, securityQuestionField, securityAnswerField,
            newPasswordField, confirmPasswordField
        };
        for (javax.swing.JTextField f : fields) {
            f.setBackground(fieldBg);
            f.setBorder(fieldBorder);
            f.setFont(new java.awt.Font("Segoe UI", 0, 13));
        }

        // Labels
        javax.swing.JLabel[] labels = {
            usernameLabel, securityQuestionLabel, securityAnswerLabel,
            newPasswordLabel, confirmPasswordLabel
        };
        for (javax.swing.JLabel l : labels) {
            l.setForeground(navy);
            l.setFont(new java.awt.Font("Segoe UI", 1, 13));
        }

   
        javax.swing.border.Border chipBorder = javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(lineColor, 1),
                javax.swing.BorderFactory.createEmptyBorder(0, 8, 0, 8));
        javax.swing.JLabel[] chips = {lengthRuleLabel, symbolRuleLabel};
        for (javax.swing.JLabel c : chips) {
            c.setOpaque(true);
            c.setBackground(new java.awt.Color(242, 246, 251));
            c.setForeground(new java.awt.Color(95, 107, 122));
            c.setFont(new java.awt.Font("Segoe UI", 0, 12));
            c.setBorder(chipBorder);
        }

     
        javax.swing.JToggleButton[] tabs = {passwordTabButton, pinTabButton};
        for (javax.swing.JToggleButton t : tabs) {
            t.putClientProperty("JButton.selectedBackground", java.awt.Color.WHITE);
            t.putClientProperty("JButton.selectedForeground", new java.awt.Color(30, 64, 175));
            t.setFocusPainted(false);
        }

     
        resetPasswordButton.setBackground(blue);
        resetPasswordButton.setForeground(java.awt.Color.WHITE);
        resetPasswordButton.setBorder(javax.swing.BorderFactory.createLineBorder(blue, 1));
        resetPasswordButton.setFocusPainted(false);
        resetPasswordButton.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        cancelButton.setBackground(java.awt.Color.WHITE);
        cancelButton.setForeground(navy);
        cancelButton.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(190, 200, 215), 1));
        cancelButton.setFocusPainted(false);
        cancelButton.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        
        showPasswordCheckBox.setBackground(java.awt.Color.WHITE);
        showPasswordCheckBox.setForeground(new java.awt.Color(95, 107, 122));
        backToLoginLabel.setFont(new java.awt.Font("Segoe UI", 1, 12));
        backToLoginLabel.setForeground(blue);
        backToLoginLabel.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
    }
            private void setupTabs() {
        // Strip behind the tabs: light grey-blue with even padding
        tabsPanel.setBackground(new java.awt.Color(234, 241, 250));
        tabsPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 4, 4, 4));

        // Two equal-width tabs side by side
        tabsPanel.removeAll();
        tabsPanel.setLayout(new java.awt.GridLayout(1, 2, 4, 0));
        tabsPanel.add(passwordTabButton);
        tabsPanel.add(pinTabButton);

        passwordTabButton.setText("Password");
        pinTabButton.setText("PIN");

        javax.swing.JToggleButton[] tabs = {passwordTabButton, pinTabButton};
        for (javax.swing.JToggleButton t : tabs) {
            t.setContentAreaFilled(false);   // stops FlatLaf's grey fill
            t.setOpaque(true);               // lets our own background colour show
            t.setBorderPainted(false);
            t.setBorder(javax.swing.BorderFactory.createEmptyBorder());
            t.setFocusPainted(false);
            t.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        }

        // Make the strip a little taller: x=40, y=100, 200 wide, 36 tall
        formPanel.add(tabsPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 100, 200, 36));
        formPanel.revalidate();
        formPanel.repaint();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        formPanel = new javax.swing.JPanel();
        resetTitleLabel = new javax.swing.JLabel();
        resetSubtitleLabel = new javax.swing.JLabel();
        tabsPanel = new javax.swing.JPanel();
        passwordTabButton = new javax.swing.JToggleButton();
        pinTabButton = new javax.swing.JToggleButton();
        usernameLabel = new javax.swing.JLabel();
        securityQuestionLabel = new javax.swing.JLabel();
        usernameField = new javax.swing.JTextField();
        securityQuestionField = new javax.swing.JTextField();
        securityAnswerLabel = new javax.swing.JLabel();
        securityAnswerField = new javax.swing.JTextField();
        newPasswordLabel = new javax.swing.JLabel();
        newPasswordField = new javax.swing.JPasswordField();
        confirmPasswordLabel = new javax.swing.JLabel();
        confirmPasswordField = new javax.swing.JPasswordField();
        lengthRuleLabel = new javax.swing.JLabel();
        symbolRuleLabel = new javax.swing.JLabel();
        showPasswordCheckBox = new javax.swing.JCheckBox();
        resetPasswordButton = new javax.swing.JButton();
        cancelButton = new javax.swing.JButton();
        backToLoginLabel = new javax.swing.JLabel();
        logoLabel = new javax.swing.JLabel();
        shieldDecorationLabel = new javax.swing.JLabel();
        cardDecorationLabel = new javax.swing.JLabel();
        chartDecorationLabel = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new java.awt.Dimension(1280, 800));
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        formPanel.setBackground(new java.awt.Color(255, 255, 255));
        formPanel.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(213, 224, 238), 1, true));
        formPanel.setRequestFocusEnabled(false);
        formPanel.setVerifyInputWhenFocusTarget(false);
        formPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        resetTitleLabel.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        resetTitleLabel.setForeground(new java.awt.Color(18, 48, 95));
        resetTitleLabel.setText("Reset your account");
        formPanel.add(resetTitleLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 30, -1, -1));

        resetSubtitleLabel.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        resetSubtitleLabel.setForeground(new java.awt.Color(95, 107, 122));
        resetSubtitleLabel.setText("Enter your details below to create a new password or pin");
        formPanel.add(resetSubtitleLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 70, -1, -1));

        tabsPanel.setBackground(new java.awt.Color(234, 241, 250));
        tabsPanel.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(234, 240, 246), 1, true));

        passwordTabButton.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        passwordTabButton.setForeground(new java.awt.Color(51, 51, 255));
        passwordTabButton.setText("Password");
        passwordTabButton.setBorderPainted(false);
        passwordTabButton.addActionListener(this::passwordTabButtonActionPerformed);

        pinTabButton.setBackground(new java.awt.Color(234, 241, 250));
        pinTabButton.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        pinTabButton.setForeground(new java.awt.Color(153, 153, 153));
        pinTabButton.setText("PIN ");
        pinTabButton.setBorderPainted(false);
        pinTabButton.setOpaque(true);
        pinTabButton.addActionListener(this::pinTabButtonActionPerformed);

        javax.swing.GroupLayout tabsPanelLayout = new javax.swing.GroupLayout(tabsPanel);
        tabsPanel.setLayout(tabsPanelLayout);
        tabsPanelLayout.setHorizontalGroup(
            tabsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(tabsPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(passwordTabButton, javax.swing.GroupLayout.PREFERRED_SIZE, 87, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 35, Short.MAX_VALUE)
                .addComponent(pinTabButton)
                .addContainerGap())
        );
        tabsPanelLayout.setVerticalGroup(
            tabsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, tabsPanelLayout.createSequentialGroup()
                .addGap(0, 5, Short.MAX_VALUE)
                .addGroup(tabsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(passwordTabButton)
                    .addComponent(pinTabButton)))
        );

        formPanel.add(tabsPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 100, 190, 30));

        usernameLabel.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        usernameLabel.setForeground(new java.awt.Color(18, 48, 95));
        usernameLabel.setText("Username");
        formPanel.add(usernameLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 150, -1, -1));

        securityQuestionLabel.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        securityQuestionLabel.setForeground(new java.awt.Color(18, 48, 95));
        securityQuestionLabel.setText("Security questions");
        formPanel.add(securityQuestionLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 220, -1, 20));

        usernameField.setBackground(new java.awt.Color(234, 240, 246));
        usernameField.setText("  Enter your username");
        usernameField.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(213, 224, 238), 1, true));
        usernameField.setPreferredSize(new java.awt.Dimension(700, 48));
        usernameField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                usernameFieldFocusLost(evt);
            }
        });
        usernameField.addActionListener(this::usernameFieldActionPerformed);
        formPanel.add(usernameField, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 180, 420, 30));

        securityQuestionField.setBackground(new java.awt.Color(234, 240, 246));
        securityQuestionField.setText("  Enter your username first");
        securityQuestionField.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(213, 224, 238), 1, true));
        securityQuestionField.addActionListener(this::securityQuestionFieldActionPerformed);
        formPanel.add(securityQuestionField, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 250, 420, 30));

        securityAnswerLabel.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        securityAnswerLabel.setForeground(new java.awt.Color(18, 48, 87));
        securityAnswerLabel.setText("Your answer");
        formPanel.add(securityAnswerLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 290, -1, -1));

        securityAnswerField.setBackground(new java.awt.Color(234, 240, 246));
        securityAnswerField.setText("  Enter your security answer");
        securityAnswerField.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(213, 224, 238), 1, true));
        formPanel.add(securityAnswerField, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 320, 420, 30));

        newPasswordLabel.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        newPasswordLabel.setForeground(new java.awt.Color(18, 48, 95));
        newPasswordLabel.setText("New password");
        formPanel.add(newPasswordLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 370, -1, -1));

        newPasswordField.setBackground(new java.awt.Color(234, 240, 246));
        newPasswordField.setText(" Create a strong password");
        newPasswordField.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(213, 224, 238)));
        newPasswordField.setCursor(new java.awt.Cursor(java.awt.Cursor.TEXT_CURSOR));
        newPasswordField.addActionListener(this::newPasswordFieldActionPerformed);
        formPanel.add(newPasswordField, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 400, 200, 30));

        confirmPasswordLabel.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        confirmPasswordLabel.setForeground(new java.awt.Color(18, 48, 87));
        confirmPasswordLabel.setText("Confirm password");
        formPanel.add(confirmPasswordLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(270, 370, -1, -1));

        confirmPasswordField.setBackground(new java.awt.Color(234, 240, 246));
        confirmPasswordField.setText(" Re-enter your password");
        confirmPasswordField.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(213, 224, 238)));
        confirmPasswordField.addActionListener(this::confirmPasswordFieldActionPerformed);
        formPanel.add(confirmPasswordField, new org.netbeans.lib.awtextra.AbsoluteConstraints(270, 400, 170, 30));

        lengthRuleLabel.setBackground(new java.awt.Color(242, 246, 251));
        lengthRuleLabel.setText("● At least 8 characters");
        lengthRuleLabel.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(213, 224, 238)));
        lengthRuleLabel.setOpaque(true);
        formPanel.add(lengthRuleLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 450, 210, 20));

        symbolRuleLabel.setBackground(new java.awt.Color(242, 246, 251));
        symbolRuleLabel.setText("● Include a number and symbol");
        symbolRuleLabel.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(213, 224, 238), 1, true));
        symbolRuleLabel.setOpaque(true);
        formPanel.add(symbolRuleLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(270, 450, 190, -1));

        showPasswordCheckBox.setText("Show password");
        showPasswordCheckBox.addActionListener(this::showPasswordCheckBoxActionPerformed);
        formPanel.add(showPasswordCheckBox, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 490, 110, -1));

        resetPasswordButton.setBackground(new java.awt.Color(11, 58, 122));
        resetPasswordButton.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        resetPasswordButton.setForeground(new java.awt.Color(255, 255, 255));
        resetPasswordButton.setText("Reset password");
        resetPasswordButton.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        resetPasswordButton.setFocusPainted(false);
        formPanel.add(resetPasswordButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 530, 210, 40));

        cancelButton.setBackground(new java.awt.Color(234, 240, 246));
        cancelButton.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        cancelButton.setForeground(new java.awt.Color(18, 48, 95));
        cancelButton.setText("Cancel");
        cancelButton.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        cancelButton.setFocusPainted(false);
        formPanel.add(cancelButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(290, 530, 80, 40));

        backToLoginLabel.setForeground(new java.awt.Color(11, 58, 122));
        backToLoginLabel.setText("Back to login");
        formPanel.add(backToLoginLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 600, -1, -1));

        getContentPane().add(formPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(390, 68, 500, 650));

        logoLabel.setIcon(new javax.swing.ImageIcon("C:\\Users\\PRASANNA\\Downloads\\IJgYqIyicCLccYDZ.png")); // NOI18N
        getContentPane().add(logoLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 680, 110, -1));

        shieldDecorationLabel.setIcon(new javax.swing.ImageIcon("C:\\Users\\PRASANNA\\Downloads\\security-shield-background.png")); // NOI18N
        getContentPane().add(shieldDecorationLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(1060, 70, -1, -1));

        cardDecorationLabel.setIcon(new javax.swing.ImageIcon("C:\\Users\\PRASANNA\\Downloads\\credit-card-background.png")); // NOI18N
        getContentPane().add(cardDecorationLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 80, 220, 150));

        chartDecorationLabel.setIcon(new javax.swing.ImageIcon("C:\\Users\\PRASANNA\\Downloads\\statistics-background.png")); // NOI18N
        getContentPane().add(chartDecorationLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(1080, 570, -1, 160));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void passwordTabButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_passwordTabButtonActionPerformed
                      setMode(false);

    }//GEN-LAST:event_passwordTabButtonActionPerformed

    private void pinTabButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_pinTabButtonActionPerformed
               setMode(true);
    }//GEN-LAST:event_pinTabButtonActionPerformed

    private void usernameFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_usernameFieldActionPerformed
                showSecurityQuestion();
    }//GEN-LAST:event_usernameFieldActionPerformed

    private void securityQuestionFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_securityQuestionFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_securityQuestionFieldActionPerformed

    private void showPasswordCheckBoxActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_showPasswordCheckBoxActionPerformed
    char echo = showPasswordCheckBox.isSelected() ? (char) 0 : '\u2022';
        ((javax.swing.JPasswordField) newPasswordField).setEchoChar(echo);
        ((javax.swing.JPasswordField) confirmPasswordField).setEchoChar(echo);

    
    }//GEN-LAST:event_showPasswordCheckBoxActionPerformed

    private void usernameFieldFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_usernameFieldFocusLost
             showSecurityQuestion();
    }//GEN-LAST:event_usernameFieldFocusLost

    private void confirmPasswordFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_confirmPasswordFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_confirmPasswordFieldActionPerformed

    private void newPasswordFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_newPasswordFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_newPasswordFieldActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
     
            
            com.formdev.flatlaf.FlatLightLaf.setup();
              
      
        //</editor-fold>
        
        java.awt.EventQueue.invokeLater(() -> new LoginResetForm().setVisible(true));

       
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel backToLoginLabel;
    private javax.swing.JButton cancelButton;
    private javax.swing.JLabel cardDecorationLabel;
    private javax.swing.JLabel chartDecorationLabel;
    private javax.swing.JTextField confirmPasswordField;
    private javax.swing.JLabel confirmPasswordLabel;
    private javax.swing.JPanel formPanel;
    private javax.swing.JLabel lengthRuleLabel;
    private javax.swing.JLabel logoLabel;
    private javax.swing.JTextField newPasswordField;
    private javax.swing.JLabel newPasswordLabel;
    private javax.swing.JToggleButton passwordTabButton;
    private javax.swing.JToggleButton pinTabButton;
    private javax.swing.JButton resetPasswordButton;
    private javax.swing.JLabel resetSubtitleLabel;
    private javax.swing.JLabel resetTitleLabel;
    private javax.swing.JTextField securityAnswerField;
    private javax.swing.JLabel securityAnswerLabel;
    private javax.swing.JTextField securityQuestionField;
    private javax.swing.JLabel securityQuestionLabel;
    private javax.swing.JLabel shieldDecorationLabel;
    private javax.swing.JCheckBox showPasswordCheckBox;
    private javax.swing.JLabel symbolRuleLabel;
    private javax.swing.JPanel tabsPanel;
    private javax.swing.JTextField usernameField;
    private javax.swing.JLabel usernameLabel;
    // End of variables declaration//GEN-END:variables
}
