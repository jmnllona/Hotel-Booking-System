/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package com.mycompany.hotel_booking_system.reservation_panels;

import com.mycompany.hotel_booking_system.MainFrame;
import com.mycompany.hotel_booking_system.models.Reservation;
import com.mycompany.hotel_booking_system.Service.ReservationService;
import com.mycompany.hotel_booking_system.models.Room;
import com.mycompany.hotel_booking_system.Service.RoomService;
import com.mycompany.hotel_booking_system.utils.Toast;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.time.ZoneId;
import java.util.Date;
import java.util.Optional;

/**
 *
 * @author jeral
 */
public class updateReservationPanel extends javax.swing.JPanel {

    private MainFrame parent;
    private final RoomService roomService = new RoomService("data/rooms.json");
    private final ReservationService reservationService = new ReservationService("data/reservations.json");
    private Reservation reservation;

    // true while the form is being filled by code, so listeners don't react
    private boolean loading = false;

    // ---------- helpers ----------
    private String toIso(Date d) {
        return d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate().toString();
    }

    private boolean isCheckedIn() {
        return "Checked-In".equalsIgnoreCase(reservation.getStatus());
    }

    private boolean isCompleted() {
        return "Completed".equalsIgnoreCase(reservation.getStatus());
    }

    // ---------- fill the form ----------
    private void initializeReservation(Reservation reservation) {
        loading = true;

        IDlabel.setText(String.valueOf(reservation.getReservationId()));
        jTextField1.setText(reservation.getCustomerName());

        dateCheckIn.setDate(java.sql.Date.valueOf(reservation.getCheckIn()));
        dateCheckOut.setDate(java.sql.Date.valueOf(reservation.getCheckOut()));

        loadAvailableRooms();

        cmbStatus.setSelectedItem(reservation.getStatus());
        lblTotalPrice.setText(String.format("₱%.2f", reservation.getTotalPrice()));

        applyStatusLocks();
        loading = false;
    }

    // Checked-In: room, check-in date and status are locked (only name and check-out can change)
    // Completed: everything is read-only
    private void applyStatusLocks() {
        boolean locked = isCheckedIn() || isCompleted();

        cmbStatus.setEnabled(!locked);
        cmbRoom.setEnabled(!locked);
        dateCheckIn.setEnabled(!locked);

        dateCheckOut.setEnabled(!isCompleted());
        jTextField1.setEnabled(!isCompleted());
        saveButton.setEnabled(!isCompleted());
    }

    // ---------- rooms depend on the chosen dates ----------
    // The reservation's own room is always listed.
    // Other rooms are listed only if they are free on the chosen dates.
    private void loadAvailableRooms() {
        Room previous = (Room) cmbRoom.getSelectedItem();
        int preferredId = (previous != null) ? previous.getRoomId() : reservation.getRoomId();

        boolean wasLoading = loading;
        loading = true;
        try {
            cmbRoom.removeAllItems();

            Optional<Room> own = roomService.findById(reservation.getRoomId());
            if (own.isPresent()) {
                cmbRoom.addItem(own.get());
            } else {
                Toast.show(this, "Reservation Room not found.", "Red");
            }

            boolean roomLocked = isCheckedIn() || isCompleted();
            Date in = dateCheckIn.getDate();
            Date out = dateCheckOut.getDate();

            if (!roomLocked && in != null && out != null && out.after(in)) {
                String checkIn = toIso(in);
                String checkOut = toIso(out);

                for (Room r : roomService.getAvailableRooms()) {   // must skip Maintenance rooms
                    if (r.getRoomId() == reservation.getRoomId()) {
                        continue;                                   // already added above
                    }
                    if (reservationService.isRoomAvailable(
                            r.getRoomId(), checkIn, checkOut, reservation.getReservationId())) {
                        cmbRoom.addItem(r);
                    }
                }
            }

            // keep the previous choice if it is still in the list
            for (int i = 0; i < cmbRoom.getItemCount(); i++) {
                if (cmbRoom.getItemAt(i).getRoomId() == preferredId) {
                    cmbRoom.setSelectedIndex(i);
                    break;
                }
            }
        } finally {
            loading = wasLoading;
        }
    }

    private void onDatesChanged() {
        if (loading) {
            return;
        }
        loadAvailableRooms();
        updatePrice();
    }

    private void updatePrice() {
        Room r = (Room) cmbRoom.getSelectedItem();
        if (r == null) {
            lblTotalPrice.setText("₱0.00");
            return;
        }
        double price = calculateTotalPrice(r.getPrice());   // shows "Invalid dates" itself if needed
        if (price > 0) {
            lblTotalPrice.setText(String.format("₱%.2f", price));
        }
    }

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

        return roomPrice * nights;
    }

    private String validateForm() {
        if (jTextField1.getText().isBlank()) {
            return "Enter the customer's name.";
        }
        if (cmbRoom.getSelectedItem() == null) {
            return "Please select a room.";
        }
        if (dateCheckIn.getDate() == null || dateCheckOut.getDate() == null) {
            return "Pick both dates.";
        }
        if (!dateCheckOut.getDate().after(dateCheckIn.getDate())) {
            return "Check-out must be after check-in.";
        }
        return null;   // no errors
    }

    /**
     * Creates new form updateReservationPanel
     */
    public updateReservationPanel(MainFrame parent, Reservation reservation) {

        initComponents();
        this.parent = parent;
        this.reservation = reservation;

        // status choices depend on where the reservation is in its life
        cmbStatus.removeAllItems();
        if (isCheckedIn()) {
            cmbStatus.addItem("Checked-In");
        } else if (isCompleted()) {
            cmbStatus.addItem("Completed");
        } else {
            cmbStatus.addItem("Pending");
            cmbStatus.addItem("Confirmed");
            cmbStatus.addItem("Cancelled");
        }

        initializeReservation(this.reservation);

        // listeners are added after filling the form
        dateCheckIn.addPropertyChangeListener("date", e -> onDatesChanged());
        dateCheckOut.addPropertyChangeListener("date", e -> onDatesChanged());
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

    // ignores this reservation itself, so it never conflicts with its own dates
    private boolean checkRoomAvailable(int roomId, String checkIn, String checkOut) {
        if (!reservationService.isRoomAvailable(roomId, checkIn, checkOut, reservation.getReservationId())) {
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

        jLabel6 = new javax.swing.JLabel();
        lblTotalPrice = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        cmbStatus = new javax.swing.JComboBox<>();
        jLabel1 = new javax.swing.JLabel();
        resetFormButton = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        saveButton = new javax.swing.JButton();
        dateCheckIn = new com.toedter.calendar.JDateChooser();
        jLabel3 = new javax.swing.JLabel();
        dateCheckOut = new com.toedter.calendar.JDateChooser();
        cmbRoom = new javax.swing.JComboBox<>();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        IDlabel = new javax.swing.JLabel();

        setBackground(new java.awt.Color(30, 36, 66));

        jLabel6.setForeground(new java.awt.Color(255, 255, 255));
        jLabel6.setText("Status:");

        lblTotalPrice.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblTotalPrice.setForeground(new java.awt.Color(204, 255, 204));
        lblTotalPrice.setText("$10000");

        jLabel8.setForeground(new java.awt.Color(255, 255, 255));
        jLabel8.setText("Price:");

        cmbStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("Update Reservation");

        resetFormButton.setBackground(new java.awt.Color(204, 204, 255));
        resetFormButton.setText("Discard Changes");
        resetFormButton.addActionListener(this::resetFormButtonActionPerformed);

        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("Customer's name:");

        saveButton.setBackground(new java.awt.Color(204, 255, 204));
        saveButton.setText("Save Reservation");
        saveButton.addActionListener(this::saveButtonActionPerformed);

        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setText("Room:");

        cmbRoom.addActionListener(this::cmbRoomActionPerformed);

        jLabel4.setForeground(new java.awt.Color(255, 255, 255));
        jLabel4.setText("Check-in-Date");

        jLabel5.setForeground(new java.awt.Color(255, 255, 255));
        jLabel5.setText("Check-out-Date:");

        jTextField1.addActionListener(this::jTextField1ActionPerformed);

        jLabel7.setForeground(new java.awt.Color(255, 255, 255));
        jLabel7.setText("Id:");

        IDlabel.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        IDlabel.setForeground(new java.awt.Color(255, 255, 255));
        IDlabel.setText("0");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(51, 51, 51)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 256, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel6)
                            .addComponent(resetFormButton)
                            .addComponent(jLabel8)
                            .addComponent(jLabel3)
                            .addComponent(jLabel5)
                            .addComponent(jLabel4)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(6, 6, 6)
                                .addComponent(jLabel7))
                            .addComponent(jLabel2))
                        .addGap(25, 25, 25)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(saveButton, javax.swing.GroupLayout.Alignment.TRAILING)
                                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                        .addComponent(dateCheckIn, javax.swing.GroupLayout.DEFAULT_SIZE, 146, Short.MAX_VALUE)
                                        .addComponent(dateCheckOut, javax.swing.GroupLayout.DEFAULT_SIZE, 146, Short.MAX_VALUE)
                                        .addComponent(lblTotalPrice))
                                    .addGap(121, 121, 121))
                                .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 243, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(cmbStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 146, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(IDlabel, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cmbRoom, javax.swing.GroupLayout.PREFERRED_SIZE, 243, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(257, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addGap(11, 11, 11)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(IDlabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel3)
                        .addGap(27, 27, 27)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel4)
                                .addGap(18, 18, 18)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(dateCheckOut, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel5))
                                .addGap(18, 18, 18)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(lblTotalPrice)
                                    .addComponent(jLabel8))
                                .addGap(31, 31, 31)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(jLabel6)
                                    .addComponent(cmbStatus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 41, Short.MAX_VALUE)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(resetFormButton)
                                    .addComponent(saveButton))
                                .addGap(18, 18, 18))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(dateCheckIn, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(cmbRoom, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void resetFormButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_resetFormButtonActionPerformed
        onDiscard();   // TODO add your handling code here:
    }//GEN-LAST:event_resetFormButtonActionPerformed

    private void saveButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_saveButtonActionPerformed

        String error = validateForm();
        if (error != null) {
            Toast.show(this, error, "Red");
            return;
        }

        // everything is valid, build the updated Reservation
        String checkInDate = toIso(dateCheckIn.getDate());
        String checkOutDate = toIso(dateCheckOut.getDate());

        int reservationId = reservation.getReservationId();
        String customerName = jTextField1.getText().trim();
        Room selectedRoom = (Room) cmbRoom.getSelectedItem();
        int roomId = selectedRoom.getRoomId();
        String status = cmbStatus.getSelectedItem().toString();
        double price = calculateTotalPrice(selectedRoom.getPrice());
        lblTotalPrice.setText(String.format("₱%.2f", price));

        // a cancelled reservation holds no room, so only check the other statuses
        if (!"Cancelled".equalsIgnoreCase(status)
                && !checkRoomAvailable(roomId, checkInDate, checkOutDate)) {
            return;
        }

        Reservation updated = new Reservation(reservationId, customerName, roomId, checkInDate, checkOutDate, price, status);
        if (!reservationService.updateReservation(updated)) {
            Toast.show(this, "Couldn't save changes. Check that data/reservations.json isn't open or read-only.", "Red");
            return;
        }

        Toast.show(this, "Reservation Updated!", "Green");
        parent.showPanel(new reservationManagementPanel(parent));

    }//GEN-LAST:event_saveButtonActionPerformed

    private void cmbRoomActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbRoomActionPerformed
        if (!loading) {
            updatePrice();   // new room -> new price
        }
    }//GEN-LAST:event_cmbRoomActionPerformed

    private void jTextField1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField1ActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel IDlabel;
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
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JLabel lblTotalPrice;
    private javax.swing.JButton resetFormButton;
    private javax.swing.JButton saveButton;
    // End of variables declaration//GEN-END:variables
}