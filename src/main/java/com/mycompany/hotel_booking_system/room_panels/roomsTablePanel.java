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
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author jeral
 */
public class roomsTablePanel extends javax.swing.JPanel {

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

        this.parent = parent;

        styleTableColumns();
        initSelectionBar();
        initRowListener();
        refreshTable();
    }

    // ---------- center align ALL columns + green/red status dot ----------
    private void styleTableColumns() {
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < roomTable.getColumnCount(); i++) {
            roomTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        // Custom centered renderer with colored dot for the Status column (index 4)
        DefaultTableCellRenderer statusRenderer = new DefaultTableCellRenderer() {
            private final Icon greenDot = createDotIcon(new Color(0, 140, 0), 9);
            private final Icon redDot = createDotIcon(new Color(235, 0, 0), 9);

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setIconTextGap(6);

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

            lblSelected.setText("Selected: Room #" + selectedRoom.getRoomId()
                    + " - " + selectedRoom.getRoomType());
            selectionBar.setVisible(true);
        });
    }

    private void clearSelection() {
        selectedRoom = null;
        lblSelected.setText("No room selected");
        selectionBar.setVisible(false);
    }

    // ---------- delete ----------
    private void onDelete() {
        if (selectedRoom == null) {
            return;
        }

        int choice = javax.swing.JOptionPane.showConfirmDialog(
                this,
                "Delete room #" + selectedRoom.getRoomId()
                + "?\nThis cannot be undone.",
                "Confirm Delete",
                javax.swing.JOptionPane.YES_NO_OPTION,
                javax.swing.JOptionPane.WARNING_MESSAGE);

        if (choice == javax.swing.JOptionPane.YES_OPTION) {
            roomService.deleteRoom(selectedRoom.getRoomId());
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
