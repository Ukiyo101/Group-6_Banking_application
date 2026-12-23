
package view;

import controller.BillPaymentController;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class mobileutilitybillpayament extends JFrame {

    private final int accountId;
    private final BillPaymentController controller;

    private JComboBox<String> serviceBox;
    private JComboBox<String> providerBox;
    private JTextField numberField;
    private JTextField amountField;
    private JLabel balanceLabel;
    private JLabel statusLabel;
    private DefaultTableModel tableModel;

    public mobileutilitybillpayament(int accountId) {
        this.accountId = accountId;
        controller = new BillPaymentController();

        setTitle("Mobile and Utility Bill Payments");
        setSize(950, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        createInterface();
        refreshBalance();
    }

    private void createInterface() {
        setLayout(new BorderLayout(15, 15));

        JLabel heading = new JLabel(
                "Mobile and Utility Bill Payments",
                SwingConstants.CENTER
        );
        heading.setFont(new java.awt.Font(
                "Segoe UI", java.awt.Font.BOLD, 24
        ));
        add(heading, BorderLayout.NORTH);

        JPanel mainPanel = new JPanel(new GridLayout(1, 2, 15, 15));

        JPanel form = new JPanel(new GridLayout(0, 1, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Make Payment"));

        balanceLabel = new JLabel("Available Balance: Loading...");

        serviceBox = new JComboBox<>(new String[]{
            "MOBILE_RECHARGE", "ELECTRICITY", "WATER",
            "INTERNET", "TELEVISION", "INSURANCE"
        });

        providerBox = new JComboBox<>();
        numberField = new JTextField();
        amountField = new JTextField();
        statusLabel = new JLabel("Enter payment details.");

        JButton payButton = new JButton("Pay Now");
        JButton clearButton = new JButton("Clear");

        form.add(balanceLabel);
        form.add(new JLabel("Service"));
        form.add(serviceBox);
        form.add(new JLabel("Provider"));
        form.add(providerBox);
        form.add(new JLabel("Mobile / Consumer Number"));
        form.add(numberField);
        form.add(new JLabel("Amount (NPR)"));
        form.add(amountField);
        form.add(payButton);
        form.add(clearButton);
        form.add(statusLabel);

        mainPanel.add(form);

        JPanel historyPanel = new JPanel(new BorderLayout());
        historyPanel.setBorder(
                BorderFactory.createTitledBorder("Payment History")
        );

        tableModel = new DefaultTableModel(
                new String[]{"Service", "Provider", "Number", "Amount"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        historyPanel.add(
                new JScrollPane(new JTable(tableModel)),
                BorderLayout.CENTER
        );

        mainPanel.add(historyPanel);
        add(mainPanel, BorderLayout.CENTER);

        // Event listeners
        serviceBox.addActionListener(e -> updateProviders());

        payButton.addActionListener(e -> {
            boolean success = controller.makePayment(
                    accountId,
                    (String) serviceBox.getSelectedItem(),
                    (String) providerBox.getSelectedItem(),
                    numberField.getText(),
                    amountField.getText()
            );

            if (success) {
                tableModel.addRow(new Object[]{
                    serviceBox.getSelectedItem(),
                    providerBox.getSelectedItem(),
                    numberField.getText(),
                    "NPR " + amountField.getText()
                });

                JOptionPane.showMessageDialog(
                        this, "Payment successful!"
                );

                clearFields();
                refreshBalance();
                statusLabel.setText("Payment successful.");
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        controller.getErrorMessage(),
                        "Payment Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });

        clearButton.addActionListener(e -> clearFields());

        updateProviders();
    }

    private void updateProviders() {
        providerBox.removeAllItems();

        String service = (String) serviceBox.getSelectedItem();
        if (service == null) {
            return;
        }

        switch (service) {
            case "MOBILE_RECHARGE":
                providerBox.addItem("NTC");
                providerBox.addItem("Ncell");
                break;
            case "ELECTRICITY":
                providerBox.addItem("Nepal Electricity Authority");
                break;
            case "WATER":
                providerBox.addItem("KUKL");
                break;
            case "INTERNET":
                providerBox.addItem("WorldLink");
                providerBox.addItem("Vianet");
                break;
            case "TELEVISION":
                providerBox.addItem("DishHome");
                break;
            case "INSURANCE":
                providerBox.addItem("Nepal Life Insurance");
                break;
            default:
                providerBox.addItem("Other");
        }
    }

    private void refreshBalance() {
        BigDecimal balance = controller.getAccountBalance(accountId);

        balanceLabel.setText(balance == null
                ? "Available Balance: Unavailable"
                : "Available Balance: NPR " + balance.toPlainString());
    }

    private void clearFields() {
        numberField.setText("");
        amountField.setText("");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
                new mobileutilitybillpayament(1).setVisible(true)
        );
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        left_sidebarleval = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        qrpaybutton = new javax.swing.JButton();
        dipositsbutton = new javax.swing.JButton();
        locatorbutton = new javax.swing.JButton();
        securitybutton = new javax.swing.JButton();
        supportbutton = new javax.swing.JButton();
        notificationsbutton = new javax.swing.JButton();
        logoutbutton = new javax.swing.JButton();
        billsbutton = new javax.swing.JButton();
        autopaybutton = new javax.swing.JButton();
        cardbutton = new javax.swing.JButton();
        ststmentsbutton = new javax.swing.JButton();
        froudalertsbutton = new javax.swing.JButton();
        billpayamentsleval = new javax.swing.JLabel();
        paymobileandutilitybillsinafewtapslevel = new javax.swing.JLabel();
        mobilerechargebutton = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        mobilerecharge1button = new javax.swing.JLabel();
        provideleval = new javax.swing.JLabel();
        ntcprepaidleval = new javax.swing.JLabel();
        mobilnumberleval = new javax.swing.JLabel();
        numberindigitleval = new javax.swing.JLabel();
        amountleval = new javax.swing.JLabel();
        rsleval = new javax.swing.JLabel();
        jTabbedPane1 = new javax.swing.JTabbedPane();
        jScrollPane1 = new javax.swing.JScrollPane();
        resentpayamentstable = new javax.swing.JTable();
        Rsoption1 = new javax.swing.JLabel();
        RSoption2 = new javax.swing.JLabel();
        Rsoption3 = new javax.swing.JLabel();
        Paynowbutton = new javax.swing.JButton();
        recharge_bg = new javax.swing.JLabel();
        Waterbutton = new javax.swing.JButton();
        water_bg = new javax.swing.JLabel();
        electricityleval = new javax.swing.JLabel();
        electricitybutton = new javax.swing.JButton();
        insuranceleval = new javax.swing.JLabel();
        insurencebutton = new javax.swing.JButton();
        tvleval = new javax.swing.JLabel();
        tvbutton = new javax.swing.JButton();
        internetleval = new javax.swing.JLabel();
        internetbuutton = new javax.swing.JButton();
        uleval = new javax.swing.JLabel();
        ubackgroundleval = new javax.swing.JLabel();
        Userleval = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        left_sidebarleval.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/logo with blue bg.png"))); // NOI18N
        jLabel1.setText("jLabel1");

        qrpaybutton.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/icon-qr.png"))); // NOI18N
        qrpaybutton.setText("     QR Pay");
        qrpaybutton.setBorder(null);

        dipositsbutton.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/icon-layers - Copy.png"))); // NOI18N
        dipositsbutton.setText("     Deposits");
        dipositsbutton.setBorder(null);

        locatorbutton.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/icon-pin.png"))); // NOI18N
        locatorbutton.setText("  Locator");
        locatorbutton.setBorder(null);

        securitybutton.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/icon-shield.png"))); // NOI18N
        securitybutton.setText(" Security");
        securitybutton.setBorder(null);

        supportbutton.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/icon-chat.png"))); // NOI18N
        supportbutton.setText("  Support");
        supportbutton.setBorder(null);

        notificationsbutton.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/icon-bell.png"))); // NOI18N
        notificationsbutton.setText("Notifications");
        notificationsbutton.setBorder(null);

        logoutbutton.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/icon-user.png"))); // NOI18N
        logoutbutton.setText("     Log out");

        billsbutton.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/icon-zap.png"))); // NOI18N
        billsbutton.setText("  Bills");
        billsbutton.setBorder(null);

        autopaybutton.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/icon-repeat (1).png"))); // NOI18N
        autopaybutton.setText("  Auto-Pay");
        autopaybutton.setBorder(null);

        cardbutton.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/icon-card (1).png"))); // NOI18N
        cardbutton.setText("  Cards");
        cardbutton.setBorder(null);

        ststmentsbutton.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/icon-file (1).png"))); // NOI18N
        ststmentsbutton.setText(" Statments");
        ststmentsbutton.setBorder(null);

        froudalertsbutton.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/icon-alert.png"))); // NOI18N
        froudalertsbutton.setText("Froud  Alerts");
        froudalertsbutton.setBorder(null);

        javax.swing.GroupLayout left_sidebarlevalLayout = new javax.swing.GroupLayout(left_sidebarleval);
        left_sidebarleval.setLayout(left_sidebarlevalLayout);
        left_sidebarlevalLayout.setHorizontalGroup(
            left_sidebarlevalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(left_sidebarlevalLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(left_sidebarlevalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addGroup(left_sidebarlevalLayout.createSequentialGroup()
                        .addGroup(left_sidebarlevalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(billsbutton, javax.swing.GroupLayout.PREFERRED_SIZE, 151, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(qrpaybutton, javax.swing.GroupLayout.PREFERRED_SIZE, 151, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(left_sidebarlevalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addComponent(supportbutton, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(notificationsbutton, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(securitybutton, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(froudalertsbutton, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 151, Short.MAX_VALUE)
                                .addComponent(autopaybutton, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(ststmentsbutton, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(cardbutton, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(dipositsbutton, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(locatorbutton, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, left_sidebarlevalLayout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(logoutbutton, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        left_sidebarlevalLayout.setVerticalGroup(
            left_sidebarlevalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(left_sidebarlevalLayout.createSequentialGroup()
                .addComponent(jLabel1)
                .addGap(18, 18, 18)
                .addComponent(billsbutton)
                .addGap(18, 18, 18)
                .addComponent(qrpaybutton)
                .addGap(18, 18, 18)
                .addComponent(dipositsbutton)
                .addGap(18, 18, 18)
                .addComponent(cardbutton)
                .addGap(18, 18, 18)
                .addComponent(ststmentsbutton)
                .addGap(29, 29, 29)
                .addComponent(autopaybutton)
                .addGap(29, 29, 29)
                .addComponent(froudalertsbutton)
                .addGap(26, 26, 26)
                .addComponent(securitybutton)
                .addGap(26, 26, 26)
                .addComponent(notificationsbutton)
                .addGap(33, 33, 33)
                .addComponent(supportbutton)
                .addGap(39, 39, 39)
                .addComponent(locatorbutton)
                .addGap(59, 59, 59)
                .addComponent(logoutbutton)
                .addContainerGap(179, Short.MAX_VALUE))
        );

        getContentPane().add(left_sidebarleval, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 0, 280, 880));

        billpayamentsleval.setFont(new java.awt.Font("Segoe UI", 0, 36)); // NOI18N
        billpayamentsleval.setText("Bill payaments");
        getContentPane().add(billpayamentsleval, new org.netbeans.lib.awtextra.AbsoluteConstraints(340, 30, 240, -1));

        paymobileandutilitybillsinafewtapslevel.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        paymobileandutilitybillsinafewtapslevel.setText("pay  mobile  and utility bills in a few taps");
        getContentPane().add(paymobileandutilitybillsinafewtapslevel, new org.netbeans.lib.awtextra.AbsoluteConstraints(340, 80, 270, -1));

        mobilerechargebutton.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        mobilerechargebutton.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        mobilerechargebutton.setContentAreaFilled(false);
        mobilerechargebutton.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        getContentPane().add(mobilerechargebutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 130, 308, 96));
        getContentPane().add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(380, 400, -1, -1));

        mobilerecharge1button.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        mobilerecharge1button.setText("Mobil  Recharge");
        getContentPane().add(mobilerecharge1button, new org.netbeans.lib.awtextra.AbsoluteConstraints(350, 350, 180, -1));

        provideleval.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        provideleval.setText("provider");
        getContentPane().add(provideleval, new org.netbeans.lib.awtextra.AbsoluteConstraints(350, 380, 90, -1));

        ntcprepaidleval.setText("NTC prepaid");
        ntcprepaidleval.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        getContentPane().add(ntcprepaidleval, new org.netbeans.lib.awtextra.AbsoluteConstraints(350, 410, 370, -1));

        mobilnumberleval.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        mobilnumberleval.setText("Mobile Number");
        getContentPane().add(mobilnumberleval, new org.netbeans.lib.awtextra.AbsoluteConstraints(350, 460, 150, -1));

        numberindigitleval.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        numberindigitleval.setText("98********");
        numberindigitleval.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        getContentPane().add(numberindigitleval, new org.netbeans.lib.awtextra.AbsoluteConstraints(350, 490, 120, -1));

        amountleval.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        amountleval.setText("Amount");
        getContentPane().add(amountleval, new org.netbeans.lib.awtextra.AbsoluteConstraints(680, 460, 70, 20));

        rsleval.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        rsleval.setText("Rs  0");
        rsleval.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        getContentPane().add(rsleval, new org.netbeans.lib.awtextra.AbsoluteConstraints(680, 490, 60, -1));
        getContentPane().add(jTabbedPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(1090, 410, -1, -1));

        resentpayamentstable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {"", null},
                {null, null},
                {null, null},
                {null, null}
            },
            new String [] {
                "Name", "Amount"
            }
        ));
        jScrollPane1.setViewportView(resentpayamentstable);

        getContentPane().add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(800, 410, -1, 310));

        Rsoption1.setText("Rs  200");
        Rsoption1.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        getContentPane().add(Rsoption1, new org.netbeans.lib.awtextra.AbsoluteConstraints(350, 560, -1, -1));

        RSoption2.setText("Rs  500");
        RSoption2.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        getContentPane().add(RSoption2, new org.netbeans.lib.awtextra.AbsoluteConstraints(480, 560, -1, -1));

        Rsoption3.setText("Rs  1000");
        Rsoption3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        getContentPane().add(Rsoption3, new org.netbeans.lib.awtextra.AbsoluteConstraints(630, 560, -1, -1));

        Paynowbutton.setBackground(new java.awt.Color(51, 51, 255));
        Paynowbutton.setForeground(new java.awt.Color(255, 255, 255));
        Paynowbutton.setText("Pay Now");
        getContentPane().add(Paynowbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 680, 450, 40));

        recharge_bg.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/button.png"))); // NOI18N
        getContentPane().add(recharge_bg, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 130, 310, -1));

        Waterbutton.setBorder(null);
        Waterbutton.setContentAreaFilled(false);
        Waterbutton.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        getContentPane().add(Waterbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(630, 260, 308, 96));

        water_bg.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/category-water.png"))); // NOI18N
        water_bg.setText("jLabel4");
        getContentPane().add(water_bg, new org.netbeans.lib.awtextra.AbsoluteConstraints(630, 130, 308, 96));

        electricityleval.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/category-electricity.png"))); // NOI18N
        getContentPane().add(electricityleval, new org.netbeans.lib.awtextra.AbsoluteConstraints(950, 130, 310, -1));

        electricitybutton.setText("jButton1");
        getContentPane().add(electricitybutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(950, 140, 310, 80));

        insuranceleval.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/category-insurance.png"))); // NOI18N
        getContentPane().add(insuranceleval, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 250, -1, -1));

        insurencebutton.setText("jButton1");
        getContentPane().add(insurencebutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 260, 310, 80));

        tvleval.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/category-tv.png"))); // NOI18N
        getContentPane().add(tvleval, new org.netbeans.lib.awtextra.AbsoluteConstraints(620, 250, 310, -1));

        tvbutton.setText("jButton1");
        tvbutton.setBorder(null);
        getContentPane().add(tvbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(620, 250, 310, 90));

        internetleval.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/category-internet.png"))); // NOI18N
        getContentPane().add(internetleval, new org.netbeans.lib.awtextra.AbsoluteConstraints(950, 260, -1, -1));

        internetbuutton.setBorder(null);
        getContentPane().add(internetbuutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(950, 260, 310, 90));

        uleval.setBackground(new java.awt.Color(51, 51, 51));
        uleval.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/U - Copy.png"))); // NOI18N
        getContentPane().add(uleval, new org.netbeans.lib.awtextra.AbsoluteConstraints(1230, 10, 30, 30));

        ubackgroundleval.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/Vector.png"))); // NOI18N
        getContentPane().add(ubackgroundleval, new org.netbeans.lib.awtextra.AbsoluteConstraints(1220, 10, -1, -1));

        Userleval.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        Userleval.setText("User");
        getContentPane().add(Userleval, new org.netbeans.lib.awtextra.AbsoluteConstraints(1160, 20, 50, 30));

        setBounds(0, 0, 1280, 800);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton Paynowbutton;
    private javax.swing.JLabel RSoption2;
    private javax.swing.JLabel Rsoption1;
    private javax.swing.JLabel Rsoption3;
    private javax.swing.JLabel Userleval;
    private javax.swing.JButton Waterbutton;
    private javax.swing.JLabel amountleval;
    private javax.swing.JButton autopaybutton;
    private javax.swing.JLabel billpayamentsleval;
    private javax.swing.JButton billsbutton;
    private javax.swing.JButton cardbutton;
    private javax.swing.JButton dipositsbutton;
    private javax.swing.JButton electricitybutton;
    private javax.swing.JLabel electricityleval;
    private javax.swing.JButton froudalertsbutton;
    private javax.swing.JLabel insuranceleval;
    private javax.swing.JButton insurencebutton;
    private javax.swing.JButton internetbuutton;
    private javax.swing.JLabel internetleval;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JPanel left_sidebarleval;
    private javax.swing.JButton locatorbutton;
    private javax.swing.JButton logoutbutton;
    private javax.swing.JLabel mobilerecharge1button;
    private javax.swing.JButton mobilerechargebutton;
    private javax.swing.JLabel mobilnumberleval;
    private javax.swing.JButton notificationsbutton;
    private javax.swing.JLabel ntcprepaidleval;
    private javax.swing.JLabel numberindigitleval;
    private javax.swing.JLabel paymobileandutilitybillsinafewtapslevel;
    private javax.swing.JLabel provideleval;
    private javax.swing.JButton qrpaybutton;
    private javax.swing.JLabel recharge_bg;
    private javax.swing.JTable resentpayamentstable;
    private javax.swing.JLabel rsleval;
    private javax.swing.JButton securitybutton;
    private javax.swing.JButton ststmentsbutton;
    private javax.swing.JButton supportbutton;
    private javax.swing.JButton tvbutton;
    private javax.swing.JLabel tvleval;
    private javax.swing.JLabel ubackgroundleval;
    private javax.swing.JLabel uleval;
    private javax.swing.JLabel water_bg;
    // End of variables declaration//GEN-END:variables
}
