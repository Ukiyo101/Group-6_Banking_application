package view;

import controller.DashboardController;

public class Dashboardforusers extends javax.swing.JFrame {

    private DashboardController controller;
    private int userId;

    public Dashboardforusers() {
        this(-1);
    }

    public Dashboardforusers(int userId) {

        initComponents();

        this.userId = userId;

        setLocationRelativeTo(null);

        controller = new DashboardController(this, userId);

        Fundtransferbutton.addActionListener(
                e -> controller.openFundTransfer()
        );

        fundtransferbutton.addActionListener(
                e -> controller.openFundTransfer()
        );

        loanbutton.addActionListener(
                e -> controller.openLoan()
        );

        transactioncategorizationbutton.addActionListener(
                e -> controller.showCategories()
        );

        Viewallbutton.addActionListener(
                e -> controller.showAllTransactions()
        );

        iconeButton.addActionListener(
                e -> controller.toggleBalance()
        );

        SurchiconButton.addActionListener(
                e -> controller.searchTransaction()
        );

        notifacationButton.addActionListener(
                e -> controller.showNotifications()
        );

        scanebutton.addActionListener(
                e -> controller.scan()
        );
    }

    public int getUserId() {
        return userId;
    }

    public javax.swing.JLabel getAmountleavel() {
        return amountleavel;
    }

    public javax.swing.JTable getTableleval() {
        return tableleval;
    }
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        userimageleval = new javax.swing.JLabel();
        hiuserleval = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        UserAccountleval = new javax.swing.JLabel();
        AvaliableBalanceleval = new javax.swing.JLabel();
        nrpleval = new javax.swing.JLabel();
        amountleavel = new javax.swing.JLabel();
        EasyBalanceleval = new javax.swing.JLabel();
        Easyhistoryleval = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tableleval = new javax.swing.JTable();
        Fundtransferbutton = new javax.swing.JButton();
        scanebutton = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        iconeButton = new javax.swing.JButton();
        SurchiconButton = new javax.swing.JButton();
        notifacationButton = new javax.swing.JButton();
        logofundtransferleval = new javax.swing.JLabel();
        transactioncategorizationlogoleval = new javax.swing.JLabel();
        logoofloanleval = new javax.swing.JLabel();
        logoofviewallleval = new javax.swing.JLabel();
        fundtransferbutton = new javax.swing.JButton();
        loanbutton = new javax.swing.JButton();
        transactioncategorizationbutton = new javax.swing.JButton();
        Viewallbutton = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(255, 255, 255));
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        userimageleval.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/hi usre.png"))); // NOI18N
        userimageleval.setText("jLabel2");
        getContentPane().add(userimageleval, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, 70, 60));

        hiuserleval.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        hiuserleval.setText("Hi User");
        getContentPane().add(hiuserleval, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 90, 80, -1));

        jPanel2.setBackground(new java.awt.Color(51, 102, 255));
        jPanel2.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        UserAccountleval.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        UserAccountleval.setText("User A/C");
        jPanel2.add(UserAccountleval, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 120, -1));

        AvaliableBalanceleval.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        AvaliableBalanceleval.setText("Avaliable Balance");
        jPanel2.add(AvaliableBalanceleval, new org.netbeans.lib.awtextra.AbsoluteConstraints(1130, 90, -1, -1));

        nrpleval.setText("NRP");
        jPanel2.add(nrpleval, new org.netbeans.lib.awtextra.AbsoluteConstraints(1150, 10, 50, 20));

        amountleavel.setText("*************");
        jPanel2.add(amountleavel, new org.netbeans.lib.awtextra.AbsoluteConstraints(1152, 54, 70, -1));

        getContentPane().add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 310, 1250, 130));

        EasyBalanceleval.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        EasyBalanceleval.setText("Balance");
        getContentPane().add(EasyBalanceleval, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 280, -1, -1));

        Easyhistoryleval.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        Easyhistoryleval.setText("History");
        getContentPane().add(Easyhistoryleval, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 490, 120, -1));

        tableleval.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null},
                {null, null},
                {null, null},
                {null, null}
            },
            new String [] {
                "name", "amount"
            }
        ));
        jScrollPane1.setViewportView(tableleval);

        getContentPane().add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 530, 1250, 150));

        Fundtransferbutton.setBackground(new java.awt.Color(51, 102, 255));
        Fundtransferbutton.setText("Fund Transfer");
        getContentPane().add(Fundtransferbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 760, -1, -1));

        scanebutton.setBackground(new java.awt.Color(51, 102, 255));
        scanebutton.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        scanebutton.setText("Scan");
        getContentPane().add(scanebutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(1200, 760, -1, -1));
        getContentPane().add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(710, 310, -1, -1));

        iconeButton.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/eye.png"))); // NOI18N
        iconeButton.setText("jButton1");
        getContentPane().add(iconeButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(1170, 20, 80, 60));

        SurchiconButton.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/surchicon.png"))); // NOI18N
        SurchiconButton.setBorder(null);
        getContentPane().add(SurchiconButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(980, 20, 70, 60));

        notifacationButton.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/notification.png"))); // NOI18N
        getContentPane().add(notifacationButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(1070, 20, 80, 60));

        logofundtransferleval.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/fundtransfer.png"))); // NOI18N
        getContentPane().add(logofundtransferleval, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 150, -1, -1));

        transactioncategorizationlogoleval.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/transaction.png"))); // NOI18N
        getContentPane().add(transactioncategorizationlogoleval, new org.netbeans.lib.awtextra.AbsoluteConstraints(860, 140, -1, 70));

        logoofloanleval.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/loan.png"))); // NOI18N
        getContentPane().add(logoofloanleval, new org.netbeans.lib.awtextra.AbsoluteConstraints(440, 140, -1, 70));

        logoofviewallleval.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/viewall.png"))); // NOI18N
        getContentPane().add(logoofviewallleval, new org.netbeans.lib.awtextra.AbsoluteConstraints(1150, 120, -1, 90));

        fundtransferbutton.setText("Fund Transfer");
        getContentPane().add(fundtransferbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 230, -1, -1));

        loanbutton.setText("Loan");
        getContentPane().add(loanbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(450, 230, -1, -1));

        transactioncategorizationbutton.setText(" Transaction Categorization");
        getContentPane().add(transactioncategorizationbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(830, 230, 180, -1));

        Viewallbutton.setText("View All");
        getContentPane().add(Viewallbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(1170, 230, -1, -1));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel AvaliableBalanceleval;
    private javax.swing.JLabel EasyBalanceleval;
    private javax.swing.JLabel Easyhistoryleval;
    private javax.swing.JButton Fundtransferbutton;
    private javax.swing.JButton SurchiconButton;
    private javax.swing.JLabel UserAccountleval;
    private javax.swing.JButton Viewallbutton;
    private javax.swing.JLabel amountleavel;
    private javax.swing.JButton fundtransferbutton;
    private javax.swing.JLabel hiuserleval;
    private javax.swing.JButton iconeButton;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JButton loanbutton;
    private javax.swing.JLabel logofundtransferleval;
    private javax.swing.JLabel logoofloanleval;
    private javax.swing.JLabel logoofviewallleval;
    private javax.swing.JButton notifacationButton;
    private javax.swing.JLabel nrpleval;
    private javax.swing.JButton scanebutton;
    private javax.swing.JTable tableleval;
    private javax.swing.JButton transactioncategorizationbutton;
    private javax.swing.JLabel transactioncategorizationlogoleval;
    private javax.swing.JLabel userimageleval;
    // End of variables declaration//GEN-END:variables
}