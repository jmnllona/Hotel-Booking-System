/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package com.mycompany.hotel_booking_system.reservation_panels;

import com.mycompany.hotel_booking_system.MainFrame;
import com.mycompany.hotel_booking_system.utils.Toast;
import com.mycompany.hotel_booking_system.Service.ReservationService;
import com.mycompany.hotel_booking_system.models.Reservation;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

/**
 *
 * @author jeral
 */
public class reservationsTablePanel extends javax.swing.JPanel {

    private static final Color CONTENT_BG = new Color(24, 29, 54);
    private static final Color ROW_EVEN = new Color(36, 42, 74);
    private static final Color ROW_ODD = new Color(43, 50, 86);
    private static final Color ROW_SELECTED = new Color(72, 83, 134);
    private static final Color HEADER_BG = new Color(19, 23, 44);
    private static final Color BORDER_COLOR = new Color(58, 67, 110);
    private static final Color ACCENT_YELLOW = new Color(250, 204, 21);
    private static final Color TEXT_LIGHT = new Color(241, 245, 249);
    private static final Color TEXT_MUTED = new Color(180, 190, 215);
    private static final String DEFAULT_SELECTION_TEXT = "Select a row to edit/delete";
    private static final Color ACCENT_GOLD_BTN = new Color(234, 197, 94);

    private static final Color PENDING_COLOR = new Color(250, 204, 21);
    private static final Color CONFIRMED_COLOR = new Color(74, 222, 128);
    private static final Color CANCELLED_COLOR = new Color(248, 113, 113);
    private static final Color CHECKED_IN_COLOR = new Color(74, 222, 128);
    private static final Color COMPLETED_COLOR = new Color(56, 189, 248);

    private final ReservationService reservationService = new ReservationService("data/reservations.json");
    private final MainFrame parent;
    private Reservation selectedReservation;
    private String currentQuery = "";

    /**
     * Creates new form reservationTablePanel
     */
    public reservationsTablePanel(MainFrame parent) {
        initComponents();
        reservationTable.setDefaultEditor(Object.class, null);

        this.parent = parent;

        applyTheme();
        centerAlignAllColumns();
        initStatusRenderer();
        initSelectionBar();
        initRowListener();
        refreshTable();
        polish();
    }

    private void applyTheme() {
        setBackground(CONTENT_BG);
        jPanel1.setBackground(CONTENT_BG);
        jPanel2.setBackground(CONTENT_BG);
        selectionBar.setBackground(CONTENT_BG);

        lblSelected.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSelected.setForeground(TEXT_MUTED);
        lblTotalReservations.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTotalReservations.setForeground(ACCENT_YELLOW);

        checkOutBtn.setText("Check-Out");
        btnEdit.setText("Edit");
        btnDelete.setText("Delete");
        btnDeleteAll.setText("Delete All");
        // filled = main action, outlined = secondary, ghost = rarely used
        styleRoundButton(checkInBtn, new Color(22, 163, 74), null, Color.WHITE);
        styleRoundButton(checkOutBtn, new Color(2, 132, 199), null, Color.WHITE);
        styleRoundButton(btnEdit, ACCENT_GOLD_BTN, null, new Color(19, 23, 44));
        styleRoundButton(btnDelete, null, new Color(239, 68, 68), new Color(252, 165, 165));
        styleRoundButton(btnDeleteAll, null, null, new Color(248, 113, 113));
        btnDeleteAll.setToolTipText("Delete every reservation (asks first)");
        rebuildToolbar();

        jScrollPane1.setBackground(CONTENT_BG);
        jScrollPane1.getViewport().setBackground(CONTENT_BG);
        jScrollPane1.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));

        // stretch to fill the window (the designer layout had a fixed 748x444 size,
        // which left the table floating in the middle when maximized)
        removeAll();
        setLayout(new java.awt.BorderLayout(0, 8));
        javax.swing.JPanel top = new javax.swing.JPanel(new java.awt.BorderLayout(0, 6));
        top.setOpaque(false);
        top.add(jPanel2, java.awt.BorderLayout.NORTH);
        top.add(buildFilterBar(), java.awt.BorderLayout.SOUTH);
        add(top, java.awt.BorderLayout.NORTH);
        add(jScrollPane1, java.awt.BorderLayout.CENTER);

        reservationTable.getColumnModel().getColumn(4).setHeaderValue("Check-Out");
        reservationTable.setBackground(ROW_EVEN);
        reservationTable.setForeground(TEXT_LIGHT);
        reservationTable.setSelectionBackground(ROW_SELECTED);
        reservationTable.setSelectionForeground(ACCENT_YELLOW);
        reservationTable.setGridColor(BORDER_COLOR);
        reservationTable.setRowHeight(32);
        reservationTable.setIntercellSpacing(new Dimension(0, 1));
        reservationTable.setShowHorizontalLines(true);
        reservationTable.setShowVerticalLines(false);
        reservationTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JTableHeader header = reservationTable.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(header.getWidth(), 36));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                label.setBackground(HEADER_BG);
                label.setForeground(TEXT_MUTED);
                label.setFont(new Font("Segoe UI", Font.BOLD, 12));
                label.setOpaque(true);
                label.setText(value + sortArrow(column));
                if (column == 5) {
                    label.setHorizontalAlignment(SwingConstants.RIGHT);
                    label.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR),
                            BorderFactory.createEmptyBorder(0, 0, 0, 24)));
                } else {
                    label.setHorizontalAlignment(SwingConstants.CENTER);
                    label.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR));
                }
                return label;
            }
        });
        installSorting();
    }

    // ---------- sorting: click a column header; click again to reverse ----------
    private javax.swing.table.TableRowSorter<javax.swing.table.TableModel> sorter;

    private void installSorting() {
        sorter = new javax.swing.table.TableRowSorter<>(reservationTable.getModel());
        sorter.setSortsOnUpdates(true);
        sorter.setComparator(0, java.util.Comparator.comparingInt((Object o) -> parseIntSafe(o)));
        sorter.setComparator(1, java.util.Comparator.comparing((Object o) -> String.valueOf(o), String.CASE_INSENSITIVE_ORDER));
        sorter.setComparator(2, java.util.Comparator.comparingInt((Object o) -> parseIntSafe(o)));
        sorter.setComparator(5, java.util.Comparator.comparingDouble((Object o) -> parsePrice(o)));
        sorter.setComparator(6, java.util.Comparator.comparingInt((Object o) -> statusRank(o)));
        reservationTable.setRowSorter(sorter);
        // keep the newest bookings on top by default
        sorter.setSortKeys(java.util.List.of(new javax.swing.RowSorter.SortKey(0, javax.swing.SortOrder.DESCENDING)));
        reservationTable.getTableHeader().setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        reservationTable.getTableHeader().setToolTipText("Click a column to sort");
        syncOrderWithHeaders();
    }

    private String sortArrow(int column) {
        if (sorter == null) {
            return "";
        }
        for (javax.swing.RowSorter.SortKey k : sorter.getSortKeys()) {
            if (k.getColumn() == column && k.getSortOrder() != javax.swing.SortOrder.UNSORTED) {
                return k.getSortOrder() == javax.swing.SortOrder.ASCENDING ? "  \u25B2" : "  \u25BC";
            }
            break;   // only the main sort column gets an arrow
        }
        return "";
    }

    // ---------- filter bar: date range + sort order ----------
    private static final String PERIOD_ALL = "Everything";
    private static final String PERIOD_TODAY = "Today";
    private static final String PERIOD_WEEK = "Last Week";
    private static final String PERIOD_MONTH = "Last Month";
    private static final String ORDER_DESC = "Descending";
    private static final String ORDER_ASC = "Ascending";

    private final javax.swing.JComboBox<String> cmbPeriod
            = new javax.swing.JComboBox<>(new String[]{PERIOD_ALL, PERIOD_TODAY, PERIOD_WEEK, PERIOD_MONTH});
    private final javax.swing.JComboBox<String> cmbOrder
            = new javax.swing.JComboBox<>(new String[]{ORDER_DESC, ORDER_ASC});
    private boolean syncingOrder = false;

    private javax.swing.JPanel buildFilterBar() {
        javax.swing.JPanel bar = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 0, 0));
        bar.setOpaque(false);

        for (javax.swing.JComboBox<String> box : List.of(cmbPeriod, cmbOrder)) {
            com.mycompany.hotel_booking_system.utils.DarkInputs.styleComboBox(box, null);
            box.setPreferredSize(new Dimension(150, 32));
            box.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        }
        cmbPeriod.setToolTipText("Show stays that fall in this period");
        cmbOrder.setToolTipText("Order of the sorted column (click a column header to choose which)");

        bar.add(filterLabel("Show"));
        bar.add(cmbPeriod);
        bar.add(javax.swing.Box.createHorizontalStrut(22));
        bar.add(filterLabel("Order"));
        bar.add(cmbOrder);

        cmbPeriod.addActionListener(e -> {
            clearSelection();
            refreshTable();
        });
        cmbOrder.addActionListener(e -> {
            if (!syncingOrder) {
                applyOrder();
            }
        });
        return bar;
    }

    // clicking a header flips the order too: keep the dropdown in step
    private void syncOrderWithHeaders() {
        sorter.addRowSorterListener(e -> {
            if (e.getType() != javax.swing.event.RowSorterEvent.Type.SORT_ORDER_CHANGED) {
                return;
            }
            List<? extends javax.swing.RowSorter.SortKey> keys = sorter.getSortKeys();
            if (!keys.isEmpty()) {
                syncingOrder = true;
                cmbOrder.setSelectedItem(keys.get(0).getSortOrder() == javax.swing.SortOrder.ASCENDING ? ORDER_ASC : ORDER_DESC);
                syncingOrder = false;
            }
        });
    }

    private JLabel filterLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        l.setForeground(TEXT_MUTED);
        l.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
        return l;
    }

    // applies Ascending/Descending to whichever column is being sorted
    private void applyOrder() {
        List<? extends javax.swing.RowSorter.SortKey> keys = sorter.getSortKeys();
        int column = keys.isEmpty() ? 0 : keys.get(0).getColumn();
        javax.swing.SortOrder order = ORDER_ASC.equals(cmbOrder.getSelectedItem())
                ? javax.swing.SortOrder.ASCENDING : javax.swing.SortOrder.DESCENDING;
        sorter.setSortKeys(List.of(new javax.swing.RowSorter.SortKey(column, order)));
        reservationTable.getTableHeader().repaint();
    }

    // a stay is shown if any of its nights fall inside the chosen period
    private boolean inSelectedPeriod(Reservation r) {
        String period = String.valueOf(cmbPeriod.getSelectedItem());
        if (PERIOD_ALL.equals(period)) {
            return true;
        }
        java.time.LocalDate today = LocalDate.now();
        java.time.LocalDate start;
        java.time.LocalDate end;   // inclusive
        switch (period) {
            case PERIOD_TODAY:
                start = today;
                end = today;
                break;
            case PERIOD_WEEK:   // the past 7 days, today included
                start = today.minusDays(6);
                end = today;
                break;
            default:   // last month: the past 30 days, today included
                start = today.minusDays(29);
                end = today;
        }
        try {
            LocalDate in = LocalDate.parse(r.getCheckIn());
            LocalDate out = LocalDate.parse(r.getCheckOut());
            return !in.isAfter(end) && !out.isBefore(start);
        } catch (RuntimeException e) {
            return false;   // bad dates: only shown under "Everything"
        }
    }

    private static int parseIntSafe(Object o) {
        try {
            return Integer.parseInt(String.valueOf(o).trim());
        } catch (NumberFormatException e) {
            return Integer.MAX_VALUE;
        }
    }

    private static double parsePrice(Object o) {
        try {
            return Double.parseDouble(String.valueOf(o).replaceAll("[^0-9.]", ""));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    // statuses sort in the order a booking moves through them
    private static int statusRank(Object o) {
        switch (String.valueOf(o).trim().toLowerCase()) {
            case "pending": return 0;
            case "confirmed": return 1;
            case "checked-in": return 2;
            case "completed": return 3;
            case "cancelled": return 4;
            default: return 5;
        }
    }

    // =====================================================================
    // Polished look: toolbar row, then a card holding a clean table
    // =====================================================================
    private static final Color CARD_BG = new Color(36, 42, 74);
    private static final Color CARD_HEAD_BG = new Color(31, 37, 66);
    private static final Color ROW_LINE = new Color(48, 56, 94);
    private static final Color ROW_HOVER = new Color(43, 50, 86);
    private static final Color ROW_PICKED = new Color(52, 61, 104);
    private static final Color GOLD = new Color(234, 197, 94);
    private static final Color FAINT = new Color(140, 152, 186);
    private static final java.time.format.DateTimeFormatter NICE_DATE
            = java.time.format.DateTimeFormatter.ofPattern("MMM d, yyyy");
    private int hoverRow = -1;

    private void polish() {
        // ---- toolbar: filters on the left, row actions + Delete All on the right ----
        javax.swing.JPanel filters = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 0, 0));
        filters.setOpaque(false);
        filters.add(filterLabel("Show"));
        filters.add(cmbPeriod);
        filters.add(javax.swing.Box.createHorizontalStrut(18));
        filters.add(filterLabel("Order"));
        filters.add(cmbOrder);
        cmbPeriod.setPreferredSize(new Dimension(140, 32));
        cmbOrder.setPreferredSize(new Dimension(140, 32));

        javax.swing.JPanel actions = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.add(selectionBar);
        actions.add(btnDeleteAll);

        javax.swing.JPanel toolbar = new javax.swing.JPanel(new java.awt.BorderLayout());
        toolbar.setOpaque(false);
        toolbar.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));
        toolbar.add(centered(filters), java.awt.BorderLayout.WEST);
        toolbar.add(centered(actions), java.awt.BorderLayout.EAST);
        toolbar.setPreferredSize(new Dimension(10, 40));

        // ---- card header: title + count on the left, current selection on the right ----
        JLabel title = new JLabel("All Reservations");
        title.setFont(new Font("Segoe UI", Font.BOLD, 15));
        title.setForeground(TEXT_LIGHT);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
        lblTotalReservations.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblTotalReservations.setForeground(GOLD);
        lblTotalReservations.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 4));
        lblSelected.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSelected.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 4));

        javax.swing.JPanel headLeft = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 0, 0));
        headLeft.setOpaque(false);
        headLeft.add(title);
        headLeft.add(lblTotalReservations);

        javax.swing.JPanel cardHead = new javax.swing.JPanel(new java.awt.BorderLayout());
        cardHead.setBackground(CARD_BG);
        cardHead.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, ROW_LINE),
                BorderFactory.createEmptyBorder(14, 18, 14, 18)));
        cardHead.add(headLeft, java.awt.BorderLayout.WEST);
        cardHead.add(lblSelected, java.awt.BorderLayout.EAST);

        // ---- table ----
        reservationTable.setBackground(CARD_BG);
        reservationTable.setForeground(TEXT_LIGHT);
        reservationTable.setRowHeight(42);
        reservationTable.setShowVerticalLines(false);
        reservationTable.setShowHorizontalLines(true);
        reservationTable.setGridColor(ROW_LINE);
        reservationTable.setIntercellSpacing(new Dimension(0, 1));
        reservationTable.setFillsViewportHeight(true);
        reservationTable.setSelectionBackground(ROW_PICKED);
        reservationTable.setSelectionForeground(TEXT_LIGHT);

        reservationTable.getColumnModel().getColumn(0).setHeaderValue("ID");
        reservationTable.getColumnModel().getColumn(1).setHeaderValue("Guest");
        reservationTable.getColumnModel().getColumn(2).setHeaderValue("Room");
        int[] widths = {90, 200, 80, 125, 125, 120, 130};
        for (int i = 0; i < widths.length && i < reservationTable.getColumnCount(); i++) {
            reservationTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
            reservationTable.getColumnModel().getColumn(i).setCellRenderer(new PolishedCell());
        }

        JTableHeader header = reservationTable.getTableHeader();
        header.setPreferredSize(new Dimension(10, 36));
        header.setBackground(CARD_HEAD_BG);
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(table, value, false, false, row, column);
                l.setOpaque(true);
                l.setBackground(CARD_HEAD_BG);
                l.setForeground(sortArrow(column).isEmpty() ? FAINT : GOLD);
                l.setFont(new Font("Segoe UI", Font.BOLD, 11));
                l.setText(String.valueOf(value).toUpperCase() + sortArrow(column));
                l.setHorizontalAlignment(alignFor(column));
                l.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, ROW_LINE),
                        paddingFor(column)));
                return l;
            }
        });

        // soft hover highlight
        reservationTable.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            @Override
            public void mouseMoved(java.awt.event.MouseEvent e) {
                int r = reservationTable.rowAtPoint(e.getPoint());
                if (r != hoverRow) {
                    hoverRow = r;
                    reservationTable.repaint();
                }
            }
        });
        reservationTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                hoverRow = -1;
                reservationTable.repaint();
            }
        });
        reservationTable.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        jScrollPane1.setBorder(BorderFactory.createEmptyBorder());
        jScrollPane1.getViewport().setBackground(CARD_BG);
        jScrollPane1.setBackground(CARD_BG);
        javax.swing.JPanel corner = new javax.swing.JPanel();
        corner.setBackground(CARD_HEAD_BG);
        jScrollPane1.setCorner(javax.swing.JScrollPane.UPPER_RIGHT_CORNER, corner);
        styleSlimScrollBar(jScrollPane1.getVerticalScrollBar());

        javax.swing.JPanel card = new javax.swing.JPanel(new java.awt.BorderLayout());
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createLineBorder(ROW_LINE));
        card.add(cardHead, java.awt.BorderLayout.NORTH);
        card.add(jScrollPane1, java.awt.BorderLayout.CENTER);

        removeAll();
        setLayout(new java.awt.BorderLayout(0, 12));
        add(toolbar, java.awt.BorderLayout.NORTH);
        add(card, java.awt.BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    private static javax.swing.JPanel centered(java.awt.Component c) {
        javax.swing.JPanel p = new javax.swing.JPanel(new java.awt.GridBagLayout());
        p.setOpaque(false);
        p.add(c);
        return p;
    }

    private static int alignFor(int column) {
        switch (column) {
            case 0:
            case 1:
                return SwingConstants.LEFT;
            case 5:
                return SwingConstants.RIGHT;
            default:
                return SwingConstants.CENTER;
        }
    }

    private static javax.swing.border.Border paddingFor(int column) {
        if (column == 0) {
            return BorderFactory.createEmptyBorder(0, 18, 0, 6);
        }
        if (column == 5) {
            return BorderFactory.createEmptyBorder(0, 6, 0, 22);
        }
        return BorderFactory.createEmptyBorder(0, 6, 0, 6);
    }

    private static String niceDate(Object iso) {
        try {
            return LocalDate.parse(String.valueOf(iso)).format(NICE_DATE);
        } catch (RuntimeException e) {
            return String.valueOf(iso);
        }
    }

    private static Color statusTint(String status) {
        switch (status.trim().toLowerCase()) {
            case "pending":
                return new Color(250, 204, 21);
            case "confirmed":
                return new Color(74, 222, 128);
            case "checked-in":
            case "checked in":
                return new Color(52, 211, 153);
            case "completed":
                return new Color(96, 165, 250);
            case "cancelled":
            case "canceled":
                return new Color(248, 113, 113);
            default:
                return new Color(172, 182, 208);
        }
    }

    /** One renderer for every column: padding, formatting, gold bar on the selected row, status pill. */
    private final class PolishedCell extends DefaultTableCellRenderer {

        private boolean picked;
        private boolean pill;
        private Color tint;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
            picked = isSelected && column == 0;
            pill = column == 6;
            setIcon(null);
            setHorizontalAlignment(alignFor(column));
            setBorder(paddingFor(column));
            setBackground(isSelected ? ROW_PICKED : (row == hoverRow ? ROW_HOVER : CARD_BG));
            setForeground(TEXT_LIGHT);
            setFont(new Font("Segoe UI", Font.PLAIN, 13));

            switch (column) {
                case 0:
                    setText("#" + value);
                    setForeground(isSelected ? GOLD : FAINT);
                    break;
                case 1:
                    setFont(new Font("Segoe UI Semibold", Font.PLAIN, 13));
                    break;
                case 2:
                    setForeground(TEXT_MUTED);
                    break;
                case 3:
                case 4:
                    setText(niceDate(value));
                    break;
                case 5:
                    setFont(new Font("Segoe UI Semibold", Font.PLAIN, 13));
                    break;
                case 6:
                    tint = statusTint(String.valueOf(value));
                    setForeground(tint);
                    setFont(new Font("Segoe UI", Font.BOLD, 12));
                    break;
                default:
                    break;
            }
            return this;
        }

        @Override
        protected void paintComponent(java.awt.Graphics g) {
            java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
            g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRect(0, 0, getWidth(), getHeight());
            if (picked) {   // gold marker on the left edge of the selected row
                g2.setColor(GOLD);
                g2.fillRect(0, 0, 3, getHeight());
            }
            if (pill) {   // soft tinted pill behind the status text
                java.awt.FontMetrics fm = g2.getFontMetrics(getFont());
                int w = fm.stringWidth(getText()) + 22;
                int h = 24;
                int x = (getWidth() - w) / 2;
                int y = (getHeight() - h) / 2;
                g2.setColor(new Color(tint.getRed(), tint.getGreen(), tint.getBlue(), 38));
                g2.fillRoundRect(x, y, w, h, h, h);
            }
            g2.dispose();
            setOpaque(false);
            super.paintComponent(g);
            setOpaque(true);
        }
    }

    private static void styleSlimScrollBar(javax.swing.JScrollBar bar) {
        bar.setPreferredSize(new Dimension(10, 10));
        bar.setUnitIncrement(16);
        bar.setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                thumbColor = new Color(72, 83, 134);
                trackColor = CARD_BG;
            }

            @Override
            protected javax.swing.JButton createDecreaseButton(int o) {
                return zeroButton();
            }

            @Override
            protected javax.swing.JButton createIncreaseButton(int o) {
                return zeroButton();
            }

            private javax.swing.JButton zeroButton() {
                javax.swing.JButton b = new javax.swing.JButton();
                b.setPreferredSize(new Dimension(0, 0));
                return b;
            }

            @Override
            protected void paintThumb(java.awt.Graphics g, javax.swing.JComponent c, java.awt.Rectangle r) {
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(thumbColor);
                g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 6, 6);
                g2.dispose();
            }
        });
    }

    // left: selection text + total.  right: actions for the selected row, a divider, then Delete All
    private void rebuildToolbar() {
        jPanel2.removeAll();
        jPanel2.setLayout(new java.awt.BorderLayout());
        jPanel2.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));

        javax.swing.JPanel left = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 0, 0));
        left.setOpaque(false);
        lblTotalReservations.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 22));
        lblSelected.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 6));
        left.add(lblTotalReservations);
        left.add(lblSelected);

        selectionBar.removeAll();
        selectionBar.setOpaque(false);
        selectionBar.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 0));
        selectionBar.add(checkInBtn);
        selectionBar.add(checkOutBtn);
        selectionBar.add(btnEdit);
        selectionBar.add(btnDelete);

        // divider lives in the selection bar so it hides with it
        javax.swing.JPanel divider = new javax.swing.JPanel();
        divider.setBackground(BORDER_COLOR);
        divider.setPreferredSize(new Dimension(1, 22));
        selectionBar.add(javax.swing.Box.createHorizontalStrut(2));
        selectionBar.add(divider);

        javax.swing.JPanel right = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        right.add(selectionBar);
        right.add(btnDeleteAll);

        // keep both sides vertically centred
        javax.swing.JPanel leftWrap = new javax.swing.JPanel(new java.awt.GridBagLayout());
        leftWrap.setOpaque(false);
        leftWrap.add(left);
        javax.swing.JPanel rightWrap = new javax.swing.JPanel(new java.awt.GridBagLayout());
        rightWrap.setOpaque(false);
        rightWrap.add(right);

        jPanel2.add(leftWrap, java.awt.BorderLayout.WEST);
        jPanel2.add(rightWrap, java.awt.BorderLayout.EAST);
        jPanel2.setPreferredSize(new Dimension(10, 44));
    }

    /**
     * Rounded button. fill = background (null for none), outline = border colour (null for none).
     * Lightens a little on hover.
     */
    private void styleRoundButton(JButton btn, Color fill, Color outline, Color fg) {
        btn.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            @Override
            public void paint(java.awt.Graphics g, javax.swing.JComponent c) {
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                javax.swing.ButtonModel m = ((JButton) c).getModel();
                boolean hover = m.isRollover() || m.isPressed();
                int w = c.getWidth();
                int h = c.getHeight();
                if (fill != null) {
                    g2.setColor(hover ? fill.brighter() : fill);
                    g2.fillRoundRect(0, 0, w, h, 12, 12);
                } else if (hover) {
                    g2.setColor(new Color(255, 255, 255, 18));
                    g2.fillRoundRect(0, 0, w, h, 12, 12);
                }
                if (outline != null) {
                    g2.setColor(outline);
                    g2.drawRoundRect(0, 0, w - 1, h - 1, 12, 12);
                }
                g2.dispose();
                super.paint(g, c);
            }
        });
        btn.setForeground(fg);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setRolloverEnabled(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(7, 16, 7, 16));
    }

    private void styleActionButton(JButton btn, Color bg, Color fg) {
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
    }

    // ---------- center align ALL columns ----------
    private void centerAlignAllColumns() {
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                if (column == 5) {
                    // Total Price: right-aligned so the digits line up
                    label.setHorizontalAlignment(SwingConstants.RIGHT);
                    label.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 24));
                } else {
                    label.setHorizontalAlignment(SwingConstants.CENTER);
                    label.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                }
                if (isSelected) {
                    label.setBackground(ROW_SELECTED);
                    label.setForeground(ACCENT_YELLOW);
                } else {
                    label.setBackground(row % 2 == 0 ? ROW_EVEN : ROW_ODD);
                    label.setForeground(TEXT_LIGHT);
                }
                return label;
            }
        };
        for (int i = 0; i < reservationTable.getColumnCount(); i++) {
            reservationTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
    }

    // ---------- status circle renderer ----------
    private void initStatusRenderer() {
        int statusColIndex = reservationTable.getColumnCount() - 1;
        reservationTable.getColumnModel().getColumn(statusColIndex).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(SwingConstants.CENTER);
                if (isSelected) {
                    setBackground(ROW_SELECTED);
                    setForeground(ACCENT_YELLOW);
                } else {
                    setBackground(row % 2 == 0 ? ROW_EVEN : ROW_ODD);
                    setForeground(TEXT_LIGHT);
                }

                String status = Objects.toString(value, "");
                Color dotColor = getStatusColor(status);
                setIcon(dotColor != null ? new StatusCircleIcon(dotColor, 10) : null);
                setIconTextGap(6);
                return this;
            }
        });
    }

    private Color getStatusColor(String status) {
        if ("Pending".equalsIgnoreCase(status)) {
            return PENDING_COLOR;
        }
        if ("Confirmed".equalsIgnoreCase(status)) {
            return CONFIRMED_COLOR;
        }
        if ("Cancelled".equalsIgnoreCase(status) || "Canceled".equalsIgnoreCase(status)) {
            return CANCELLED_COLOR;
        }
        if ("Checked-In".equalsIgnoreCase(status) || "Checked In".equalsIgnoreCase(status)) {
            return CHECKED_IN_COLOR;
        }
        if ("Completed".equalsIgnoreCase(status)) {
            return COMPLETED_COLOR;
        }
        return null;
    }

    private static class StatusCircleIcon implements Icon {

        private final Color color;
        private final int size;

        StatusCircleIcon(Color color, int size) {
            this.color = color;
            this.size = size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.fillOval(x, y + 1, size, size);
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size + 2;
        }
    }

    // ---------- selection bar ----------
    private void initSelectionBar() {
        selectionBar.setVisible(false);
        checkInBtn.setVisible(false);
        checkOutBtn.setVisible(false);

        btnEdit.addActionListener(e -> onEdit());
        btnDelete.addActionListener(e -> onDelete());
        btnDeleteAll.addActionListener(e -> onDeleteAll());
        checkInBtn.addActionListener(e -> onCheckIn());
        checkOutBtn.addActionListener(e -> onCheckOut());
    }

    // ---------- row listener ----------
    private void initRowListener() {

        reservationTable.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);

        reservationTable.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }

            int viewRow = reservationTable.getSelectedRow();
            if (viewRow == -1) {
                clearSelection();
                return;
            }

            int modelRow = reservationTable.convertRowIndexToModel(viewRow);
            int id = Integer.parseInt(reservationTable.getModel().getValueAt(modelRow, 0).toString());

            Optional<Reservation> sr = reservationService.getReservationById(id);
            if (sr.isEmpty()) {
                return;
            }
            selectedReservation = sr.get();

            lblSelected.setForeground(TEXT_LIGHT);
            lblSelected.setText("Selected  #" + String.format("%03d", selectedReservation.getReservationId())
                    + "  \u00B7  " + selectedReservation.getCustomerName());
            selectionBar.setVisible(true);
            updateCheckButtons();
        });
    }

    private void clearSelection() {
        selectedReservation = null;
        lblSelected.setForeground(TEXT_MUTED);
        lblSelected.setText(DEFAULT_SELECTION_TEXT);
        selectionBar.setVisible(false);
        updateCheckButtons();
    }

    // ---------- confirm dialog ----------
    private void confirmAction(String title, String message, Runnable onYes) {
        int choice = javax.swing.JOptionPane.showConfirmDialog(
                this,
                message,
                title,
                javax.swing.JOptionPane.YES_NO_OPTION,
                javax.swing.JOptionPane.WARNING_MESSAGE);

        if (choice == javax.swing.JOptionPane.YES_OPTION) {
            onYes.run();
        }
    }

    private String selectedLabel() {
        return "reservation #" + String.format("%03d", selectedReservation.getReservationId())
                + " for " + selectedReservation.getCustomerName();
    }

    // ---------- delete ----------
    private void onDelete() {
        if (selectedReservation == null) {
            return;
        }
        confirmAction("Confirm Delete",
                "Delete " + selectedLabel() + "?\nThis cannot be undone.",
                () -> {
                    if (!reservationService.deleteReservation(selectedReservation.getReservationId())) {
                        Toast.show(this, "Couldn't delete: saving to reservations.json failed.", "Red");
                    }
                    clearSelection();
                    refreshTable();
                });
    }

    // ---------- delete all ----------
    private void onDeleteAll() {
        List<Reservation> all = new ArrayList<>(reservationService.getAllReservations());
        if (all.isEmpty()) {
            return;
        }
        // a plain Yes/No is too easy to click by accident: make the user type DELETE
        Object typed = javax.swing.JOptionPane.showInputDialog(this,
                "This will permanently delete ALL " + all.size() + " reservations.\n"
                + "Type DELETE to confirm:",
                "Delete All Reservations", javax.swing.JOptionPane.WARNING_MESSAGE, null, null, "");
        if (typed == null) {
            return;   // cancelled
        }
        if (!"DELETE".equals(typed.toString().trim())) {
            Toast.show(this, "Nothing was deleted (you didn't type DELETE).", "neutral");
            return;
        }
        Runnable deleteAll =
                () -> {
                    int failed = 0;
                    for (Reservation r : all) {
                        if (!reservationService.deleteReservation(r.getReservationId())) {
                            failed++;
                        }
                    }
                    if (failed > 0) {
                        Toast.show(this, failed + " reservation(s) couldn't be deleted: saving failed.", "Red");
                    }
                    clearSelection();
                    refreshTable();
                };
        deleteAll.run();
    }

    // ---------- edit ----------
    private void onEdit() {
        if (selectedReservation == null) {
            return;
        }
        parent.showPanel(new updateReservationPanel(parent, selectedReservation));
    }

    // ---------- check in / check out ----------
    private void onCheckIn() {
        if (selectedReservation == null) {
            return;
        }
        confirmAction("Confirm Check-In",
                "Check in " + selectedLabel() + "?",
                () -> changeReservationStatus("Checked-In"));
    }

    private void onCheckOut() {
        if (selectedReservation == null) {
            return;
        }
        confirmAction("Confirm Check-Out",
                "Check out " + selectedLabel() + "?",
                () -> changeReservationStatus("Completed"));
    }

    // the room is never touched: only the reservation status changes
    private void changeReservationStatus(String newStatus) {
        if (selectedReservation == null) {
            return;
        }
        selectedReservation.setStatus(newStatus);
        if (!reservationService.updateReservation(selectedReservation)) {
            Toast.show(this, "Couldn't update status: saving to reservations.json failed.", "Red");
        }
        clearSelection();
        refreshTable();
    }

    // Check-In: Pending or Confirmed, and the check-in date has arrived
    // Check-Out: guest is Checked-In
    private void updateCheckButtons() {
        boolean showIn = false;
        boolean showOut = false;

        if (selectedReservation != null) {
            String status = selectedReservation.getStatus();
            LocalDate checkIn;
            try {
                checkIn = LocalDate.parse(selectedReservation.getCheckIn());
            } catch (RuntimeException e) {
                checkIn = null;   // bad date in the file: just don't offer check-in
            }

            // Pending or Confirmed guests can check in once their check-in day arrives
            boolean waiting = "Confirmed".equalsIgnoreCase(status) || "Pending".equalsIgnoreCase(status);
            showIn = waiting && checkIn != null && !checkIn.isAfter(LocalDate.now());
            showOut = "Checked-In".equalsIgnoreCase(status);
        }

        checkInBtn.setVisible(false);   // check-in now happens on the Dashboard (showIn kept for reference)
        checkOutBtn.setVisible(showOut);
    }

    // ---------- search + table ----------
    // called by the search bar
    public void search(String query) {
        currentQuery = (query == null) ? "" : query.trim().toLowerCase();
        clearSelection();
        refreshTable();
    }

    private List<Reservation> filter(List<Reservation> list, String q) {
        if (q.isEmpty()) {
            return list;
        }
        return list.stream()
                .filter(r -> matches(r, q))
                .collect(Collectors.toList());
    }

    // matches reservation ID or customer name
    private boolean matches(Reservation r, String q) {
        return has(String.valueOf(r.getReservationId()), q)
                || has(String.format("%03d", r.getReservationId()), q)
                || has(r.getCustomerName(), q);
    }

    private boolean has(String value, String q) {
        return Objects.toString(value, "").toLowerCase().contains(q);
    }

    // reload from the service, keeping the current search applied
    public void refreshTable() {

        List<Reservation> reservations
                = filter(reservationService.getAllReservations(),
                        currentQuery).stream()
                        .filter(this::inSelectedPeriod)
                        .collect(Collectors.toList());

        lblTotalReservations.setText(
                reservations.size() + (reservations.size() == 1 ? " reservation" : " reservations")
        );

        loadTable(reservations);
    }

    // fills the table with whatever list you pass in
    private void loadTable(List<Reservation> reservations) {
        DefaultTableModel model = (DefaultTableModel) reservationTable.getModel();
        model.setRowCount(0);
        for (Reservation r : reservations) {
            model.addRow(new Object[]{
                String.format("%03d", r.getReservationId()),
                r.getCustomerName(),
                r.getRoomId(),
                r.getCheckIn(),
                r.getCheckOut(),
                String.format("\u20B1%,.2f", r.getTotalPrice()),
                r.getStatus()
            });
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        reservationTable = new javax.swing.JTable();
        jPanel2 = new javax.swing.JPanel();
        selectionBar = new javax.swing.JPanel();
        btnEdit = new javax.swing.JButton();
        btnDelete = new javax.swing.JButton();
        btnDeleteAll = new javax.swing.JButton();
        checkInBtn = new javax.swing.JButton();
        checkOutBtn = new javax.swing.JButton();
        lblSelected = new javax.swing.JLabel();
        lblTotalReservations = new javax.swing.JLabel();

        setBackground(new java.awt.Color(30, 36, 66));

        jPanel1.setBackground(new java.awt.Color(30, 36, 66));
        jPanel1.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                jPanel1handleFocus(evt);
            }
        });
        jPanel1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                jPanel1handleKeypress(evt);
            }
        });

        jScrollPane1.setBackground(new java.awt.Color(30, 36, 66));

        reservationTable.setBackground(new java.awt.Color(58, 69, 91));
        reservationTable.setForeground(new java.awt.Color(255, 255, 255));
        reservationTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Reservation ID", "Customer Name", "Room ID", "Check-In", "Check-out", "Total Price", "Status"
            }
        ));
        reservationTable.setRowHeight(25);
        reservationTable.setRowMargin(5);
        reservationTable.setShowGrid(false);
        jScrollPane1.setViewportView(reservationTable);

        jPanel2.setBackground(new java.awt.Color(30, 36, 66));

        selectionBar.setBackground(new java.awt.Color(30, 36, 66));

        btnEdit.setBackground(new java.awt.Color(204, 204, 255));
        btnEdit.setText("Edit");
        btnEdit.addActionListener(this::btnEditActionPerformed);

        btnDelete.setBackground(new java.awt.Color(255, 204, 204));
        btnDelete.setText("Delete");
        btnDelete.addActionListener(this::btnDeleteActionPerformed);

        btnDeleteAll.setBackground(new java.awt.Color(255, 204, 204));
        btnDeleteAll.setText("Delete All");
        btnDeleteAll.addActionListener(this::btnDeleteAllActionPerformed);

        javax.swing.GroupLayout selectionBarLayout = new javax.swing.GroupLayout(selectionBar);
        selectionBar.setLayout(selectionBarLayout);
        selectionBarLayout.setHorizontalGroup(
            selectionBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(selectionBarLayout.createSequentialGroup()
                .addComponent(btnEdit, javax.swing.GroupLayout.PREFERRED_SIZE, 78, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnDelete)
                .addGap(18, 18, 18)
                .addComponent(btnDeleteAll))
        );
        selectionBarLayout.setVerticalGroup(
            selectionBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(selectionBarLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(selectionBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnEdit)
                    .addComponent(btnDelete)
                    .addComponent(btnDeleteAll))
                .addContainerGap(10, Short.MAX_VALUE))
        );

        checkInBtn.setBackground(new java.awt.Color(204, 204, 255));
        checkInBtn.setText("Check-In");
        checkInBtn.addActionListener(this::checkInBtnActionPerformed);

        checkOutBtn.setBackground(new java.awt.Color(204, 204, 255));
        checkOutBtn.setText("Check-out");

        lblSelected.setForeground(new java.awt.Color(255, 255, 255));
        lblSelected.setText("Select a row to edit/delete");

        lblTotalReservations.setForeground(new java.awt.Color(255, 255, 255));
        lblTotalReservations.setText("Total Reservations: 0");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(checkInBtn)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(checkOutBtn)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblSelected)
                .addGap(35, 35, 35)
                .addComponent(lblTotalReservations)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 44, Short.MAX_VALUE)
                .addComponent(selectionBar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(selectionBar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(checkOutBtn)
                        .addComponent(checkInBtn)
                        .addComponent(lblSelected, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(lblTotalReservations)))
                .addContainerGap())
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 748, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 444, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 760, Short.MAX_VALUE)
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                    .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 748, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 495, Short.MAX_VALUE)
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnEditActionPerformed

    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnDeleteActionPerformed

    private void checkInBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_checkInBtnActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_checkInBtnActionPerformed

    private void jPanel1handleFocus(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_jPanel1handleFocus
        // TODO add your handling code here:
    }//GEN-LAST:event_jPanel1handleFocus

    private void jPanel1handleKeypress(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_jPanel1handleKeypress
        // TODO add your handling code here:
    }//GEN-LAST:event_jPanel1handleKeypress

    private void btnDeleteAllActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteAllActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnDeleteAllActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnDelete;
    private javax.swing.JButton btnDeleteAll;
    private javax.swing.JButton btnEdit;
    private javax.swing.JButton checkInBtn;
    private javax.swing.JButton checkOutBtn;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblSelected;
    private javax.swing.JLabel lblTotalReservations;
    private javax.swing.JTable reservationTable;
    private javax.swing.JPanel selectionBar;
    // End of variables declaration//GEN-END:variables
}