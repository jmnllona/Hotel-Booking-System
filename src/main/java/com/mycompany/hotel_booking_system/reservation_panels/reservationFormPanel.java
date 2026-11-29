/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package com.mycompany.hotel_booking_system.reservation_panels;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Date;

import com.mycompany.hotel_booking_system.MainFrame;
import com.mycompany.hotel_booking_system.Service.ReservationService;
import com.mycompany.hotel_booking_system.Service.RoomService;
import com.mycompany.hotel_booking_system.models.Reservation;
import com.mycompany.hotel_booking_system.models.Room;
import com.mycompany.hotel_booking_system.utils.Toast;

/**
 *
 * @author jeral
 */
public class reservationFormPanel extends javax.swing.JPanel {

    private RoomService roomService = new RoomService("data/rooms.json");
    private ReservationService reservationService = new ReservationService("data/reservations.json");
    private MainFrame parent;

    /**
     * Creates new form reservationFormPanel
     */
    private double calculateTotalPrice(double roomPrice) {

        Date checkIn = dateCheckIn.getDate();
        Date checkOut = dateCheckOut.getDate();

        if (checkIn == null || checkOut == null) {
            lblTotalPrice.setText("₱0.00");
            return 0;
        }

        LocalDate start = checkIn.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();

        LocalDate end = checkOut.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();

        long nights = ChronoUnit.DAYS.between(start, end);

        if (nights <= 0) {
            lblTotalPrice.setText("Invalid dates");
            return 0;
        }

        double totalPrice = roomPrice * nights;
        System.out.println(totalPrice);
        System.out.println(start);
        System.out.println(end);
        System.out.println(checkIn);
        System.out.println(checkOut);

        return totalPrice;
    }

    private void updatePricePreview() {
        Room selectedRoom = (Room) cmbRoom.getSelectedItem();
        if (selectedRoom == null) {
            if (dateCheckIn.getDate() == null || dateCheckOut.getDate() == null) {
                lblTotalPrice.setText("₱0.00");
            } else if (!dateCheckOut.getDate().after(dateCheckIn.getDate())) {
                lblTotalPrice.setText("Invalid dates");
            } else {
                lblTotalPrice.setText("₱0.00");
            }
            return;
        }

        Date checkIn = dateCheckIn.getDate();
        Date checkOut = dateCheckOut.getDate();
        if (checkIn == null || checkOut == null) {
            lblTotalPrice.setText(String.format("₱%.2f", selectedRoom.getPrice()));
            return;
        }

        double totalPrice = calculateTotalPrice(selectedRoom.getPrice());
        if (totalPrice > 0) {
            lblTotalPrice.setText(String.format("₱%.2f", totalPrice));
        }
    }

    private String validateForm() {
        if (jTextField1.getText().isBlank()) {
            return "Enter the customer's name.";
        }
        if (cmbRoom.getSelectedItem() == null) {
            return "Pick your dates first, then select a room.";
        }
        if (dateCheckIn.getDate() == null || dateCheckOut.getDate() == null) {
            return "Pick both dates.";
        }
        if (!dateCheckOut.getDate().after(dateCheckIn.getDate())) {
            return "Check-out must be after check-in.";
        }
        return null;   // no errors
    }

    public reservationFormPanel(MainFrame parent) {
        initComponents();
        this.parent = parent;

        cmbStatus.removeAllItems();
        cmbStatus.addItem("Pending");
        cmbStatus.addItem("Confirmed");

        cmbRoom.addActionListener(e -> updatePricePreview());
        dateCheckIn.addPropertyChangeListener("date", e -> {
            loadAvailableRooms();
            updatePricePreview();
        });
        dateCheckOut.addPropertyChangeListener("date", e -> {
            loadAvailableRooms();
            updatePricePreview();
        });

        loadAvailableRooms();
        updatePricePreview();
    }

    private String toIso(Date d) {
        return d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate().toString();
    }

    private void loadAvailableRooms() {
        Room previous = (Room) cmbRoom.getSelectedItem();
        cmbRoom.removeAllItems();

        Date in = dateCheckIn.getDate();
        Date out = dateCheckOut.getDate();

        // no room list until both dates are valid
        if (in == null || out == null || !out.after(in)) {
            cmbRoom.setEnabled(false);
            return;
        }

        String checkIn = toIso(in);
        String checkOut = toIso(out);

        for (Room r : roomService.getAvailableRooms()) {   // must skip Maintenance rooms
            if (reservationService.isRoomAvailable(r.getRoomId(), checkIn, checkOut)) {
                cmbRoom.addItem(r);
            }
        }
        cmbRoom.setEnabled(cmbRoom.getItemCount() > 0);

        // keep the previously chosen room if it's still free on the new dates
        if (previous != null) {
            for (int i = 0; i < cmbRoom.getItemCount(); i++) {
                if (cmbRoom.getItemAt(i).getRoomId() == previous.getRoomId()) {
                    cmbRoom.setSelectedIndex(i);
                    break;
                }
            }
        }

        if (cmbRoom.getItemCount() == 0) {
            Toast.show(this, "No rooms available for those dates.", "Red");
        }
    }

    public void clearForm() {
        jTextField1.setText("");                 // customer name
        loadAvailableRooms();                    // refresh rooms, selects the first one
        dateCheckIn.setDate(null);
        dateCheckOut.setDate(null);
        lblTotalPrice.setText("₱0.00");
        if (cmbStatus.getItemCount() > 0) {
            cmbStatus.setSelectedIndex(0);       // back to "Pending"
        }
        jTextField1.requestFocusInWindow();      // cursor back on the name field
    }

    public void onDiscard() {

        int choice = javax.swing.JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to discard your changes?",
                "Discard Changes",
                javax.swing.JOptionPane.YES_NO_OPTION,
                javax.swing.JOptionPane.QUESTION_MESSAGE);

        if (choice == javax.swing.JOptionPane.YES_OPTION) {

            parent.showPanel(new reservationManagementPanel(parent));
        }
    }

    private boolean checkRoomAvailable(int roomId, String checkIn, String checkOut) {
        if (!reservationService.isRoomAvailable(roomId, checkIn, checkOut)) {
            Toast.show(
                    this,
                    "Room " + roomId + " is not available on the chosen dates\n("
                    + checkIn + " to " + checkOut + ").\nPlease pick other dates or another room.",
                    "Red");
            return false;
        }
        return true;
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        cmbRoom = new javax.swing.JComboBox<>();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        lblTotalPrice = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        cmbStatus = new javax.swing.JComboBox<>();
        clearButton = new javax.swing.JButton();
        saveButton = new javax.swing.JButton();
        dateCheckIn = new com.toedter.calendar.JDateChooser();
        dateCheckOut = new com.toedter.calendar.JDateChooser();

        setBackground(new java.awt.Color(30, 36, 66));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("New Reservation");

        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("Customer's name:");

        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setText("Room:");

        cmbRoom.addActionListener(this::cmbRoomActionPerformed);

        jLabel4.setForeground(new java.awt.Color(255, 255, 255));
        jLabel4.setText("Check-in-Date");

        jLabel5.setForeground(new java.awt.Color(255, 255, 255));
        jLabel5.setText("Check-out-Date:");

        jLabel6.setForeground(new java.awt.Color(255, 255, 255));
        jLabel6.setText("Status:");

        lblTotalPrice.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblTotalPrice.setForeground(new java.awt.Color(204, 255, 204));
        lblTotalPrice.setText("$10000");

        jLabel8.setForeground(new java.awt.Color(255, 255, 255));
        jLabel8.setText("Price:");

        cmbStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        clearButton.setBackground(new java.awt.Color(204, 204, 255));
        clearButton.setText("Cancel");
        clearButton.addActionListener(this::clearButtonActionPerformed);

        saveButton.setBackground(new java.awt.Color(204, 255, 204));
        saveButton.setText("Save Reservation");
        saveButton.addActionListener(this::saveButtonActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(51, 51, 51)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 256, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5)
                    .addComponent(jLabel4)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel6)
                            .addComponent(clearButton)
                            .addComponent(jLabel2)
                            .addComponent(jLabel8)
                            .addComponent(jLabel3))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 267, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(cmbRoom, javax.swing.GroupLayout.PREFERRED_SIZE, 146, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(dateCheckIn, javax.swing.GroupLayout.PREFERRED_SIZE, 146, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(dateCheckOut, javax.swing.GroupLayout.PREFERRED_SIZE, 146, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(lblTotalPrice))
                                .addComponent(saveButton, javax.swing.GroupLayout.Alignment.TRAILING))
                            .addComponent(cmbStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 146, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(53, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addGap(28, 28, 28)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(cmbRoom, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel4, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(dateCheckIn, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel5)
                    .addComponent(dateCheckOut, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(35, 35, 35)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTotalPrice)
                    .addComponent(jLabel8))
                .addGap(31, 31, 31)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(cmbStatus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 67, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(clearButton)
                    .addComponent(saveButton))
                .addGap(18, 18, 18))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void cmbRoomActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbRoomActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbRoomActionPerformed

    private void saveButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_saveButtonActionPerformed

        String error = validateForm();
        if (error != null) {
            System.err.print(error);
            Toast.show(this, error, "Red");
            return;
        }
        // everything is valid, build the Reservation

        //check in , check out date
        String checkInDate = toIso(dateCheckIn.getDate());
        String checkOutDate = toIso(dateCheckOut.getDate());

        int reservationId = reservationService.generateNextId();
        String customerName = jTextField1.getText();
        Room selectedRoom = (Room) cmbRoom.getSelectedItem();
        int roomId = selectedRoom.getRoomId();
        String status = cmbStatus.getSelectedItem().toString();
        double price = calculateTotalPrice(selectedRoom.getPrice());
        lblTotalPrice.setText(String.format("₱%.2f", price));

        if (!checkRoomAvailable(roomId, checkInDate, checkOutDate)) {
            return;
        }

        Reservation newReservation = new Reservation(reservationId, customerName, roomId, checkInDate, checkOutDate, price, status);

        reservationService.addReservation(newReservation);

        Toast.show(this, "New Reservation Created!", "Green");

        parent.showPanel(new reservationManagementPanel(parent));

        // TODO add your handling code here:
    }//GEN-LAST:event_saveButtonActionPerformed

    private void clearButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_clearButtonActionPerformed
        onDiscard(); // TODO add your handling code here:
    }//GEN-LAST:event_clearButtonActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton clearButton;
    private javax.swing.JComboBox<Room> cmbRoom;
    private javax.swing.JComboBox<String> cmbStatus;
    private com.toedter.calendar.JDateChooser dateCheckIn;
    private com.toedter.calendar.JDateChooser dateCheckOut;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JLabel lblTotalPrice;
    private javax.swing.JButton saveButton;
    // End of variables declaration//GEN-END:variables
}