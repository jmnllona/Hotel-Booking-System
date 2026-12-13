/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package com.mycompany.hotel_booking_system.room_panels;

import com.mycompany.hotel_booking_system.MainFrame;
import com.mycompany.hotel_booking_system.Service.RoomService;
import com.mycompany.hotel_booking_system.models.Room;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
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
public class roomsTablePanel extends javax.swing.JPanel {

    private static final Color CONTENT_BG = new Color(24, 29, 54);
    private static final Color ROW_EVEN = new Color(36, 42, 74);
    private static final Color ROW_ODD = new Color(43, 50, 86);
    private static final Color ROW_SELECTED = new Color(72, 83, 134);
    private static final Color HEADER_BG = new Color(19, 23, 44);
    private static final Color BORDER_COLOR = new Color(58, 67, 110);
    private static final Color ACCENT_YELLOW = new Color(250, 204, 21);
    private static final Color TEXT_LIGHT = new Color(241, 245, 249);
    private static final Color TEXT_MUTED = new Color(180, 190, 215);
    private static final Color TEXT_FAINT = new Color(120, 132, 168);
    private static final String DEFAULT_SELECTION_TEXT = "Select a row to edit/delete";
    private static final int PRICE_COL = 3;

    private final RoomService roomService = new RoomService("data/rooms.json");
    private final MainFrame parent;
    private Room selectedRoom;
    private String currentQuery = "";

    /**
     * Creates new form roomsTablePanell
     */
    public roomsTablePanel(MainFrame parent) {
        initComponents();
        roomTable.setDefaultEditor(Object.class, null);
        installEmptyStateViewport();

        this.parent = parent;

        applyTheme();
        styleTableColumns();
        initSelectionBar();
        initRowListener();
        refreshTable();
    }

    private void applyTheme() {
        setBackground(CONTENT_BG);
        jPanel3.setBackground(CONTENT_BG);
        selectionBar.setBackground(CONTENT_BG);

        lblSelected.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSelected.setForeground(TEXT_MUTED);
        lblTotalRooms.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTotalRooms.setForeground(ACCENT_YELLOW);

        styleActionButton(btnEdit, new Color(72, 83, 134), TEXT_LIGHT);
        styleActionButton(btnDelete, new Color(185, 28, 28), Color.WHITE);
        styleActionButton(btnDeleteAll, new Color(127, 29, 29), Color.WHITE);

        jScrollPane1.setBackground(CONTENT_BG);
        jScrollPane1.getViewport().setBackground(CONTENT_BG);
        jScrollPane1.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        styleScrollBar(jScrollPane1.getVerticalScrollBar());
        styleScrollBar(jScrollPane1.getHorizontalScrollBar());
        javax.swing.JPanel corner = new javax.swing.JPanel();
        corner.setBackground(HEADER_BG);
        jScrollPane1.setCorner(javax.swing.JScrollPane.UPPER_RIGHT_CORNER, corner);

        // let the table stretch to fill the available height (no gap below it)
        removeAll();
        setLayout(new java.awt.BorderLayout(0, 8));
        add(jPanel3, java.awt.BorderLayout.NORTH);
        add(jScrollPane1, java.awt.BorderLayout.CENTER);

        roomTable.setBackground(ROW_EVEN);
        roomTable.setForeground(TEXT_LIGHT);
        roomTable.setSelectionBackground(ROW_SELECTED);
        roomTable.setSelectionForeground(ACCENT_YELLOW);
        roomTable.setGridColor(BORDER_COLOR);
        roomTable.setRowHeight(32);
        roomTable.setIntercellSpacing(new Dimension(0, 1));
        roomTable.setShowHorizontalLines(true);
        roomTable.setShowVerticalLines(false);
        roomTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JTableHeader header = roomTable.getTableHeader();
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
                if (column == PRICE_COL) {
                    // header lines up with the right-aligned prices
                    label.setHorizontalAlignment(SwingConstants.RIGHT);
                    label.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR),
                            BorderFactory.createEmptyBorder(0, 0, 0, 28)));
                } else {
                    label.setHorizontalAlignment(SwingConstants.CENTER);
                    label.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR));
                }
                return label;
            }
        });
    }

    // shows a friendly message in the table area when there are no rows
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
        jScrollPane1.setViewport(viewport);
        viewport.setView(roomTable);
    }

    // dark, slim scrollbar to match the theme
    private void styleScrollBar(javax.swing.JScrollBar bar) {
        bar.setBackground(CONTENT_BG);
        bar.setPreferredSize(bar.getOrientation() == javax.swing.JScrollBar.VERTICAL
                ? new Dimension(10, 0) : new Dimension(0, 10));
        bar.setUnitIncrement(16);
        bar.setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                thumbColor = BORDER_COLOR;
                trackColor = CONTENT_BG;
            }

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return zeroButton();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return zeroButton();
            }

            private JButton zeroButton() {
                JButton b = new JButton();
                b.setPreferredSize(new Dimension(0, 0));
                b.setMinimumSize(new Dimension(0, 0));
                b.setMaximumSize(new Dimension(0, 0));
                return b;
            }

            @Override
            protected void paintThumb(Graphics g, javax.swing.JComponent c, java.awt.Rectangle r) {
                if (r.isEmpty()) {
                    return;
                }
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isDragging ? ROW_SELECTED : thumbColor);
                g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 8, 8);
                g2.dispose();
            }

            @Override
            protected void paintTrack(Graphics g, javax.swing.JComponent c, java.awt.Rectangle r) {
                g.setColor(trackColor);
                g.fillRect(r.x, r.y, r.width, r.height);
            }
        });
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

    // ---------- center align ALL columns + green/red status dot ----------
    private void styleTableColumns() {
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                if (column == PRICE_COL) {
                    // money reads best right-aligned so the digits line up
                    label.setHorizontalAlignment(SwingConstants.RIGHT);
                    label.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 28));
                } else {
                    label.setHorizontalAlignment(SwingConstants.CENTER);
                    label.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                }
                if (isSelected) {
                    label.setBackground(ROW_SELECTED);
                    label.setForeground(ACCENT_YELLOW);
                } else {
                    label.setBackground(row % 2 == 0 ? ROW_EVEN : ROW_ODD);
                    // the row counter is secondary info, so it's dimmer
                    label.setForeground(column == 0 ? TEXT_FAINT : TEXT_LIGHT);
                }
                return label;
            }
        };
        for (int i = 0; i < roomTable.getColumnCount(); i++) {
            roomTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        // narrow "#" column; Room ID is the real identifier
        javax.swing.table.TableColumn numCol = roomTable.getColumnModel().getColumn(0);
        numCol.setPreferredWidth(56);
        numCol.setMaxWidth(70);

        // Custom centered renderer with colored dot for the Status column (index 4)
        DefaultTableCellRenderer statusRenderer = new DefaultTableCellRenderer() {
            private final Icon greenDot = createDotIcon(new Color(74, 222, 128), 9);
            private final Icon redDot = createDotIcon(new Color(248, 113, 113), 9);

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setIconTextGap(6);
                if (isSelected) {
                    label.setBackground(ROW_SELECTED);
                    label.setForeground(ACCENT_YELLOW);
                } else {
                    label.setBackground(row % 2 == 0 ? ROW_EVEN : ROW_ODD);
                    label.setForeground(TEXT_LIGHT);
                }

                String status = (value == null) ? "" : value.toString().trim();
                if ("Available".equalsIgnoreCase(status)) {
                    label.setIcon(greenDot);
                } else if ("Maintenance".equalsIgnoreCase(status)) {
                    label.setIcon(redDot);
                } else {
                    label.setIcon(null);
                }
                return label;
            }
        };
        roomTable.getColumnModel().getColumn(4).setCellRenderer(statusRenderer);
    }

    private Icon createDotIcon(Color color, int size) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.fillOval(x, y, size, size);
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return size;
            }

            @Override
            public int getIconHeight() {
                return size;
            }
        };
    }

    // ---------- selection bar ----------
    private void initSelectionBar() {
        selectionBar.setVisible(false);
        btnEdit.addActionListener(e -> onEdit());
        btnDelete.addActionListener(e -> onDelete());
    }

    // ---------- row listener ----------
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
            lblSelected.setText("Selected: Room #" + selectedRoom.getRoomId()
                    + " - " + selectedRoom.getRoomType());
            selectionBar.setVisible(true);
        });
    }

    private void clearSelection() {
        selectedRoom = null;
        lblSelected.setForeground(TEXT_MUTED);
        lblSelected.setText(DEFAULT_SELECTION_TEXT);
        selectionBar.setVisible(false);
    }

    // ---------- delete ----------
    private void onDelete() {
        if (selectedRoom == null) {
            return;
        }

        // a room that still has upcoming/current guests can't be deleted
        int roomId = selectedRoom.getRoomId();
        List<com.mycompany.hotel_booking_system.models.Reservation> active
                = new com.mycompany.hotel_booking_system.Service.ReservationService()
                        .getActiveReservationsForRoom(roomId);
        if (!active.isEmpty()) {
            StringBuilder list = new StringBuilder();
            for (int i = 0; i < Math.min(active.size(), 5); i++) {
                var r = active.get(i);
                list.append("\n  • #").append(String.format("%03d", r.getReservationId()))
                        .append("  ").append(r.getCustomerName())
                        .append("  (").append(r.getCheckIn()).append(" → ").append(r.getCheckOut())
                        .append(", ").append(r.getStatus()).append(")");
            }
            if (active.size() > 5) {
                list.append("\n  … and ").append(active.size() - 5).append(" more");
            }
            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "Room #" + roomId + " can't be deleted: it has "
                    + active.size() + (active.size() == 1 ? " active reservation" : " active reservations")
                    + "." + list
                    + "\n\nCancel or complete them first, or set the room to Maintenance instead.",
                    "Room In Use",
                    javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }

        int choice = javax.swing.JOptionPane.showConfirmDialog(
                this,
                "Delete room #" + roomId
                + "?\nThis cannot be undone.",
                "Confirm Delete",
                javax.swing.JOptionPane.YES_NO_OPTION,
                javax.swing.JOptionPane.WARNING_MESSAGE);

        if (choice == javax.swing.JOptionPane.YES_OPTION) {
            if (roomService.deleteRoom(roomId)) {
                com.mycompany.hotel_booking_system.utils.Toast.show(this, "Room deleted.", "Green");
            } else {
                com.mycompany.hotel_booking_system.utils.Toast.show(this,
                        "Couldn't delete the room: saving to rooms.json failed.", "Red");
            }
            clearSelection();
            refreshTable();
        }
    }

    // ---------- edit ----------
    private void onEdit() {
        if (selectedRoom == null) {
            return;
        }
        parent.showPanel(new updateRoomFormPanel(parent, selectedRoom));
    }

    // called by the search bar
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

    // matches room ID, type, price, or status
    private boolean matches(Room r, String q) {
        return has(String.valueOf(r.getRoomId()), q)
                || has(r.getRoomType(), q)
                || has(r.getStatus(), q);
    }

    private boolean has(String value, String q) {
        return Objects.toString(value, "").toLowerCase().contains(q);
    }

    // reload from the service, keeping the current search applied
    public void refreshTable() {

        List<Room> rooms
                = filter(roomService.getAllRooms(), currentQuery);

        lblTotalRooms.setText(
                "Total Rooms: " + rooms.size()
        );

        loadTable(rooms);
    }

    // fills the table with whatever list you pass in
    private void loadTable(List<Room> rooms) {
        DefaultTableModel model = (DefaultTableModel) roomTable.getModel();
        model.setRowCount(0);
        int count = 1;

        for (Room r : rooms) {
            model.addRow(new Object[]{
                String.format("%03d", count++),
                r.getRoomId(),
                r.getRoomType(),
                String.format("\u20B1%,.2f", r.getPrice()),
                r.getStatus()
            });
        }
        jScrollPane1.getViewport().repaint();   // refresh the empty-state message
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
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
        // TODO add your handling code here:
    }//GEN-LAST:event_btnEditActionPerformed

    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnDeleteActionPerformed

    private void btnDeleteAllActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteAllActionPerformed
        // TODO add your handling code here:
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