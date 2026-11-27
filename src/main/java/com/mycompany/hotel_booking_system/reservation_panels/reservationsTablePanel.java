/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package com.mycompany.hotel_booking_system.reservation_panels;

import com.mycompany.hotel_booking_system.MainFrame;
import com.mycompany.hotel_booking_system.reservation_panels.updateReservationPanel;
import com.mycompany.hotel_booking_system.models.Reservation;
import com.mycompany.hotel_booking_system.Service.ReservationService;
import java.util.List;
import java.util.Optional;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author jeral
 */
public class reservationsTablePanel extends javax.swing.JPanel {

    private final ReservationService reservationService = new ReservationService("data/reservations.json");
    private final MainFrame parent;
    private Reservation selectedReservation;

    /**
     * Creates new form reservationsTablePanel
     */
    public reservationsTablePanel(MainFrame parent) {
        initComponents();

        this.parent = parent;
        List<Reservation> reservations = reservationService.getAllReservations();
        DefaultTableModel model = (DefaultTableModel) reservationTable.getModel();

        // Loop through reservations
        for (Reservation r : reservations) {

            model.addRow(new Object[]{
                r.getReservationId(),
                r.getCustomerName(),
                r.getRoomId(),
                r.getCheckIn(),
                r.getCheckOut(),
                r.getTotalPrice(),
                r.getStatus()
            });
        }
        
        
        
        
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
        
        reservationTable.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);

        reservationTable.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;

            int viewRow = reservationTable.getSelectedRow();
            if (viewRow == -1) {
                clearSelection();
                return;
            }

            int modelRow = reservationTable.convertRowIndexToModel(viewRow);
            int id = Integer.parseInt(reservationTable.getModel().getValueAt(modelRow, 0).toString());

           Optional<Reservation> sr = reservationService.getReservationById(id);
            if (sr.isEmpty()) return;
            selectedReservation = sr.get();

            lblSelected.setText("Selected: Reservation #" + selectedReservation.getReservationId()
                    + " - " + selectedReservation.getCustomerName());
            selectionBar.setVisible(true);
        });
    }

    private void clearSelection() {
        selectedReservation = null;
        lblSelected.setText("No reservation selected");
        selectionBar.setVisible(false);
    }

    // ---------- delete ----------
    private void onDelete() {
        if (selectedReservation == null) return;

        int choice = javax.swing.JOptionPane.showConfirmDialog(
                this,
                "Delete reservation #" + selectedReservation.getReservationId()
                        + " for " + selectedReservation.getCustomerName() + "?\nThis cannot be undone.",
                "Confirm Delete",
                javax.swing.JOptionPane.YES_NO_OPTION,
                javax.swing.JOptionPane.WARNING_MESSAGE);

        if (choice == javax.swing.JOptionPane.YES_OPTION) {
            reservationService.deleteReservation(selectedReservation.getReservationId());
            clearSelection();
            refreshTable();
        }
    }

    // ---------- edit ----------
    private void onEdit() {
        if (selectedReservation == null) return;
        parent.showPanel(new updateReservationPanel(parent ,selectedReservation)); ;
    }

    // ---------- reload table ----------
    public void refreshTable() {
        
           List<Reservation> reservations = reservationService.getAllReservations();
        DefaultTableModel model = (DefaultTableModel) reservationTable.getModel();

        model.setRowCount(0);
        for (Reservation r : reservations) {

            model.addRow(new Object[]{
                r.getReservationId(),
                r.getCustomerName(),
                r.getRoomId(),
                r.getCheckIn(),
                r.getCheckOut(),
                r.getTotalPrice(),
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
        reservationTable = new javax.swing.JTable();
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
    private javax.swing.JTable reservationTable;
    private javax.swing.JPanel selectionBar;
    // End of variables declaration//GEN-END:variables
}
