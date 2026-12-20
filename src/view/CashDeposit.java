
package view;

import controller.DepositController;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import javax.swing.ButtonGroup;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.SwingConstants;

public class CashDeposit extends javax.swing.JFrame {

    private final int accountId;
    private final DepositController controller;
    private final ButtonGroup depositTypeGroup;
    private JLabel availableBalanceLabel;

    public CashDeposit(int accountId) {
        this.accountId = accountId;
        this.controller = new DepositController();
        this.depositTypeGroup = new ButtonGroup();

        initComponents();

        setTitle("Banking Application - Deposits");
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        setupDepositPage();
        addListeners();
        refreshBalance();
    }

    private void setupDepositPage() {

        Rs100000.setText("");

        cbmtenure.removeAllItems();
        cbmtenure.addItem("3");
        cbmtenure.addItem("6");
        cbmtenure.addItem("12");
        cbmtenure.addItem("24");
        cbmtenure.addItem("36");

        txtinterestrate.setText("6.8");

        depositTypeGroup.add(fixeddepositbutton);
        depositTypeGroup.add(recurringdepositbutton);

        fixeddepositbutton.setSelected(true);

        availableBalanceLabel = new JLabel(
                "Available Balance: Loading...",
                SwingConstants.LEFT
        );

        availableBalanceLabel.setFont(
                new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 15)
        );

        getContentPane().add(
                availableBalanceLabel,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(
                        310, 80, 400, 25
                )
        );

        rs106800.setText("NPR 0.00");
        rs6800.setText("NPR 0.00");

        ProgressBar1.setMinimum(0);
        ProgressBar1.setMaximum(100);
        ProgressBar2.setMinimum(0);
        ProgressBar2.setMaximum(100);
        ProgressBar3.setMinimum(0);
        ProgressBar3.setMaximum(100);

        jButton1.setText("Create Deposit");
    }

    private void addListeners() {

        fixeddepositbutton.addActionListener(e -> {
            fixeddepositbutton.setSelected(true);
            updateDepositType();
        });

        recurringdepositbutton.addActionListener(e -> {
            recurringdepositbutton.setSelected(true);
            updateDepositType();
        });

        cbmtenure.addActionListener(e -> calculateDeposit());

        Rs100000.addActionListener(e -> calculateDeposit());

        txtinterestrate.addActionListener(e -> calculateDeposit());

        jButton1.addActionListener(e -> createDeposit());

        logoutbutton.addActionListener(e -> logout());

        clearDepositFields();
    }

    private void updateDepositType() {

        if (fixeddepositbutton.isSelected()) {
            createdepositleval.setText("Create Fixed Deposit");
        } else {
            createdepositleval.setText("Create Recurring Deposit");
        }

        calculateDeposit();
    }

    private void calculateDeposit() {

        String amount = Rs100000.getText().trim();
        String rate = txtinterestrate.getText().trim();
        String months = (String) cbmtenure.getSelectedItem();

        if (amount.isEmpty() || rate.isEmpty() || months == null) {
            return;
        }

        String maturity = controller.calculateMaturity(
                amount,
                rate,
                months
        );

        if (maturity == null) {
            rs106800.setText("NPR 0.00");
            rs6800.setText("NPR 0.00");
            return;
        }

        try {
            BigDecimal amountValue = new BigDecimal(amount);
            BigDecimal maturityValue = new BigDecimal(maturity);

            BigDecimal interest = maturityValue.subtract(amountValue);

            rs106800.setText(
                    "NPR " + formatMoney(maturityValue)
            );

            rs6800.setText(
                    "NPR " + formatMoney(interest)
            );

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid amount and interest rate."
            );
        }
    }

    private void createDeposit() {

        String type = fixeddepositbutton.isSelected()
                ? "FIXED"
                : "RECURRING";

        String amount = Rs100000.getText().trim();
        String rate = txtinterestrate.getText().trim();
        String months = (String) cbmtenure.getSelectedItem();

        if (amount.isEmpty() || rate.isEmpty() || months == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please complete all deposit details.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int confirmation = JOptionPane.showConfirmDialog(
                this,
                "Create " + type + " deposit?\n"
                + "Amount: NPR " + amount + "\n"
                + "Interest Rate: " + rate + "%\n"
                + "Tenure: " + months + " months",
                "Confirm Deposit",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        jButton1.setEnabled(false);

        try {
            boolean success = controller.createDeposit(
                    accountId,
                    type,
                    amount,
                    rate,
                    months
            );

            if (success) {

                String maturity = controller.getLastMaturityAmount();

                JOptionPane.showMessageDialog(
                        this,
                        "Deposit created successfully!\n\n"
                        + "Deposit Type: " + type + "\n"
                        + "Deposit Amount: NPR " + amount + "\n"
                        + "Maturity Amount: NPR " + maturity,
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );

                refreshBalance();
                clearDepositFields();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        controller.getErrorMessage(),
                        "Deposit Failed",
                        JOptionPane.ERROR_MESSAGE
                );
            }

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Something went wrong: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );

        } finally {
            jButton1.setEnabled(true);
        }
    }

    private void refreshBalance() {

        BigDecimal balance = controller.getAccountBalance(accountId);

        if (balance == null) {
            availableBalanceLabel.setText(
                    "Available Balance: Unavailable"
            );
        } else {
            availableBalanceLabel.setText(
                    "Available Balance: NPR " + formatMoney(balance)
            );
        }
    }

    private void clearDepositFields() {

        Rs100000.setText("");
        txtinterestrate.setText("6.8");
        cbmtenure.setSelectedItem("12");

        rs106800.setText("NPR 0.00");
        rs6800.setText("NPR 0.00");

        fixeddepositbutton.setSelected(true);
        createdepositleval.setText("Create Fixed Deposit");
    }

    private void logout() {

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to log out?",
                "Logout",
                JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {
            dispose();
            new Login().setVisible(true);
        }
    }

    private String formatMoney(BigDecimal amount) {
        return new DecimalFormat("#,##0.00").format(amount);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        Buttonpanel = new javax.swing.JPanel();
        logoleval = new javax.swing.JLabel();
        billsbutton = new javax.swing.JButton();
        qrpaybutton = new javax.swing.JButton();
        cardsbutton = new javax.swing.JButton();
        statementbutton = new javax.swing.JButton();
        autopaybutton = new javax.swing.JButton();
        fraudalertsbutton = new javax.swing.JButton();
        Securitybutton = new javax.swing.JButton();
        notificationsbutton = new javax.swing.JButton();
        Supportbutton = new javax.swing.JButton();
        locatorbutton = new javax.swing.JButton();
        logoutbutton = new javax.swing.JButton();
        depositsleval = new javax.swing.JLabel();
        createandtrackfixedandrecurringdepositsleval = new javax.swing.JLabel();
        totaldepositsleval = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        rs450000 = new javax.swing.JLabel();
        interestearnedleval = new javax.swing.JLabel();
        rs18640 = new javax.swing.JLabel();
        activedepositsleeval = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        createdepositleval = new javax.swing.JLabel();
        fixeddepositbutton = new javax.swing.JToggleButton();
        recurringdepositbutton = new javax.swing.JToggleButton();
        amountleval = new javax.swing.JLabel();
        Rs100000 = new javax.swing.JTextField();
        tenure = new javax.swing.JLabel();
        cbmtenure = new javax.swing.JComboBox<>();
        interestrateleval = new javax.swing.JLabel();
        txtinterestrate = new javax.swing.JTextField();
        maturityamountleval = new javax.swing.JLabel();
        rs106800 = new javax.swing.JLabel();
        interestearned = new javax.swing.JLabel();
        rs6800 = new javax.swing.JLabel();
        jButton1 = new javax.swing.JButton();
        yourdeposit = new javax.swing.JLabel();
        fixeddepositfd1024 = new javax.swing.JLabel();
        rs200000 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        ProgressBar1 = new javax.swing.JProgressBar();
        recurriingdepositrd0871 = new javax.swing.JLabel();
        rs1500000 = new javax.swing.JLabel();
        ProgressBar2 = new javax.swing.JProgressBar();
        active1 = new javax.swing.JLabel();
        fixeddepositrd0932 = new javax.swing.JLabel();
        rs100000 = new javax.swing.JLabel();
        active2 = new javax.swing.JLabel();
        ProgressBar3 = new javax.swing.JProgressBar();
        user = new javax.swing.JLabel();
        u = new javax.swing.JLabel();
        bluebackground = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        Buttonpanel.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        logoleval.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/logo with blue bg.png"))); // NOI18N

        billsbutton.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/icon-zap.png"))); // NOI18N
        billsbutton.setText(" Bills");

        qrpaybutton.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/icon-qr.png"))); // NOI18N
        qrpaybutton.setText("  QR Pay");

        cardsbutton.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/icon-card (1).png"))); // NOI18N
        cardsbutton.setText("  Cards");

        statementbutton.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/icon-file (1).png"))); // NOI18N
        statementbutton.setText("   Statements");

        autopaybutton.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/icon-repeat (1).png"))); // NOI18N
        autopaybutton.setText("  Auto-Pay");

        fraudalertsbutton.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/icon-alert.png"))); // NOI18N
        fraudalertsbutton.setText("  Fraud-Alerts");

        Securitybutton.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/icon-shield.png"))); // NOI18N
        Securitybutton.setText("  Security");

        notificationsbutton.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/icon-bell.png"))); // NOI18N
        notificationsbutton.setText(" Notifications");

        Supportbutton.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/icon-chat.png"))); // NOI18N
        Supportbutton.setText("  Support");

        locatorbutton.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/icon-pin.png"))); // NOI18N
        locatorbutton.setText("  locator");

        logoutbutton.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/icon-user.png"))); // NOI18N
        logoutbutton.setText("  Log Out");

        javax.swing.GroupLayout ButtonpanelLayout = new javax.swing.GroupLayout(Buttonpanel);
        Buttonpanel.setLayout(ButtonpanelLayout);
        ButtonpanelLayout.setHorizontalGroup(
            ButtonpanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(logoleval, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
            .addGroup(ButtonpanelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(ButtonpanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(ButtonpanelLayout.createSequentialGroup()
                        .addGroup(ButtonpanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(billsbutton, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(qrpaybutton, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(cardsbutton, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(statementbutton, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(autopaybutton, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(fraudalertsbutton, javax.swing.GroupLayout.DEFAULT_SIZE, 146, Short.MAX_VALUE)
                            .addComponent(Securitybutton, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(notificationsbutton, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(Supportbutton, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(locatorbutton, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(0, 98, Short.MAX_VALUE))
                    .addComponent(logoutbutton, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        ButtonpanelLayout.setVerticalGroup(
            ButtonpanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(ButtonpanelLayout.createSequentialGroup()
                .addComponent(logoleval)
                .addGap(18, 18, 18)
                .addComponent(billsbutton)
                .addGap(26, 26, 26)
                .addComponent(qrpaybutton)
                .addGap(26, 26, 26)
                .addComponent(cardsbutton)
                .addGap(18, 18, 18)
                .addComponent(statementbutton)
                .addGap(18, 18, 18)
                .addComponent(autopaybutton)
                .addGap(18, 18, 18)
                .addComponent(fraudalertsbutton)
                .addGap(26, 26, 26)
                .addComponent(Securitybutton)
                .addGap(18, 18, 18)
                .addComponent(notificationsbutton)
                .addGap(18, 18, 18)
                .addComponent(Supportbutton)
                .addGap(18, 18, 18)
                .addComponent(locatorbutton)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 146, Short.MAX_VALUE)
                .addComponent(logoutbutton)
                .addGap(29, 29, 29))
        );

        getContentPane().add(Buttonpanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 260, 800));

        depositsleval.setFont(new java.awt.Font("Segoe UI", 0, 36)); // NOI18N
        depositsleval.setText("Deposits");
        getContentPane().add(depositsleval, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 20, 160, -1));

        createandtrackfixedandrecurringdepositsleval.setText("create and track fixed and recurring deposits");
        getContentPane().add(createandtrackfixedandrecurringdepositsleval, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 70, -1, -1));

        totaldepositsleval.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        totaldepositsleval.setText("Total deposits");
        totaldepositsleval.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        getContentPane().add(totaldepositsleval, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 100, 290, 100));
        getContentPane().add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(340, 160, -1, -1));

        rs450000.setFont(new java.awt.Font("Segoe UI", 0, 36)); // NOI18N
        rs450000.setText("Rs .450,000");
        getContentPane().add(rs450000, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 150, -1, -1));

        interestearnedleval.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        interestearnedleval.setText("Interest earned");
        interestearnedleval.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        getContentPane().add(interestearnedleval, new org.netbeans.lib.awtextra.AbsoluteConstraints(940, 100, 290, 100));

        rs18640.setFont(new java.awt.Font("Segoe UI", 0, 36)); // NOI18N
        rs18640.setText("Rs .18,640");
        getContentPane().add(rs18640, new org.netbeans.lib.awtextra.AbsoluteConstraints(950, 150, -1, -1));

        activedepositsleeval.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        activedepositsleeval.setText("Active deposits");
        activedepositsleeval.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        getContentPane().add(activedepositsleeval, new org.netbeans.lib.awtextra.AbsoluteConstraints(620, 100, 280, 100));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 36)); // NOI18N
        jLabel1.setText("3");
        getContentPane().add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(630, 150, 50, -1));

        createdepositleval.setFont(new java.awt.Font("Segoe UI", 0, 36)); // NOI18N
        createdepositleval.setText("create Deposit");
        getContentPane().add(createdepositleval, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 240, -1, -1));

        fixeddepositbutton.setForeground(new java.awt.Color(51, 51, 255));
        fixeddepositbutton.setText("Fixed Deposit");
        getContentPane().add(fixeddepositbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 310, 140, -1));

        recurringdepositbutton.setText("Recurring Deposit");
        getContentPane().add(recurringdepositbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(460, 310, 150, -1));

        amountleval.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        amountleval.setText("Amount");
        getContentPane().add(amountleval, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 350, -1, -1));

        Rs100000.setText("RS. 100,000");
        getContentPane().add(Rs100000, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 390, 280, -1));

        tenure.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        tenure.setText("Tenure");
        getContentPane().add(tenure, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 430, -1, -1));

        cbmtenure.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        getContentPane().add(cbmtenure, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 480, 210, -1));

        interestrateleval.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        interestrateleval.setText("interest rate");
        getContentPane().add(interestrateleval, new org.netbeans.lib.awtextra.AbsoluteConstraints(550, 430, -1, -1));

        txtinterestrate.setText("6.8% P.a");
        getContentPane().add(txtinterestrate, new org.netbeans.lib.awtextra.AbsoluteConstraints(550, 480, 180, -1));

        maturityamountleval.setText("Maturity amount");
        getContentPane().add(maturityamountleval, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 540, -1, -1));

        rs106800.setForeground(new java.awt.Color(51, 51, 255));
        rs106800.setText("RS.  106,800");
        getContentPane().add(rs106800, new org.netbeans.lib.awtextra.AbsoluteConstraints(710, 530, -1, -1));

        interestearned.setText("interest earned");
        getContentPane().add(interestearned, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 590, -1, -1));

        rs6800.setText("RS.  6800");
        getContentPane().add(rs6800, new org.netbeans.lib.awtextra.AbsoluteConstraints(710, 570, -1, -1));

        jButton1.setBackground(new java.awt.Color(0, 51, 255));
        jButton1.setForeground(new java.awt.Color(255, 255, 255));
        jButton1.setText("Creat deposit");
        getContentPane().add(jButton1, new org.netbeans.lib.awtextra.AbsoluteConstraints(290, 740, 460, -1));

        yourdeposit.setFont(new java.awt.Font("Segoe UI", 0, 36)); // NOI18N
        yourdeposit.setText("Your Deposit");
        getContentPane().add(yourdeposit, new org.netbeans.lib.awtextra.AbsoluteConstraints(860, 230, -1, -1));

        fixeddepositfd1024.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        fixeddepositfd1024.setText("Fixed deposit  . FD-1024");
        getContentPane().add(fixeddepositfd1024, new org.netbeans.lib.awtextra.AbsoluteConstraints(870, 300, -1, -1));

        rs200000.setForeground(new java.awt.Color(51, 51, 255));
        rs200000.setText("RS. 200,000");
        getContentPane().add(rs200000, new org.netbeans.lib.awtextra.AbsoluteConstraints(870, 320, 110, 30));

        jLabel4.setForeground(new java.awt.Color(51, 51, 255));
        jLabel4.setText("Active");
        getContentPane().add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(1200, 300, -1, -1));
        getContentPane().add(ProgressBar1, new org.netbeans.lib.awtextra.AbsoluteConstraints(870, 350, 390, 10));

        recurriingdepositrd0871.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        recurriingdepositrd0871.setText("Recurring deposit . RD-0871");
        getContentPane().add(recurriingdepositrd0871, new org.netbeans.lib.awtextra.AbsoluteConstraints(870, 400, -1, -1));

        rs1500000.setForeground(new java.awt.Color(51, 51, 255));
        rs1500000.setText("RS.  150,000");
        getContentPane().add(rs1500000, new org.netbeans.lib.awtextra.AbsoluteConstraints(880, 430, 90, -1));
        getContentPane().add(ProgressBar2, new org.netbeans.lib.awtextra.AbsoluteConstraints(870, 460, 380, 10));

        active1.setForeground(new java.awt.Color(51, 51, 255));
        active1.setText("Active");
        getContentPane().add(active1, new org.netbeans.lib.awtextra.AbsoluteConstraints(1200, 400, 40, -1));

        fixeddepositrd0932.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        fixeddepositrd0932.setText("Fixed Deposit . FD-0932");
        getContentPane().add(fixeddepositrd0932, new org.netbeans.lib.awtextra.AbsoluteConstraints(880, 520, -1, -1));

        rs100000.setForeground(new java.awt.Color(51, 51, 255));
        rs100000.setText("RS . 100,000");
        getContentPane().add(rs100000, new org.netbeans.lib.awtextra.AbsoluteConstraints(880, 540, -1, 20));

        active2.setForeground(new java.awt.Color(51, 51, 255));
        active2.setText("Active");
        getContentPane().add(active2, new org.netbeans.lib.awtextra.AbsoluteConstraints(1220, 520, -1, -1));
        getContentPane().add(ProgressBar3, new org.netbeans.lib.awtextra.AbsoluteConstraints(880, 590, 370, 10));

        user.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        user.setText("User");
        getContentPane().add(user, new org.netbeans.lib.awtextra.AbsoluteConstraints(1170, 10, 60, 30));

        u.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/U - Copy.png"))); // NOI18N
        getContentPane().add(u, new org.netbeans.lib.awtextra.AbsoluteConstraints(1240, 20, 30, 20));

        bluebackground.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/Vector.png"))); // NOI18N
        getContentPane().add(bluebackground, new org.netbeans.lib.awtextra.AbsoluteConstraints(1230, 10, 40, -1));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel Buttonpanel;
    private javax.swing.JProgressBar ProgressBar1;
    private javax.swing.JProgressBar ProgressBar2;
    private javax.swing.JProgressBar ProgressBar3;
    private javax.swing.JTextField Rs100000;
    private javax.swing.JButton Securitybutton;
    private javax.swing.JButton Supportbutton;
    private javax.swing.JLabel active1;
    private javax.swing.JLabel active2;
    private javax.swing.JLabel activedepositsleeval;
    private javax.swing.JLabel amountleval;
    private javax.swing.JButton autopaybutton;
    private javax.swing.JButton billsbutton;
    private javax.swing.JLabel bluebackground;
    private javax.swing.JButton cardsbutton;
    private javax.swing.JComboBox<String> cbmtenure;
    private javax.swing.JLabel createandtrackfixedandrecurringdepositsleval;
    private javax.swing.JLabel createdepositleval;
    private javax.swing.JLabel depositsleval;
    private javax.swing.JToggleButton fixeddepositbutton;
    private javax.swing.JLabel fixeddepositfd1024;
    private javax.swing.JLabel fixeddepositrd0932;
    private javax.swing.JButton fraudalertsbutton;
    private javax.swing.JLabel interestearned;
    private javax.swing.JLabel interestearnedleval;
    private javax.swing.JLabel interestrateleval;
    private javax.swing.JButton jButton1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JButton locatorbutton;
    private javax.swing.JLabel logoleval;
    private javax.swing.JButton logoutbutton;
    private javax.swing.JLabel maturityamountleval;
    private javax.swing.JButton notificationsbutton;
    private javax.swing.JButton qrpaybutton;
    private javax.swing.JLabel recurriingdepositrd0871;
    private javax.swing.JToggleButton recurringdepositbutton;
    private javax.swing.JLabel rs100000;
    private javax.swing.JLabel rs106800;
    private javax.swing.JLabel rs1500000;
    private javax.swing.JLabel rs18640;
    private javax.swing.JLabel rs200000;
    private javax.swing.JLabel rs450000;
    private javax.swing.JLabel rs6800;
    private javax.swing.JButton statementbutton;
    private javax.swing.JLabel tenure;
    private javax.swing.JLabel totaldepositsleval;
    private javax.swing.JTextField txtinterestrate;
    private javax.swing.JLabel u;
    private javax.swing.JLabel user;
    private javax.swing.JLabel yourdeposit;
    // End of variables declaration//GEN-END:variables
}
