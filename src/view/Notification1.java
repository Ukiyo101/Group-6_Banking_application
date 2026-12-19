/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseEvent;
import java.text.DecimalFormat;
import javax.swing.SwingUtilities;
import javax.swing.plaf.basic.BasicSliderUI;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.prefs.Preferences;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JSeparator;
import javax.swing.JToggleButton;
import org.netbeans.lib.awtextra.AbsoluteConstraints;
import org.netbeans.lib.awtextra.AbsoluteLayout;

public class Notification1 extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Notification1.class.getName());

    public Notification1() {
        initComponents();
        setupSlider();
        setupToggles();
        setupNotifications();
        setupNavigation();
    }
        // ----- Stage 7: sidebar navigation -----
    private void setupNavigation() {
        makeNavLink(navCardsLabel, () -> openPage(new CardManagement()));
    }

    private void makeNavLink(JLabel label, final Runnable action) {
        label.setCursor(new Cursor(Cursor.HAND_CURSOR));
        label.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                action.run();
            }
        });
    }

    private void openPage(javax.swing.JFrame next) {
        next.setLocation(getLocation());
        next.setVisible(true);
        dispose();
    }

    
    private void setupSlider() {
        jSlider2.setOpaque(false);
        jSlider2.setPaintTicks(false);
        jSlider2.setPaintLabels(false);
        jSlider2.setMinimum(0);
        jSlider2.setMaximum(10000);
        jSlider2.setUI(new ThinSliderUI(jSlider2));
        jSlider2.setValue(PREFS.getInt("pref.threshold", 1000));
        updateThresholdLabel();
        jSlider2.addChangeListener(new javax.swing.event.ChangeListener() {
            @Override
            public void stateChanged(javax.swing.event.ChangeEvent e) {
                int snapped = Math.round(jSlider2.getValue() / 100f) * 100;
                if (snapped != jSlider2.getValue()) {
                    jSlider2.setValue(snapped);
                    return;
                }
                                updateThresholdLabel();
                if (previewText != null) updatePreview();
                if (!jSlider2.getValueIsAdjusting()) {
                    PREFS.putInt("pref.threshold", jSlider2.getValue());
                }
            }
        });
    }

    private void updateThresholdLabel() {
        jLabel4.setText("Rs. " + new DecimalFormat("#,##0").format(jSlider2.getValue()));
    }
    // ----- Stage 3: toggle switches -----
    private static final Preferences PREFS = Preferences.userNodeForPackage(Notification1.class);

    private void setupToggles() {
        JLabel[] t = {ToggleOn1, ToggleON2, ToggleOFF1};
        Arrays.sort(t, Comparator.comparingInt(JLabel::getY));   // top = Push, middle = SMS, bottom = Email
        makeSwitch(t[0], "pref.push", true);
        makeSwitch(t[1], "pref.sms", true);
        makeSwitch(t[2], "pref.email", false);
    }

    private void makeSwitch(final JLabel label, final String key, boolean defaultOn) {
        final SwitchIcon icon = new SwitchIcon(PREFS.getBoolean(key, defaultOn));
        label.setText("");
        label.setIcon(icon);
        label.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        label.setCursor(new Cursor(Cursor.HAND_CURSOR));
        label.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                icon.on = !icon.on;
                PREFS.putBoolean(key, icon.on);
                label.repaint();
                if (previewText != null) updatePreview();
            }
        });
    }

    private static class SwitchIcon implements Icon {
        boolean on;
        SwitchIcon(boolean on) { this.on = on; }
        @Override public int getIconWidth() { return 44; }
        @Override public int getIconHeight() { return 24; }
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(on ? new Color(0x1D4ED8) : new Color(0xD9DEE8));
            g2.fillRoundRect(x, y, 44, 24, 24, 24);
            g2.setColor(Color.WHITE);
            g2.fillOval(on ? x + 44 - 21 : x + 3, y + 3, 18, 18);
            g2.dispose();
        }
    }
       // ----- Stage 4: notifications -----
    private static class Notif {
        final String id, category, time, preview;
        boolean read;
        Notif(String id, String category, String time, String preview, boolean defaultRead) {
            this.id = id; this.category = category; this.time = time; this.preview = preview;
            this.read = PREFS.getBoolean("read." + id, defaultRead);
        }
    }

    private static class DotIcon implements Icon {
        @Override public int getIconWidth() { return 10; }
        @Override public int getIconHeight() { return 10; }
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(0x1D4ED8));
            g2.fillOval(x + 1, y + 1, 8, 8);
            g2.dispose();
        }
    }

    private final List<Notif> notifs = new ArrayList<Notif>();
    private final List<List<Component>> rowParts = new ArrayList<List<Component>>();
    private final List<JLabel> rowDots = new ArrayList<JLabel>();
    private final List<JSeparator> seps = new ArrayList<JSeparator>();
    private final Map<Component, Rectangle> orig = new HashMap<Component, Rectangle>();
    private final boolean[] rowVisible = new boolean[6];
    private int[] anchors, rowTop;
    private int pitch, dotDx, dotDy;
    private Notif selected;
    private javax.swing.JTextArea previewText;
    private final int[] amounts = {5000, 65000, 1840, -1, 4500, -1};

    private void put(Component c, Rectangle r, boolean add) {
        AbsoluteLayout lm = (AbsoluteLayout) AlertboxPanel.getLayout();
        AbsoluteConstraints k = new AbsoluteConstraints(r.x, r.y, r.width, r.height);
        if (add) {
            AlertboxPanel.add(c, k);
        } else {
            lm.addLayoutComponent(c, k);
        }
        c.setBounds(r);
    }

    private void setupNotifications() {
        if (!(AlertboxPanel.getLayout() instanceof AbsoluteLayout)) {
            System.out.println("PROBLEM: AlertboxPanel layout is " + AlertboxPanel.getLayout());
            return;
        }
        notifs.add(new Notif("sent", "SMS", "2 min", "BANK: Rs. 5,000 debited from\nA/C ••4821 on 04-Dec.\nAvl bal: Rs. 245,300.\nRef: TXN8842019", false));
        notifs.add(new Notif("salary", "SMS", "3 Dec", "BANK: Rs. 65,000 credited to\nA/C ••4821 on 03-Dec.\nAvl bal: Rs. 250,300.\nRef: TXN8831207", false));
        notifs.add(new Notif("bill", "PUSH", "2 Dec", "Unity: Bill payment successful.\nNEA Electricity · Rs. 1,840\nPaid on 02-Dec.", true));
        notifs.add(new Notif("device", "PUSH", "2 Dec", "Unity: New login to your account from Chrome on Windows.\nNot you? Contact Support now.", true));
        notifs.add(new Notif("card", "SMS", "28 Nov", "BANK: Rs. 4,500 spent on card at Daraz Online.\nDate: 28-Nov.\nRef: CRD7710458", true));
        notifs.add(new Notif("deposit", "PUSH", "25 Nov", "Unity: Deposit FD-0771 has matured and been credited to your savings.\nDate: 25-Nov.", true));

        for (Component c : AlertboxPanel.getComponents()) {
            if (c instanceof JSeparator) seps.add((JSeparator) c);
        }
        seps.sort(Comparator.comparingInt(Component::getY));
        if (seps.size() != 5) {
            System.out.println("PROBLEM: expected 5 separators, found " + seps.size());
            return;
        }
        int headerBottom = 0;
        for (JToggleButton b : new JToggleButton[]{AllButton, PushButton, SmsButton}) {
            headerBottom = Math.max(headerBottom, b.getY() + b.getHeight());
        }
        for (int i = 0; i < 6; i++) rowParts.add(new ArrayList<Component>());
        for (Component c : AlertboxPanel.getComponents()) {
            if (c instanceof JSeparator || c == AllButton || c == PushButton || c == SmsButton
                    || c == DotLabel || c == DotLabel1) continue;
            int cy = c.getY() + c.getHeight() / 2;
            if (cy <= headerBottom) continue;
            int band = 0;
            for (JSeparator s : seps) if (s.getY() < cy) band++;
            rowParts.get(band).add(c);
            orig.put(c, c.getBounds());
        }
        for (JSeparator s : seps) orig.put(s, s.getBounds());
        anchors = new int[6];
        rowTop = new int[6];
        for (int i = 0; i < 6; i++) {
            int min = Integer.MAX_VALUE;
            for (Component c : rowParts.get(i)) min = Math.min(min, orig.get(c).y);
            anchors[i] = min;
            rowTop[i] = min;
        }
        pitch = (anchors[5] - anchors[0]) / 5;
        dotDx = DotLabel.getX() + DotLabel.getWidth() / 2;
        dotDy = DotLabel.getY() + DotLabel.getHeight() / 2 - anchors[0];
        DotLabel.setVisible(false);
        DotLabel1.setVisible(false);
        for (int i = 0; i < 6; i++) {
            JLabel d = new JLabel(new DotIcon());
            put(d, new Rectangle(dotDx - 5, anchors[i] + dotDy - 5, 10, 10), true);
            AlertboxPanel.setComponentZOrder(d, 0);
            rowDots.add(d);
        }

        // SMS preview box: replace the old text labels with one wrapping text area
        java.awt.Font f = null;
        Color col = null;
        for (Component c : MessagePanel.getComponents()) {
            if (c instanceof JLabel) { f = c.getFont(); col = c.getForeground(); break; }
        }
        MessagePanel.removeAll();
        MessagePanel.setLayout(new BorderLayout());
        previewText = new javax.swing.JTextArea();
        previewText.setEditable(false);
        previewText.setFocusable(false);
        previewText.setOpaque(false);
        previewText.setLineWrap(true);
        previewText.setWrapStyleWord(true);
        previewText.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 24, 14, 14));
        if (f != null) previewText.setFont(f);
        if (col != null) previewText.setForeground(col);
        MessagePanel.add(previewText, BorderLayout.CENTER);

        // clicking a row
        AlertboxPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                int hit = -1;
                for (int i = 0; i < 6; i++) {
                    if (rowVisible[i] && e.getY() >= rowTop[i] - 14) hit = i;
                }
                if (hit >= 0 && e.getY() < rowTop[hit] + pitch - 14) selectRow(hit);
            }
        });

        // hand cursor when the mouse is over an alert row
        AlertboxPanel.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                boolean overRow = false;
                for (int i = 0; i < 6; i++) {
                    if (rowVisible[i] && e.getY() >= rowTop[i] - 14 && e.getY() < rowTop[i] + pitch - 14) {
                        overRow = true;
                    }
                }
                AlertboxPanel.setCursor(new Cursor(overRow ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            }
        });

        // All / Push / SMS buttons
        AllButton.addActionListener(e -> applyFilter("ALL"));
        PushButton.addActionListener(e -> applyFilter("PUSH"));
        SmsButton.addActionListener(e -> applyFilter("SMS"));
        AllButton.setSelected(true);
        applyFilter("ALL");
        updatePreview();
    }

    private void applyFilter(String filter) {
        List<Integer> vis = new ArrayList<Integer>();
        for (int i = 0; i < 6; i++) {
            if (filter.equals("ALL") || notifs.get(i).category.equals(filter)) vis.add(i);
        }
        for (int i = 0; i < 6; i++) {
            boolean show = vis.contains(i);
            int slot = vis.indexOf(i);
            int target = filter.equals("ALL") ? anchors[i] : anchors[0] + Math.max(slot, 0) * pitch;
            int dy = target - anchors[i];
            rowVisible[i] = show;
            rowTop[i] = target;
            for (Component c : rowParts.get(i)) {
                Rectangle o = orig.get(c);
                put(c, new Rectangle(o.x, o.y + dy, o.width, o.height), false);
                c.setVisible(show);
            }
            if (i < 5) {
                JSeparator s = seps.get(i);
                Rectangle o = orig.get(s);
                put(s, new Rectangle(o.x, o.y + dy, o.width, o.height), false);
                s.setVisible(show && (filter.equals("ALL") || slot < vis.size() - 1));
            }
            put(rowDots.get(i), new Rectangle(dotDx - 5, target + dotDy - 5, 10, 10), false);
            rowDots.get(i).setVisible(show && !notifs.get(i).read);
        }
        styleTab(AllButton);
        styleTab(PushButton);
        styleTab(SmsButton);
        AlertboxPanel.revalidate();
        AlertboxPanel.repaint();
    }

    private void styleTab(JToggleButton b) {
        b.setContentAreaFilled(false);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorder(javax.swing.BorderFactory.createEmptyBorder());
        b.setBackground(b.isSelected() ? Color.WHITE : new Color(0xEEF1F6));
        b.setForeground(b.isSelected() ? new Color(0x1D4ED8) : new Color(0x6B7280));
        b.setFont(b.getFont().deriveFont(b.isSelected() ? java.awt.Font.BOLD : java.awt.Font.PLAIN));
    }

    private void selectRow(int i) {
        Notif n = notifs.get(i);
        n.read = true;
        PREFS.putBoolean("read." + n.id, true);
        rowDots.get(i).setVisible(false);
        selected = n;
        updatePreview();
    }

    private void updatePreview() {
        Notif n = selected != null ? selected : notifs.get(0);
        previewText.setText(n.preview);
        String name = n.category.equals("SMS") ? "SMS" : "Push";
        boolean enabled = PREFS.getBoolean(n.category.equals("SMS") ? "pref.sms" : "pref.push", true);
                int amount = amounts[notifs.indexOf(n)];
        boolean belowLimit = amount >= 0 && amount < jSlider2.getValue();
        if (!enabled) {
            jLabel8.setText("Not sent - " + name + " alerts are off");
        } else if (belowLimit) {
            jLabel8.setText("Not sent - below your Rs. " + new DecimalFormat("#,##0").format(jSlider2.getValue()) + " limit");
        } else {
            jLabel8.setText("Sent by " + name);
        }
        jLabel9.setText(selected != null ? n.time : "Now");
    }
    
    private static class ThinSliderUI extends BasicSliderUI {

        private static final Color BLUE = new Color(0x1D4ED8);
        private static final Color GREY = new Color(0xDDE2EC);

        ThinSliderUI(javax.swing.JSlider s) {
            super(s);
        }

        @Override
        protected Dimension getThumbSize() {
            return new Dimension(18, 18);
        }

        @Override
        public void paintTrack(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int cy = thumbRect.y + thumbRect.height / 2;
            int left = contentRect.x + 2;
            int right = contentRect.x + contentRect.width - 2;
            int thumbCenter = thumbRect.x + thumbRect.width / 2;
            g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(GREY);
            g2.drawLine(left, cy, right, cy);
            g2.setColor(BLUE);
            g2.drawLine(left, cy, thumbCenter, cy);
            g2.dispose();
        }

        @Override
        public void paintThumb(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.fillOval(thumbRect.x + 1, thumbRect.y + 1, thumbRect.width - 2, thumbRect.height - 2);
            g2.setColor(BLUE);
            g2.setStroke(new BasicStroke(2.5f));
            g2.drawOval(thumbRect.x + 2, thumbRect.y + 2, thumbRect.width - 4, thumbRect.height - 4);
            g2.dispose();
        }

        @Override
        public void paintFocus(Graphics g) {
        }

        @Override
        protected TrackListener createTrackListener(javax.swing.JSlider s) {
            return new TrackListener() {
                @Override
                public void mousePressed(MouseEvent e) {
                    if (slider.isEnabled() && SwingUtilities.isLeftMouseButton(e)
                            && !thumbRect.contains(e.getX(), e.getY())) {
                        slider.setValue(valueForXPosition(e.getX()));
                    }
                    super.mousePressed(e);
                }
            };
        }
    }
/**
 *
 * @author PRASANNA
 */

    
    
    
   
        
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        buttonGroup1 = new javax.swing.ButtonGroup();
        jPanel1 = new javax.swing.JPanel();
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
        jSeparator6 = new javax.swing.JSeparator();
        AlertboxPanel = new javax.swing.JPanel();
        AlertLbl = new javax.swing.JLabel();
        AllButton = new javax.swing.JToggleButton();
        PushButton = new javax.swing.JToggleButton();
        SmsButton = new javax.swing.JToggleButton();
        jLabel1 = new javax.swing.JLabel();
        DescriptionLabel = new javax.swing.JLabel();
        timeLabel = new javax.swing.JLabel();
        DotLabel = new javax.swing.JLabel();
        NewLoginLabel = new javax.swing.JLabel();
        DescriptionLabel2 = new javax.swing.JLabel();
        timeLabel1 = new javax.swing.JLabel();
        DotLabel1 = new javax.swing.JLabel();
        SalaryCreditLabel1 = new javax.swing.JLabel();
        BillspaidLabel = new javax.swing.JLabel();
        DescriptionLabel3 = new javax.swing.JLabel();
        timeLabel2 = new javax.swing.JLabel();
        DescriptionLabel4 = new javax.swing.JLabel();
        jSeparator1 = new javax.swing.JSeparator();
        jSeparator2 = new javax.swing.JSeparator();
        jSeparator3 = new javax.swing.JSeparator();
        jSeparator4 = new javax.swing.JSeparator();
        timeLabel3 = new javax.swing.JLabel();
        CardpaymentLabel = new javax.swing.JLabel();
        DescriptionLabel5 = new javax.swing.JLabel();
        timeLabel4 = new javax.swing.JLabel();
        jSeparator5 = new javax.swing.JSeparator();
        DepositmaturedLabel = new javax.swing.JLabel();
        DescriptionLabel6 = new javax.swing.JLabel();
        timeLabel5 = new javax.swing.JLabel();
        SendIcon = new javax.swing.JLabel();
        $Icon = new javax.swing.JLabel();
        BillIcon = new javax.swing.JLabel();
        ShieldIcon = new javax.swing.JLabel();
        CardIcon = new javax.swing.JLabel();
        DepositIcon = new javax.swing.JLabel();
        NotificationLabel = new javax.swing.JLabel();
        SubtitleLabel = new javax.swing.JLabel();
        AlertPrefrencePanel1 = new javax.swing.JPanel();
        AlertPreferencesLabel1 = new javax.swing.JLabel();
        PushNotificationLabel1 = new javax.swing.JLabel();
        jSeparator8 = new javax.swing.JSeparator();
        SmsLabel1 = new javax.swing.JLabel();
        ToggleON2 = new javax.swing.JLabel();
        jSeparator9 = new javax.swing.JSeparator();
        EmailAlertsLabel1 = new javax.swing.JLabel();
        ToggleOFF1 = new javax.swing.JLabel();
        ToggleOn1 = new javax.swing.JLabel();
        AlertSubtitle1 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jSlider2 = new javax.swing.JSlider();
        SmsPreviewPanel = new javax.swing.JPanel();
        SmsPreviewLabel = new javax.swing.JLabel();
        MessagePanel = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        UserLabel = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(234, 240, 255));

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

        navCardsLabel.setBackground(new java.awt.Color(255, 255, 255));
        navCardsLabel.setFont(new java.awt.Font("Segoe UI", 0, 15)); // NOI18N
        navCardsLabel.setForeground(new java.awt.Color(59, 69, 96));
        navCardsLabel.setIcon(new javax.swing.ImageIcon("C:\\Users\\PRASANNA\\Downloads\\card_grey_24.png")); // NOI18N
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

        navNotificationsLabel.setBackground(new java.awt.Color(232, 238, 255));
        navNotificationsLabel.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        navNotificationsLabel.setForeground(new java.awt.Color(36, 80, 216));
        navNotificationsLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        navNotificationsLabel.setIcon(new javax.swing.ImageIcon("C:\\Users\\PRASANNA\\Downloads\\bell_blue_24.png")); // NOI18N
        navNotificationsLabel.setText("Notification");
        navNotificationsLabel.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 46, 0, 46));
        navNotificationsLabel.setOpaque(true);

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

        jSeparator6.setForeground(new java.awt.Color(226, 232, 240));

        javax.swing.GroupLayout sidebarPanelLayout = new javax.swing.GroupLayout(sidebarPanel);
        sidebarPanel.setLayout(sidebarPanelLayout);
        sidebarPanelLayout.setHorizontalGroup(
            sidebarPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(navAutoPayLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(navFraudAlertsLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(sidebarPanelLayout.createSequentialGroup()
                .addGroup(sidebarPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(sidebarPanelLayout.createSequentialGroup()
                        .addGroup(sidebarPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(sidebarPanelLayout.createSequentialGroup()
                                .addGap(36, 36, 36)
                                .addComponent(logoLabel))
                            .addGroup(sidebarPanelLayout.createSequentialGroup()
                                .addContainerGap()
                                .addComponent(navLocatorLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(jSeparator6, javax.swing.GroupLayout.Alignment.TRAILING))
                .addContainerGap())
            .addGroup(sidebarPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(navSupportLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(92, Short.MAX_VALUE))
            .addGroup(sidebarPanelLayout.createSequentialGroup()
                .addGroup(sidebarPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(navBillsLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(navQrPayLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 166, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(navCardsLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 186, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(navStatementsLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 162, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(navDepositsLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 157, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(navSecurityLabel, javax.swing.GroupLayout.PREFERRED_SIZE, 157, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(navLocatorLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(navNotificationsLabel))
                .addGap(0, 0, Short.MAX_VALUE))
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
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 216, Short.MAX_VALUE)
                .addComponent(jSeparator6, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(navLocatorLabel)
                .addGap(14, 14, 14))
        );

        AlertboxPanel.setBackground(new java.awt.Color(255, 255, 255));
        AlertboxPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        AlertLbl.setFont(new java.awt.Font("Segoe UI", 1, 17)); // NOI18N
        AlertLbl.setForeground(new java.awt.Color(23, 35, 60));
        AlertLbl.setText("Recent Alerts");
        AlertboxPanel.add(AlertLbl, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 16, -1, -1));

        buttonGroup1.add(AllButton);
        AllButton.setForeground(new java.awt.Color(36, 84, 214));
        AllButton.setSelected(true);
        AllButton.setText("All");
        AllButton.setFocusPainted(false);
        AllButton.setMargin(new java.awt.Insets(2, 2, 2, 2));
        AlertboxPanel.add(AllButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(374, 19, 72, -1));

        PushButton.setBackground(new java.awt.Color(241, 245, 255));
        buttonGroup1.add(PushButton);
        PushButton.setForeground(new java.awt.Color(123, 132, 150));
        PushButton.setText("Push");
        AlertboxPanel.add(PushButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(452, 19, 64, -1));

        SmsButton.setBackground(new java.awt.Color(241, 245, 255));
        buttonGroup1.add(SmsButton);
        SmsButton.setForeground(new java.awt.Color(123, 132, 150));
        SmsButton.setText("SMS");
        SmsButton.setFocusPainted(false);
        SmsButton.setMargin(new java.awt.Insets(2, 2, 2, 2));
        AlertboxPanel.add(SmsButton, new org.netbeans.lib.awtextra.AbsoluteConstraints(522, 19, 69, -1));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(23, 35, 60));
        jLabel1.setText("Rs 5,000 sent");
        jLabel1.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 14, 1, 1));
        AlertboxPanel.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(79, 60, -1, -1));

        DescriptionLabel.setForeground(new java.awt.Color(123, 132, 150));
        DescriptionLabel.setText("To Sita Sharma · Savings ••4821");
        AlertboxPanel.add(DescriptionLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(95, 93, -1, -1));

        timeLabel.setForeground(new java.awt.Color(123, 132, 150));
        timeLabel.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        timeLabel.setText("2 min");
        AlertboxPanel.add(timeLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(587, 64, 37, -1));

        DotLabel.setForeground(new java.awt.Color(36, 84, 214));
        DotLabel.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        DotLabel.setText("●");
        AlertboxPanel.add(DotLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(587, 93, 37, -1));

        NewLoginLabel.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        NewLoginLabel.setForeground(new java.awt.Color(23, 35, 60));
        NewLoginLabel.setText("New Device login");
        NewLoginLabel.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 14, 1, 1));
        AlertboxPanel.add(NewLoginLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(73, 317, -1, -1));

        DescriptionLabel2.setForeground(new java.awt.Color(123, 132, 150));
        DescriptionLabel2.setText("Rs. 65,000 received");
        AlertboxPanel.add(DescriptionLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(96, 178, -1, -1));

        timeLabel1.setForeground(new java.awt.Color(123, 132, 150));
        timeLabel1.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        timeLabel1.setText("3 dec");
        AlertboxPanel.add(timeLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(587, 150, 37, -1));

        DotLabel1.setForeground(new java.awt.Color(36, 84, 214));
        DotLabel1.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        DotLabel1.setText("●");
        AlertboxPanel.add(DotLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(587, 178, 37, -1));

        SalaryCreditLabel1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        SalaryCreditLabel1.setForeground(new java.awt.Color(23, 35, 60));
        SalaryCreditLabel1.setText("Salary credited");
        SalaryCreditLabel1.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 14, 1, 1));
        AlertboxPanel.add(SalaryCreditLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(79, 146, -1, -1));

        BillspaidLabel.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        BillspaidLabel.setForeground(new java.awt.Color(23, 35, 60));
        BillspaidLabel.setText("Bill paid");
        BillspaidLabel.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 14, 1, 1));
        AlertboxPanel.add(BillspaidLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(79, 229, -1, -1));

        DescriptionLabel3.setForeground(new java.awt.Color(123, 132, 150));
        DescriptionLabel3.setText("NEA Electricity · Rs. 1,840");
        AlertboxPanel.add(DescriptionLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(94, 263, 147, -1));

        timeLabel2.setForeground(new java.awt.Color(123, 132, 150));
        timeLabel2.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        timeLabel2.setText("2 dec");
        AlertboxPanel.add(timeLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(587, 233, 37, -1));

        DescriptionLabel4.setForeground(new java.awt.Color(123, 132, 150));
        DescriptionLabel4.setText("Chrome on Windows");
        AlertboxPanel.add(DescriptionLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(85, 351, 147, -1));
        AlertboxPanel.add(jSeparator1, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 386, 622, 10));
        AlertboxPanel.add(jSeparator2, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 301, 622, 10));
        AlertboxPanel.add(jSeparator3, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 205, 622, 6));
        AlertboxPanel.add(jSeparator4, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 118, 622, 10));

        timeLabel3.setForeground(new java.awt.Color(123, 132, 150));
        timeLabel3.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        timeLabel3.setText("2 dec");
        AlertboxPanel.add(timeLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(587, 321, 37, -1));

        CardpaymentLabel.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        CardpaymentLabel.setForeground(new java.awt.Color(23, 35, 60));
        CardpaymentLabel.setText("Card payment");
        CardpaymentLabel.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 14, 1, 1));
        AlertboxPanel.add(CardpaymentLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(79, 402, -1, -1));

        DescriptionLabel5.setForeground(new java.awt.Color(123, 132, 150));
        DescriptionLabel5.setText("FD-0771 credited to savings");
        AlertboxPanel.add(DescriptionLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(95, 545, 147, -1));

        timeLabel4.setForeground(new java.awt.Color(123, 132, 150));
        timeLabel4.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        timeLabel4.setText("28 nov");
        AlertboxPanel.add(timeLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(587, 406, 37, -1));
        AlertboxPanel.add(jSeparator5, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 483, 622, 10));

        DepositmaturedLabel.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        DepositmaturedLabel.setForeground(new java.awt.Color(23, 35, 60));
        DepositmaturedLabel.setText("Deposit matured");
        DepositmaturedLabel.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 14, 1, 1));
        AlertboxPanel.add(DepositmaturedLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(79, 511, -1, -1));

        DescriptionLabel6.setForeground(new java.awt.Color(123, 132, 150));
        DescriptionLabel6.setText("Rs. 4,500 at Daraz Online");
        AlertboxPanel.add(DescriptionLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(94, 442, 147, -1));

        timeLabel5.setForeground(new java.awt.Color(123, 132, 150));
        timeLabel5.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        timeLabel5.setText("25 nov");
        AlertboxPanel.add(timeLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(595, 515, 37, -1));

        SendIcon.setBackground(new java.awt.Color(234, 240, 254));
        SendIcon.setForeground(new java.awt.Color(234, 240, 255));
        SendIcon.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        SendIcon.setIcon(new javax.swing.ImageIcon("C:\\Users\\PRASANNA\\Downloads\\send.png")); // NOI18N
        SendIcon.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(234, 240, 255), 1, true));
        SendIcon.setOpaque(true);
        AlertboxPanel.add(SendIcon, new org.netbeans.lib.awtextra.AbsoluteConstraints(24, 60, 43, 39));

        $Icon.setBackground(new java.awt.Color(234, 240, 255));
        $Icon.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        $Icon.setIcon(new javax.swing.ImageIcon("C:\\Users\\PRASANNA\\Downloads\\salary.png")); // NOI18N
        $Icon.setOpaque(true);
        AlertboxPanel.add($Icon, new org.netbeans.lib.awtextra.AbsoluteConstraints(24, 146, 43, 39));

        BillIcon.setBackground(new java.awt.Color(234, 240, 255));
        BillIcon.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        BillIcon.setIcon(new javax.swing.ImageIcon("C:\\Users\\PRASANNA\\Downloads\\bill.png")); // NOI18N
        BillIcon.setOpaque(true);
        AlertboxPanel.add(BillIcon, new org.netbeans.lib.awtextra.AbsoluteConstraints(24, 240, 43, 39));

        ShieldIcon.setBackground(new java.awt.Color(234, 240, 255));
        ShieldIcon.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        ShieldIcon.setIcon(new javax.swing.ImageIcon("C:\\Users\\PRASANNA\\Downloads\\shield.png")); // NOI18N
        ShieldIcon.setOpaque(true);
        AlertboxPanel.add(ShieldIcon, new org.netbeans.lib.awtextra.AbsoluteConstraints(24, 328, 43, 39));

        CardIcon.setBackground(new java.awt.Color(234, 240, 255));
        CardIcon.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        CardIcon.setIcon(new javax.swing.ImageIcon("C:\\Users\\PRASANNA\\Downloads\\card.png")); // NOI18N
        CardIcon.setOpaque(true);
        AlertboxPanel.add(CardIcon, new org.netbeans.lib.awtextra.AbsoluteConstraints(24, 416, 43, 39));

        DepositIcon.setBackground(new java.awt.Color(234, 240, 255));
        DepositIcon.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        DepositIcon.setIcon(new javax.swing.ImageIcon("C:\\Users\\PRASANNA\\Downloads\\deposit.png")); // NOI18N
        DepositIcon.setOpaque(true);
        AlertboxPanel.add(DepositIcon, new org.netbeans.lib.awtextra.AbsoluteConstraints(24, 511, 43, 39));

        NotificationLabel.setFont(new java.awt.Font("Segoe UI", 1, 26)); // NOI18N
        NotificationLabel.setForeground(new java.awt.Color(23, 35, 60));
        NotificationLabel.setText("Notification");

        SubtitleLabel.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        SubtitleLabel.setForeground(new java.awt.Color(123, 132, 150));
        SubtitleLabel.setText("Alerts for every transaction, by push or SMS");

        AlertPrefrencePanel1.setBackground(new java.awt.Color(255, 255, 255));

        AlertPreferencesLabel1.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        AlertPreferencesLabel1.setForeground(new java.awt.Color(23, 35, 60));
        AlertPreferencesLabel1.setText(" Alert Preferences");

        PushNotificationLabel1.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        PushNotificationLabel1.setForeground(new java.awt.Color(23, 35, 60));
        PushNotificationLabel1.setText("Push Notifications");

        SmsLabel1.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        SmsLabel1.setForeground(new java.awt.Color(23, 35, 60));
        SmsLabel1.setText("SMS alerts");

        ToggleON2.setIcon(new javax.swing.ImageIcon("C:\\Users\\PRASANNA\\Downloads\\toggle_on.png")); // NOI18N

        EmailAlertsLabel1.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        EmailAlertsLabel1.setForeground(new java.awt.Color(23, 35, 60));
        EmailAlertsLabel1.setText("Email alerts");

        ToggleOFF1.setIcon(new javax.swing.ImageIcon("C:\\Users\\PRASANNA\\Downloads\\toggle_off.png")); // NOI18N

        ToggleOn1.setIcon(new javax.swing.ImageIcon("C:\\Users\\PRASANNA\\Downloads\\toggle_on.png")); // NOI18N

        AlertSubtitle1.setForeground(new java.awt.Color(123, 132, 150));
        AlertSubtitle1.setText("Alert me above");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(36, 84, 214));
        jLabel4.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel4.setText("Rs 1,000");

        jSlider2.setBackground(new java.awt.Color(255, 255, 255));
        jSlider2.setForeground(new java.awt.Color(230, 234, 240));
        jSlider2.setMaximum(10000);
        jSlider2.setToolTipText("");
        jSlider2.setValue(1000);

        javax.swing.GroupLayout AlertPrefrencePanel1Layout = new javax.swing.GroupLayout(AlertPrefrencePanel1);
        AlertPrefrencePanel1.setLayout(AlertPrefrencePanel1Layout);
        AlertPrefrencePanel1Layout.setHorizontalGroup(
            AlertPrefrencePanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(AlertPrefrencePanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(AlertPrefrencePanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(AlertPrefrencePanel1Layout.createSequentialGroup()
                        .addGroup(AlertPrefrencePanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(AlertPreferencesLabel1)
                            .addGroup(AlertPrefrencePanel1Layout.createSequentialGroup()
                                .addGap(15, 15, 15)
                                .addGroup(AlertPrefrencePanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addGroup(AlertPrefrencePanel1Layout.createSequentialGroup()
                                        .addComponent(PushNotificationLabel1)
                                        .addGap(134, 134, 134)
                                        .addComponent(ToggleON2)
                                        .addGap(10, 10, 10))
                                    .addComponent(SmsLabel1, javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jSeparator8, javax.swing.GroupLayout.PREFERRED_SIZE, 289, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addComponent(jSlider2, javax.swing.GroupLayout.PREFERRED_SIZE, 302, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addContainerGap(12, Short.MAX_VALUE))
                    .addGroup(AlertPrefrencePanel1Layout.createSequentialGroup()
                        .addGroup(AlertPrefrencePanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(AlertPrefrencePanel1Layout.createSequentialGroup()
                                .addGap(6, 6, 6)
                                .addGroup(AlertPrefrencePanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(AlertPrefrencePanel1Layout.createSequentialGroup()
                                        .addComponent(EmailAlertsLabel1)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(ToggleOFF1, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(AlertPrefrencePanel1Layout.createSequentialGroup()
                                        .addComponent(AlertSubtitle1)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(11, 11, 11))))
                            .addGroup(AlertPrefrencePanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                .addComponent(ToggleOn1)
                                .addComponent(jSeparator9, javax.swing.GroupLayout.PREFERRED_SIZE, 299, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
        );
        AlertPrefrencePanel1Layout.setVerticalGroup(
            AlertPrefrencePanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(AlertPrefrencePanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(AlertPreferencesLabel1)
                .addGap(33, 33, 33)
                .addGroup(AlertPrefrencePanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(PushNotificationLabel1)
                    .addComponent(ToggleON2))
                .addGap(18, 18, 18)
                .addComponent(jSeparator8, javax.swing.GroupLayout.PREFERRED_SIZE, 3, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(AlertPrefrencePanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(AlertPrefrencePanel1Layout.createSequentialGroup()
                        .addComponent(SmsLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jSeparator9, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(ToggleOn1))
                .addGap(12, 12, 12)
                .addGroup(AlertPrefrencePanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(AlertPrefrencePanel1Layout.createSequentialGroup()
                        .addComponent(EmailAlertsLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addGroup(AlertPrefrencePanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(AlertSubtitle1)
                            .addComponent(jLabel4))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jSlider2, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(ToggleOFF1))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        SmsPreviewPanel.setBackground(new java.awt.Color(255, 255, 255));

        SmsPreviewLabel.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        SmsPreviewLabel.setForeground(new java.awt.Color(23, 35, 60));
        SmsPreviewLabel.setText("Sms preview");

        MessagePanel.setBackground(new java.awt.Color(241, 243, 247));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(15, 27, 61));
        jLabel2.setText("BANK: Rs. 5,000 debited from");

        jLabel6.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(15, 27, 61));
        jLabel6.setText("A/C ••4821 on 04-Dec.");

        jLabel5.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(15, 27, 61));
        jLabel5.setText("Avl bal: Rs. 245,300.");

        jLabel7.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(15, 27, 61));
        jLabel7.setText("Ref: TXN8842019");

        javax.swing.GroupLayout MessagePanelLayout = new javax.swing.GroupLayout(MessagePanel);
        MessagePanel.setLayout(MessagePanelLayout);
        MessagePanelLayout.setHorizontalGroup(
            MessagePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(MessagePanelLayout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addGroup(MessagePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel2)
                    .addGroup(MessagePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addComponent(jLabel5, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel6, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(jLabel7))
                .addContainerGap(89, Short.MAX_VALUE))
        );
        MessagePanelLayout.setVerticalGroup(
            MessagePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(MessagePanelLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 18, Short.MAX_VALUE)
                .addComponent(jLabel7))
        );

        jLabel8.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(91, 103, 132));
        jLabel8.setText("Sent by Sms");

        jLabel9.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(91, 103, 132));
        jLabel9.setText("Now");

        javax.swing.GroupLayout SmsPreviewPanelLayout = new javax.swing.GroupLayout(SmsPreviewPanel);
        SmsPreviewPanel.setLayout(SmsPreviewPanelLayout);
        SmsPreviewPanelLayout.setHorizontalGroup(
            SmsPreviewPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(SmsPreviewPanelLayout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addGroup(SmsPreviewPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(SmsPreviewPanelLayout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(jLabel8)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(MessagePanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(SmsPreviewLabel))
                .addContainerGap(28, Short.MAX_VALUE))
        );
        SmsPreviewPanelLayout.setVerticalGroup(
            SmsPreviewPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(SmsPreviewPanelLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(SmsPreviewLabel)
                .addGap(18, 18, 18)
                .addComponent(MessagePanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(SmsPreviewPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8)
                    .addComponent(jLabel9))
                .addContainerGap(75, Short.MAX_VALUE))
        );

        UserLabel.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        UserLabel.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        UserLabel.setIcon(new javax.swing.ImageIcon("C:\\Users\\PRASANNA\\Downloads\\user_avatar_32x32.png")); // NOI18N
        UserLabel.setText("User  ");
        UserLabel.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 46));

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(sidebarPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 240, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(24, 24, 24)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(NotificationLabel, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 300, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addGroup(jPanel1Layout.createSequentialGroup()
                            .addComponent(SubtitleLabel)
                            .addGap(597, 597, 597)
                            .addComponent(UserLabel))
                        .addGroup(jPanel1Layout.createSequentialGroup()
                            .addComponent(AlertboxPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(18, 18, 18)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(SmsPreviewPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(AlertPrefrencePanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addGap(6, 6, 6))))
                .addContainerGap(26, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(36, 36, 36)
                        .addComponent(NotificationLabel)
                        .addGap(21, 21, 21)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(SubtitleLabel)
                            .addComponent(UserLabel))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(AlertPrefrencePanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(SmsPreviewPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(AlertboxPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(sidebarPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, -10, 1280, 800));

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
               /* Create and display the form */
                /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                new Notification1().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel $Icon;
    private javax.swing.JLabel AlertLbl;
    private javax.swing.JLabel AlertPreferencesLabel1;
    private javax.swing.JPanel AlertPrefrencePanel1;
    private javax.swing.JLabel AlertSubtitle1;
    private javax.swing.JPanel AlertboxPanel;
    private javax.swing.JToggleButton AllButton;
    private javax.swing.JLabel BillIcon;
    private javax.swing.JLabel BillspaidLabel;
    private javax.swing.JLabel CardIcon;
    private javax.swing.JLabel CardpaymentLabel;
    private javax.swing.JLabel DepositIcon;
    private javax.swing.JLabel DepositmaturedLabel;
    private javax.swing.JLabel DescriptionLabel;
    private javax.swing.JLabel DescriptionLabel2;
    private javax.swing.JLabel DescriptionLabel3;
    private javax.swing.JLabel DescriptionLabel4;
    private javax.swing.JLabel DescriptionLabel5;
    private javax.swing.JLabel DescriptionLabel6;
    private javax.swing.JLabel DotLabel;
    private javax.swing.JLabel DotLabel1;
    private javax.swing.JLabel EmailAlertsLabel1;
    private javax.swing.JPanel MessagePanel;
    private javax.swing.JLabel NewLoginLabel;
    private javax.swing.JLabel NotificationLabel;
    private javax.swing.JToggleButton PushButton;
    private javax.swing.JLabel PushNotificationLabel1;
    private javax.swing.JLabel SalaryCreditLabel1;
    private javax.swing.JLabel SendIcon;
    private javax.swing.JLabel ShieldIcon;
    private javax.swing.JToggleButton SmsButton;
    private javax.swing.JLabel SmsLabel1;
    private javax.swing.JLabel SmsPreviewLabel;
    private javax.swing.JPanel SmsPreviewPanel;
    private javax.swing.JLabel SubtitleLabel;
    private javax.swing.JLabel ToggleOFF1;
    private javax.swing.JLabel ToggleON2;
    private javax.swing.JLabel ToggleOn1;
    private javax.swing.JLabel UserLabel;
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator2;
    private javax.swing.JSeparator jSeparator3;
    private javax.swing.JSeparator jSeparator4;
    private javax.swing.JSeparator jSeparator5;
    private javax.swing.JSeparator jSeparator6;
    private javax.swing.JSeparator jSeparator8;
    private javax.swing.JSeparator jSeparator9;
    private javax.swing.JSlider jSlider2;
    private javax.swing.JLabel logoLabel;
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
    private javax.swing.JPanel sidebarPanel;
    private javax.swing.JLabel timeLabel;
    private javax.swing.JLabel timeLabel1;
    private javax.swing.JLabel timeLabel2;
    private javax.swing.JLabel timeLabel3;
    private javax.swing.JLabel timeLabel4;
    private javax.swing.JLabel timeLabel5;
    // End of variables declaration//GEN-END:variables
}
