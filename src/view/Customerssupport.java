/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package view;

/**
 *
 * @author ~Aspire 5~
 */
public class Customerssupport extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Customerssupport.class.getName());

    /**
     * Creates new form Customerssupport
     */
       private final javax.swing.JTextArea chatArea = new javax.swing.JTextArea();
    private int nextTicket = 1043;

    public Customerssupport() {
        initComponents();
        setupScreen();
        setLocationRelativeTo(null);
    }

    private void setupScreen() {
        // Area for new chat messages
        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        chatArea.setFont(new java.awt.Font("Segoe UI", 0, 13));
        javax.swing.JScrollPane scroll = new javax.swing.JScrollPane(chatArea);
        scroll.setBorder(null);
        pnlMainBackground.add(scroll,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 476, 545, 170), 0);

        // Text box: full width, placeholder clears on click
      txtChatMessage.setPreferredSize(new java.awt.Dimension(420, 22));
        txtChatMessage.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                if (txtChatMessage.getText().equals("Type your message")) {
                    txtChatMessage.setText("");
                }
            }
        });

        // Chat buttons
        btnSendMessage.addActionListener(e -> sendMessage());
        
        btnNewTicket.addActionListener(e -> newTicket());

        // Put each status pill and its text into one label
        mergePill(lblTicket1Status, blTicket1StatusBox, 240);
        mergePill(lblTicket2Status, lblTicket2StatusBox, 340);
        mergePill(lblTicket3Status, lblTicket3StatusBox, 430);
        mergePill(lblTicket4Status, lblTicket4StatusBox, 530);

        // Sidebar: change these names to match your class names
        link(lblIconBills, "Bills");
        link(lblIconQRPay, "QRPay");
        link(lblIconDeposits, "Deposits");
        link(lblIconCards, "Cards");
        link(lblIconStatements, "viewaccountBalanceandtransactionhistory");
        link(lblIconAutoPay, "AutoPay");
        link(lblIconFraudAlerts, "FraudAlerts");
        link(lblIconSecurity, "Devicemanagement");
        link(lblIconNotifications, "Notifications");
        link(lblIconLocator, "Locator");
        link(lblIconLogout, "Login");
    }

    private void link(javax.swing.JButton button, String className) {
        button.addActionListener(e -> {
            try {
                javax.swing.JFrame next = (javax.swing.JFrame) Class
                        .forName("view." + className)
                        .getDeclaredConstructor()
                        .newInstance();
                next.setVisible(true);
                dispose();
            } catch (ReflectiveOperationException ex) {
                javax.swing.JOptionPane.showMessageDialog(this,
                        "Could not open view." + className);
            }
        });
    }

    private void sendMessage() {
        String text = txtChatMessage.getText().trim();
        if (text.isEmpty() || text.equals("Type your message")) {
            return;
        }
        chatArea.append("You: " + text + "\n");
        txtChatMessage.setText("");
        botSays("Thanks. Click \"Raise a ticket\" if you need our team to check this.");
    }

    private void botSays(String text) {
        chatArea.append("Assistant: " + text + "\n\n");
        chatArea.setCaretPosition(chatArea.getDocument().getLength());
    }

    private void mergePill(javax.swing.JLabel status, javax.swing.JLabel box, int y) {
        status.setIcon(box.getIcon());
        status.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        box.setVisible(false);
        pnlMainBackground.remove(status);
        pnlMainBackground.add(status,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(940, y, -1, -1), 0);
    }

    // Adds the new ticket on top; the oldest one drops off the list
    private void newTicket() {
        String title = javax.swing.JOptionPane.showInputDialog(this, "Describe your problem:");
        if (title == null || title.trim().isEmpty()) {
            return;
        }
        title = title.trim();
        if (title.length() > 24) {
            title = title.substring(0, 22) + "...";
        }

        javax.swing.Icon openPill = new javax.swing.ImageIcon(
                getClass().getResource("/images/Vector (20).png"));

        moveTicket(lblTicket3Title, lblTicket3Meta, lblTicket3Status,
                lblTicket4Title, lblTicket4Meta, lblTicket4Status);
        moveTicket(lblTicket2Title, lblTicket2Meta, lblTicket2Status,
                lblTicket3Title, lblTicket3Meta, lblTicket3Status);
        moveTicket(lblTicket1Title, lblTicket1Meta, lblTicket1Status,
                lblTicket2Title, lblTicket2Meta, lblTicket2Status);

        String date = java.time.LocalDate.now().format(
                java.time.format.DateTimeFormatter.ofPattern("dd MMM", java.util.Locale.ENGLISH));
        lblTicket1Title.setText(title);
        lblTicket1Meta.setText("TK-" + nextTicket++ + " · " + date);
        lblTicket1Status.setText("Open");
        lblTicket1Status.setForeground(new java.awt.Color(37, 99, 235));
        lblTicket1Status.setIcon(openPill);

        pnlMainBackground.revalidate();
        pnlMainBackground.repaint();
        botSays("Your ticket has been added under My tickets.");
    }

    private void moveTicket(javax.swing.JLabel fromTitle, javax.swing.JLabel fromMeta,
            javax.swing.JLabel fromStatus, javax.swing.JLabel toTitle,
            javax.swing.JLabel toMeta, javax.swing.JLabel toStatus) {
        toTitle.setText(fromTitle.getText());
        toMeta.setText(fromMeta.getText());
        toStatus.setText(fromStatus.getText());
        toStatus.setForeground(fromStatus.getForeground());
        toStatus.setIcon(fromStatus.getIcon());
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlMainBackground = new javax.swing.JPanel();
        pnlSidebar = new javax.swing.JPanel();
        pnlLogo = new javax.swing.JLabel();
        lblIconBills = new javax.swing.JButton();
        lblIconQRPay = new javax.swing.JButton();
        lblIconDeposits = new javax.swing.JButton();
        lblIconCards = new javax.swing.JButton();
        lblIconStatements = new javax.swing.JButton();
        lblIconAutoPay = new javax.swing.JButton();
        lblIconFraudAlerts = new javax.swing.JButton();
        lblIconSecurity = new javax.swing.JButton();
        btnSupport = new javax.swing.JButton();
        lblIconNotifications = new javax.swing.JButton();
        lblSupportIcon = new javax.swing.JLabel();
        lblIconLocator = new javax.swing.JButton();
        lblIconLogout = new javax.swing.JButton();
        jSeparator1 = new javax.swing.JSeparator();
        lblAiBadge = new javax.swing.JLabel();
        lblAssistantTitle = new javax.swing.JLabel();
        lblOnlineStatus = new javax.swing.JLabel();
        jSeparator2 = new javax.swing.JSeparator();
        txtChatMessage = new javax.swing.JTextField();
        pnlChatInput = new javax.swing.JLabel();
        lblMyTicketsTitle = new javax.swing.JLabel();
        btnSendMessage = new javax.swing.JButton();
        btnNewTicket = new javax.swing.JButton();
        lblNewTicketBg = new javax.swing.JLabel();
        lblTitleSupport = new javax.swing.JLabel();
        lblTicket1Title = new javax.swing.JLabel();
        lblTicket1Meta = new javax.swing.JLabel();
        lblTicket1Status = new javax.swing.JLabel();
        blTicket1StatusBox = new javax.swing.JLabel();
        lblTicket1Box = new javax.swing.JLabel();
        lblTicket2Title = new javax.swing.JLabel();
        lblTicket2Meta = new javax.swing.JLabel();
        lblTicket2Status = new javax.swing.JLabel();
        lblTicket2StatusBox = new javax.swing.JLabel();
        lblTicket2Box = new javax.swing.JLabel();
        lblTicket3Title = new javax.swing.JLabel();
        lblTicket3Meta = new javax.swing.JLabel();
        lblTicket3Status = new javax.swing.JLabel();
        lblTicket3StatusBox = new javax.swing.JLabel();
        lblTicket3Box = new javax.swing.JLabel();
        lblTicket4Title = new javax.swing.JLabel();
        lblTicket4Meta = new javax.swing.JLabel();
        lblTicket4Status = new javax.swing.JLabel();
        lblTicket4StatusBox = new javax.swing.JLabel();
        lblTicket4Box = new javax.swing.JLabel();
        lblSubtitleSupport = new javax.swing.JLabel();
        lblPageTitle = new javax.swing.JLabel();
        lblPageSubtitle = new javax.swing.JLabel();
        lblUserLabel = new javax.swing.JLabel();
        lblUserAvatarText = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        pnlMainBackground.setBackground(new java.awt.Color(238, 243, 255));
        pnlMainBackground.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        pnlSidebar.setBackground(new java.awt.Color(255, 255, 255));
        pnlSidebar.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        pnlSidebar.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        pnlLogo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/Unity logo.png"))); // NOI18N
        pnlSidebar.add(pnlLogo, new org.netbeans.lib.awtextra.AbsoluteConstraints(24, 24, 192, 48));

        lblIconBills.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblIconBills.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/Bills icon.png"))); // NOI18N
        lblIconBills.setText("Bills");
        lblIconBills.setBorderPainted(false);
        lblIconBills.setContentAreaFilled(false);
        lblIconBills.setIconTextGap(13);
        pnlSidebar.add(lblIconBills, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 105, 110, 40));

        lblIconQRPay.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblIconQRPay.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/QR Pay icon.png"))); // NOI18N
        lblIconQRPay.setText("QR Pay");
        lblIconQRPay.setBorderPainted(false);
        lblIconQRPay.setContentAreaFilled(false);
        lblIconQRPay.setIconTextGap(13);
        pnlSidebar.add(lblIconQRPay, new org.netbeans.lib.awtextra.AbsoluteConstraints(29, 144, -1, -1));

        lblIconDeposits.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblIconDeposits.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/Deposits icon.png"))); // NOI18N
        lblIconDeposits.setText("Deposits");
        lblIconDeposits.setBorderPainted(false);
        lblIconDeposits.setContentAreaFilled(false);
        lblIconDeposits.setIconTextGap(13);
        pnlSidebar.add(lblIconDeposits, new org.netbeans.lib.awtextra.AbsoluteConstraints(29, 181, -1, -1));

        lblIconCards.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblIconCards.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/Cards icon.png"))); // NOI18N
        lblIconCards.setText("Cards");
        lblIconCards.setBorderPainted(false);
        lblIconCards.setContentAreaFilled(false);
        lblIconCards.setIconTextGap(13);
        pnlSidebar.add(lblIconCards, new org.netbeans.lib.awtextra.AbsoluteConstraints(28, 221, -1, -1));

        lblIconStatements.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblIconStatements.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/Statements icon.png"))); // NOI18N
        lblIconStatements.setText("Statements");
        lblIconStatements.setBorderPainted(false);
        lblIconStatements.setContentAreaFilled(false);
        lblIconStatements.setIconTextGap(13);
        pnlSidebar.add(lblIconStatements, new org.netbeans.lib.awtextra.AbsoluteConstraints(31, 257, -1, -1));

        lblIconAutoPay.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblIconAutoPay.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/Auto-Pay icon.png"))); // NOI18N
        lblIconAutoPay.setText("Auto-Pay");
        lblIconAutoPay.setBorderPainted(false);
        lblIconAutoPay.setContentAreaFilled(false);
        lblIconAutoPay.setIconTextGap(13);
        pnlSidebar.add(lblIconAutoPay, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 294, -1, -1));

        lblIconFraudAlerts.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblIconFraudAlerts.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/Fraud Alerts icon.png"))); // NOI18N
        lblIconFraudAlerts.setText("Fraud Alerts");
        lblIconFraudAlerts.setBorderPainted(false);
        lblIconFraudAlerts.setContentAreaFilled(false);
        pnlSidebar.add(lblIconFraudAlerts, new org.netbeans.lib.awtextra.AbsoluteConstraints(29, 334, -1, -1));

        lblIconSecurity.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblIconSecurity.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/Security icon (1).png"))); // NOI18N
        lblIconSecurity.setText("Security");
        lblIconSecurity.setBorderPainted(false);
        lblIconSecurity.setContentAreaFilled(false);
        lblIconSecurity.setIconTextGap(13);
        lblIconSecurity.addActionListener(this::lblIconSecurityActionPerformed);
        pnlSidebar.add(lblIconSecurity, new org.netbeans.lib.awtextra.AbsoluteConstraints(31, 371, -1, -1));

        btnSupport.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnSupport.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/Support icon (1).png"))); // NOI18N
        btnSupport.setText("Support");
        btnSupport.setBorderPainted(false);
        btnSupport.setContentAreaFilled(false);
        btnSupport.setIconTextGap(13);
        pnlSidebar.add(btnSupport, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 450, -1, -1));

        lblIconNotifications.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblIconNotifications.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/Notifications icon.png"))); // NOI18N
        lblIconNotifications.setText("Notifications");
        lblIconNotifications.setBorderPainted(false);
        lblIconNotifications.setContentAreaFilled(false);
        lblIconNotifications.setIconTextGap(13);
        pnlSidebar.add(lblIconNotifications, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 409, -1, -1));

        lblSupportIcon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/nav-active.png"))); // NOI18N
        pnlSidebar.add(lblSupportIcon, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 450, -1, -1));

        lblIconLocator.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblIconLocator.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/Locator icon_1.png"))); // NOI18N
        lblIconLocator.setText("Locator");
        lblIconLocator.setBorderPainted(false);
        lblIconLocator.setContentAreaFilled(false);
        lblIconLocator.setIconTextGap(13);
        pnlSidebar.add(lblIconLocator, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 484, -1, -1));

        lblIconLogout.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/Log out icon.png"))); // NOI18N
        lblIconLogout.setText("Logout");
        lblIconLogout.setBorderPainted(false);
        lblIconLogout.setContentAreaFilled(false);
        lblIconLogout.setIconTextGap(13);
        pnlSidebar.add(lblIconLogout, new org.netbeans.lib.awtextra.AbsoluteConstraints(31, 758, -1, -1));

        jSeparator1.setBackground(new java.awt.Color(206, 206, 206));
        pnlSidebar.add(jSeparator1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 730, 180, 20));

        pnlMainBackground.add(pnlSidebar, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 240, 800));

        lblAiBadge.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/AI assistant icon.png"))); // NOI18N
        pnlMainBackground.add(lblAiBadge, new org.netbeans.lib.awtextra.AbsoluteConstraints(288, 136, -1, -1));

        lblAssistantTitle.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblAssistantTitle.setText("Support assistant");
        pnlMainBackground.add(lblAssistantTitle, new org.netbeans.lib.awtextra.AbsoluteConstraints(340, 138, -1, -1));

        lblOnlineStatus.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblOnlineStatus.setForeground(new java.awt.Color(22, 163, 74));
        lblOnlineStatus.setText("Online");
        pnlMainBackground.add(lblOnlineStatus, new org.netbeans.lib.awtextra.AbsoluteConstraints(349, 160, -1, -1));
        pnlMainBackground.add(jSeparator2, new org.netbeans.lib.awtextra.AbsoluteConstraints(272, 196, 600, -1));

        txtChatMessage.setBackground(new java.awt.Color(238, 241, 246));
        txtChatMessage.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtChatMessage.setForeground(new java.awt.Color(91, 103, 132));
        txtChatMessage.setText("Type your message");
        txtChatMessage.setBorder(null);
        txtChatMessage.addActionListener(this::txtChatMessageActionPerformed);
        pnlMainBackground.add(txtChatMessage, new org.netbeans.lib.awtextra.AbsoluteConstraints(332, 669, -1, -1));

        pnlChatInput.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/Vector (17).png"))); // NOI18N
        pnlMainBackground.add(pnlChatInput, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 656, -1, -1));

        lblMyTicketsTitle.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblMyTicketsTitle.setText("My tickets");
        pnlMainBackground.add(lblMyTicketsTitle, new org.netbeans.lib.awtextra.AbsoluteConstraints(924, 136, -1, -1));

        btnSendMessage.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/Send icon.png"))); // NOI18N
        btnSendMessage.setBorderPainted(false);
        btnSendMessage.setContentAreaFilled(false);
        pnlMainBackground.add(btnSendMessage, new org.netbeans.lib.awtextra.AbsoluteConstraints(800, 650, -1, -1));

        btnNewTicket.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        btnNewTicket.setForeground(new java.awt.Color(255, 255, 255));
        btnNewTicket.setText("New ticket");
        btnNewTicket.setBorderPainted(false);
        btnNewTicket.setContentAreaFilled(false);
        pnlMainBackground.add(btnNewTicket, new org.netbeans.lib.awtextra.AbsoluteConstraints(1100, 130, -1, -1));

        lblNewTicketBg.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/Vector (18).png"))); // NOI18N
        pnlMainBackground.add(lblNewTicketBg, new org.netbeans.lib.awtextra.AbsoluteConstraints(1092, 130, -1, -1));

        lblTitleSupport.setBackground(new java.awt.Color(255, 255, 255));
        lblTitleSupport.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/chat-window.png"))); // NOI18N
        pnlMainBackground.add(lblTitleSupport, new org.netbeans.lib.awtextra.AbsoluteConstraints(272, 116, -1, -1));

        lblTicket1Title.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblTicket1Title.setText("Card not working");
        pnlMainBackground.add(lblTicket1Title, new org.netbeans.lib.awtextra.AbsoluteConstraints(942, 202, -1, -1));

        lblTicket1Meta.setForeground(new java.awt.Color(91, 103, 132));
        lblTicket1Meta.setText("TK-1042 · 04 Dec");
        pnlMainBackground.add(lblTicket1Meta, new org.netbeans.lib.awtextra.AbsoluteConstraints(940, 210, -1, 40));

        lblTicket1Status.setFont(new java.awt.Font("Segoe UI", 1, 11)); // NOI18N
        lblTicket1Status.setForeground(new java.awt.Color(37, 99, 235));
        lblTicket1Status.setText("Open");
        pnlMainBackground.add(lblTicket1Status, new org.netbeans.lib.awtextra.AbsoluteConstraints(945, 240, -1, -1));

        blTicket1StatusBox.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/Vector (20).png"))); // NOI18N
        pnlMainBackground.add(blTicket1StatusBox, new org.netbeans.lib.awtextra.AbsoluteConstraints(940, 240, -1, -1));

        lblTicket1Box.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/Vector (19).png"))); // NOI18N
        pnlMainBackground.add(lblTicket1Box, new org.netbeans.lib.awtextra.AbsoluteConstraints(924, 186, -1, -1));

        lblTicket2Title.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblTicket2Title.setText("Wrong amount debited");
        pnlMainBackground.add(lblTicket2Title, new org.netbeans.lib.awtextra.AbsoluteConstraints(942, 298, -1, 20));

        lblTicket2Meta.setForeground(new java.awt.Color(91, 103, 132));
        lblTicket2Meta.setText("TK-1031 · 28 Nov");
        pnlMainBackground.add(lblTicket2Meta, new org.netbeans.lib.awtextra.AbsoluteConstraints(940, 320, -1, -1));

        lblTicket2Status.setFont(new java.awt.Font("Segoe UI", 1, 11)); // NOI18N
        lblTicket2Status.setForeground(new java.awt.Color(180, 83, 9));
        lblTicket2Status.setText("In progress");
        pnlMainBackground.add(lblTicket2Status, new org.netbeans.lib.awtextra.AbsoluteConstraints(960, 340, -1, -1));

        lblTicket2StatusBox.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/Vector (21).png"))); // NOI18N
        pnlMainBackground.add(lblTicket2StatusBox, new org.netbeans.lib.awtextra.AbsoluteConstraints(940, 340, -1, -1));

        lblTicket2Box.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/Vector (19).png"))); // NOI18N
        pnlMainBackground.add(lblTicket2Box, new org.netbeans.lib.awtextra.AbsoluteConstraints(924, 282, -1, -1));

        lblTicket3Title.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblTicket3Title.setText("Update phone number");
        pnlMainBackground.add(lblTicket3Title, new org.netbeans.lib.awtextra.AbsoluteConstraints(940, 390, -1, 20));

        lblTicket3Meta.setForeground(new java.awt.Color(91, 103, 132));
        lblTicket3Meta.setText("TK-1008 · 15 Nov");
        pnlMainBackground.add(lblTicket3Meta, new org.netbeans.lib.awtextra.AbsoluteConstraints(940, 410, -1, -1));

        lblTicket3Status.setFont(new java.awt.Font("Segoe UI", 1, 11)); // NOI18N
        lblTicket3Status.setForeground(new java.awt.Color(22, 163, 74));
        lblTicket3Status.setText("Resolved");
        pnlMainBackground.add(lblTicket3Status, new org.netbeans.lib.awtextra.AbsoluteConstraints(950, 430, -1, -1));

        lblTicket3StatusBox.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/Vector (22).png"))); // NOI18N
        pnlMainBackground.add(lblTicket3StatusBox, new org.netbeans.lib.awtextra.AbsoluteConstraints(940, 430, -1, 20));

        lblTicket3Box.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/Vector (19).png"))); // NOI18N
        pnlMainBackground.add(lblTicket3Box, new org.netbeans.lib.awtextra.AbsoluteConstraints(924, 378, -1, -1));

        lblTicket4Title.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblTicket4Title.setText("Statement request");
        pnlMainBackground.add(lblTicket4Title, new org.netbeans.lib.awtextra.AbsoluteConstraints(942, 490, -1, -1));

        lblTicket4Meta.setForeground(new java.awt.Color(91, 103, 132));
        lblTicket4Meta.setText("TK-0987 · 02 Nov");
        pnlMainBackground.add(lblTicket4Meta, new org.netbeans.lib.awtextra.AbsoluteConstraints(940, 510, -1, -1));

        lblTicket4Status.setFont(new java.awt.Font("Segoe UI", 1, 11)); // NOI18N
        lblTicket4Status.setForeground(new java.awt.Color(22, 163, 74));
        lblTicket4Status.setText("Resolved");
        pnlMainBackground.add(lblTicket4Status, new org.netbeans.lib.awtextra.AbsoluteConstraints(950, 530, -1, -1));

        lblTicket4StatusBox.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/Vector (22).png"))); // NOI18N
        pnlMainBackground.add(lblTicket4StatusBox, new org.netbeans.lib.awtextra.AbsoluteConstraints(940, 530, -1, -1));

        lblTicket4Box.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/Vector (19).png"))); // NOI18N
        pnlMainBackground.add(lblTicket4Box, new org.netbeans.lib.awtextra.AbsoluteConstraints(924, 474, -1, -1));

        lblSubtitleSupport.setBackground(new java.awt.Color(255, 255, 255));
        lblSubtitleSupport.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/tickets.png"))); // NOI18N
        pnlMainBackground.add(lblSubtitleSupport, new org.netbeans.lib.awtextra.AbsoluteConstraints(896, 116, -1, -1));

        lblPageTitle.setFont(new java.awt.Font("Segoe UI", 1, 26)); // NOI18N
        lblPageTitle.setText("Support");
        pnlMainBackground.add(lblPageTitle, new org.netbeans.lib.awtextra.AbsoluteConstraints(272, 36, -1, -1));

        lblPageSubtitle.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblPageSubtitle.setForeground(new java.awt.Color(91, 103, 132));
        lblPageSubtitle.setText("Chat with our assistant or raise a ticket");
        pnlMainBackground.add(lblPageSubtitle, new org.netbeans.lib.awtextra.AbsoluteConstraints(272, 74, -1, -1));

        lblUserLabel.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblUserLabel.setForeground(new java.awt.Color(15, 27, 61));
        lblUserLabel.setText("User");
        pnlMainBackground.add(lblUserLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(1144, 45, -1, -1));

        lblUserAvatarText.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/User avatar.png"))); // NOI18N
        pnlMainBackground.add(lblUserAvatarText, new org.netbeans.lib.awtextra.AbsoluteConstraints(1190, 36, -1, -1));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 1280, Short.MAX_VALUE)
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(pnlMainBackground, javax.swing.GroupLayout.PREFERRED_SIZE, 1280, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 804, Short.MAX_VALUE)
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(pnlMainBackground, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void lblIconSecurityActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_lblIconSecurityActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_lblIconSecurityActionPerformed

    private void txtChatMessageActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtChatMessageActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtChatMessageActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new Customerssupport().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel blTicket1StatusBox;
    private javax.swing.JButton btnNewTicket;
    private javax.swing.JButton btnSendMessage;
    private javax.swing.JButton btnSupport;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator2;
    private javax.swing.JLabel lblAiBadge;
    private javax.swing.JLabel lblAssistantTitle;
    private javax.swing.JButton lblIconAutoPay;
    private javax.swing.JButton lblIconBills;
    private javax.swing.JButton lblIconCards;
    private javax.swing.JButton lblIconDeposits;
    private javax.swing.JButton lblIconFraudAlerts;
    private javax.swing.JButton lblIconLocator;
    private javax.swing.JButton lblIconLogout;
    private javax.swing.JButton lblIconNotifications;
    private javax.swing.JButton lblIconQRPay;
    private javax.swing.JButton lblIconSecurity;
    private javax.swing.JButton lblIconStatements;
    private javax.swing.JLabel lblMyTicketsTitle;
    private javax.swing.JLabel lblNewTicketBg;
    private javax.swing.JLabel lblOnlineStatus;
    private javax.swing.JLabel lblPageSubtitle;
    private javax.swing.JLabel lblPageTitle;
    private javax.swing.JLabel lblSubtitleSupport;
    private javax.swing.JLabel lblSupportIcon;
    private javax.swing.JLabel lblTicket1Box;
    private javax.swing.JLabel lblTicket1Meta;
    private javax.swing.JLabel lblTicket1Status;
    private javax.swing.JLabel lblTicket1Title;
    private javax.swing.JLabel lblTicket2Box;
    private javax.swing.JLabel lblTicket2Meta;
    private javax.swing.JLabel lblTicket2Status;
    private javax.swing.JLabel lblTicket2StatusBox;
    private javax.swing.JLabel lblTicket2Title;
    private javax.swing.JLabel lblTicket3Box;
    private javax.swing.JLabel lblTicket3Meta;
    private javax.swing.JLabel lblTicket3Status;
    private javax.swing.JLabel lblTicket3StatusBox;
    private javax.swing.JLabel lblTicket3Title;
    private javax.swing.JLabel lblTicket4Box;
    private javax.swing.JLabel lblTicket4Meta;
    private javax.swing.JLabel lblTicket4Status;
    private javax.swing.JLabel lblTicket4StatusBox;
    private javax.swing.JLabel lblTicket4Title;
    private javax.swing.JLabel lblTitleSupport;
    private javax.swing.JLabel lblUserAvatarText;
    private javax.swing.JLabel lblUserLabel;
    private javax.swing.JLabel pnlChatInput;
    private javax.swing.JLabel pnlLogo;
    private javax.swing.JPanel pnlMainBackground;
    private javax.swing.JPanel pnlSidebar;
    private javax.swing.JTextField txtChatMessage;
    // End of variables declaration//GEN-END:variables
}
