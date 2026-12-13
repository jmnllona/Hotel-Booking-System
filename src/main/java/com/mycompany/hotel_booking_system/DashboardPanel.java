/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package com.mycompany.hotel_booking_system;

import com.mycompany.hotel_booking_system.Service.ReservationService;
import com.mycompany.hotel_booking_system.Service.RoomService;
import com.mycompany.hotel_booking_system.models.Reservation;
import com.mycompany.hotel_booking_system.models.Room;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.text.DecimalFormat;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 *
 * @author jeral
 */
public class DashboardPanel extends javax.swing.JPanel {

    private static final Color CONTENT_BG = new Color(24, 29, 54);
    private static final Color CARD_BG = new Color(40, 47, 82);   // a bit lighter than the page so cards stand out
    private static final Color CARD_BORDER = new Color(58, 67, 110);
    private static final Color SUBTLE_LINE = new Color(76, 87, 136);
    private static final Color SOFT_TEAL = new Color(134, 206, 196);
    private static final Color WARM_GOLD = new Color(234, 197, 94);
    private static final Color TEXT_LIGHT = new Color(241, 245, 249);
    private static final Color TEXT_MUTED = new Color(172, 182, 208);
    private static final DecimalFormat PESO = new DecimalFormat("#,##0.00");

    private MainFrame parent;
    private RoomService roomService;
    private ReservationService reservationService;

    /**
     * Creates new form DashboardPanell
     */
    public DashboardPanel(MainFrame parent) {
        initComponents();
        this.parent = parent;
        jLabel3.setText("Total Checked-In");
        jLabel4.setText("Total Check-Outs");
        applyTheme();
        refreshDashboard();
    }

    // ---- labels created in code (the designer ones are reused where they fit) ----
    private final JLabel lblDate = new JLabel();
    private final JLabel lblOccupiedTitle = new JLabel("Booked Tonight");
    private final JLabel lblOccupied = new JLabel("0");
    private final JLabel lblTodayResTitle = new JLabel("Reservations Today");
    private final JLabel lblTodayRes = new JLabel("0");
    private final JLabel lblRevenueNote = new JLabel(" ");
    private final JLabel lblArrivals = new JLabel("0");
    private final JLabel lblDepartures = new JLabel("0");
    private final JLabel lblInHouse = new JLabel("0");
    private final javax.swing.table.DefaultTableModel upcomingModel = new javax.swing.table.DefaultTableModel(
            new Object[]{"Guest", "Room", "Check-In", "Check-Out", "Nights", "Status", "Action"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final javax.swing.JTable upcomingTable = new javax.swing.JTable(upcomingModel);
    private final JLabel lblUpcomingEmpty = new JLabel("No upcoming reservations.", SwingConstants.CENTER);
    private final JPanel upcomingBody = new JPanel(new java.awt.CardLayout());
    // reservation behind each row of the upcoming table (same order)
    private final java.util.List<Reservation> upcomingRows = new java.util.ArrayList<>();
    private static final int ACTION_COL = 6;

    private static final Color ROW_EVEN = new Color(36, 42, 74);
    private static final Color ROW_ODD = new Color(43, 50, 86);
    private static final Color HEADER_BG = new Color(19, 23, 44);
    private static final Color SOFT_BLUE = new Color(125, 175, 245);
    private static final Color SOFT_GREEN = new Color(134, 239, 172);
    // one colour per meaning, reused in the Today dots
    private static final Color C_ROOMS = new Color(203, 213, 225);       // neutral: all rooms
    private static final Color C_FREE = new Color(74, 222, 128);         // green: free
    private static final Color C_OCCUPIED = new Color(96, 165, 250);     // blue: occupied / in house
    private static final Color C_BOOKINGS = new Color(234, 197, 94);     // gold: bookings / arrivals

    private void applyTheme() {
        setBackground(CONTENT_BG);
        removeAll();
        setLayout(new GridBagLayout());

        // ---------- header: title + today's date ----------
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel heading = new JLabel("Dashboard Overview");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 22));
        heading.setForeground(TEXT_LIGHT);
        lblDate.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblDate.setForeground(TEXT_MUTED);
        lblDate.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 16));
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.add(heading);
        titles.add(Box.createVerticalStrut(2));
        titles.add(lblDate);
        header.add(titles, BorderLayout.WEST);
        header.add(buildPeriodPicker(), BorderLayout.EAST);

        // ---------- row 1: four stat cards ----------
        jLabel1.setText("Total Rooms");
        jLabel7.setText("Available Rooms");
        jLabel5.setText("Total Reservations");
        JPanel occupiedCard = new JPanel();
        styleCenteredStatCard(jPanel1, jLabel1, lblRoomCount, new Color(148, 163, 184), C_ROOMS, 28);
        styleCenteredStatCard(jPanel7, jLabel7, lblAvailableRooms, C_FREE, C_FREE, 28);
        styleCenteredStatCard(occupiedCard, lblOccupiedTitle, lblOccupied, C_OCCUPIED, C_OCCUPIED, 28);
        // all-time total is neutral, like Total Rooms
        styleCenteredStatCard(jPanel6, jLabel5, lblReservationsCount, new Color(148, 163, 184), C_ROOMS, 28);

        JPanel statRow = new JPanel(new GridLayout(1, 4, 14, 0));
        statRow.setOpaque(false);
        statRow.add(jPanel1);
        statRow.add(jPanel7);
        statRow.add(occupiedCard);
        statRow.add(jPanel6);

        // ---------- row 2: revenue (wide) + today's activity ----------
        jLabel8.setText("Total Revenue");
        styleCenteredStatCard(jPanel9, jLabel8, lblTotalRevenue, WARM_GOLD, WARM_GOLD, 32);
        lblRevenueNote.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblRevenueNote.setForeground(TEXT_MUTED);
        lblRevenueNote.setAlignmentX(CENTER_ALIGNMENT);
        jPanel9.add(Box.createVerticalStrut(4), jPanel9.getComponentCount() - 1);
        jPanel9.add(lblRevenueNote, jPanel9.getComponentCount() - 1);

        JPanel today = new JPanel(new BorderLayout(0, 10));
        today.setBackground(CARD_BG);
        today.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(2, 0, 0, 0, SUBTLE_LINE),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(CARD_BORDER),
                        BorderFactory.createEmptyBorder(14, 20, 14, 20))));
        JLabel todayTitle = sectionTitle("Today");
        today.add(todayTitle, BorderLayout.NORTH);
        JPanel todayRows = new JPanel(new GridLayout(3, 1, 0, 6));
        todayRows.setOpaque(false);
        todayRows.add(todayRow("Arrivals", lblArrivals, C_BOOKINGS));
        todayRows.add(todayRow("Departures", lblDepartures, C_FREE));
        todayRows.add(todayRow("Guests checked in", lblInHouse, C_OCCUPIED));
        today.add(todayRows, BorderLayout.CENTER);

        JPanel midRow = new JPanel(new GridBagLayout());
        midRow.setOpaque(false);
        GridBagConstraints m = new GridBagConstraints();
        m.fill = GridBagConstraints.BOTH;
        m.weighty = 1.0;
        m.gridx = 0;
        m.weightx = 2.0;
        m.insets = new Insets(0, 0, 0, 14);
        midRow.add(jPanel9, m);
        m.gridx = 1;
        m.weightx = 1.0;
        m.insets = new Insets(0, 0, 0, 0);
        midRow.add(today, m);
        // both cards get the same base width so weightx splits ~2:1
        jPanel9.setPreferredSize(new Dimension(10, 150));
        today.setPreferredSize(new Dimension(10, 150));

        // ---------- row 3: upcoming reservations (fills the rest) ----------
        JPanel upcoming = new JPanel(new BorderLayout(0, 10));
        upcoming.setBackground(CARD_BG);
        upcoming.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CARD_BORDER),
                BorderFactory.createEmptyBorder(14, 20, 16, 20)));
        upcoming.add(sectionTitle("Upcoming Reservations"), BorderLayout.NORTH);
        styleUpcomingTable();
        installActionClicks();
        javax.swing.JScrollPane sp = new javax.swing.JScrollPane(upcomingTable);
        sp.setBorder(BorderFactory.createLineBorder(CARD_BORDER));
        sp.getViewport().setBackground(CARD_BG);
        JPanel corner = new JPanel();
        corner.setBackground(HEADER_BG);
        sp.setCorner(javax.swing.JScrollPane.UPPER_RIGHT_CORNER, corner);
        lblUpcomingEmpty.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblUpcomingEmpty.setForeground(TEXT_MUTED);
        upcomingBody.setOpaque(false);
        upcomingBody.add(sp, "table");
        upcomingBody.add(buildEmptyState(), "empty");
        upcoming.add(upcomingBody, BorderLayout.CENTER);

        // ---------- stack everything ----------
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1.0;
        g.fill = GridBagConstraints.HORIZONTAL;

        g.gridy = 0;
        g.insets = new Insets(18, 20, 14, 20);
        add(header, g);

        g.gridy = 1;
        g.insets = new Insets(0, 20, 14, 20);
        statRow.setPreferredSize(new Dimension(10, 112));
        add(statRow, g);

        g.gridy = 2;
        add(midRow, g);

        g.gridy = 3;
        g.weighty = 1.0;
        g.fill = GridBagConstraints.BOTH;
        g.insets = new Insets(0, 20, 20, 20);
        upcoming.setPreferredSize(new Dimension(10, 200));
        add(upcoming, g);

        revalidate();
        repaint();
    }

    private void styleCenteredStatCard(JPanel card, JLabel title, JLabel value,
            Color topLine, Color valueColor, int valueSize) {
        card.removeAll();
        card.setBackground(CARD_BG);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(2, 0, 0, 0, topLine),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(CARD_BORDER),
                        BorderFactory.createEmptyBorder(14, 16, 14, 16))));

        title.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        title.setForeground(TEXT_MUTED);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        title.setAlignmentX(CENTER_ALIGNMENT);
        title.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 6));   // slack so text never clips

        value.setFont(new Font("Segoe UI", Font.BOLD, valueSize));
        value.setForeground(valueColor);
        value.setHorizontalAlignment(SwingConstants.CENTER);
        value.setAlignmentX(CENTER_ALIGNMENT);

        card.add(Box.createVerticalGlue());
        card.add(title);
        card.add(Box.createVerticalStrut(6));
        card.add(value);
        card.add(Box.createVerticalGlue());
    }

    private JLabel sectionTitle(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 15));
        l.setForeground(TEXT_LIGHT);
        return l;
    }

    // ---------- revenue with a period picker ----------
    private static final String REV_ALL = "All Time";
    private static final String REV_TODAY = "Today";
    private static final String REV_WEEK = "This Week";
    private static final String REV_MONTH = "This Month";
    private static final String REV_YEAR = "This Year";
    private final javax.swing.JComboBox<String> cmbRevPeriod
            = new javax.swing.JComboBox<>(new String[]{REV_TODAY, REV_WEEK, REV_MONTH, REV_YEAR, REV_ALL});
    private List<Reservation> lastReservations = java.util.Collections.emptyList();
    private long lastMaintenance = 0;

    // one picker for the whole page: drives both Revenue and Reservations
    private JPanel buildPeriodPicker() {
        com.mycompany.hotel_booking_system.utils.DarkInputs.styleComboBox(cmbRevPeriod, null);
        cmbRevPeriod.setPreferredSize(new Dimension(140, 32));
        cmbRevPeriod.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        cmbRevPeriod.setToolTipText("Period for Revenue and Reservations");
        cmbRevPeriod.addActionListener(e -> {
            updateRevenue();
            updateReservationsCount();
        });

        JLabel lbl = new JLabel("Showing");
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lbl.setForeground(TEXT_MUTED);
        lbl.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));

        JPanel row = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 0, 0));
        row.setOpaque(false);
        row.add(lbl);
        row.add(cmbRevPeriod);
        JPanel wrap = new JPanel(new GridBagLayout());   // vertically centred next to the title
        wrap.setOpaque(false);
        wrap.add(row);
        return wrap;
    }

    // first and last day (inclusive) of the chosen period; null = all time
    private java.time.LocalDate[] revenueRange(java.time.LocalDate today) {
        return rangeFor(String.valueOf(cmbRevPeriod.getSelectedItem()), today);
    }

    private static java.time.LocalDate[] rangeFor(String period, java.time.LocalDate today) {
        switch (period) {
            case REV_TODAY:
                return new java.time.LocalDate[]{today, today};
            case REV_WEEK: {
                java.time.LocalDate mon = today.with(java.time.DayOfWeek.MONDAY);
                return new java.time.LocalDate[]{mon, mon.plusDays(6)};
            }
            case REV_MONTH:
                return new java.time.LocalDate[]{today.withDayOfMonth(1), today.withDayOfMonth(today.lengthOfMonth())};
            case REV_YEAR:
                return new java.time.LocalDate[]{today.withDayOfYear(1), today.withDayOfYear(today.lengthOfYear())};
            default:
                return null;
        }
    }

    // every booking (any status) whose stay falls at least partly in the period
    private void updateReservationsCount() {
        String period = String.valueOf(cmbRevPeriod.getSelectedItem());
        java.time.LocalDate[] range = rangeFor(period, java.time.LocalDate.now());
        long count = lastReservations.stream()
                .filter(r -> {
                    if (range == null) {
                        return true;
                    }
                    java.time.LocalDate in = parse(r.getCheckIn());
                    java.time.LocalDate out = parse(r.getCheckOut());
                    return in != null && out != null && !in.isAfter(range[1]) && !out.isBefore(range[0]);
                })
                .count();
        jLabel5.setText(REV_ALL.equals(period) ? "Total Reservations" : "Reservations \u00B7 " + period);
        lblReservationsCount.setText(String.valueOf(count));
    }

    // revenue = paid bookings (Confirmed, Checked-In, Completed) whose stay falls (at least partly) in the period
    private void updateRevenue() {
        java.time.LocalDate today = java.time.LocalDate.now();
        java.time.LocalDate[] range = revenueRange(today);
        String period = String.valueOf(cmbRevPeriod.getSelectedItem());

        double total = 0;
        double collected = 0;
        double unpaid = 0;
        int bookings = 0;
        for (Reservation r : lastReservations) {
            String s = r.getStatus() == null ? "" : r.getStatus().trim().toLowerCase();
            if (s.equals("cancelled") || s.equals("canceled")) {
                continue;
            }
            if (range != null) {
                java.time.LocalDate in = parse(r.getCheckIn());
                java.time.LocalDate out = parse(r.getCheckOut());
                if (in == null || out == null || in.isAfter(range[1]) || out.isBefore(range[0])) {
                    continue;
                }
            }
            if (s.equals("pending")) {   // not paid yet: not revenue
                unpaid += r.getTotalPrice();
                continue;
            }
            total += r.getTotalPrice();
            bookings++;
            if (s.equals("completed")) {
                collected += r.getTotalPrice();
            }
        }

        jLabel8.setText(REV_ALL.equals(period) ? "Total Revenue" : "Revenue · " + period);
        lblTotalRevenue.setText("₱" + PESO.format(total));
        lblRevenueNote.setText(bookings + (bookings == 1 ? " paid booking" : " paid bookings")
                + "   ·   ₱" + PESO.format(collected) + " from completed stays"
                + (unpaid > 0 ? "   ·   ₱" + PESO.format(unpaid) + " awaiting payment" : ""));
    }

    // shown instead of the table when nothing is coming up
    private JPanel buildEmptyState() {
        JPanel box = new JPanel();
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));

        JLabel icon = new JLabel(new CalendarIcon(new Color(96, 108, 150)));
        icon.setAlignmentX(CENTER_ALIGNMENT);

        lblUpcomingEmpty.setText("No upcoming reservations");
        lblUpcomingEmpty.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 15));
        lblUpcomingEmpty.setForeground(TEXT_LIGHT);
        lblUpcomingEmpty.setAlignmentX(CENTER_ALIGNMENT);
        lblUpcomingEmpty.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 6));

        JLabel hint = new JLabel("New bookings will show up here.");
        hint.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        hint.setForeground(TEXT_MUTED);
        hint.setAlignmentX(CENTER_ALIGNMENT);
        hint.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 6));

        javax.swing.JButton add = new javax.swing.JButton("+ New Reservation");
        add.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        add.setFont(new Font("Segoe UI", Font.BOLD, 13));
        add.setForeground(WARM_GOLD);
        add.setContentAreaFilled(false);
        add.setFocusPainted(false);
        add.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        add.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        add.setAlignmentX(CENTER_ALIGNMENT);
        add.addActionListener(e -> parent.showPanel(
                new com.mycompany.hotel_booking_system.reservation_panels.reservationFormPanel(parent)));

        box.add(Box.createVerticalGlue());
        box.add(icon);
        box.add(Box.createVerticalStrut(12));
        box.add(lblUpcomingEmpty);
        box.add(Box.createVerticalStrut(4));
        box.add(hint);
        box.add(Box.createVerticalStrut(10));
        box.add(add);
        box.add(Box.createVerticalGlue());
        return box;
    }

    /** Simple outlined calendar, drawn in code. */
    private static final class CalendarIcon implements javax.swing.Icon {

        private final Color color;

        CalendarIcon(Color color) {
            this.color = color;
        }

        @Override
        public void paintIcon(java.awt.Component c, java.awt.Graphics g, int x, int y) {
            java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
            g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new java.awt.BasicStroke(2.5f, java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
            g2.drawRoundRect(x + 4, y + 8, 40, 36, 8, 8);     // body
            g2.drawLine(x + 4, y + 18, x + 44, y + 18);       // top band
            g2.drawLine(x + 15, y + 3, x + 15, y + 12);       // rings
            g2.drawLine(x + 33, y + 3, x + 33, y + 12);
            for (int row = 0; row < 2; row++) {              // day dots
                for (int col = 0; col < 3; col++) {
                    g2.fillOval(x + 13 + col * 10, y + 25 + row * 9, 4, 4);
                }
            }
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return 48;
        }

        @Override
        public int getIconHeight() {
            return 48;
        }
    }

    private JPanel todayRow(String title, JLabel value, Color dot) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        JLabel t = new JLabel(title);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.setForeground(TEXT_MUTED);
        t.setIcon(dotIcon(dot));
        t.setIconTextGap(8);
        t.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 6));
        value.setFont(new Font("Segoe UI", Font.BOLD, 16));
        value.setForeground(TEXT_LIGHT);
        row.add(t, BorderLayout.WEST);
        row.add(value, BorderLayout.EAST);
        return row;
    }

    private static javax.swing.Icon dotIcon(Color color) {
        return new javax.swing.Icon() {
            @Override
            public void paintIcon(java.awt.Component c, java.awt.Graphics g, int x, int y) {
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.fillOval(x, y + 1, 8, 8);
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return 8;
            }

            @Override
            public int getIconHeight() {
                return 10;
            }
        };
    }

    private void styleUpcomingTable() {
        upcomingTable.setRowHeight(30);
        upcomingTable.setShowVerticalLines(false);
        upcomingTable.setShowHorizontalLines(false);
        upcomingTable.setIntercellSpacing(new Dimension(0, 0));
        upcomingTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        upcomingTable.setBackground(ROW_EVEN);
        upcomingTable.setForeground(TEXT_LIGHT);
        upcomingTable.setRowSelectionAllowed(false);
        upcomingTable.setFocusable(false);
        upcomingTable.getTableHeader().setReorderingAllowed(false);
        upcomingTable.getTableHeader().setPreferredSize(new Dimension(10, 32));
        upcomingTable.getTableHeader().setDefaultRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(javax.swing.JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                l.setOpaque(true);
                l.setBackground(HEADER_BG);
                l.setForeground(TEXT_MUTED);
                l.setFont(new Font("Segoe UI", Font.BOLD, 12));
                l.setHorizontalAlignment(col == 0 ? SwingConstants.LEFT : SwingConstants.CENTER);
                l.setBorder(BorderFactory.createEmptyBorder(0, col == 0 ? 14 : 6, 0, 6));
                return l;
            }
        });
        upcomingTable.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(javax.swing.JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, false, false, row, col);
                l.setBackground(row % 2 == 0 ? ROW_EVEN : ROW_ODD);
                l.setForeground(TEXT_LIGHT);
                l.setIcon(null);
                l.setHorizontalAlignment(col == 0 ? SwingConstants.LEFT : SwingConstants.CENTER);
                l.setBorder(BorderFactory.createEmptyBorder(0, col == 0 ? 14 : 6, 0, 6));
                if (col == 3 && String.valueOf(v).startsWith("Overdue")) {
                    l.setForeground(new Color(248, 113, 113));
                    l.setFont(l.getFont().deriveFont(Font.BOLD));
                }
                if (col == 2 && "Today".equals(v)) {
                    l.setForeground(WARM_GOLD);
                    l.setFont(l.getFont().deriveFont(Font.BOLD));
                }
                if (col == ACTION_COL) {
                    return actionCell(String.valueOf(v), row);
                }
                if (col == 5) {
                    l.setIcon(dotIcon(statusColor(String.valueOf(v))));
                    l.setIconTextGap(6);
                }
                return l;
            }
        });
    }

    // ---------- check-in / check-out / cancel straight from the dashboard ----------
    private static final String CHECK_IN = "Check In";
    private static final String CHECK_OUT = "Check Out";
    private static final String CANCEL = "Cancel";
    private static final String PAID = "Paid";
    private static final Color PAID_BG = new Color(37, 99, 235);
    private static final Color CHECK_IN_BG = new Color(22, 163, 74);
    private static final Color CHECK_OUT_BG = new Color(54, 63, 102);
    private static final Color CANCEL_BG = new Color(185, 28, 28);
    private static final Font PILL_FONT = new Font("Segoe UI", Font.BOLD, 12);
    private static final int PILL_H = 22;
    private static final int PILL_GAP = 8;

    // Pending: Paid or Cancel.  Confirmed (paid): Check In once the day has come, or Cancel.
    // Checked-In: Check Out.
    // Several actions are stored in one cell, separated by "|".
    private static String actionFor(Reservation r, java.time.LocalDate today) {
        String s = r.getStatus() == null ? "" : r.getStatus().trim().toLowerCase();
        java.time.LocalDate outDate = parse(r.getCheckOut());
        boolean overdue = outDate != null && outDate.isBefore(today);
        if (overdue && (s.equals("pending") || s.equals("confirmed"))) {
            return CANCEL;   // no-show: the stay is over, so only cancelling makes sense
        }
        if (s.equals("pending")) {
            return PAID + "|" + CANCEL;
        }
        if (s.equals("confirmed")) {
            java.time.LocalDate in = parse(r.getCheckIn());
            return (in != null && !in.isAfter(today)) ? CHECK_IN + "|" + CANCEL : CANCEL;
        }
        if (isCheckedIn(r)) {
            return CHECK_OUT;
        }
        return "";
    }

    private static String[] actionsIn(Object cellValue) {
        String v = String.valueOf(cellValue);
        return v.isEmpty() ? new String[0] : v.split("\\|");
    }

    private static Color pillColor(String action) {
        switch (action) {
            case CHECK_IN:
                return CHECK_IN_BG;
            case PAID:
                return PAID_BG;
            case CANCEL:
                return CANCEL_BG;
            default:
                return CHECK_OUT_BG;
        }
    }

    // where each button sits inside a cell of the given size (centered, side by side)
    private static java.awt.Rectangle[] pillBounds(java.awt.FontMetrics fm, String[] actions, int width, int height) {
        java.awt.Rectangle[] out = new java.awt.Rectangle[actions.length];
        int total = 0;
        for (String a : actions) {
            total += fm.stringWidth(a) + 24;
        }
        total += PILL_GAP * Math.max(0, actions.length - 1);
        int x = (width - total) / 2;
        int y = (height - PILL_H) / 2;
        for (int i = 0; i < actions.length; i++) {
            int w = fm.stringWidth(actions[i]) + 24;
            out[i] = new java.awt.Rectangle(x, y, w, PILL_H);
            x += w + PILL_GAP;
        }
        return out;
    }

    private final PillCell actionCell = new PillCell();

    private java.awt.Component actionCell(String value, int row) {
        actionCell.actions = actionsIn(value);
        actionCell.setBackground(row % 2 == 0 ? ROW_EVEN : ROW_ODD);
        return actionCell;
    }

    // which button (if any) is under the mouse
    private String actionAt(java.awt.Point p) {
        int row = upcomingTable.rowAtPoint(p);
        int col = upcomingTable.columnAtPoint(p);
        if (row < 0 || col != ACTION_COL || row >= upcomingRows.size()) {
            return null;
        }
        String[] actions = actionsIn(upcomingModel.getValueAt(row, ACTION_COL));
        java.awt.Rectangle cell = upcomingTable.getCellRect(row, col, false);
        java.awt.Rectangle[] pills = pillBounds(upcomingTable.getFontMetrics(PILL_FONT), actions, cell.width, cell.height);
        for (int i = 0; i < actions.length; i++) {
            if (pills[i].contains(p.x - cell.x, p.y - cell.y)) {
                return actions[i];
            }
        }
        return null;
    }

    private void installActionClicks() {
        upcomingTable.getColumnModel().getColumn(ACTION_COL).setPreferredWidth(170);
        upcomingTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                String action = actionAt(e.getPoint());
                if (action != null) {
                    runAction(upcomingRows.get(upcomingTable.rowAtPoint(e.getPoint())), action);
                }
            }
        });
        // hand cursor only over a real button
        upcomingTable.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            @Override
            public void mouseMoved(java.awt.event.MouseEvent e) {
                upcomingTable.setCursor(java.awt.Cursor.getPredefinedCursor(
                        actionAt(e.getPoint()) != null ? java.awt.Cursor.HAND_CURSOR : java.awt.Cursor.DEFAULT_CURSOR));
            }
        });
    }

    private void runAction(Reservation r, String action) {
        String who = r.getCustomerName() + " (Room " + r.getRoomId() + ")";
        String question;
        String title;
        String newStatus;
        String done;
        int icon = javax.swing.JOptionPane.QUESTION_MESSAGE;
        switch (action) {
            case CHECK_IN:
                question = "Check in " + who + "?";
                title = "Confirm Check-In";
                newStatus = "Checked-In";
                done = "Checked in ";
                break;
            case PAID:
                question = "Mark the reservation for " + who + " as paid?\nIt becomes Confirmed and can be checked in on its check-in day.";
                title = "Confirm Payment";
                newStatus = "Confirmed";
                done = "Payment recorded for ";
                break;
            case CHECK_OUT:
                question = "Check out " + who + "?";
                title = "Confirm Check-Out";
                newStatus = "Completed";
                done = "Checked out ";
                break;
            default:
                question = "Cancel the reservation for " + who + "?\nThis frees the room and can't be undone.";
                title = "Cancel Reservation";
                newStatus = "Cancelled";
                done = "Cancelled reservation for ";
                icon = javax.swing.JOptionPane.WARNING_MESSAGE;
        }
        int choice = javax.swing.JOptionPane.showConfirmDialog(this, question, title,
                javax.swing.JOptionPane.YES_NO_OPTION, icon);
        if (choice != javax.swing.JOptionPane.YES_OPTION) {
            return;
        }
        r.setStatus(newStatus);
        if (!reservationService.updateReservation(r)) {
            com.mycompany.hotel_booking_system.utils.Toast.show(this,
                    "Couldn't save: check that data/reservations.json isn't open or read-only.", "Red");
            refreshDashboard();
            return;
        }
        com.mycompany.hotel_booking_system.utils.Toast.show(this, done + r.getCustomerName(), "Green");
        // reload the page so the cards, badge and sidebar numbers all update
        parent.showPanel(new DashboardPanel(parent));
    }

    /** Table cell that draws one or more small rounded buttons. */
    private static final class PillCell extends JLabel {

        String[] actions = new String[0];

        PillCell() {
            setOpaque(true);
            setFont(PILL_FONT);
        }

        @Override
        protected void paintComponent(java.awt.Graphics g) {
            java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
            g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(java.awt.RenderingHints.KEY_TEXT_ANTIALIASING, java.awt.RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setFont(PILL_FONT);
            java.awt.FontMetrics fm = g2.getFontMetrics();
            java.awt.Rectangle[] pills = pillBounds(fm, actions, getWidth(), getHeight());
            for (int i = 0; i < actions.length; i++) {
                java.awt.Rectangle b = pills[i];
                g2.setColor(pillColor(actions[i]));
                g2.fillRoundRect(b.x, b.y, b.width, b.height, 10, 10);
                g2.setColor(Color.WHITE);
                g2.drawString(actions[i], b.x + 12, b.y + (b.height - fm.getHeight()) / 2 + fm.getAscent());
            }
            g2.dispose();
        }
    }

    private static Color statusColor(String status) {
        switch (status.toLowerCase()) {
            case "confirmed":
                return SOFT_GREEN;
            case "checked-in":
            case "checked in":
                return new Color(56, 189, 248);
            default:
                return new Color(250, 204, 21);   // pending
        }
    }

    // ---------- data ----------
    private static boolean isClosed(Reservation r) {
        String s = r.getStatus() == null ? "" : r.getStatus().trim().toLowerCase();
        return s.equals("cancelled") || s.equals("canceled") || s.equals("completed");
    }

    private static boolean isCheckedIn(Reservation r) {
        String s = r.getStatus() == null ? "" : r.getStatus().trim().toLowerCase();
        return s.equals("checked-in") || s.equals("checked in");
    }

    private static java.time.LocalDate parse(String d) {
        try {
            return java.time.LocalDate.parse(d);
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static final java.time.format.DateTimeFormatter SHORT
            = java.time.format.DateTimeFormatter.ofPattern("MMM d");

    private static String friendly(java.time.LocalDate d, java.time.LocalDate today) {
        if (d.equals(today)) {
            return "Today";
        }
        if (d.equals(today.plusDays(1))) {
            return "Tomorrow";
        }
        return d.format(SHORT);
    }

    public final void refreshDashboard() {
        this.roomService = new RoomService("data/rooms.json");
        this.reservationService = new ReservationService("data/reservations.json");
        java.time.LocalDate today = java.time.LocalDate.now();

        lblDate.setText(today.format(java.time.format.DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy")));

        List<Room> rooms = roomService.getAllRooms();
        List<Reservation> reservations = reservationService.getAllReservations();

        // rooms someone is staying in tonight (or already checked into)
        java.util.Set<Integer> occupiedIds = new java.util.HashSet<>();
        for (Reservation r : reservations) {
            if (isClosed(r)) {
                continue;
            }
            java.time.LocalDate in = parse(r.getCheckIn());
            java.time.LocalDate out = parse(r.getCheckOut());
            boolean staysTonight = in != null && out != null
                    && !in.isAfter(today) && out.isAfter(today);
            if (staysTonight || isCheckedIn(r)) {
                occupiedIds.add(r.getRoomId());
            }
        }

        long maintenance = rooms.stream()
                .filter(room -> "Maintenance".equalsIgnoreCase(
                        room.getStatus() == null ? "" : room.getStatus().trim()))
                .count();
        long occupied = rooms.stream().filter(room -> occupiedIds.contains(room.getRoomId())).count();
        long available = Math.max(0, rooms.size() - maintenance - occupied);

        // cancelled bookings never brought in money
        double revenue = reservations.stream()
                .filter(r -> {
                    String s = r.getStatus() == null ? "" : r.getStatus().trim().toLowerCase();
                    return !s.equals("cancelled") && !s.equals("canceled");
                })
                .mapToDouble(Reservation::getTotalPrice).sum();
        double collected = reservations.stream()
                .filter(r -> "completed".equalsIgnoreCase(r.getStatus()))
                .mapToDouble(Reservation::getTotalPrice).sum();

        long arrivals = reservations.stream()
                .filter(r -> !isClosed(r) && !isCheckedIn(r) && today.equals(parse(r.getCheckIn())))
                .count();
        long departures = reservations.stream()
                .filter(r -> !isClosed(r) && today.equals(parse(r.getCheckOut())))
                .count();
        long inHouse = reservations.stream().filter(DashboardPanel::isCheckedIn).count();

        lblRoomCount.setText(String.valueOf(rooms.size()));
        lblAvailableRooms.setText(String.valueOf(available));
        lblOccupied.setText(String.valueOf(occupied));
        lastReservations = reservations;   // needed by the period pickers
        updateReservationsCount();
        // bookings whose stay touches today (arriving, staying or leaving), cancelled ones left out
        long todayRes = reservations.stream()
                .filter(r -> !"cancelled".equalsIgnoreCase(r.getStatus() == null ? "" : r.getStatus().trim()))
                .filter(r -> {
                    java.time.LocalDate in = parse(r.getCheckIn());
                    java.time.LocalDate out = parse(r.getCheckOut());
                    return in != null && out != null && !in.isAfter(today) && !out.isBefore(today);
                })
                .count();
        lblTodayRes.setText(String.valueOf(todayRes));
        lastReservations = reservations;
        lastMaintenance = maintenance;
        updateRevenue();
        lblArrivals.setText(String.valueOf(arrivals));
        lblDepartures.setText(String.valueOf(departures));
        lblInHouse.setText(String.valueOf(inHouse));
        // keep the old designer labels in sync (not shown any more)
        lblTotalCheckInsToday.setText(String.valueOf(inHouse));
        lblTotalCheckOutsToday.setText(String.valueOf(departures));

        // upcoming = not finished, not yet checked out, soonest first
        java.util.Map<Integer, Room> roomById = new java.util.HashMap<>();
        for (Room room : rooms) {
            roomById.put(room.getRoomId(), room);
        }
        List<Reservation> upcoming = reservations.stream()
                .filter(r -> !isClosed(r))
                // overdue ones (check-out already passed) stay listed so they can still be handled
                .sorted(java.util.Comparator.comparing(
                        (Reservation r) -> parse(r.getCheckIn()),
                        java.util.Comparator.nullsLast(java.util.Comparator.naturalOrder())))
                .toList();

        upcomingModel.setRowCount(0);
        upcomingRows.clear();
        for (Reservation r : upcoming) {
            upcomingRows.add(r);
            java.time.LocalDate in = parse(r.getCheckIn());
            java.time.LocalDate out = parse(r.getCheckOut());
            Room room = roomById.get(r.getRoomId());
            String roomText = r.getRoomId() + (room != null ? "  ·  " + room.getRoomType() : "");
            long nights = (in != null && out != null) ? java.time.temporal.ChronoUnit.DAYS.between(in, out) : 0;
            upcomingModel.addRow(new Object[]{
                r.getCustomerName(),
                roomText,
                in != null ? friendly(in, today) : r.getCheckIn(),
                out != null ? (out.isBefore(today) ? "Overdue \u00B7 " + out.format(SHORT) : friendly(out, today)) : r.getCheckOut(),
                nights,
                r.getStatus(),
                actionFor(r, today)
            });
        }
        ((java.awt.CardLayout) upcomingBody.getLayout()).show(upcomingBody, upcoming.isEmpty() ? "empty" : "table");
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel5 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        lblTotalCheckInsToday = new javax.swing.JLabel();
        jPanel9 = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        lblTotalRevenue = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        lblReservationsCount = new javax.swing.JLabel();
        jPanel10 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        lblTotalCheckOutsToday = new javax.swing.JLabel();
        jPanel7 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        lblAvailableRooms = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        lblRoomCount = new javax.swing.JLabel();

        setBackground(new java.awt.Color(30, 36, 66));

        jPanel5.setBackground(new java.awt.Color(30, 36, 66));
        jPanel5.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(153, 153, 153)));

        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setText("Total Check-Ins Today");

        lblTotalCheckInsToday.setBackground(new java.awt.Color(255, 204, 204));
        lblTotalCheckInsToday.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblTotalCheckInsToday.setForeground(new java.awt.Color(255, 255, 255));
        lblTotalCheckInsToday.setText("0");

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblTotalCheckInsToday)
                .addGap(25, 25, 25))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel3)
                    .addComponent(lblTotalCheckInsToday, javax.swing.GroupLayout.PREFERRED_SIZE, 19, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel9.setBackground(new java.awt.Color(255, 255, 255));
        jPanel9.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(153, 153, 153)));
        jPanel9.setForeground(new java.awt.Color(255, 255, 255));

        jLabel8.setForeground(new java.awt.Color(51, 102, 0));
        jLabel8.setText("Total Revenue");

        lblTotalRevenue.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblTotalRevenue.setForeground(new java.awt.Color(0, 102, 0));
        lblTotalRevenue.setText("0");

        javax.swing.GroupLayout jPanel9Layout = new javax.swing.GroupLayout(jPanel9);
        jPanel9.setLayout(jPanel9Layout);
        jPanel9Layout.setHorizontalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel9Layout.createSequentialGroup()
                        .addGap(24, 24, 24)
                        .addComponent(jLabel8))
                    .addGroup(jPanel9Layout.createSequentialGroup()
                        .addGap(46, 46, 46)
                        .addComponent(lblTotalRevenue)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel9Layout.setVerticalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel8)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblTotalRevenue)
                .addContainerGap(21, Short.MAX_VALUE))
        );

        jPanel6.setBackground(new java.awt.Color(255, 255, 255));
        jPanel6.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(153, 153, 153)));
        jPanel6.setForeground(new java.awt.Color(255, 255, 255));

        jLabel5.setForeground(new java.awt.Color(0, 102, 0));
        jLabel5.setText("Total Reservations");

        lblReservationsCount.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblReservationsCount.setForeground(new java.awt.Color(0, 102, 51));
        lblReservationsCount.setText("0");

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel6Layout.createSequentialGroup()
                .addContainerGap(21, Short.MAX_VALUE)
                .addComponent(jLabel5)
                .addGap(16, 16, 16))
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(64, 64, 64)
                .addComponent(lblReservationsCount)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblReservationsCount)
                .addContainerGap(21, Short.MAX_VALUE))
        );

        jPanel10.setBackground(new java.awt.Color(30, 36, 66));
        jPanel10.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(153, 153, 153)));

        jLabel4.setForeground(new java.awt.Color(255, 255, 255));
        jLabel4.setText("Total Check-Out Today");

        lblTotalCheckOutsToday.setBackground(new java.awt.Color(255, 204, 204));
        lblTotalCheckOutsToday.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblTotalCheckOutsToday.setForeground(new java.awt.Color(255, 255, 255));
        lblTotalCheckOutsToday.setText("0");

        javax.swing.GroupLayout jPanel10Layout = new javax.swing.GroupLayout(jPanel10);
        jPanel10.setLayout(jPanel10Layout);
        jPanel10Layout.setHorizontalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblTotalCheckOutsToday)
                .addGap(25, 25, 25))
        );
        jPanel10Layout.setVerticalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel4)
                    .addComponent(lblTotalCheckOutsToday, javax.swing.GroupLayout.PREFERRED_SIZE, 19, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel7.setBackground(new java.awt.Color(255, 255, 255));
        jPanel7.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(153, 153, 153)));
        jPanel7.setForeground(new java.awt.Color(255, 255, 255));

        jLabel7.setText("Available Rooms");

        lblAvailableRooms.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblAvailableRooms.setForeground(new java.awt.Color(0, 102, 102));
        lblAvailableRooms.setText("0");

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap(16, Short.MAX_VALUE)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel7Layout.createSequentialGroup()
                        .addComponent(jLabel7)
                        .addGap(23, 23, 23))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel7Layout.createSequentialGroup()
                        .addComponent(lblAvailableRooms)
                        .addGap(63, 63, 63))))
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel7)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblAvailableRooms)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(153, 153, 153)));
        jPanel1.setForeground(new java.awt.Color(255, 255, 255));

        jLabel1.setForeground(new java.awt.Color(0, 51, 102));
        jLabel1.setText("Total Rooms");

        lblRoomCount.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblRoomCount.setForeground(new java.awt.Color(0, 51, 102));
        lblRoomCount.setText("0");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(36, 36, 36)
                        .addComponent(jLabel1))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(61, 61, 61)
                        .addComponent(lblRoomCount)))
                .addContainerGap(39, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblRoomCount)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(148, 148, 148)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(31, 31, 31)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(48, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JLabel lblAvailableRooms;
    private javax.swing.JLabel lblReservationsCount;
    private javax.swing.JLabel lblRoomCount;
    private javax.swing.JLabel lblTotalCheckInsToday;
    private javax.swing.JLabel lblTotalCheckOutsToday;
    private javax.swing.JLabel lblTotalRevenue;
    // End of variables declaration//GEN-END:variables
}