package com.mycompany.hotel_booking_system;

import com.mycompany.hotel_booking_system.room_panels.roomManagementPanel;
import com.mycompany.hotel_booking_system.reservation_panels.reservationManagementPanel;
import com.mycompany.hotel_booking_system.utils.OptionPaneStyler;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;

public class MainFrame extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(MainFrame.class.getName());

    private static final Color SIDEBAR_BG = new Color(36, 42, 74);
    private static final Color CONTENT_BG = new Color(24, 29, 54);
    private static final Color BTN_IDLE = new Color(50, 58, 96);
    private static final Color BTN_HOVER = new Color(64, 74, 120);
    private static final Color BTN_ACTIVE = new Color(72, 83, 134);
    private static final Color ACCENT_YELLOW = new Color(250, 204, 21);
    private static final Color TEXT_LIGHT = new Color(241, 245, 249);
    private static final Color TEXT_MUTED = new Color(180, 190, 215);

    private JButton activeButton;

    public MainFrame() {
        OptionPaneStyler.install();
        initComponents();
        setTitle("AceStay — Admin Portal");
        setMinimumSize(new java.awt.Dimension(1020, 620));
        setLocationRelativeTo(null);
        addBrand();
        setActiveButton(jButton1);
        showPanel(new DashboardPanel(this));
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel3 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        contentPanel = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel3.setBackground(new java.awt.Color(65, 70, 103));

        jPanel2.setBackground(new java.awt.Color(65, 70, 103));

        jButton1.setBackground(new java.awt.Color(82, 93, 125));
        jButton1.setForeground(new java.awt.Color(255, 255, 255));
        jButton1.setText("Dashboard");
        jButton1.addActionListener(this::jButton1ActionPerformed);

        jButton2.setBackground(new java.awt.Color(82, 93, 125));
        jButton2.setForeground(new java.awt.Color(255, 255, 255));
        jButton2.setText("Room Management");
        jButton2.addActionListener(this::jButton2ActionPerformed);

        jButton3.setBackground(new java.awt.Color(82, 93, 125));
        jButton3.setForeground(new java.awt.Color(255, 255, 255));
        jButton3.setText("Reservation Management");
        jButton3.addActionListener(this::jButton3ActionPerformed);

        jLabel1.setFont(new java.awt.Font("Segoe UI Black", 1, 24));
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("ADMIN PORTAL");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 209, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(jButton3, javax.swing.GroupLayout.DEFAULT_SIZE, 228, Short.MAX_VALUE)
                        .addComponent(jButton1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jButton2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addContainerGap(8, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(100, 100, 100)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 47, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(155, Short.MAX_VALUE))
        );

        contentPanel.setBackground(new java.awt.Color(30, 36, 66));
        contentPanel.setLayout(new java.awt.CardLayout());

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(contentPanel, javax.swing.GroupLayout.DEFAULT_SIZE, 773, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(contentPanel, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private final javax.swing.JLabel clockTime = new javax.swing.JLabel();
    private final javax.swing.JLabel clockDate = new javax.swing.JLabel();
    private final javax.swing.JLabel arrivalsBadge = new BadgeLabel();
    private final javax.swing.JLabel statusRooms = new javax.swing.JLabel();
    private final javax.swing.JLabel statusMoves = new javax.swing.JLabel();

    private void addBrand() {
        jPanel3.setBackground(CONTENT_BG);
        jPanel2.setBackground(SIDEBAR_BG);
        contentPanel.setBackground(CONTENT_BG);

        javax.swing.JLabel brand = new javax.swing.JLabel("ACESTAY");
        brand.setFont(new Font("Segoe UI Black", Font.BOLD, 30));
        brand.setForeground(ACCENT_YELLOW);
        brand.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        jLabel1.setFont(new Font("Segoe UI", Font.BOLD, 13));
        jLabel1.setForeground(TEXT_MUTED);
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        jButton1.setText("Dashboard");
        jButton3.setText("Reservations");
        jButton2.setText("Rooms");
        jButton1.setIcon(new NavIcon(NavIcon.GRID));
        jButton3.setIcon(new NavIcon(NavIcon.CALENDAR));
        jButton2.setIcon(new NavIcon(NavIcon.BED));
        jButton1.setToolTipText("Dashboard  (Ctrl+1)");
        jButton3.setToolTipText("Reservations  (Ctrl+2)");
        jButton2.setToolTipText("Rooms  (Ctrl+3)");

        styleNavButton(jButton1);
        styleNavButton(jButton3);
        styleNavButton(jButton2);

        jButton3.setLayout(new java.awt.BorderLayout());
        javax.swing.JPanel badgeHolder = new javax.swing.JPanel(new java.awt.GridBagLayout());
        badgeHolder.setOpaque(false);
        badgeHolder.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 14));
        badgeHolder.add(arrivalsBadge);
        jButton3.add(badgeHolder, java.awt.BorderLayout.EAST);
        arrivalsBadge.setToolTipText("Guests arriving today");

        clockTime.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        clockTime.setForeground(TEXT_MUTED);
        clockDate.setVisible(false);
        styleStatusLine(statusRooms, new Color(74, 222, 128));
        styleStatusLine(statusMoves, new Color(234, 197, 94));
        clockDate.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));
        updateClock();
        javax.swing.Timer clock = new javax.swing.Timer(1000, e -> updateClock());
        clock.start();

        JButton exitButton = new JButton("Exit");
        exitButton.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        exitButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        exitButton.setForeground(TEXT_MUTED);
        exitButton.setBackground(SIDEBAR_BG);
        exitButton.setOpaque(true);
        exitButton.setFocusPainted(false);
        exitButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        exitButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(70, 80, 124)),
                BorderFactory.createEmptyBorder(7, 14, 7, 14)));
        exitButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                exitButton.setForeground(TEXT_LIGHT);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                exitButton.setForeground(TEXT_MUTED);
            }
        });
        exitButton.addActionListener(e -> {
            int choice = javax.swing.JOptionPane.showConfirmDialog(this,
                    "Exit AceStay?", "Exit", javax.swing.JOptionPane.YES_NO_OPTION);
            if (choice == javax.swing.JOptionPane.YES_OPTION) {
                dispose();
                System.exit(0);
            }
        });

        javax.swing.JLabel version = new javax.swing.JLabel("AceStay v1.5");
        version.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        version.setForeground(new Color(120, 132, 168));

        javax.swing.JPanel exitRow = new javax.swing.JPanel(new java.awt.BorderLayout());
        exitRow.setOpaque(false);
        exitRow.add(exitButton, java.awt.BorderLayout.WEST);
        exitRow.add(version, java.awt.BorderLayout.EAST);

        javax.swing.JPanel footer = new javax.swing.JPanel();
        footer.setOpaque(false);
        footer.setLayout(new javax.swing.BoxLayout(footer, javax.swing.BoxLayout.Y_AXIS));
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(55, 63, 102)),
                BorderFactory.createEmptyBorder(16, 2, 0, 2)));
        for (javax.swing.JComponent c : new javax.swing.JComponent[]{statusRooms, statusMoves, clockTime, clockDate, exitRow}) {
            c.setAlignmentX(LEFT_ALIGNMENT);
        }
        exitRow.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 40));
        footer.add(clockTime);
        footer.add(clockDate);
        footer.add(javax.swing.Box.createVerticalStrut(14));
        footer.add(exitRow);

        jPanel2.removeAll();
        jPanel2.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(55, 63, 102)),
                BorderFactory.createEmptyBorder(52, 18, 20, 18)));
        jPanel2.setLayout(new java.awt.BorderLayout());

        javax.swing.JPanel top = new javax.swing.JPanel();
        top.setOpaque(false);
        top.setLayout(new javax.swing.BoxLayout(top, javax.swing.BoxLayout.Y_AXIS));
        for (javax.swing.JComponent c : new javax.swing.JComponent[]{brand, jLabel1, jButton1, jButton3, jButton2}) {
            c.setAlignmentX(LEFT_ALIGNMENT);
            c.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, c instanceof JButton ? 46 : 42));
        }
        brand.setPreferredSize(new java.awt.Dimension(224, 42));
        jLabel1.setPreferredSize(new java.awt.Dimension(224, 24));
        top.add(brand);
        top.add(jLabel1);
        top.add(javax.swing.Box.createVerticalStrut(28));
        top.add(jButton1);
        top.add(javax.swing.Box.createVerticalStrut(12));
        top.add(jButton3);
        top.add(javax.swing.Box.createVerticalStrut(12));
        top.add(jButton2);
        for (JButton b : new JButton[]{jButton1, jButton3, jButton2}) {
            b.setPreferredSize(new java.awt.Dimension(224, 46));
        }

        jPanel2.add(top, java.awt.BorderLayout.NORTH);
        jPanel2.add(footer, java.awt.BorderLayout.SOUTH);
        jPanel2.revalidate();
        jPanel2.repaint();

        jPanel3.removeAll();
        jPanel3.setLayout(new java.awt.BorderLayout());
        jPanel3.add(jPanel2, java.awt.BorderLayout.WEST);
        jPanel3.add(contentPanel, java.awt.BorderLayout.CENTER);
        jPanel3.revalidate();
        jPanel3.repaint();

        installShortcuts();
    }

    private void installShortcuts() {
        javax.swing.JRootPane root = getRootPane();
        javax.swing.InputMap im = root.getInputMap(javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW);
        javax.swing.ActionMap am = root.getActionMap();
        JButton[] targets = {jButton1, jButton3, jButton2};
        for (int i = 0; i < targets.length; i++) {
            JButton target = targets[i];
            String key = "nav" + (i + 1);
            im.put(javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_1 + i,
                    java.awt.event.InputEvent.CTRL_DOWN_MASK), key);
            am.put(key, new javax.swing.AbstractAction() {
                @Override
                public void actionPerformed(java.awt.event.ActionEvent e) {
                    target.doClick();
                }
            });
        }
    }

    private void updateClock() {
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        clockTime.setText(now.format(java.time.format.DateTimeFormatter.ofPattern("h:mm a  '·'  EEE, MMM d")));
        clockDate.setText(now.format(java.time.format.DateTimeFormatter.ofPattern("EEE, MMM d, yyyy")));
    }

    private void showDataProblems() {
        String problems = com.mycompany.hotel_booking_system.utils.DataFiles.takeProblems();
        if (problems != null) {
            javax.swing.SwingUtilities.invokeLater(() -> javax.swing.JOptionPane.showMessageDialog(this,
                    problems, "Data file problem", javax.swing.JOptionPane.WARNING_MESSAGE));
        }
    }

    private void styleStatusLine(javax.swing.JLabel label, Color dot) {
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        label.setForeground(TEXT_LIGHT);
        label.setIcon(new DotIcon(dot));
        label.setIconTextGap(9);
        label.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 6));
    }

    private void refreshFooterStatus(long arrivals) {
        java.time.LocalDate today = java.time.LocalDate.now();
        String in = today.toString();
        String out = today.plusDays(1).toString();

        com.mycompany.hotel_booking_system.Service.ReservationService resService
                = new com.mycompany.hotel_booking_system.Service.ReservationService();

        java.util.Set<Integer> inHouse = new java.util.HashSet<>();
        for (com.mycompany.hotel_booking_system.models.Reservation r : resService.getAllReservations()) {
            if ("checked-in".equalsIgnoreCase(r.getStatus() == null ? "" : r.getStatus().trim())) {
                inHouse.add(r.getRoomId());
            }
        }
        int freeTonight = 0;
        for (com.mycompany.hotel_booking_system.models.Room room
                : new com.mycompany.hotel_booking_system.Service.RoomService("data/rooms.json").getAvailableRooms()) {
            if (!inHouse.contains(room.getRoomId()) && resService.isRoomAvailable(room.getRoomId(), in, out)) {
                freeTonight++;
            }
        }

        long departures = 0;
        for (com.mycompany.hotel_booking_system.models.Reservation r : resService.getAllReservations()) {
            String s = r.getStatus() == null ? "" : r.getStatus().trim().toLowerCase();
            if (!s.equals("cancelled") && !s.equals("completed") && in.equals(r.getCheckOut())) {
                departures++;
            }
        }

        statusRooms.setText(freeTonight + (freeTonight == 1 ? " room" : " rooms") + " free tonight");
        statusMoves.setText(arrivals + (arrivals == 1 ? " arrival" : " arrivals")
                + "  ·  " + departures + (departures == 1 ? " departure" : " departures"));
    }

    private static final class DotIcon implements javax.swing.Icon {

        private final Color color;

        DotIcon(Color color) {
            this.color = color;
        }

        @Override
        public void paintIcon(java.awt.Component c, java.awt.Graphics g, int x, int y) {
            java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
            g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.fillOval(x, y, 8, 8);
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return 8;
        }

        @Override
        public int getIconHeight() {
            return 8;
        }
    }

    private void refreshArrivalsBadge() {
        java.time.LocalDate today = java.time.LocalDate.now();
        long count = 0;
        for (com.mycompany.hotel_booking_system.models.Reservation r
                : new com.mycompany.hotel_booking_system.Service.ReservationService().getAllReservations()) {
            String s = r.getStatus() == null ? "" : r.getStatus().trim().toLowerCase();
            if (s.equals("pending") || s.equals("confirmed")) {
                if (today.toString().equals(r.getCheckIn())) {
                    count++;
                }
            }
        }
        refreshFooterStatus(count);
        arrivalsBadge.setText(String.valueOf(count));
        arrivalsBadge.setVisible(count > 0);
        jButton3.setToolTipText(count > 0
                ? "Reservations  (Ctrl+2)  — " + count + " arriving today"
                : "Reservations  (Ctrl+2)");
    }

    private static final class BadgeLabel extends javax.swing.JLabel {

        BadgeLabel() {
            setFont(new Font("Segoe UI", Font.BOLD, 11));
            setForeground(new Color(19, 23, 44));
            setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
            setBorder(BorderFactory.createEmptyBorder(1, 7, 1, 7));
            setVisible(false);
        }

        @Override
        public java.awt.Dimension getPreferredSize() {
            java.awt.Dimension d = super.getPreferredSize();
            return new java.awt.Dimension(Math.max(d.width, 20), 18);
        }

        @Override
        protected void paintComponent(java.awt.Graphics g) {
            java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
            g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                    java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(ACCENT_YELLOW);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static final class NavIcon implements javax.swing.Icon {

        static final int GRID = 0;
        static final int CALENDAR = 1;
        static final int BED = 2;
        private static final int S = 16;
        private final int kind;

        NavIcon(int kind) {
            this.kind = kind;
        }

        @Override
        public void paintIcon(java.awt.Component c, java.awt.Graphics g, int x, int y) {
            java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
            g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                    java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(c.getForeground());
            g2.setStroke(new java.awt.BasicStroke(1.6f, java.awt.BasicStroke.CAP_ROUND,
                    java.awt.BasicStroke.JOIN_ROUND));
            g2.translate(x, y);
            switch (kind) {
                case GRID -> {
                    g2.drawRoundRect(1, 1, 5, 5, 2, 2);
                    g2.drawRoundRect(9, 1, 5, 5, 2, 2);
                    g2.drawRoundRect(1, 9, 5, 5, 2, 2);
                    g2.drawRoundRect(9, 9, 5, 5, 2, 2);
                }
                case CALENDAR -> {
                    g2.drawRoundRect(1, 3, 14, 12, 3, 3);
                    g2.drawLine(1, 7, 15, 7);
                    g2.drawLine(5, 1, 5, 4);
                    g2.drawLine(11, 1, 11, 4);
                    g2.fillRect(4, 10, 2, 2);
                    g2.fillRect(8, 10, 2, 2);
                }
                default -> {
                    g2.drawLine(1, 3, 1, 14);
                    g2.drawLine(1, 11, 15, 11);
                    g2.drawLine(15, 8, 15, 14);
                    g2.drawRoundRect(3, 6, 4, 3, 2, 2);
                    g2.drawLine(8, 8, 15, 8);
                }
            }
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return S;
        }

        @Override
        public int getIconHeight() {
            return S;
        }
    }

    private void styleNavButton(JButton btn) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(TEXT_LIGHT);
        btn.setBackground(BTN_IDLE);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(true);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 12));
        btn.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btn.setIconTextGap(12);

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (btn != activeButton) {
                    btn.setBackground(BTN_HOVER);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (btn != activeButton) {
                    btn.setBackground(BTN_IDLE);
                }
            }
        });
    }

    private void setActiveButton(JButton selected) {
        activeButton = selected;
        for (JButton btn : new JButton[]{jButton1, jButton2, jButton3}) {
            boolean isActive = (btn == selected);
            btn.setBackground(isActive ? BTN_ACTIVE : BTN_IDLE);
            btn.setForeground(isActive ? ACCENT_YELLOW : TEXT_LIGHT);
            btn.setBorder(isActive
                ? BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 4, 0, 0, ACCENT_YELLOW),
                    BorderFactory.createEmptyBorder(0, 12, 0, 12))
                : BorderFactory.createEmptyBorder(0, 16, 0, 12));
        }
    }

    public void showPanel(javax.swing.JPanel panel) {
        contentPanel.removeAll();
        contentPanel.setLayout(new java.awt.BorderLayout());
        contentPanel.add(panel, java.awt.BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
        refreshArrivalsBadge();
        showDataProblems();
    }

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        setActiveButton(jButton1);
        showPanel(new DashboardPanel(this));
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        setActiveButton(jButton2);
        showPanel(new roomManagementPanel(this));
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        setActiveButton(jButton3);
        showPanel(new reservationManagementPanel(this));
    }//GEN-LAST:event_jButton3ActionPerformed

    public static void main(String args[]) {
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

        java.awt.EventQueue.invokeLater(() -> new MainFrame().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel contentPanel;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    // End of variables declaration//GEN-END:variables
}
