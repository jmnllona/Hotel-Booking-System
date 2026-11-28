/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package com.mycompany.hotel_booking_system.room_panels;

import com.mycompany.hotel_booking_system.MainFrame;
import com.mycompany.hotel_booking_system.models.Room;
import com.mycompany.hotel_booking_system.Service.RoomService;
import java.util.List;
import java.util.Optional;
import javax.swing.table.DefaultTableModel;
import java.util.Objects;
import java.util.stream.Collectors;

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
     * Creates new form reservationsTablePanel
     */
    public roomsTablePanel(MainFrame parent) {
        initComponents();

        this.parent = parent;

        initSelectionBar();
        initRowListener();
        refreshTable();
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
            int id = Integer.parseInt(roomTable.getModel().getValueAt(modelRow, 0).toString());

            Optional<Room> sr = roomService.findById(id);
            if (sr.isEmpty()) {
                return;
            }
            selectedRoom = sr.get();

            lblSelected.setText("Selected: Reservation #" + selectedRoom.getRoomId()
                    + " - " + selectedRoom.getRoomType());
            selectionBar.setVisible(true);
        });
    }

    private void clearSelection() {
        selectedRoom = null;
        lblSelected.setText("No reservation selected");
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
        parent.showPanel(new updateRoomFormPanel(parent, selectedRoom));;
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
        loadTable(filter(roomService.getAllRooms(), currentQuery));
    }

// fills the table with whatever list you pass in
    private void loadTable(List<Room> rooms) {
        DefaultTableModel model = (DefaultTableModel) roomTable.getModel();
        model.setRowCount(0);
        for (Room r : rooms) {
            model.addRow(new Object[]{
                r.getRoomId(),
                r.getRoomType(),
                r.getPrice(),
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
        jPanel1 = new javax.swing.JPanel();
        lblSelected = new javax.swing.JLabel();
        selectionBar = new javax.swing.JPanel();
        btnEdit = new javax.swing.JButton();
        btnDelete = new javax.swing.JButton();

        addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                handleFocus(evt);
            }
        });
        addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                handleKeypress(evt);
            }
        });

        roomTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Room ID", "Type", "Price", "Status"
            }
        ));
        roomTable.setRowHeight(25);
        roomTable.setRowMargin(5);
        roomTable.setShowGrid(false);
        jScrollPane1.setViewportView(roomTable);

        lblSelected.setText("Select a row to edit/delete");

        btnEdit.setBackground(new java.awt.Color(204, 204, 255));
        btnEdit.setText("Edit");
        btnEdit.addActionListener(this::btnEditActionPerformed);

        btnDelete.setBackground(new java.awt.Color(255, 204, 204));
        btnDelete.setText("Delete");
        btnDelete.addActionListener(this::btnDeleteActionPerformed);

        javax.swing.GroupLayout selectionBarLayout = new javax.swing.GroupLayout(selectionBar);
        selectionBar.setLayout(selectionBarLayout);
        selectionBarLayout.setHorizontalGroup(
            selectionBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(selectionBarLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnEdit)
                .addGap(18, 18, 18)
                .addComponent(btnDelete))
        );
        selectionBarLayout.setVerticalGroup(
            selectionBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(selectionBarLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(selectionBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnEdit)
                    .addComponent(btnDelete))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addComponent(lblSelected, javax.swing.GroupLayout.PREFERRED_SIZE, 297, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 279, Short.MAX_VALUE)
                .addComponent(selectionBar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(selectionBar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblSelected, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane1)
            .addComponent(jPanel1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 387, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void handleFocus(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_handleFocus
        // TODO add your handling code here:

    }//GEN-LAST:event_handleFocus

    private void handleKeypress(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_handleKeypress
        // TODO add your handling code here:


    }//GEN-LAST:event_handleKeypress

    private void btnEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnEditActionPerformed

    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnDeleteActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnDelete;
    private javax.swing.JButton btnEdit;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblSelected;
    private javax.swing.JTable roomTable;
    private javax.swing.JPanel selectionBar;
    // End of variables declaration//GEN-END:variables
}
