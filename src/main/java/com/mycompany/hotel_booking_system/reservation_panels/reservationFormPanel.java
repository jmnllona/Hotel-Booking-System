/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package com.mycompany.hotel_booking_system.reservation_panels;

import com.mycompany.hotel_booking_system.MainFrame;
import com.mycompany.hotel_booking_system.Service.ReservationService;
import com.mycompany.hotel_booking_system.Service.RoomService;
import com.mycompany.hotel_booking_system.models.Reservation;
import com.mycompany.hotel_booking_system.models.Room;
import com.mycompany.hotel_booking_system.utils.DarkInputs;
import com.mycompany.hotel_booking_system.utils.Toast;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 *
 * @author jeral
 */
public class reservationFormPanel extends javax.swing.JPanel {

    private static final Color CONTENT_BG = new Color(24, 29, 54);
    private static final Color CARD_BG = new Color(36, 42, 74);
    private static final Color INPUT_BG = new Color(26, 31, 58);
    private static final Color BORDER_COLOR = new Color(58, 67, 110);
    private static final Color ACCENT_GOLD = new Color(234, 197, 94);
    private static final Color DARK_TEXT = new Color(19, 23, 44);
    private static final Color TEXT_LIGHT = new Color(241, 245, 249);
    private static final Color TEXT_MUTED = new Color(172, 182, 208);
    private static final DecimalFormat PESO = new DecimalFormat("#,##0.00");

    private RoomService roomService = new RoomService("data/rooms.json");
    private ReservationService reservationService = new ReservationService("data/reservations.json");
    private MainFrame parent;
    private JLabel lblPriceBreakdown;

    /**
     * Creates new form reservationFormPanel
     */
    private double calculateTotalPrice(double roomPrice) {
        Date checkIn = dateCheckIn.getDate();
        Date checkOut = dateCheckOut.getDate();

        if (checkIn == null || checkOut == null) {
            lblTotalPrice.setText("\u20B10.00");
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

    // "₱5,500.00 / night × 10 nights" under the total
    private void updatePriceBreakdown() {
        if (lblPriceBreakdown == null) {
            return;
        }
        Room room = (Room) cmbRoom.getSelectedItem();
        Date in = dateCheckIn.getDate();
        Date out = dateCheckOut.getDate();
        if (room == null) {
            lblPriceBreakdown.setText(" ");
            return;
        }
        String rate = "₱" + PESO.format(room.getPrice()) + " / night";
        if (in == null || out == null) {
            lblPriceBreakdown.setText(rate);
            return;
        }
        long nights = ChronoUnit.DAYS.between(toLocal(in), toLocal(out));
        lblPriceBreakdown.setText(nights > 0
                ? rate + "  ×  " + nights + (nights == 1 ? " night" : " nights")
                : rate);
    }

    private void updatePricePreview() {
        updatePriceBreakdown();
        Room selectedRoom = (Room) cmbRoom.getSelectedItem();
        if (selectedRoom == null) {
            if (dateCheckIn.getDate() == null || dateCheckOut.getDate() == null) {
                lblTotalPrice.setText("\u20B10.00");
            } else if (!dateCheckOut.getDate().after(dateCheckIn.getDate())) {
                lblTotalPrice.setText("Invalid dates");
            } else {
                lblTotalPrice.setText("\u20B10.00");
            }
            return;
        }

        Date checkIn = dateCheckIn.getDate();
        Date checkOut = dateCheckOut.getDate();
        if (checkIn == null || checkOut == null) {
            lblTotalPrice.setText("\u20B1" + PESO.format(selectedRoom.getPrice()));
            return;
        }

        double totalPrice = calculateTotalPrice(selectedRoom.getPrice());
        if (totalPrice > 0) {
            lblTotalPrice.setText("\u20B1" + PESO.format(totalPrice));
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
        if (toLocal(dateCheckIn.getDate()).isBefore(LocalDate.now())) {
            return "Check-in can't be in the past (today is "
                    + LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("MMM d, yyyy")) + ").";
        }
        if (!dateCheckOut.getDate().after(dateCheckIn.getDate())) {
            return "Check-out must be after check-in.";
        }
        return null;
    }

    public reservationFormPanel(MainFrame parent) {
        initComponents();
        this.parent = parent;

        cmbStatus.removeAllItems();
        cmbStatus.addItem("Pending");
        cmbStatus.addItem("Confirmed");

        applyTheme();

        cmbRoom.addActionListener(e -> updatePricePreview());
        dateCheckIn.addPropertyChangeListener("date", e -> {
            keepCheckOutAfterCheckIn();
            loadAvailableRooms();
            updatePricePreview();
        });
        dateCheckOut.addPropertyChangeListener("date", e -> {
            loadAvailableRooms();
            updatePricePreview();
        });

        applyTodayDefaults();
        loadAvailableRooms();
        updatePricePreview();
    }

    // ---------- dates based on today ----------
    private static Date toDate(LocalDate d) {
        return Date.from(d.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    private static LocalDate toLocal(Date d) {
        return d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    // check-in starts today, check-out tomorrow; past days can't be picked
    private void applyTodayDefaults() {
        LocalDate today = LocalDate.now();
        dateCheckIn.setMinSelectableDate(toDate(today));
        dateCheckOut.setMinSelectableDate(toDate(today.plusDays(1)));
        dateCheckIn.setDate(toDate(today));
        dateCheckOut.setDate(toDate(today.plusDays(1)));
    }

    // check-out must be at least one night after check-in
    private void keepCheckOutAfterCheckIn() {
        Date in = dateCheckIn.getDate();
        if (in == null) {
            return;
        }
        LocalDate earliestOut = toLocal(in).plusDays(1);
        dateCheckOut.setMinSelectableDate(toDate(earliestOut));
        Date out = dateCheckOut.getDate();
        if (out == null || toLocal(out).isBefore(earliestOut)) {
            dateCheckOut.setDate(toDate(earliestOut));
        }
    }

    private void applyTheme() {
        removeAll();
        setBackground(CONTENT_BG);
        setLayout(new GridBagLayout());

        JPanel card = new JPanel(new BorderLayout(0, 20));
        card.setBackground(CARD_BG);
        card.setPreferredSize(new Dimension(540, 470));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(2, 0, 0, 0, ACCENT_GOLD),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER_COLOR),
                        BorderFactory.createEmptyBorder(24, 28, 24, 28))));

        jLabel1.setText("New Reservation");
        jLabel1.setFont(new Font("Segoe UI", Font.BOLD, 22));
        jLabel1.setForeground(TEXT_LIGHT);
        jLabel1.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR),
                BorderFactory.createEmptyBorder(0, 0, 12, 0)));
        card.add(jLabel1, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);

        jLabel2.setText("Customer Name");
        jLabel3.setText("Room");
        jLabel4.setText("Check-In Date");
        jLabel5.setText("Check-Out Date");
        jLabel8.setText("Total Price");
        jLabel6.setText("Status");

        styleTextField(jTextField1);
        styleComboBox(cmbRoom);
        styleComboBox(cmbStatus);
        styleDateChooser(dateCheckIn);
        styleDateChooser(dateCheckOut);

        lblTotalPrice.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTotalPrice.setForeground(ACCENT_GOLD);

        addFormRow(form, 0, jLabel2, jTextField1);
        addFormRow(form, 1, jLabel4, dateCheckIn);
        addFormRow(form, 2, jLabel5, dateCheckOut);
        addFormRow(form, 3, jLabel3, cmbRoom);
        addFormRow(form, 4, jLabel6, cmbStatus);
        addFormRow(form, 5, jLabel8, lblTotalPrice);

        // small "rate × nights" line under the total
        lblPriceBreakdown = new JLabel(" ");
        lblPriceBreakdown.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblPriceBreakdown.setForeground(TEXT_MUTED);
        GridBagConstraints bd = new GridBagConstraints();
        bd.gridx = 1;
        bd.gridy = 6;
        bd.anchor = GridBagConstraints.WEST;
        bd.insets = new Insets(0, 0, 4, 0);
        form.add(lblPriceBreakdown, bd);

        installRoomPriceRenderer();

        card.add(form, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));

        styleButton(clearButton, new Color(54, 63, 102), TEXT_LIGHT);
        styleButton(saveButton, ACCENT_GOLD, DARK_TEXT);
        actions.add(clearButton);
        actions.add(saveButton);

        card.add(actions, BorderLayout.SOUTH);

        GridBagConstraints outer = new GridBagConstraints();
        outer.insets = new Insets(20, 24, 20, 24);
        add(card, outer);

        revalidate();
        repaint();
    }

    // each room in the dropdown shows its nightly price on the right
    private void installRoomPriceRenderer() {
        cmbRoom.setRenderer(new javax.swing.ListCellRenderer<Room>() {
            private final JPanel row = new JPanel(new BorderLayout(12, 0));
            private final JLabel name = new JLabel();
            private final JLabel price = new JLabel();
            private final JLabel empty = new JLabel();

            {
                row.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
                row.add(name, BorderLayout.CENTER);
                row.add(price, BorderLayout.EAST);
                name.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                price.setFont(new Font("Segoe UI", Font.BOLD, 12));
                empty.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
                empty.setOpaque(true);
            }

            @Override
            public java.awt.Component getListCellRendererComponent(javax.swing.JList<? extends Room> list,
                    Room room, int index, boolean isSelected, boolean cellHasFocus) {
                if (room == null) {
                    // DarkInputs paints the "pick dates first" hint here
                    return empty;
                }
                boolean highlighted = isSelected && index >= 0;
                row.setBackground(highlighted ? DarkInputs.SELECTED_BG : DarkInputs.INPUT_BG);
                name.setText(room.toString());
                name.setForeground(highlighted ? ACCENT_GOLD : TEXT_LIGHT);
                price.setText("₱" + PESO.format(room.getPrice()) + " / night");
                price.setForeground(highlighted ? ACCENT_GOLD : TEXT_MUTED);
                return row;
            }
        });
    }

    private void addFormRow(JPanel form, int row, JLabel label, JComponent field) {
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        label.setForeground(TEXT_MUTED);

        GridBagConstraints left = new GridBagConstraints();
        left.gridx = 0;
        left.gridy = row;
        left.anchor = GridBagConstraints.WEST;
        left.insets = new Insets(8, 0, 8, 18);
        form.add(label, left);

        GridBagConstraints right = new GridBagConstraints();
        right.gridx = 1;
        right.gridy = row;
        right.weightx = 1.0;
        right.fill = GridBagConstraints.HORIZONTAL;
        right.insets = new Insets(8, 0, 8, 0);
        form.add(field, right);
    }

    private void styleTextField(JTextField field) {
        field.setPreferredSize(new Dimension(260, 34));
        field.setBackground(INPUT_BG);
        field.setForeground(TEXT_LIGHT);
        field.setCaretColor(TEXT_LIGHT);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)));
    }

    private void styleComboBox(JComboBox<?> box) {
        // stays dark even when disabled; the empty Room box shows a hint
        DarkInputs.styleComboBox(box,
                box == cmbRoom ? "Pick check-in and check-out dates first" : null);
    }

    private void styleDateChooser(com.toedter.calendar.JDateChooser chooser) {
        chooser.setPreferredSize(new Dimension(260, 34));
        chooser.setBackground(INPUT_BG);
        chooser.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        if (chooser.getDateEditor().getUiComponent() instanceof JTextField editor) {
            editor.setBackground(INPUT_BG);
            editor.setForeground(TEXT_LIGHT);
            editor.setCaretColor(TEXT_LIGHT);
            editor.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            editor.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER_COLOR),
                    BorderFactory.createEmptyBorder(4, 10, 4, 8)));
        }
        DarkInputs.fixDateChooser(chooser);   // JCalendar forces black text otherwise
    }

    private void styleButton(JButton btn, Color bg, Color fg) {
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
    }

    private String toIso(Date d) {
        return d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate().toString();
    }

    private void loadAvailableRooms() {
        Room previous = (Room) cmbRoom.getSelectedItem();
        cmbRoom.removeAllItems();

        Date in = dateCheckIn.getDate();
        Date out = dateCheckOut.getDate();

        if (in == null || out == null || !out.after(in)) {
            cmbRoom.setEnabled(false);
            return;
        }

        String checkIn = toIso(in);
        String checkOut = toIso(out);

        for (Room r : roomService.getAvailableRooms()) {
            if (reservationService.isRoomAvailable(r.getRoomId(), checkIn, checkOut)) {
                cmbRoom.addItem(r);
            }
        }
        cmbRoom.setEnabled(cmbRoom.getItemCount() > 0);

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
        jTextField1.setText("");
        applyTodayDefaults();   // back to today -> tomorrow
        loadAvailableRooms();
        updatePricePreview();
        if (cmbStatus.getItemCount() > 0) {
            cmbStatus.setSelectedIndex(0);
        }
        jTextField1.requestFocusInWindow();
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

        String checkInDate = toIso(dateCheckIn.getDate());
        String checkOutDate = toIso(dateCheckOut.getDate());

        int reservationId = reservationService.generateNextId();
        String customerName = jTextField1.getText();
        Room selectedRoom = (Room) cmbRoom.getSelectedItem();
        int roomId = selectedRoom.getRoomId();
        String status = cmbStatus.getSelectedItem().toString();
        double price = calculateTotalPrice(selectedRoom.getPrice());
        lblTotalPrice.setText("\u20B1" + PESO.format(price));

        if (!checkRoomAvailable(roomId, checkInDate, checkOutDate)) {
            return;
        }

        Reservation newReservation = new Reservation(reservationId, customerName, roomId, checkInDate, checkOutDate, price, status);
        if (!reservationService.addReservation(newReservation)) {
            Toast.show(this, "Couldn't save the reservation. Check that data/reservations.json isn't open or read-only.", "Red");
            return;
        }
        Toast.show(this, "New Reservation Created!", "Green");
        parent.showPanel(new reservationManagementPanel(parent));
    }//GEN-LAST:event_saveButtonActionPerformed

    private void clearButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_clearButtonActionPerformed
        onDiscard();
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