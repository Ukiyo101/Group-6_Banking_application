/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package view;

/**
 *
 * @author PRASANNA
 */
public class CardManagement extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(CardManagement.class.getName());
    private int selectedCard = 1;
     private boolean debitFrozen = false;      
    private boolean creditFrozen = false;     
    private javax.swing.Icon toggleOnIcon;    
    private javax.swing.Icon toggleOffIcon;   
    /**
     * Creates new form CardManagement
     */
    public CardManagement() {
        initComponents();
        toggleOnIcon  = makeToggleIcon(true);     
        toggleOffIcon = makeToggleIcon(false);    
       Offlabel.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        Offlabel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                askToFreezeOrUnfreeze();
            }
        });
         makeClickable(Debitcardlabel, 1);             
        makeClickable(CreditCardlabel, 2);   
        selectCard(1); 
        
        makeConfirmToggle(onlabel, true,  "Online payments");
        makeConfirmToggle(jLabel3, false, "International usage");
        makeConfirmToggle(jLabel4, true,  "ATM withdrawals");
        makeConfirmToggle(jLabel5, true,  "Contactless");
                
        spendingLimitSlider.setMinimum(0);
        spendingLimitSlider.setMaximum(100000);
        spendingLimitSlider.setMajorTickSpacing(500);   
        spendingLimitSlider.setSnapToTicks(true);
        spendingLimitSlider.setValue(50000);

        atmLimitSlider.setMinimum(0);
        atmLimitSlider.setMaximum(80000);
        atmLimitSlider.setMajorTickSpacing(500);
        atmLimitSlider.setSnapToTicks(true);
        atmLimitSlider.setValue(25000);
        
         spendingLimitSlider.setUI(new ModernSliderUI());   
        atmLimitSlider.setUI(new ModernSliderUI());
        spendingLimitSlider.setOpaque(false);              
        atmLimitSlider.setOpaque(false);

        spendingLimitSlider.addChangeListener(e -> updateLimitLabels());   
        atmLimitSlider.addChangeListener(e -> updateLimitLabels());
        updateLimitLabels();  
        
             
        saveLimitsButton.addActionListener(e -> saveLimits());
        addNewCardButton.addActionListener(e -> addNewCard());

        makeNavItem(navBillsLabel, "Bills");
        makeNavItem(navQrPayLabel, "QR Pay");
        makeNavItem(navDepositsLabel, "Deposits");
        makeNavItem(navStatementsLabel, "Statements");
        makeNavItem(navAutoPayLabel, "Auto-Pay");
        makeNavItem(navFraudAlertsLabel, "Fraud Alerts");
        makeNavItem(navSecurityLabel, "Security");
              navNotificationsLabel.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        navNotificationsLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                Notification1 page = new Notification1();
                page.setLocation(getLocation());
                page.setVisible(true);
                dispose();
            }
        });
        makeNavItem(navSupportLabel, "Support");
        makeNavItem(navLocatorLabel, "Locator");

        navLocatorLabel1.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        navLocatorLabel1.addMouseListener(new java.awt.event.MouseAdapter() {   // the Logout item
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                logout();
            }
        });
       
    }
       
    private javax.swing.Icon makeToggleIcon(boolean on) {
        int w = 46, h = 26;
        java.awt.image.BufferedImage img =
                new java.awt.image.BufferedImage(w, h, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        java.awt.Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                java.awt.RenderingHints.VALUE_ANTIALIAS_ON);

      
        g2.setColor(on ? new java.awt.Color(0x1D4ED8) : new java.awt.Color(0xD5DBE7));
        g2.fillRoundRect(0, 0, w, h, h, h);

     
        int d = h - 6;
        int x = on ? w - d - 3 : 3;
        g2.setColor(java.awt.Color.WHITE);
        g2.fillOval(x, 3, d, d);
        if (!on) {
            g2.setColor(new java.awt.Color(0xC3CBDA));    
            g2.drawOval(x, 3, d - 1, d - 1);
        }
        g2.dispose();
        return new javax.swing.ImageIcon(img);
    }

    
    private static class ModernSliderUI extends javax.swing.plaf.basic.BasicSliderUI {

        public ModernSliderUI() {
            super(null);
        }

        @Override
        protected java.awt.Dimension getThumbSize() {
            return new java.awt.Dimension(24, 24);       // knob size
        }

        @Override
        public void paintTrack(java.awt.Graphics g) {
            java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
            g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                    java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            int cy = trackRect.y + trackRect.height / 2;
            int left = trackRect.x;
            int width = trackRect.width;
            int knobX = thumbRect.x + thumbRect.width / 2;

            g2.setColor(new java.awt.Color(0xDDE4F0));                 // grey track
            g2.fillRoundRect(left, cy - 3, width, 6, 6, 6);
            g2.setColor(new java.awt.Color(0x1D4ED8));                 // blue filled part
            g2.fillRoundRect(left, cy - 3, knobX - left, 6, 6, 6);
            g2.dispose();
        }

        @Override
        public void paintThumb(java.awt.Graphics g) {
            java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
            g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                    java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            int d = 20;
            int x = thumbRect.x + (thumbRect.width - d) / 2;
            int y = thumbRect.y + (thumbRect.height - d) / 2;

            g2.setColor(java.awt.Color.WHITE);                         // white knob
            g2.fillOval(x, y, d, d);
            g2.setColor(new java.awt.Color(0x1D4ED8));                 // blue ring
            g2.setStroke(new java.awt.BasicStroke(3f));
            g2.drawOval(x + 1, y + 1, d - 3, d - 3);
            g2.dispose();
        }

        @Override
        public void paintFocus(java.awt.Graphics g) {
            
      
        }
                
        
    }
       
    private void selectCard(int cardNumber) {
        
        selectedCard = cardNumber;

       
        javax.swing.border.Border highlight =
                javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0x38BDF8), 3);
        javax.swing.border.Border noBorder =
                javax.swing.BorderFactory.createEmptyBorder(3, 3, 3, 3);

        if (cardNumber == 1) {
            Debitcardlabel.setBorder(highlight);
            CreditCardlabel.setBorder(noBorder);
            cardcontrolnumnerlabel.setText("Debit \u2022\u2022\u2022\u2022 4821");
        } else {
            CreditCardlabel.setBorder(highlight);
            Debitcardlabel.setBorder(noBorder);
            cardcontrolnumnerlabel.setText("Credit \u2022\u2022\u2022\u2022 7316");
           }
            refreshFreezeStatus();   
    }
        
    private void askToFreezeOrUnfreeze() {
        boolean frozen = (selectedCard == 1) ? debitFrozen : creditFrozen;
        String cardName = (selectedCard == 1) ? "debit" : "credit";
        String action = frozen ? "unfreeze" : "freeze";

        int answer = javax.swing.JOptionPane.showConfirmDialog(this,
                "Do you want to " + action + " your " + cardName + " card?",
                "Confirm", javax.swing.JOptionPane.YES_NO_OPTION);

        if (answer == javax.swing.JOptionPane.YES_OPTION) {
            if (selectedCard == 1) {
                debitFrozen = !debitFrozen;      
            } else {
                creditFrozen = !creditFrozen;
            }
            refreshFreezeStatus();
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Your " + cardName + " card has been " + (frozen ? "unfrozen." : "frozen."));
        }
    }

   
    private void refreshFreezeStatus() {
        Debitcardlabel.setEnabled(!debitFrozen);     
        CreditCardlabel.setEnabled(!creditFrozen);

        boolean frozen = (selectedCard == 1) ? debitFrozen : creditFrozen;
        Offlabel.setIcon(frozen ? toggleOnIcon : toggleOffIcon);

        String base = (selectedCard == 1) ? "Debit \u2022\u2022\u2022\u2022 4821"
                                          : "Credit \u2022\u2022\u2022\u2022 7316";
        cardcontrolnumnerlabel.setText(frozen ? base + " - Frozen" : base);
    }
    
        
    private void updateLimitLabels() {
        onlineLimitValueLabel1.setText(String.format(java.util.Locale.US, "Rs. %,d", spendingLimitSlider.getValue()));
        onlineLimitValueLabel.setText(String.format(java.util.Locale.US, "Rs. %,d", atmLimitSlider.getValue()));
    }

   
    private void makeClickable(javax.swing.JLabel card, int cardNumber) {
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                selectCard(cardNumber);
            }
        });
        card.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
    }
        // Save limits button: asks, then confirms
    private void saveLimits() {
        int online = spendingLimitSlider.getValue();
        int atm = atmLimitSlider.getValue();

        int answer = javax.swing.JOptionPane.showConfirmDialog(this,
                String.format(java.util.Locale.US,
                        "Save these limits?\n\nDaily online / POS: Rs. %,d\nDaily ATM: Rs. %,d", online, atm),
                "Save limits", javax.swing.JOptionPane.YES_NO_OPTION);

        if (answer == javax.swing.JOptionPane.YES_OPTION) {
            javax.swing.JOptionPane.showMessageDialog(this, "Your spending limits have been saved.");
        }
    }

    // Add new card button: placeholder for now
    private void addNewCard() {
        javax.swing.JOptionPane.showMessageDialog(this, "Adding a new card will be available soon.");
    }

    // Makes a sidebar item clickable (hand cursor + message)
    private void makeNavItem(javax.swing.JLabel item, String pageName) {
        item.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        item.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                javax.swing.JOptionPane.showMessageDialog(CardManagement.this,
                        "The " + pageName + " page is not built yet.");
            }
        });
    }

    // Logout item: asks, then closes this screen
    private void logout() {
        int answer = javax.swing.JOptionPane.showConfirmDialog(this,
                "Do you want to log out?", "Log out", javax.swing.JOptionPane.YES_NO_OPTION);
        if (answer == javax.swing.JOptionPane.YES_OPTION) {
            dispose();   
        }
    }
    private void makeConfirmToggle(javax.swing.JLabel toggle, boolean startsOn, String featureName) {
        toggle.putClientProperty("on", startsOn);
        toggle.setIcon(startsOn ? toggleOnIcon : toggleOffIcon);
        toggle.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));

        toggle.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                boolean isOn = (Boolean) toggle.getClientProperty("on");
                String action = isOn ? "turn OFF" : "turn ON";

                int answer = javax.swing.JOptionPane.showConfirmDialog(CardManagement.this,
                        "Do you want to " + action + " " + featureName + "?",
                        "Confirm", javax.swing.JOptionPane.YES_NO_OPTION);

                if (answer == javax.swing.JOptionPane.YES_OPTION) {
                    boolean nowOn = !isOn;
                    toggle.putClientProperty("on", nowOn);
                    toggle.setIcon(nowOn ? toggleOnIcon : toggleOffIcon);
                    javax.swing.JOptionPane.showMessageDialog(CardManagement.this,
                            featureName + " has been turned " + (nowOn ? "ON." : "OFF."));
                }
            }
        });
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        mainPanel = new javax.swing.JPanel();
        sidebarPanel = new javax.swing.JPanel();
        logoLabel = new javax.swing.JLabel();
        navBillsLabel = new javax.swing.JLabel();
        navQrPayLabel = new javax.swing.JLabel();
        navDepositsLabel = new javax.swing.JLabel();
        navCardsLabel = new javax.swing.JLabel();
        navStatementsLabel = new javax.swing.JLabel();
        navAutoPayLabel = new javax.swing.JLabel();
        navFraudAlertsLabel = new javax.swing.JLabel();
        navSecurityLabel = new javax.swing.JLabel();
        navNotificationsLabel = new javax.swing.JLabel();
        navSupportLabel = new javax.swing.JLabel();
        navLocatorLabel = new javax.swing.JLabel();
        navLocatorLabel1 = new javax.swing.JLabel();
        cardsTitleLabel = new javax.swing.JLabel();
        cardsSubtitleLabel = new javax.swing.JLabel();
        Debitcardlabel = new javax.swing.JLabel();
        CreditCardlabel = new javax.swing.JLabel();
        addNewCardButton = new javax.swing.JButton();
        CardControlPanel = new javax.swing.JPanel();
        controltitlelabel = new javax.swing.JLabel();
        cardcontrolnumnerlabel = new javax.swing.JLabel();
        freezeCardLabel = new javax.swing.JLabel();
        onlinePaymentLabel = new javax.swing.JLabel();
        internationalUsageLabel = new javax.swing.JLabel();
        contactlessLabel = new javax.swing.JLabel();
        atmWithdrawalsLabel = new javax.swing.JLabel();
        spendingLimitsLabel = new javax.swing.JLabel();
        atmLimitNameLabe = new javax.swing.JLabel();
        onlineLimitValueLabel = new javax.swing.JLabel();
        atmLimitSlider = new javax.swing.JSlider();
        onlineLimitNameLabel1 = new javax.swing.JLabel();
        spendingLimitSlider = new javax.swing.JSlider();
        onlineLimitValueLabel1 = new javax.swing.JLabel();
        saveLimitsButton = new javax.swing.JButton();
        Offlabel = new javax.swing.JLabel();
        onlabel = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        Userlabel = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setResizable(false);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        mainPanel.setBackground(new java.awt.Color(243, 246, 253));
        mainPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        sidebarPanel.setBackground(new java.awt.Color(255, 255, 255));
        sidebarPanel.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 1, 1, 1, new java.awt.Color(226, 232, 240)));
        sidebarPanel.setPreferredSize(new java.awt.Dimension(300, 800));
        sidebarPanel.setVerifyInputWhenFocusTarget(false);

        logoLabel.setIcon(new javax.swing.ImageIcon("C:\\Users\\PRASANNA\\Downloads\\IJgYqIyicCLccYDZ.png")); // NOI18N

        navBillsLabel.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        navBillsLabel.setForeground(new java.awt.Color(59, 69, 96));
        navBillsLabel.setIcon(new javax.swing.ImageIcon("C:\\Users\\PRASANNA\\Downloads\\bills.png")); // NOI18N
        navBillsLabel.setText("Bills");
        navBillsLabel.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 46, 0, 0));

        navQrPayLabel.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        navQrPayLabel.setForeground(new java.awt.Color(59, 69, 96));
        navQrPayLabel.setIcon(new javax.swing.ImageIcon("C:\\Users\\PRASANNA\\Downloads\\qr-pay.png")); // NOI18N
        navQrPayLabel.setText("QR Pay");
        navQrPayLabel.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 46, 0, 0));

        navDepositsLabel.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        navDepositsLabel.setForeground(new java.awt.Color(59, 69, 96));
        navDepositsLabel.setIcon(new javax.swing.ImageIcon("C:\\Users\\PRASANNA\\Downloads\\deposits.png")); // NOI18N
        navDepositsLabel.setText("Deposits");
        navDepositsLabel.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 46, 0, 0));

        navCardsLabel.setBackground(new java.awt.Color(232, 238, 255));
        navCardsLabel.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        navCardsLabel.setForeground(new java.awt.Color(36, 80, 216));
        navCardsLabel.setIcon(new javax.swing.ImageIcon("C:\\Users\\PRASANNA\\Downloads\\cards.png")); // NOI18N
        navCardsLabel.setText("Cards");
        navCardsLabel.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 46, 0, 0));
        navCardsLabel.setOpaque(true);

        navStatementsLabel.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        navStatementsLabel.setForeground(new java.awt.Color(59, 69, 96));
        navStatementsLabel.setIcon(new javax.swing.ImageIcon("C:\\Users\\PRASANNA\\Downloads\\statements.png")); // NOI18N
        navStatementsLabel.setText("Statements");
        navStatementsLabel.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 46, 0, 0));

        navAutoPayLabel.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        navAutoPayLabel.setForeground(new java.awt.Color(59, 69, 96));
        navAutoPayLabel.setIcon(new javax.swing.ImageIcon("C:\\Users\\PRASANNA\\Downloads\\auto-pay.png")); // NOI18N
        navAutoPayLabel.setText("Auto-Pay");
        navAutoPayLabel.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 46, 0, 0));

        navFraudAlertsLabel.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        navFraudAlertsLabel.setForeground(new java.awt.Color(59, 69, 96));
        navFraudAlertsLabel.setIcon(new javax.swing.ImageIcon("C:\\Users\\PRASANNA\\Downloads\\fraud-alerts.png")); // NOI18N
        navFraudAlertsLabel.setText("Fraud Alerts");
        navFraudAlertsLabel.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 46, 0, 0));

        navSecurityLabel.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        navSecurityLabel.setForeground(new java.awt.Color(59, 69, 96));
        navSecurityLabel.setIcon(new javax.swing.ImageIcon("C:\\Users\\PRASANNA\\Downloads\\security.png")); // NOI18N
        navSecurityLabel.setText("Security");
        navSecurityLabel.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 46, 0, 0));

        navNotificationsLabel.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        navNotificationsLabel.setForeground(new java.awt.Color(59, 69, 96));
        navNotificationsLabel.setIcon(new javax.swing.ImageIcon("C:\\Users\\PRASANNA\\Downloads\\notifications.png")); // NOI18N
        navNotificationsLabel.setText("Notification");
        navNotificationsLabel.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 46, 0, 0));

        navSupportLabel.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        navSupportLabel.setForeground(new java.awt.Color(59, 69, 96));
        navSupportLabel.setIcon(new javax.swing.ImageIcon("C:\\Users\\PRASANNA\\Downloads\\support.png")); // NOI18N
        navSupportLabel.setText("Support");
        navSupportLabel.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 46, 0, 0));

        navLocatorLabel.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        navLocatorLabel.setForeground(new java.awt.Color(59, 69, 96));
        navLocatorLabel.setIcon(new javax.swing.ImageIcon("C:\\Users\\PRASANNA\\Downloads\\logout.png")); // NOI18N
        navLocatorLabel.setText("Logout");
        navLocatorLabel.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 46, 0, 0));

        navLocatorLabel1.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        navLocatorLabel1.setForeground(new java.awt.Color(59, 69, 96));
        navLocatorLabel1.setIcon(new javax.swing.ImageIcon("C:\\Users\\PRASANNA\\Downloads\\locator.png")); // NOI18N
        navLocatorLabel1.setText("Locator");
        navLocatorLabel1.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 46, 0, 0));

        javax.swing.GroupLayout sidebarPanelLayout = new javax.swing.GroupLayout(sidebarPanel);
        sidebarPanel.setLayout(sidebarPanelLayout);
        sidebarPanelLayout.setHorizontalGroup(
            sidebarPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(navAutoPayLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(navFraudAlertsLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(sidebarPanelLayout.createSequentialGroup()
                .addGroup(sidebarPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(navBillsLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(navQrPayLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 166, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(navCardsLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 186, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(navStatementsLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 162, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(navDepositsLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 157, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(navSecurityLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 157, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(navNotificationsLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 163, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(navSupportLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(navLocatorLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 112, Short.MAX_VALUE))
            .addGroup(sidebarPanelLayout.createSequentialGroup()
                .addGroup(sidebarPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(sidebarPanelLayout.createSequentialGroup()
                        .addGap(36, 36, 36)
                        .addComponent(logoLabel))
                    .addGroup(sidebarPanelLayout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(navLocatorLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        sidebarPanelLayout.setVerticalGroup(
            sidebarPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sidebarPanelLayout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(logoLabel)
                .addGap(18, 18, 18)
                .addComponent(navBillsLabel)
                .addGap(24, 24, 24)
                .addComponent(navQrPayLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(navDepositsLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(navCardsLabel)
                .addGap(18, 18, 18)
                .addComponent(navStatementsLabel)
                .addGap(18, 18, 18)
                .addComponent(navAutoPayLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(navFraudAlertsLabel)
                .addGap(18, 18, 18)
                .addComponent(navSecurityLabel)
                .addGap(18, 18, 18)
                .addComponent(navNotificationsLabel)
                .addGap(18, 18, 18)
                .addComponent(navSupportLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(navLocatorLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 192, Short.MAX_VALUE)
                .addComponent(navLocatorLabel)
                .addGap(54, 54, 54))
        );

        mainPanel.add(sidebarPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 300, 800));

        cardsTitleLabel.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        cardsTitleLabel.setForeground(new java.awt.Color(23, 35, 63));
        cardsTitleLabel.setText("Cards");
        cardsTitleLabel.setPreferredSize(new java.awt.Dimension(300, 40));
        mainPanel.add(cardsTitleLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 40, -1, -1));

        cardsSubtitleLabel.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cardsSubtitleLabel.setForeground(new java.awt.Color(132, 144, 165));
        cardsSubtitleLabel.setText("Manage your debit and credit cards");
        mainPanel.add(cardsSubtitleLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 80, -1, -1));

        Debitcardlabel.setIcon(new javax.swing.ImageIcon("C:\\Users\\PRASANNA\\Downloads\\card1.png")); // NOI18N
        mainPanel.add(Debitcardlabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 110, -1, -1));

        CreditCardlabel.setIcon(new javax.swing.ImageIcon("C:\\Users\\PRASANNA\\Downloads\\card2.png")); // NOI18N
        mainPanel.add(CreditCardlabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 300, -1, -1));

        addNewCardButton.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        addNewCardButton.setForeground(new java.awt.Color(29, 78, 216));
        addNewCardButton.setText("Add new card");
        addNewCardButton.setBorder(null);
        addNewCardButton.setFocusPainted(false);
        addNewCardButton.setPreferredSize(new java.awt.Dimension(400, 48));
        mainPanel.add(addNewCardButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 500, 340, 50));

        CardControlPanel.setBackground(new java.awt.Color(255, 255, 255));
        CardControlPanel.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(232, 236, 244), 1, true));
        CardControlPanel.setMaximumSize(new java.awt.Dimension(540, 603));
        CardControlPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        controltitlelabel.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        controltitlelabel.setForeground(new java.awt.Color(23, 35, 63));
        controltitlelabel.setText("Card controls");
        controltitlelabel.setMaximumSize(new java.awt.Dimension(250, 26));
        CardControlPanel.add(controltitlelabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(26, 20, -1, -1));

        cardcontrolnumnerlabel.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        cardcontrolnumnerlabel.setForeground(new java.awt.Color(132, 144, 165));
        cardcontrolnumnerlabel.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        cardcontrolnumnerlabel.setText("Debit •••• 4821");
        CardControlPanel.add(cardcontrolnumnerlabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 10, 220, -1));

        freezeCardLabel.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        freezeCardLabel.setForeground(new java.awt.Color(42, 53, 80));
        freezeCardLabel.setText("Freeze card");
        freezeCardLabel.setMaximumSize(new java.awt.Dimension(300, 24));
        CardControlPanel.add(freezeCardLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(26, 78, -1, -1));

        onlinePaymentLabel.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        onlinePaymentLabel.setForeground(new java.awt.Color(42, 53, 80));
        onlinePaymentLabel.setText("Online payment");
        onlinePaymentLabel.setMaximumSize(new java.awt.Dimension(300, 24));
        CardControlPanel.add(onlinePaymentLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 110, -1, 70));

        internationalUsageLabel.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        internationalUsageLabel.setForeground(new java.awt.Color(42, 53, 80));
        internationalUsageLabel.setText("International usage");
        internationalUsageLabel.setMaximumSize(new java.awt.Dimension(300, 24));
        CardControlPanel.add(internationalUsageLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 190, -1, -1));

        contactlessLabel.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        contactlessLabel.setForeground(new java.awt.Color(42, 53, 80));
        contactlessLabel.setText("Contactless");
        contactlessLabel.setMaximumSize(new java.awt.Dimension(300, 24));
        CardControlPanel.add(contactlessLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 310, -1, -1));

        atmWithdrawalsLabel.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        atmWithdrawalsLabel.setForeground(new java.awt.Color(42, 53, 80));
        atmWithdrawalsLabel.setText("ATM withdrawals");
        atmWithdrawalsLabel.setMaximumSize(new java.awt.Dimension(300, 24));
        CardControlPanel.add(atmWithdrawalsLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 250, -1, -1));

        spendingLimitsLabel.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        spendingLimitsLabel.setForeground(new java.awt.Color(23, 35, 63));
        spendingLimitsLabel.setText("Spending limits");
        CardControlPanel.add(spendingLimitsLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 380, -1, -1));

        atmLimitNameLabe.setForeground(new java.awt.Color(132, 144, 165));
        atmLimitNameLabe.setText("Daily ATM limit");
        CardControlPanel.add(atmLimitNameLabe, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 470, -1, -1));

        onlineLimitValueLabel.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        onlineLimitValueLabel.setForeground(new java.awt.Color(36, 80, 216));
        onlineLimitValueLabel.setText("Rs. 25,00");
        CardControlPanel.add(onlineLimitValueLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(470, 470, -1, -1));

        atmLimitSlider.setBackground(new java.awt.Color(255, 255, 255));
        atmLimitSlider.setForeground(new java.awt.Color(0, 51, 255));
        atmLimitSlider.setMaximum(80000);
        atmLimitSlider.setToolTipText("");
        atmLimitSlider.setValue(25000);
        atmLimitSlider.setMaximumSize(new java.awt.Dimension(488, 1));
        atmLimitSlider.setMinimumSize(new java.awt.Dimension(488, 1));
        CardControlPanel.add(atmLimitSlider, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 500, 510, 30));

        onlineLimitNameLabel1.setForeground(new java.awt.Color(132, 144, 165));
        onlineLimitNameLabel1.setText("Daily online / POS limit");
        CardControlPanel.add(onlineLimitNameLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 420, -1, -1));

        spendingLimitSlider.setBackground(new java.awt.Color(255, 255, 255));
        spendingLimitSlider.setForeground(new java.awt.Color(0, 51, 255));
        spendingLimitSlider.setMaximum(100000);
        spendingLimitSlider.setValue(50000);
        spendingLimitSlider.setMaximumSize(new java.awt.Dimension(488, 1));
        spendingLimitSlider.setMinimumSize(new java.awt.Dimension(488, 1));
        CardControlPanel.add(spendingLimitSlider, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 440, 510, 30));

        onlineLimitValueLabel1.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        onlineLimitValueLabel1.setForeground(new java.awt.Color(36, 80, 216));
        onlineLimitValueLabel1.setText("Rs. 50,000");
        CardControlPanel.add(onlineLimitValueLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(460, 420, -1, -1));

        saveLimitsButton.setBackground(new java.awt.Color(29, 78, 216));
        saveLimitsButton.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        saveLimitsButton.setForeground(new java.awt.Color(255, 255, 255));
        saveLimitsButton.setText("Save limits");
        saveLimitsButton.setBorderPainted(false);
        saveLimitsButton.setFocusPainted(false);
        saveLimitsButton.setPreferredSize(new java.awt.Dimension(488, 44));
        CardControlPanel.add(saveLimitsButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 540, -1, -1));

        Offlabel.setIcon(new javax.swing.ImageIcon("C:\\Users\\PRASANNA\\Downloads\\toggle-off.png")); // NOI18N
        CardControlPanel.add(Offlabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(440, 70, -1, -1));

        onlabel.setIcon(new javax.swing.ImageIcon("C:\\Users\\PRASANNA\\Downloads\\toggle-on.png")); // NOI18N
        CardControlPanel.add(onlabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(440, 120, -1, -1));

        jLabel3.setIcon(new javax.swing.ImageIcon("C:\\Users\\PRASANNA\\Downloads\\toggle-off.png")); // NOI18N
        CardControlPanel.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(440, 180, -1, -1));

        jLabel4.setIcon(new javax.swing.ImageIcon("C:\\Users\\PRASANNA\\Downloads\\toggle-on.png")); // NOI18N
        CardControlPanel.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(440, 240, -1, -1));

        jLabel5.setIcon(new javax.swing.ImageIcon("C:\\Users\\PRASANNA\\Downloads\\toggle-on.png")); // NOI18N
        CardControlPanel.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(440, 300, -1, -1));

        mainPanel.add(CardControlPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(690, 110, 540, 603));
        CardControlPanel.getAccessibleContext().setAccessibleName("");

        Userlabel.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        Userlabel.setIcon(new javax.swing.ImageIcon("C:\\Users\\PRASANNA\\Downloads\\user-profile.png")); // NOI18N
        Userlabel.setText("User");
        Userlabel.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 46));
        mainPanel.add(Userlabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(1140, 70, -1, -1));

        getContentPane().add(mainPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(-10, -20, 1300, 860));

        setBounds(0, 0, 1294, 808);
    }// </editor-fold>//GEN-END:initComponents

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
        java.awt.EventQueue.invokeLater(() -> new CardManagement().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel CardControlPanel;
    private javax.swing.JLabel CreditCardlabel;
    private javax.swing.JLabel Debitcardlabel;
    private javax.swing.JLabel Offlabel;
    private javax.swing.JLabel Userlabel;
    private javax.swing.JButton addNewCardButton;
    private javax.swing.JLabel atmLimitNameLabe;
    private javax.swing.JSlider atmLimitSlider;
    private javax.swing.JLabel atmWithdrawalsLabel;
    private javax.swing.JLabel cardcontrolnumnerlabel;
    private javax.swing.JLabel cardsSubtitleLabel;
    private javax.swing.JLabel cardsTitleLabel;
    private javax.swing.JLabel contactlessLabel;
    private javax.swing.JLabel controltitlelabel;
    private javax.swing.JLabel freezeCardLabel;
    private javax.swing.JLabel internationalUsageLabel;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel logoLabel;
    private javax.swing.JPanel mainPanel;
    private javax.swing.JLabel navAutoPayLabel;
    private javax.swing.JLabel navBillsLabel;
    private javax.swing.JLabel navCardsLabel;
    private javax.swing.JLabel navDepositsLabel;
    private javax.swing.JLabel navFraudAlertsLabel;
    private javax.swing.JLabel navLocatorLabel;
    private javax.swing.JLabel navLocatorLabel1;
    private javax.swing.JLabel navNotificationsLabel;
    private javax.swing.JLabel navQrPayLabel;
    private javax.swing.JLabel navSecurityLabel;
    private javax.swing.JLabel navStatementsLabel;
    private javax.swing.JLabel navSupportLabel;
    private javax.swing.JLabel onlabel;
    private javax.swing.JLabel onlineLimitNameLabel1;
    private javax.swing.JLabel onlineLimitValueLabel;
    private javax.swing.JLabel onlineLimitValueLabel1;
    private javax.swing.JLabel onlinePaymentLabel;
    private javax.swing.JButton saveLimitsButton;
    private javax.swing.JPanel sidebarPanel;
    private javax.swing.JSlider spendingLimitSlider;
    private javax.swing.JLabel spendingLimitsLabel;
    // End of variables declaration//GEN-END:variables
}
