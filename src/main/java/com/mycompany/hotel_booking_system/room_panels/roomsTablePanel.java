package com.mycompany.hotel_booking_system.room_panels;

import com.mycompany.hotel_booking_system.MainFrame;
import com.mycompany.hotel_booking_system.Service.ReservationService;
import com.mycompany.hotel_booking_system.Service.RoomService;
import com.mycompany.hotel_booking_system.models.Reservation;
import com.mycompany.hotel_booking_system.models.Room;
import com.mycompany.hotel_booking_system.utils.Toast;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class roomsTablePanel extends javax.swing.JPanel {

    private static final Color CONTENT_BG = new Color(24, 29, 54);
    private static final Color ROW_SELECTED = new Color(72, 83, 134);
    private static final Color BORDER_COLOR = new Color(58, 67, 110);
    private static final Color ACCENT_YELLOW = new Color(250, 204, 21);
    private static final Color TEXT_LIGHT = new Color(241, 245, 249);
    private static final Color TEXT_MUTED = new Color(180, 190, 215);
    private static final String DEFAULT_SELECTION_TEXT = "Select a row to edit/delete";
    private static final Color ACCENT_GOLD_BTN = new Color(234, 197, 94);

    private static final Color CARD_BG = new Color(36, 42, 74);
    private static final Color CARD_HEAD_BG = new Color(31, 37, 66);
    private static final Color ROW_LINE = new Color(48, 56, 94);
    private static final Color ROW_HOVER = new Color(43, 50, 86);
    private static final Color ROW_PICKED = new Color(52, 61, 104);
    private static final Color GOLD = new Color(234, 197, 94);
    private static final Color FAINT = new Color(140, 152, 186);
    private static final Color AVAILABLE_COLOR = new Color(74, 222, 128);
    private static final Color MAINTENANCE_COLOR = new Color(248, 113, 113);
    private static final int PRICE_COL = 3;
    private static final int STATUS_COL = 4;

    private final RoomService roomService = new RoomService("data/rooms.json");
    private final ReservationService reservationService = new ReservationService("data/reservations.json");
    private final MainFrame parent;
    private Room selectedRoom;
    private String currentQuery = "";
    private int hoverRow = -1;

    private static final String STATUS_ALL = "All Statuses";
    private static final String TYPE_ALL = "All Types";
    private final javax.swing.JComboBox<String> cmbStatus
            = new javax.swing.JComboBox<>(new String[]{STATUS_ALL, "Available", "Maintenance"});
    private final javax.swing.JComboBox<String> cmbType = new javax.swing.JComboBox<>(new String[]{TYPE_ALL});

    public roomsTablePanel(MainFrame parent) {
        initComponents();
        roomTable.setDefaultEditor(Object.class, null);

        this.parent = parent;

        applyTheme();
        initSelectionBar();
        initRowListener();
        refreshTable();
        polish();
    }

    private void applyTheme() {
        setBackground(CONTENT_BG);
        jPanel3.setBackground(CONTENT_BG);
        selectionBar.setBackground(CONTENT_BG);

        jScrollPane1.setBackground(CONTENT_BG);
        jScrollPane1.getViewport().setBackground(CONTENT_BG);

        roomTable.getColumnModel().getColumn(0).setHeaderValue("#");
        roomTable.getColumnModel().getColumn(1).setHeaderValue("Room ID");
        roomTable.getColumnModel().getColumn(2).setHeaderValue("Type");
        roomTable.getColumnModel().getColumn(3).setHeaderValue("Price");
        roomTable.getColumnModel().getColumn(4).setHeaderValue("Status");

        installSorting();
    }

    private javax.swing.table.TableRowSorter<javax.swing.table.TableModel> sorter;

    private void installSorting() {
        sorter = new javax.swing.table.TableRowSorter<>(roomTable.getModel());
        sorter.setSortsOnUpdates(true);
        sorter.setComparator(0, java.util.Comparator.comparingInt((Object o) -> parseIntSafe(o)));
        sorter.setComparator(1, java.util.Comparator.comparingInt((Object o) -> parseIntSafe(o)));
        sorter.setComparator(2, java.util.Comparator.comparing((Object o) -> String.valueOf(o), String.CASE_INSENSITIVE_ORDER));
        sorter.setComparator(PRICE_COL, java.util.Comparator.comparingDouble((Object o) -> parsePrice(o)));
        sorter.setComparator(STATUS_COL, java.util.Comparator.comparingInt((Object o) -> statusRank(o)));
        roomTable.setRowSorter(sorter);

        sorter.setSortKeys(List.of(new javax.swing.RowSorter.SortKey(1, javax.swing.SortOrder.ASCENDING)));
        roomTable.getTableHeader().setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        roomTable.getTableHeader().setToolTipText("Click a column to sort");
    }

    private String sortArrow(int column) {
        if (sorter == null) {
            return "";
        }
        for (javax.swing.RowSorter.SortKey k : sorter.getSortKeys()) {
            if (k.getColumn() == column && k.getSortOrder() != javax.swing.SortOrder.UNSORTED) {
                return k.getSortOrder() == javax.swing.SortOrder.ASCENDING ? "  ▲" : "  ▼";
            }
            break;
        }
        return "";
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

    private static int statusRank(Object o) {
        switch (String.valueOf(o).trim().toLowerCase()) {
            case "available": return 0;
            case "maintenance": return 1;
            default: return 2;
        }
    }

    private void polish() {

        javax.swing.JPanel filters = buildFilterBar();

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

        JLabel title = new JLabel("All Rooms");
        title.setFont(new Font("Segoe UI", Font.BOLD, 15));
        title.setForeground(TEXT_LIGHT);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
        lblTotalRooms.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblTotalRooms.setForeground(GOLD);
        lblTotalRooms.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 4));
        lblSelected.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSelected.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 4));

        javax.swing.JPanel headLeft = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 0, 0));
        headLeft.setOpaque(false);
        headLeft.add(title);
        headLeft.add(lblTotalRooms);

        javax.swing.JPanel cardHead = new javax.swing.JPanel(new java.awt.BorderLayout());
        cardHead.setBackground(CARD_BG);
        cardHead.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, ROW_LINE),
                BorderFactory.createEmptyBorder(14, 18, 14, 18)));
        cardHead.add(headLeft, java.awt.BorderLayout.WEST);
        cardHead.add(lblSelected, java.awt.BorderLayout.EAST);

        roomTable.setBackground(CARD_BG);
        roomTable.setForeground(TEXT_LIGHT);
        roomTable.setRowHeight(42);
        roomTable.setShowVerticalLines(false);
        roomTable.setShowHorizontalLines(true);
        roomTable.setGridColor(ROW_LINE);
        roomTable.setIntercellSpacing(new Dimension(0, 1));
        roomTable.setFillsViewportHeight(true);
        roomTable.setSelectionBackground(ROW_PICKED);
        roomTable.setSelectionForeground(TEXT_LIGHT);
        roomTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        int[] widths = {60, 110, 150, 140, 140};
        for (int i = 0; i < widths.length && i < roomTable.getColumnCount(); i++) {
            roomTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
            roomTable.getColumnModel().getColumn(i).setCellRenderer(new PolishedCell());
        }

        JTableHeader header = roomTable.getTableHeader();
        header.setReorderingAllowed(false);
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

        roomTable.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            @Override
            public void mouseMoved(java.awt.event.MouseEvent e) {
                int r = roomTable.rowAtPoint(e.getPoint());
                if (r != hoverRow) {
                    hoverRow = r;
                    roomTable.repaint();
                }
            }
        });
        roomTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                hoverRow = -1;
                roomTable.repaint();
            }
        });
        roomTable.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        jScrollPane1.setBorder(BorderFactory.createEmptyBorder());
        jScrollPane1.getViewport().setBackground(CARD_BG);
        jScrollPane1.setBackground(CARD_BG);
        javax.swing.JPanel corner = new javax.swing.JPanel();
        corner.setBackground(CARD_HEAD_BG);
        jScrollPane1.setCorner(javax.swing.JScrollPane.UPPER_RIGHT_CORNER, corner);
        styleSlimScrollBar(jScrollPane1.getVerticalScrollBar());
        installEmptyStateViewport();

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

    private javax.swing.JPanel buildFilterBar() {
        javax.swing.JPanel bar = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 0, 0));
        bar.setOpaque(false);

        for (javax.swing.JComboBox<String> box : List.of(cmbStatus, cmbType)) {
            com.mycompany.hotel_booking_system.utils.DarkInputs.styleComboBox(box, null);
            box.setPreferredSize(new Dimension(150, 32));
            box.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
        cmbStatus.setToolTipText("Show rooms with this status");
        cmbType.setToolTipText("Show rooms of this type");

        bar.add(filterLabel("Status"));
        bar.add(cmbStatus);
        bar.add(javax.swing.Box.createHorizontalStrut(18));
        bar.add(filterLabel("Type"));
        bar.add(cmbType);

        cmbStatus.addActionListener(e -> {
            clearSelection();
            refreshTable();
        });
        cmbType.addActionListener(e -> {
            clearSelection();
            refreshTable();
        });
        return bar;
    }

    private JLabel filterLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        l.setForeground(TEXT_MUTED);
        l.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
        return l;
    }

    private void populateTypeFilter(List<Room> allRooms) {
        String current = (String) cmbType.getSelectedItem();
        List<String> types = allRooms.stream()
                .map(Room::getRoomType)
                .filter(Objects::nonNull)
                .distinct()
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .collect(Collectors.toList());

        javax.swing.DefaultComboBoxModel<String> model = new javax.swing.DefaultComboBoxModel<>();
        model.addElement(TYPE_ALL);
        for (String t : types) {
            model.addElement(t);
        }
        cmbType.setModel(model);
        cmbType.setSelectedItem(types.contains(current) || TYPE_ALL.equals(current) ? current : TYPE_ALL);
    }

    private boolean matchesFilters(Room r) {
        String status = (String) cmbStatus.getSelectedItem();
        if (status != null && !STATUS_ALL.equals(status) && !status.equalsIgnoreCase(r.getStatus())) {
            return false;
        }
        String type = (String) cmbType.getSelectedItem();
        if (type != null && !TYPE_ALL.equals(type) && !type.equalsIgnoreCase(r.getRoomType())) {
            return false;
        }
        return true;
    }

    private static javax.swing.JPanel centered(java.awt.Component c) {
        javax.swing.JPanel p = new javax.swing.JPanel(new java.awt.GridBagLayout());
        p.setOpaque(false);
        p.add(c);
        return p;
    }

    private static int alignFor(int column) {
        if (column == 0) {
            return SwingConstants.LEFT;
        }
        if (column == PRICE_COL) {
            return SwingConstants.RIGHT;
        }
        return SwingConstants.CENTER;
    }

    private static javax.swing.border.Border paddingFor(int column) {
        if (column == 0) {
            return BorderFactory.createEmptyBorder(0, 18, 0, 6);
        }
        if (column == PRICE_COL) {
            return BorderFactory.createEmptyBorder(0, 6, 0, 22);
        }
        return BorderFactory.createEmptyBorder(0, 6, 0, 6);
    }

    private static Color statusTint(String status) {
        if ("Available".equalsIgnoreCase(status)) {
            return AVAILABLE_COLOR;
        }
        if ("Maintenance".equalsIgnoreCase(status)) {
            return MAINTENANCE_COLOR;
        }
        return FAINT;
    }

    private void installEmptyStateViewport() {
        javax.swing.JViewport viewport = new javax.swing.JViewport() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (roomTable.getRowCount() > 0) {
                    return;
                }
                String msg = currentQuery.isEmpty()
                        ? "No rooms yet. Click \"+ New Room\" to add one."
                        : "No rooms match \"" + currentQuery + "\".";
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                g2.setColor(TEXT_MUTED);
                int w = g2.getFontMetrics().stringWidth(msg);
                g2.drawString(msg, (getWidth() - w) / 2, 60);
                g2.dispose();
            }
        };
        viewport.setBackground(CARD_BG);
        jScrollPane1.setViewport(viewport);
        viewport.setView(roomTable);
    }

    private final class PolishedCell extends DefaultTableCellRenderer {

        private boolean picked;
        private boolean pill;
        private Color tint;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
            picked = isSelected && column == 0;
            pill = column == STATUS_COL;
            setIcon(null);
            setHorizontalAlignment(alignFor(column));
            setBorder(paddingFor(column));
            setBackground(isSelected ? ROW_PICKED : (row == hoverRow ? ROW_HOVER : CARD_BG));
            setForeground(TEXT_LIGHT);
            setFont(new Font("Segoe UI", Font.PLAIN, 13));

            switch (column) {
                case 0:

                    setText(String.format("%03d", row + 1));
                    setForeground(isSelected ? GOLD : FAINT);
                    break;
                case 1:
                    setFont(new Font("Segoe UI Semibold", Font.PLAIN, 13));
                    break;
                case 2:
                    setForeground(TEXT_MUTED);
                    break;
                case PRICE_COL:
                    setFont(new Font("Segoe UI Semibold", Font.PLAIN, 13));
                    break;
                case STATUS_COL:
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
            if (picked) {
                g2.setColor(GOLD);
                g2.fillRect(0, 0, 3, getHeight());
            }
            if (pill) {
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
            protected JButton createDecreaseButton(int o) {
                return zeroButton();
            }

            @Override
            protected JButton createIncreaseButton(int o) {
                return zeroButton();
            }

            private JButton zeroButton() {
                JButton b = new JButton();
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

    private void initSelectionBar() {
        btnEdit.setText("Edit");
        btnDelete.setText("Delete");
        btnDeleteAll.setText("Delete All");
        styleRoundButton(btnEdit, ACCENT_GOLD_BTN, null, new Color(19, 23, 44));
        styleRoundButton(btnDelete, null, new Color(239, 68, 68), new Color(252, 165, 165));
        styleRoundButton(btnDeleteAll, null, null, new Color(248, 113, 113));
        btnDeleteAll.setToolTipText("Delete every room (asks first)");

        selectionBar.removeAll();
        selectionBar.setOpaque(false);
        selectionBar.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 0));
        selectionBar.add(btnEdit);
        selectionBar.add(btnDelete);
        selectionBar.setVisible(false);

        btnEdit.addActionListener(e -> onEdit());
        btnDelete.addActionListener(e -> onDelete());
        btnDeleteAll.addActionListener(e -> onDeleteAll());
    }

    private void initRowListener() {

        roomTable.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);

        roomTable.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }

            int viewRow = roomTable.getSelectedRow();
            if (viewRow == -1) {
                clearSelection();
                return;
            }

            int modelRow = roomTable.convertRowIndexToModel(viewRow);
            int id = Integer.parseInt(
                    roomTable.getModel().getValueAt(modelRow, 1).toString()
            );

            Optional<Room> sr = roomService.findById(id);
            if (sr.isEmpty()) {
                return;
            }
            selectedRoom = sr.get();

            lblSelected.setForeground(TEXT_LIGHT);
            lblSelected.setText("Selected  Room #" + selectedRoom.getRoomId()
                    + "  ·  " + selectedRoom.getRoomType());
            selectionBar.setVisible(true);
        });
    }

    private void clearSelection() {
        selectedRoom = null;
        lblSelected.setForeground(TEXT_MUTED);
        lblSelected.setText(DEFAULT_SELECTION_TEXT);
        selectionBar.setVisible(false);
    }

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

    private void onDelete() {
        if (selectedRoom == null) {
            return;
        }

        int roomId = selectedRoom.getRoomId();
        List<Reservation> active = reservationService.getActiveReservationsForRoom(roomId);
        if (!active.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "Room #" + roomId + " can't be deleted: it has "
                    + active.size() + (active.size() == 1 ? " active reservation" : " active reservations")
                    + "." + activeListText(active)
                    + "\n\nCancel or complete them first, or set the room to Maintenance instead.",
                    "Room In Use",
                    javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }

        confirmAction("Confirm Delete",
                "Delete room #" + roomId + "?\nThis cannot be undone.",
                () -> {
                    if (roomService.deleteRoom(roomId)) {
                        Toast.show(this, "Room deleted.", "Green");
                    } else {
                        Toast.show(this, "Couldn't delete the room: saving to rooms.json failed.", "Red");
                    }
                    clearSelection();
                    refreshTable();
                });
    }

    private void onDeleteAll() {
        List<Room> all = new ArrayList<>(roomService.getAllRooms());
        if (all.isEmpty()) {
            return;
        }

        Object typed = javax.swing.JOptionPane.showInputDialog(this,
                "This will permanently delete every room that has no active reservation.\n"
                + "Rooms with upcoming or current guests are kept.\n"
                + "Type DELETE to confirm:",
                "Delete All Rooms", javax.swing.JOptionPane.WARNING_MESSAGE, null, null, "");
        if (typed == null) {
            return;
        }
        if (!"DELETE".equals(typed.toString().trim())) {
            Toast.show(this, "Nothing was deleted (you didn't type DELETE).", "neutral");
            return;
        }

        int deleted = 0;
        int inUse = 0;
        int failed = 0;
        for (Room r : all) {
            if (!reservationService.getActiveReservationsForRoom(r.getRoomId()).isEmpty()) {
                inUse++;
                continue;
            }
            if (roomService.deleteRoom(r.getRoomId())) {
                deleted++;
            } else {
                failed++;
            }
        }

        if (inUse > 0) {
            Toast.show(this, inUse + " room(s) skipped: still have active reservations.", "neutral");
        }
        if (failed > 0) {
            Toast.show(this, failed + " room(s) couldn't be deleted: saving failed.", "Red");
        }
        if (inUse == 0 && failed == 0) {
            Toast.show(this, deleted + " room(s) deleted.", "Green");
        }
        clearSelection();
        refreshTable();
    }

    private String activeListText(List<Reservation> active) {
        StringBuilder list = new StringBuilder();
        for (int i = 0; i < Math.min(active.size(), 5); i++) {
            Reservation r = active.get(i);
            list.append("\n  • #").append(String.format("%03d", r.getReservationId()))
                    .append("  ").append(r.getCustomerName())
                    .append("  (").append(r.getCheckIn()).append(" → ").append(r.getCheckOut())
                    .append(", ").append(r.getStatus()).append(")");
        }
        if (active.size() > 5) {
            list.append("\n  … and ").append(active.size() - 5).append(" more");
        }
        return list.toString();
    }

    private void onEdit() {
        if (selectedRoom == null) {
            return;
        }
        parent.showPanel(new updateRoomFormPanel(parent, selectedRoom));
    }

    public void search(String query) {
        currentQuery = (query == null) ? "" : query.trim().toLowerCase();
        clearSelection();
        refreshTable();
    }

    private List<Room> filter(List<Room> list, String q) {
        if (q.isEmpty()) {
            return list;
        }
        return list.stream()
                .filter(r -> matches(r, q))
                .collect(Collectors.toList());
    }

    private boolean matches(Room r, String q) {
        return has(String.valueOf(r.getRoomId()), q)
                || has(r.getRoomType(), q)
                || has(r.getStatus(), q);
    }

    private boolean has(String value, String q) {
        return Objects.toString(value, "").toLowerCase().contains(q);
    }

    public void refreshTable() {

        List<Room> all = roomService.getAllRooms();
        populateTypeFilter(all);

        List<Room> rooms = filter(all, currentQuery).stream()
                .filter(this::matchesFilters)
                .collect(Collectors.toList());

        lblTotalRooms.setText(
                rooms.size() + (rooms.size() == 1 ? " room" : " rooms")
        );

        loadTable(rooms);
    }

    private void loadTable(List<Room> rooms) {
        DefaultTableModel model = (DefaultTableModel) roomTable.getModel();
        model.setRowCount(0);
        int count = 1;

        for (Room r : rooms) {
            model.addRow(new Object[]{
                String.format("%03d", count++),
                r.getRoomId(),
                r.getRoomType(),
                String.format("₱%,.2f", r.getPrice()),
                r.getStatus()
            });
        }
        jScrollPane1.getViewport().repaint();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane1 = new javax.swing.JScrollPane();
        roomTable = new javax.swing.JTable();
        jPanel3 = new javax.swing.JPanel();
        lblSelected = new javax.swing.JLabel();
        selectionBar = new javax.swing.JPanel();
        btnEdit = new javax.swing.JButton();
        btnDelete = new javax.swing.JButton();
        btnDeleteAll = new javax.swing.JButton();
        lblTotalRooms = new javax.swing.JLabel();

        setBackground(new java.awt.Color(30, 36, 66));

        jScrollPane1.setBackground(new java.awt.Color(30, 36, 66));

        roomTable.setBackground(new java.awt.Color(58, 69, 91));
        roomTable.setForeground(new java.awt.Color(255, 255, 255));
        roomTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "#", "Room ID", "Type", "Price", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, true, true, true, true
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        roomTable.setRowHeight(25);
        roomTable.setRowMargin(5);
        roomTable.setShowGrid(false);
        jScrollPane1.setViewportView(roomTable);

        jPanel3.setBackground(new java.awt.Color(30, 36, 66));

        lblSelected.setBackground(new java.awt.Color(255, 255, 255));
        lblSelected.setForeground(new java.awt.Color(255, 255, 255));
        lblSelected.setText("Select a row to edit/delete");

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
                .addGap(85, 85, 85)
                .addComponent(btnEdit)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 12, Short.MAX_VALUE)
                .addComponent(btnDelete)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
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
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        lblTotalRooms.setBackground(new java.awt.Color(255, 255, 255));
        lblTotalRooms.setForeground(new java.awt.Color(255, 255, 255));
        lblTotalRooms.setText("total rooms");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addComponent(lblSelected, javax.swing.GroupLayout.PREFERRED_SIZE, 297, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblTotalRooms)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 47, Short.MAX_VALUE)
                .addComponent(selectionBar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(selectionBar, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblSelected, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblTotalRooms)))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane1)
            .addComponent(jPanel3, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 381, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditActionPerformed

    }//GEN-LAST:event_btnEditActionPerformed

    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed

    }//GEN-LAST:event_btnDeleteActionPerformed

    private void btnDeleteAllActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteAllActionPerformed

    }//GEN-LAST:event_btnDeleteAllActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnDelete;
    private javax.swing.JButton btnDeleteAll;
    private javax.swing.JButton btnEdit;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblSelected;
    private javax.swing.JLabel lblTotalRooms;
    private javax.swing.JTable roomTable;
    private javax.swing.JPanel selectionBar;
    // End of variables declaration//GEN-END:variables
}
