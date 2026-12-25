/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package view;

/**
 *
 * @author Sneha
 */
public class Instructions extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Instructions.class.getName());

    /**
     * Creates new form Instructions
     */
    public Instructions() {
        initComponents();
        setUpInstructionsPage();
    }

    // ------------------------------------------------------------------
    // Page set-up and the methods InstructionsController uses.
    // The design itself stays in the generated initComponents() below.
    // ------------------------------------------------------------------

    /** Number of rows in the Active Instructions panel. */
    public static final int ROWS = 5;

    private static final java.awt.Cursor HAND = java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR);
    private static final java.awt.Color BOX_COLOR = new java.awt.Color(238, 241, 246);
    private static final java.awt.Color GREY = new java.awt.Color(91, 103, 132);
    private static final java.awt.Color BLUE = new java.awt.Color(29, 78, 216);
    private static final java.awt.Font INPUT_FONT = new java.awt.Font("Plus Jakarta Sans", 0, 14);

    private javax.swing.JTextField amountField, startField, endField;
    private javax.swing.JLabel[] names, details, amounts, toggles;
    private javax.swing.JLabel[][] rowParts;       // everything that belongs to one row
    private javax.swing.ImageIcon onIcon, offIcon, selectedPill, plainPill;
    private String frequency = "MONTHLY";
    private int userNameRight, amountRight;

    private void setUpInstructionsPage() {
        names = new javax.swing.JLabel[]{room_rent, elec_bill, internet, recurring_dep, loan_EMI};
        details = new javax.swing.JLabel[]{date_1, date_2, date_3, date_4, date_5};
        amounts = new javax.swing.JLabel[]{amt_1, amt_2, amt_3, amt_4, amt_5};
        toggles = new javax.swing.JLabel[]{on_btn, on_btn1, on_btn3, on_btn4, off_btn};
        javax.swing.JLabel[] icons = {home_icon, elec_bill_icon, wifi_icon, deposit_icon, dollar_icon};
        javax.swing.JLabel[] boxes = {blue_box, blue_box_2, blue_box_3, blue_box_4, blue_box_5};
        rowParts = new javax.swing.JLabel[ROWS][];
        for (int i = 0; i < ROWS; i++) {
            rowParts[i] = new javax.swing.JLabel[]{names[i], details[i], amounts[i], toggles[i], icons[i], boxes[i]};
            // payee names are typed by users, so never treat them as HTML
            names[i].putClientProperty("html.disable", Boolean.TRUE);
            toggles[i].setCursor(HAND);
        }
        onIcon = (javax.swing.ImageIcon) on_btn.getIcon();
        offIcon = (javax.swing.ImageIcon) off_btn.getIcon();
        selectedPill = (javax.swing.ImageIcon) jLabel5.getIcon();
        plainPill = (javax.swing.ImageIcon) jLabel7.getIcon();
        amountRight = amt_1.getX() + amt_1.getPreferredSize().width;
        userNameRight = jLabel19.getX() + jLabel19.getPreferredSize().width;
        jLabel19.putClientProperty("html.disable", Boolean.TRUE);
        jLabel18.putClientProperty("html.disable", Boolean.TRUE);

        setUpForm();
        showNoRows("", "");                  // no sample data before the real rows are loaded

        setTitle("Unity - Standing Instructions");
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private void setUpForm() {
        // Pay to: the old placeholder labels would sit on top of the drop-down and block clicks
        jLabel20.setVisible(false);
        jLabel13.setVisible(false);
        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[0]));
        jComboBox1.setEditor(new javax.swing.plaf.basic.BasicComboBoxEditor() {
            @Override
            protected javax.swing.JTextField createEditorComponent() {
                return hintField("Select payee");
            }
        });
        jComboBox1.setEditable(true);
        jComboBox1.setFont(INPUT_FONT);

        jLabel21.setText("NPR");
        amountField = addField("0.00", 938, 279, 262);
        // Only digits, commas, one dot and a leading minus can be typed (minus gets its own message)
        ((javax.swing.text.AbstractDocument) amountField.getDocument()).setDocumentFilter(
                new javax.swing.text.DocumentFilter() {
            @Override
            public void replace(FilterBypass fb, int offset, int length, String text,
                    javax.swing.text.AttributeSet attrs) throws javax.swing.text.BadLocationException {
                String old = fb.getDocument().getText(0, fb.getDocument().getLength());
                String added = text == null ? "" : text;
                String result = old.substring(0, offset) + added + old.substring(offset + length);
                if (result.matches("-?[0-9,]*[.]?[0-9]*")) {
                    super.replace(fb, offset, length, text, attrs);
                } else {
                    java.awt.Toolkit.getDefaultToolkit().beep();
                }
            }
        });
        startField = addField("YYYY-MM-DD", 896, 457, 304);
        endField = addField("YYYY-MM-DD", 896, 537, 304);

        // Frequency: both the pill image and its text can be clicked
        click(jLabel7, () -> selectFrequency("WEEKLY"));
        click(jLabel8, () -> selectFrequency("WEEKLY"));
        click(jLabel5, () -> selectFrequency("MONTHLY"));
        click(jLabel6, () -> selectFrequency("MONTHLY"));
        click(jLabel9, () -> selectFrequency("YEARLY"));
        click(jLabel10, () -> selectFrequency("YEARLY"));

        // The invisible Save button now covers exactly the blue button image
        jButton1.setBorderPainted(false);
        jButton1.setFocusPainted(false);
        jButton1.setCursor(HAND);
        getContentPane().add(jButton1, new org.netbeans.lib.awtextra.AbsoluteConstraints(884, 650, 328, 48), 0);
        // Close: the invisible button over the user picture
        jButton2.setBorderPainted(false);
        jButton2.setFocusPainted(false);
        jButton2.setCursor(HAND);
        jButton2.setToolTipText("Close");
    }

    /** A see-through text box placed on top of one of the grey box images. */
    private javax.swing.JTextField addField(String hint, int x, int y, int width) {
        javax.swing.JTextField field = hintField(hint);
        getContentPane().add(field, new org.netbeans.lib.awtextra.AbsoluteConstraints(x, y, width, 30), 0);
        return field;
    }

    /** A text field without its own border that shows a grey hint while it is empty. */
    private static javax.swing.JTextField hintField(String hint) {
        javax.swing.JTextField field = new javax.swing.JTextField() {
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                g.setColor(BOX_COLOR);
                g.fillRect(0, 0, getWidth(), getHeight());
                super.paintComponent(g);
                if (getText().isEmpty()) {
                    g.setColor(GREY);
                    g.setFont(getFont());
                    java.awt.FontMetrics fm = g.getFontMetrics();
                    g.drawString(hint, getInsets().left, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                }
            }
        };
        field.setOpaque(false);
        field.setBackground(new java.awt.Color(0, 0, 0, 0));
        field.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 4, 0, 4));
        field.setFont(INPUT_FONT);
        return field;
    }

    private void selectFrequency(String chosen) {
        frequency = chosen;
        showPill(jLabel7, jLabel8, chosen.equals("WEEKLY"));
        showPill(jLabel5, jLabel6, chosen.equals("MONTHLY"));
        showPill(jLabel9, jLabel10, chosen.equals("YEARLY"));
    }

    private void showPill(javax.swing.JLabel pill, javax.swing.JLabel text, boolean selected) {
        pill.setIcon(selected ? selectedPill : plainPill);
        text.setFont(new java.awt.Font("Plus Jakarta Sans", selected ? java.awt.Font.BOLD : java.awt.Font.PLAIN, 13));
        text.setForeground(selected ? BLUE : GREY);
    }

    private void click(javax.swing.JComponent component, Runnable action) {
        component.setCursor(HAND);
        component.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {
                if (javax.swing.SwingUtilities.isLeftMouseButton(e)) {
                    action.run();
                }
            }
        });
    }

    /** Moves a label or sets its size inside the AbsoluteLayout. */
    private void place(javax.swing.JComponent c, int x, int y, int width) {
        ((org.netbeans.lib.awtextra.AbsoluteLayout) getContentPane().getLayout()).addLayoutComponent(c,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(x, y, width, -1));
        getContentPane().revalidate();
    }

    // ----- reading the form -----
    public String getPayee() {
        Object item = jComboBox1.getEditor().getItem();
        return item == null ? "" : item.toString().trim();
    }

    public String getAmountText() { return amountField.getText().trim(); }
    public String getFrequency() { return frequency; }
    public String getStartDateText() { return startField.getText().trim(); }
    public String getEndDateText() { return endField.getText().trim(); }

    // ----- listeners (the controller attaches its methods here) -----
    public void onSave(Runnable action) { jButton1.addActionListener(e -> action.run()); }
    public void onClose(Runnable action) { jButton2.addActionListener(e -> action.run()); }

    /** The action receives the row (0 to 4) whose ON/OFF picture was clicked. */
    public void onToggle(java.util.function.IntConsumer action) {
        for (int i = 0; i < ROWS; i++) {
            int row = i;
            click(toggles[i], () -> action.accept(row));
        }
    }

    /** Mouse wheel: used when there are more than five instructions. */
    public void onScroll(java.util.function.IntConsumer action) {
        getContentPane().addMouseWheelListener(e -> {
            if (active_inst_panel.getBounds().contains(e.getPoint()) && e.getWheelRotation() != 0) {
                action.accept(e.getWheelRotation() > 0 ? 1 : -1);
            }
        });
    }

    /** A sidebar entry, named as it is written on screen. The icon and the text both react. */
    public void onSidebar(String item, Runnable action) {
        javax.swing.JLabel[][] items = {
            {bills, bills_icon}, {qr_pay, qr_icon}, {deposits, deposits_icon}, {cards, card_icon},
            {statements, statement_icon}, {auto_pay, autopay_icon, active}, {fraud_alert, fraud_icon},
            {security, security_icon}, {notifications, notif_icon}, {support, support_icon},
            {locator, locator_icon}, {log_out, user_icon}};
        for (javax.swing.JLabel[] parts : items) {
            if (parts[0].getText().equals(item)) {
                for (javax.swing.JLabel part : parts) {
                    click(part, action);
                }
            }
        }
    }

    // ----- showing information -----
    public void setUserName(String fullName) {
        String firstName = fullName.trim().split(" ")[0];
        jLabel19.setText(firstName);
        int width = Math.min(jLabel19.getPreferredSize().width, 300);
        place(jLabel19, userNameRight - width, jLabel19.getY(), width);
        jLabel18.setText(firstName.isEmpty() ? "" : firstName.substring(0, 1).toUpperCase());
    }

    /** Fills the drop-down but keeps whatever the user is typing. */
    public void setPayees(String[] payees) {
        String typed = getPayee();
        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(payees));
        jComboBox1.setSelectedItem(typed);
        jComboBox1.getEditor().setItem(typed);
    }

    public void showRow(int row, String payee, String detail, String amountText, boolean on) {
        names[row].setText(payee);
        place(names[row], 360, 188 + row * 108, 210);        // long names end with "..."
        details[row].setText(detail);
        place(details[row], 360, 212 + row * 108, 210);
        amounts[row].setText(amountText);
        int width = amounts[row].getPreferredSize().width;
        place(amounts[row], amountRight - width, 197 + row * 108, width);
        toggles[row].setIcon(on ? onIcon : offIcon);
        toggles[row].setToolTipText(on ? "On - click to turn off" : "Off - click to turn on");
        for (javax.swing.JLabel part : rowParts[row]) {
            part.setVisible(true);
        }
    }

    public void hideRow(int row) {
        for (javax.swing.JLabel part : rowParts[row]) {
            part.setVisible(false);
        }
    }

    /** Hides every row and shows a short message where the first row would be. */
    public void showNoRows(String title, String hint) {
        for (int i = 0; i < ROWS; i++) {
            hideRow(i);
        }
        room_rent.setText(title);
        place(room_rent, 300, 188, 400);
        room_rent.setVisible(true);
        date_1.setText(hint);
        place(date_1, 300, 212, 400);
        date_1.setVisible(true);
    }

    public void setSaveEnabled(boolean enabled) { jButton1.setEnabled(enabled); }

    /** Clears the form and goes back to Monthly. */
    public void resetForm() {
        jComboBox1.setSelectedItem("");
        jComboBox1.getEditor().setItem("");
        amountField.setText("");
        startField.setText("");
        endField.setText("");
        selectFrequency("MONTHLY");
    }

    public void showMessage(String message, String title, int type) {
        javax.swing.JOptionPane.showMessageDialog(this, message, title, type);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        bills_icon = new javax.swing.JLabel();
        bills = new javax.swing.JLabel();
        qr_icon = new javax.swing.JLabel();
        qr_pay = new javax.swing.JLabel();
        deposits_icon = new javax.swing.JLabel();
        deposits = new javax.swing.JLabel();
        card_icon = new javax.swing.JLabel();
        cards = new javax.swing.JLabel();
        statement_icon = new javax.swing.JLabel();
        statements = new javax.swing.JLabel();
        autopay_icon = new javax.swing.JLabel();
        auto_pay = new javax.swing.JLabel();
        active = new javax.swing.JLabel();
        fraud_icon = new javax.swing.JLabel();
        fraud_alert = new javax.swing.JLabel();
        security_icon = new javax.swing.JLabel();
        security = new javax.swing.JLabel();
        notif_icon = new javax.swing.JLabel();
        notifications = new javax.swing.JLabel();
        support_icon = new javax.swing.JLabel();
        support = new javax.swing.JLabel();
        locator_icon = new javax.swing.JLabel();
        locator = new javax.swing.JLabel();
        logo = new javax.swing.JLabel();
        sidebar_Line = new javax.swing.JLabel();
        user_icon = new javax.swing.JLabel();
        log_out = new javax.swing.JLabel();
        standing_instruction = new javax.swing.JLabel();
        side_Bar = new javax.swing.JLabel();
        setup_payment = new javax.swing.JLabel();
        active_inst = new javax.swing.JLabel();
        home_icon = new javax.swing.JLabel();
        blue_box = new javax.swing.JLabel();
        elec_bill_icon = new javax.swing.JLabel();
        blue_box_2 = new javax.swing.JLabel();
        wifi_icon = new javax.swing.JLabel();
        blue_box_3 = new javax.swing.JLabel();
        deposit_icon = new javax.swing.JLabel();
        blue_box_4 = new javax.swing.JLabel();
        dollar_icon = new javax.swing.JLabel();
        blue_box_5 = new javax.swing.JLabel();
        room_rent = new javax.swing.JLabel();
        elec_bill = new javax.swing.JLabel();
        internet = new javax.swing.JLabel();
        recurring_dep = new javax.swing.JLabel();
        loan_EMI = new javax.swing.JLabel();
        date_1 = new javax.swing.JLabel();
        date_2 = new javax.swing.JLabel();
        date_3 = new javax.swing.JLabel();
        date_4 = new javax.swing.JLabel();
        date_5 = new javax.swing.JLabel();
        amt_1 = new javax.swing.JLabel();
        amt_2 = new javax.swing.JLabel();
        amt_3 = new javax.swing.JLabel();
        amt_4 = new javax.swing.JLabel();
        amt_5 = new javax.swing.JLabel();
        jLabel20 = new javax.swing.JLabel();
        jLabel21 = new javax.swing.JLabel();
        on_btn = new javax.swing.JLabel();
        on_btn1 = new javax.swing.JLabel();
        on_btn3 = new javax.swing.JLabel();
        on_btn4 = new javax.swing.JLabel();
        off_btn = new javax.swing.JLabel();
        active_inst_panel = new javax.swing.JLabel();
        new_inst = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        jComboBox1 = new javax.swing.JComboBox<>();
        amount = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        jButton1 = new javax.swing.JButton();
        jLabel16 = new javax.swing.JLabel();
        jButton2 = new javax.swing.JButton();
        new_inst_panel = new javax.swing.JLabel();
        jLabel18 = new javax.swing.JLabel();
        jLabel17 = new javax.swing.JLabel();
        jLabel19 = new javax.swing.JLabel();
        background = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        bills_icon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/newpackage/icon-zap.png"))); // NOI18N
        getContentPane().add(bills_icon, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 105, -1, -1));

        bills.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        bills.setForeground(new java.awt.Color(91, 103, 132));
        bills.setText("Bills");
        getContentPane().add(bills, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 105, -1, -1));

        qr_icon.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        qr_icon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/newpackage/icon-qr.png"))); // NOI18N
        getContentPane().add(qr_icon, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 144, -1, -1));

        qr_pay.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        qr_pay.setForeground(new java.awt.Color(91, 103, 132));
        qr_pay.setText("QR Pay");
        getContentPane().add(qr_pay, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 143, -1, -1));

        deposits_icon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/newpackage/icon-layers.png"))); // NOI18N
        getContentPane().add(deposits_icon, new org.netbeans.lib.awtextra.AbsoluteConstraints(29, 181, -1, -1));

        deposits.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        deposits.setForeground(new java.awt.Color(91, 103, 132));
        deposits.setText("Deposits");
        getContentPane().add(deposits, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 181, -1, -1));

        card_icon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/newpackage/icon-card.png"))); // NOI18N
        getContentPane().add(card_icon, new org.netbeans.lib.awtextra.AbsoluteConstraints(28, 221, -1, -1));

        cards.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        cards.setForeground(new java.awt.Color(91, 103, 132));
        cards.setText("Cards");
        getContentPane().add(cards, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 219, -1, -1));

        statement_icon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/instruction/icon-file (1).png"))); // NOI18N
        getContentPane().add(statement_icon, new org.netbeans.lib.awtextra.AbsoluteConstraints(31, 257, -1, -1));

        statements.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        statements.setForeground(new java.awt.Color(91, 103, 132));
        statements.setText("Statements");
        getContentPane().add(statements, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 257, -1, -1));

        autopay_icon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/instruction/icon-repeat (1).png"))); // NOI18N
        getContentPane().add(autopay_icon, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 294, -1, -1));

        auto_pay.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        auto_pay.setForeground(new java.awt.Color(29, 78, 216));
        auto_pay.setText("Auto-Pay");
        getContentPane().add(auto_pay, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 295, -1, -1));

        active.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/instruction/nav-active (1).png"))); // NOI18N
        getContentPane().add(active, new org.netbeans.lib.awtextra.AbsoluteConstraints(12, 286, -1, -1));

        fraud_icon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/newpackage/icon-alert.png"))); // NOI18N
        getContentPane().add(fraud_icon, new org.netbeans.lib.awtextra.AbsoluteConstraints(29, 334, -1, -1));

        fraud_alert.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        fraud_alert.setForeground(new java.awt.Color(91, 103, 132));
        fraud_alert.setText("Fraud Alerts");
        getContentPane().add(fraud_alert, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 333, -1, -1));

        security_icon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/newpackage/icon-shield.png"))); // NOI18N
        getContentPane().add(security_icon, new org.netbeans.lib.awtextra.AbsoluteConstraints(31, 371, -1, -1));

        security.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        security.setForeground(new java.awt.Color(91, 103, 132));
        security.setText("Security");
        getContentPane().add(security, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 371, -1, -1));

        notif_icon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/newpackage/icon-bell.png"))); // NOI18N
        getContentPane().add(notif_icon, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 409, -1, -1));

        notifications.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        notifications.setForeground(new java.awt.Color(91, 103, 132));
        notifications.setText("Notifications");
        getContentPane().add(notifications, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 409, -1, -1));

        support_icon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/newpackage/icon-chat.png"))); // NOI18N
        getContentPane().add(support_icon, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 448, -1, -1));

        support.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        support.setForeground(new java.awt.Color(91, 103, 132));
        support.setText("Support");
        getContentPane().add(support, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 447, -1, -1));

        locator_icon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/newpackage/icon-pin.png"))); // NOI18N
        getContentPane().add(locator_icon, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 484, -1, -1));

        locator.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        locator.setForeground(new java.awt.Color(91, 103, 132));
        locator.setText("Locator");
        getContentPane().add(locator, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 485, -1, -1));

        logo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/instruction/Component 1.png"))); // NOI18N
        getContentPane().add(logo, new org.netbeans.lib.awtextra.AbsoluteConstraints(24, 24, -1, -1));

        sidebar_Line.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/newpackage/line.png"))); // NOI18N
        getContentPane().add(sidebar_Line, new org.netbeans.lib.awtextra.AbsoluteConstraints(24, 736, -1, -1));

        user_icon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/newpackage/icon-user.png"))); // NOI18N
        getContentPane().add(user_icon, new org.netbeans.lib.awtextra.AbsoluteConstraints(31, 758, -1, -1));

        log_out.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        log_out.setForeground(new java.awt.Color(91, 103, 132));
        log_out.setText("Log out");
        getContentPane().add(log_out, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 757, -1, -1));

        standing_instruction.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 26)); // NOI18N
        standing_instruction.setText("Standing instructions");
        getContentPane().add(standing_instruction, new org.netbeans.lib.awtextra.AbsoluteConstraints(272, 36, -1, -1));

        side_Bar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/newpackage/sidebar.png"))); // NOI18N
        getContentPane().add(side_Bar, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, -1, -1));

        setup_payment.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        setup_payment.setForeground(new java.awt.Color(91, 103, 132));
        setup_payment.setText("Set up payments that run on their own");
        getContentPane().add(setup_payment, new org.netbeans.lib.awtextra.AbsoluteConstraints(272, 74, -1, -1));

        active_inst.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 16)); // NOI18N
        active_inst.setText("Active Instruction");
        getContentPane().add(active_inst, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 136, -1, -1));

        home_icon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/instruction/icon-home2.png"))); // NOI18N
        getContentPane().add(home_icon, new org.netbeans.lib.awtextra.AbsoluteConstraints(313, 196, -1, -1));

        blue_box.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/instruction/blue_box.png"))); // NOI18N
        getContentPane().add(blue_box, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 184, -1, -1));

        elec_bill_icon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/instruction/icon-zap _inst.png"))); // NOI18N
        getContentPane().add(elec_bill_icon, new org.netbeans.lib.awtextra.AbsoluteConstraints(313, 304, -1, -1));

        blue_box_2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/instruction/blue_box.png"))); // NOI18N
        getContentPane().add(blue_box_2, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 292, -1, -1));

        wifi_icon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/instruction/icon-wifi.png"))); // NOI18N
        getContentPane().add(wifi_icon, new org.netbeans.lib.awtextra.AbsoluteConstraints(312, 415, -1, -1));

        blue_box_3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/instruction/blue_box.png"))); // NOI18N
        getContentPane().add(blue_box_3, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 400, -1, -1));

        deposit_icon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/instruction/icon-layers_blue.png"))); // NOI18N
        getContentPane().add(deposit_icon, new org.netbeans.lib.awtextra.AbsoluteConstraints(312, 520, -1, -1));

        blue_box_4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/instruction/blue_box.png"))); // NOI18N
        getContentPane().add(blue_box_4, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 508, -1, -1));

        dollar_icon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/instruction/icon-dollar (1).png"))); // NOI18N
        getContentPane().add(dollar_icon, new org.netbeans.lib.awtextra.AbsoluteConstraints(316, 627, -1, -1));

        blue_box_5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/instruction/blue_box.png"))); // NOI18N
        getContentPane().add(blue_box_5, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 616, -1, -1));

        room_rent.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        room_rent.setText("Room rent");
        getContentPane().add(room_rent, new org.netbeans.lib.awtextra.AbsoluteConstraints(360, 188, -1, -1));

        elec_bill.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        elec_bill.setText("Electricity bill");
        getContentPane().add(elec_bill, new org.netbeans.lib.awtextra.AbsoluteConstraints(360, 296, -1, -1));

        internet.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        internet.setText("Internet");
        getContentPane().add(internet, new org.netbeans.lib.awtextra.AbsoluteConstraints(360, 404, -1, -1));

        recurring_dep.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        recurring_dep.setText("Recurring deposit");
        getContentPane().add(recurring_dep, new org.netbeans.lib.awtextra.AbsoluteConstraints(360, 512, -1, -1));

        loan_EMI.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        loan_EMI.setText("Loan EMI");
        getContentPane().add(loan_EMI, new org.netbeans.lib.awtextra.AbsoluteConstraints(360, 620, -1, -1));

        date_1.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 12)); // NOI18N
        date_1.setForeground(new java.awt.Color(91, 103, 132));
        date_1.setText("Monthly · next 01 Jan");
        getContentPane().add(date_1, new org.netbeans.lib.awtextra.AbsoluteConstraints(360, 212, -1, -1));

        date_2.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 12)); // NOI18N
        date_2.setForeground(new java.awt.Color(91, 103, 132));
        date_2.setText("Monthly · next 15 Dec");
        getContentPane().add(date_2, new org.netbeans.lib.awtextra.AbsoluteConstraints(360, 320, -1, -1));

        date_3.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 12)); // NOI18N
        date_3.setForeground(new java.awt.Color(91, 103, 132));
        date_3.setText("Monthly · next 10 Dec");
        getContentPane().add(date_3, new org.netbeans.lib.awtextra.AbsoluteConstraints(360, 428, -1, -1));

        date_4.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 12)); // NOI18N
        date_4.setForeground(new java.awt.Color(91, 103, 132));
        date_4.setText("Monthly · next 05 Jan");
        getContentPane().add(date_4, new org.netbeans.lib.awtextra.AbsoluteConstraints(360, 536, -1, -1));

        date_5.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 12)); // NOI18N
        date_5.setForeground(new java.awt.Color(91, 103, 132));
        date_5.setText("Monthly · next 15 Dec");
        getContentPane().add(date_5, new org.netbeans.lib.awtextra.AbsoluteConstraints(360, 644, -1, -1));

        amt_1.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 15)); // NOI18N
        amt_1.setText("Rs.12,000");
        getContentPane().add(amt_1, new org.netbeans.lib.awtextra.AbsoluteConstraints(651, 197, -1, -1));

        amt_2.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 15)); // NOI18N
        amt_2.setText("Rs.1,800");
        getContentPane().add(amt_2, new org.netbeans.lib.awtextra.AbsoluteConstraints(661, 305, -1, -1));

        amt_3.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 15)); // NOI18N
        amt_3.setText("Rs.1,200");
        getContentPane().add(amt_3, new org.netbeans.lib.awtextra.AbsoluteConstraints(662, 413, -1, -1));

        amt_4.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 15)); // NOI18N
        amt_4.setText("Rs.5,000");
        getContentPane().add(amt_4, new org.netbeans.lib.awtextra.AbsoluteConstraints(657, 521, -1, -1));

        amt_5.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 15)); // NOI18N
        amt_5.setText("Rs.9,200");
        getContentPane().add(amt_5, new org.netbeans.lib.awtextra.AbsoluteConstraints(659, 629, -1, -1));

        jLabel20.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        jLabel20.setForeground(new java.awt.Color(91, 103, 132));
        jLabel20.setText("Select payee");
        getContentPane().add(jLabel20, new org.netbeans.lib.awtextra.AbsoluteConstraints(900, 205, -1, -1));

        jLabel21.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        jLabel21.setForeground(new java.awt.Color(91, 103, 132));
        jLabel21.setText("rs.0.00");
        getContentPane().add(jLabel21, new org.netbeans.lib.awtextra.AbsoluteConstraints(900, 285, -1, -1));

        on_btn.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/instruction/toggle-on.png"))); // NOI18N
        getContentPane().add(on_btn, new org.netbeans.lib.awtextra.AbsoluteConstraints(764, 201, -1, -1));

        on_btn1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/instruction/toggle-on.png"))); // NOI18N
        getContentPane().add(on_btn1, new org.netbeans.lib.awtextra.AbsoluteConstraints(764, 309, -1, -1));

        on_btn3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/instruction/toggle-on.png"))); // NOI18N
        getContentPane().add(on_btn3, new org.netbeans.lib.awtextra.AbsoluteConstraints(764, 417, -1, -1));

        on_btn4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/instruction/toggle-on.png"))); // NOI18N
        getContentPane().add(on_btn4, new org.netbeans.lib.awtextra.AbsoluteConstraints(764, 525, -1, -1));

        off_btn.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/instruction/toggle-off.png"))); // NOI18N
        getContentPane().add(off_btn, new org.netbeans.lib.awtextra.AbsoluteConstraints(764, 633, -1, -1));

        active_inst_panel.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/instruction/activeinst_panel.png"))); // NOI18N
        getContentPane().add(active_inst_panel, new org.netbeans.lib.awtextra.AbsoluteConstraints(272, 116, -1, -1));

        new_inst.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 16)); // NOI18N
        new_inst.setText("New instruction");
        getContentPane().add(new_inst, new org.netbeans.lib.awtextra.AbsoluteConstraints(884, 136, -1, -1));

        jLabel1.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 12)); // NOI18N
        jLabel1.setText("Pay to");
        getContentPane().add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(884, 172, -1, -1));

        jComboBox1.setBackground(new java.awt.Color(238, 241, 246));
        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { " ", " " }));
        jComboBox1.setBorder(null);
        getContentPane().add(jComboBox1, new org.netbeans.lib.awtextra.AbsoluteConstraints(890, 200, 310, 30));

        amount.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 12)); // NOI18N
        amount.setText("Amount");
        getContentPane().add(amount, new org.netbeans.lib.awtextra.AbsoluteConstraints(884, 252, -1, -1));

        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/instruction/Vector (2).png"))); // NOI18N
        getContentPane().add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(884, 192, -1, -1));

        jLabel3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/instruction/Vector (2).png"))); // NOI18N
        getContentPane().add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(884, 272, -1, -1));

        jLabel4.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 12)); // NOI18N
        jLabel4.setText("Frequency");
        getContentPane().add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(884, 348, -1, -1));

        jLabel6.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 13)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(29, 78, 216));
        jLabel6.setText("Monthly");
        getContentPane().add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(1022, 380, -1, -1));

        jLabel5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/newpackage/30Days.png"))); // NOI18N
        getContentPane().add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(1000, 370, -1, -1));

        jLabel8.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 13)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(91, 103, 132));
        jLabel8.setText("Weekly");
        getContentPane().add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(909, 380, -1, -1));

        jLabel7.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/newpackage/days.png"))); // NOI18N
        getContentPane().add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(884, 370, -1, -1));

        jLabel10.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 13)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(91, 103, 132));
        jLabel10.setText("Yearly");
        getContentPane().add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(1145, 380, -1, -1));

        jLabel9.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/newpackage/days.png"))); // NOI18N
        getContentPane().add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(1116, 370, -1, -1));

        jLabel11.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 12)); // NOI18N
        jLabel11.setText("Start date");
        getContentPane().add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(884, 430, -1, -1));

        jLabel13.setText("jLabel13");
        getContentPane().add(jLabel13, new org.netbeans.lib.awtextra.AbsoluteConstraints(1030, 200, -1, -1));

        jLabel12.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/instruction/Vector (2).png"))); // NOI18N
        getContentPane().add(jLabel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(884, 450, -1, -1));

        jLabel14.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 12)); // NOI18N
        jLabel14.setText("End date (optional)");
        getContentPane().add(jLabel14, new org.netbeans.lib.awtextra.AbsoluteConstraints(884, 510, -1, -1));

        jLabel15.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/instruction/Vector (2).png"))); // NOI18N
        getContentPane().add(jLabel15, new org.netbeans.lib.awtextra.AbsoluteConstraints(884, 530, -1, -1));

        jButton1.setContentAreaFilled(false);
        getContentPane().add(jButton1, new org.netbeans.lib.awtextra.AbsoluteConstraints(890, 660, 320, 30));

        jLabel16.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/instruction/button-save-instruction.png"))); // NOI18N
        getContentPane().add(jLabel16, new org.netbeans.lib.awtextra.AbsoluteConstraints(884, 650, -1, -1));

        jButton2.setContentAreaFilled(false);
        getContentPane().add(jButton2, new org.netbeans.lib.awtextra.AbsoluteConstraints(1190, 30, 30, 40));

        new_inst_panel.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/instruction/new-instruction.png"))); // NOI18N
        getContentPane().add(new_inst_panel, new org.netbeans.lib.awtextra.AbsoluteConstraints(856, 116, -1, -1));

        jLabel18.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        jLabel18.setForeground(new java.awt.Color(255, 255, 255));
        jLabel18.setText("U");
        getContentPane().add(jLabel18, new org.netbeans.lib.awtextra.AbsoluteConstraints(1202, 45, -1, -1));

        jLabel17.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/newpackage/user_icon.png"))); // NOI18N
        getContentPane().add(jLabel17, new org.netbeans.lib.awtextra.AbsoluteConstraints(1190, 36, -1, -1));

        jLabel19.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        jLabel19.setText("User");
        getContentPane().add(jLabel19, new org.netbeans.lib.awtextra.AbsoluteConstraints(1144, 45, -1, -1));

        background.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/instruction/background _inst.png"))); // NOI18N
        getContentPane().add(background, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, -1, -1));

        pack();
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
        java.awt.EventQueue.invokeLater(() -> new Instructions().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel active;
    private javax.swing.JLabel active_inst;
    private javax.swing.JLabel active_inst_panel;
    private javax.swing.JLabel amount;
    private javax.swing.JLabel amt_1;
    private javax.swing.JLabel amt_2;
    private javax.swing.JLabel amt_3;
    private javax.swing.JLabel amt_4;
    private javax.swing.JLabel amt_5;
    private javax.swing.JLabel auto_pay;
    private javax.swing.JLabel autopay_icon;
    private javax.swing.JLabel background;
    private javax.swing.JLabel bills;
    private javax.swing.JLabel bills_icon;
    private javax.swing.JLabel blue_box;
    private javax.swing.JLabel blue_box_2;
    private javax.swing.JLabel blue_box_3;
    private javax.swing.JLabel blue_box_4;
    private javax.swing.JLabel blue_box_5;
    private javax.swing.JLabel card_icon;
    private javax.swing.JLabel cards;
    private javax.swing.JLabel date_1;
    private javax.swing.JLabel date_2;
    private javax.swing.JLabel date_3;
    private javax.swing.JLabel date_4;
    private javax.swing.JLabel date_5;
    private javax.swing.JLabel deposit_icon;
    private javax.swing.JLabel deposits;
    private javax.swing.JLabel deposits_icon;
    private javax.swing.JLabel dollar_icon;
    private javax.swing.JLabel elec_bill;
    private javax.swing.JLabel elec_bill_icon;
    private javax.swing.JLabel fraud_alert;
    private javax.swing.JLabel fraud_icon;
    private javax.swing.JLabel home_icon;
    private javax.swing.JLabel internet;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JLabel loan_EMI;
    private javax.swing.JLabel locator;
    private javax.swing.JLabel locator_icon;
    private javax.swing.JLabel log_out;
    private javax.swing.JLabel logo;
    private javax.swing.JLabel new_inst;
    private javax.swing.JLabel new_inst_panel;
    private javax.swing.JLabel notif_icon;
    private javax.swing.JLabel notifications;
    private javax.swing.JLabel off_btn;
    private javax.swing.JLabel on_btn;
    private javax.swing.JLabel on_btn1;
    private javax.swing.JLabel on_btn3;
    private javax.swing.JLabel on_btn4;
    private javax.swing.JLabel qr_icon;
    private javax.swing.JLabel qr_pay;
    private javax.swing.JLabel recurring_dep;
    private javax.swing.JLabel room_rent;
    private javax.swing.JLabel security;
    private javax.swing.JLabel security_icon;
    private javax.swing.JLabel setup_payment;
    private javax.swing.JLabel side_Bar;
    private javax.swing.JLabel sidebar_Line;
    private javax.swing.JLabel standing_instruction;
    private javax.swing.JLabel statement_icon;
    private javax.swing.JLabel statements;
    private javax.swing.JLabel support;
    private javax.swing.JLabel support_icon;
    private javax.swing.JLabel user_icon;
    private javax.swing.JLabel wifi_icon;
    // End of variables declaration//GEN-END:variables
}
