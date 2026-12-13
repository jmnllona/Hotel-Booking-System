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

    // finished bookings (Completed or Cancelled) are read-only
    private boolean isCompleted() {
        return "Completed".equalsIgnoreCase(reservation.getStatus()) || isCancelled();
    }

    private boolean isCancelled() {
        return "Cancelled".equalsIgnoreCase(reservation.getStatus());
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
        lblTotalPrice.setText(peso(reservation.getTotalPrice()));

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
        saveButton.setVisible(!isCompleted());   // nothing to save on a completed stay
        if (isCompleted()) {
            resetFormButton.setText("Back");
        }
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
            lblTotalPrice.setText(peso(0));
            return;
        }
        double price = calculateTotalPrice(r.getPrice());   // shows "Invalid dates" itself if needed
        if (price > 0) {
            lblTotalPrice.setText(peso(price));
        }
    }

    private double calculateTotalPrice(double roomPrice) {

        Date checkIn = dateCheckIn.getDate();
        Date checkOut = dateCheckOut.getDate();

        if (checkIn == null || checkOut == null) {
            lblTotalPrice.setText(peso(0));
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
        // dates can't be moved into the past (leaving an old date as it was is fine)
        LocalDate today = LocalDate.now();
        LocalDate newIn = LocalDate.parse(toIso(dateCheckIn.getDate()));
        LocalDate newOut = LocalDate.parse(toIso(dateCheckOut.getDate()));
        if (newIn.isBefore(today) && !newIn.toString().equals(reservation.getCheckIn())) {
            return "Check-in can't be moved to a past date.";
        }
        if (newOut.isBefore(today) && !newOut.toString().equals(reservation.getCheckOut())) {
            return "Check-out can't be moved to a past date.";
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

        // status is changed only from the Dashboard (Paid / Check In / Check Out / Cancel),
        // so here it is just kept as it is
        cmbStatus.removeAllItems();
        cmbStatus.addItem(reservation.getStatus() == null ? "Pending" : reservation.getStatus());

        applyTheme();
        initializeReservation(this.reservation);
        updateLockNote();

        // listeners are added after filling the form
        dateCheckIn.addPropertyChangeListener("date", e -> onDatesChanged());
        dateCheckOut.addPropertyChangeListener("date", e -> onDatesChanged());
    }

    // ---------- theme: same dark card as the New Reservation form ----------
    private static final java.awt.Color CONTENT_BG = new java.awt.Color(24, 29, 54);
    private static final java.awt.Color CARD_BG = new java.awt.Color(36, 42, 74);
    private static final java.awt.Color INPUT_BG = new java.awt.Color(26, 31, 58);
    private static final java.awt.Color BORDER_COLOR = new java.awt.Color(58, 67, 110);
    private static final java.awt.Color ACCENT_GOLD = new java.awt.Color(234, 197, 94);
    private static final java.awt.Color DARK_TEXT = new java.awt.Color(19, 23, 44);
    private static final java.awt.Color TEXT_LIGHT = new java.awt.Color(241, 245, 249);
    private static final java.awt.Color TEXT_MUTED = new java.awt.Color(172, 182, 208);
    private static final java.text.DecimalFormat PESO = new java.text.DecimalFormat("#,##0.00");

    private final javax.swing.JLabel lblLockNote = new javax.swing.JLabel(" ");
    private final javax.swing.JLabel lblStatusValue = new javax.swing.JLabel();

    private static String peso(double v) {
        return "₱" + PESO.format(v);
    }

    private void applyTheme() {
        removeAll();
        setBackground(CONTENT_BG);
        setLayout(new java.awt.GridBagLayout());

        javax.swing.JPanel card = new javax.swing.JPanel(new java.awt.BorderLayout(0, 20));
        card.setBackground(CARD_BG);
        card.setPreferredSize(new java.awt.Dimension(560, 540));
        card.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createMatteBorder(2, 0, 0, 0, ACCENT_GOLD),
                javax.swing.BorderFactory.createCompoundBorder(
                        javax.swing.BorderFactory.createLineBorder(BORDER_COLOR),
                        javax.swing.BorderFactory.createEmptyBorder(24, 28, 24, 28))));

        jLabel1.setText("Edit Reservation");
        jLabel1.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 22));
        jLabel1.setForeground(TEXT_LIGHT);
        jLabel1.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR),
                javax.swing.BorderFactory.createEmptyBorder(0, 0, 12, 0)));
        card.add(jLabel1, java.awt.BorderLayout.NORTH);

        javax.swing.JPanel form = new javax.swing.JPanel(new java.awt.GridBagLayout());
        form.setOpaque(false);

        jLabel7.setText("Reservation #");
        jLabel2.setText("Customer Name");
        jLabel4.setText("Check-In Date");
        jLabel5.setText("Check-Out Date");
        jLabel3.setText("Room");
        jLabel6.setText("Status");
        jLabel8.setText("Total Price");

        IDlabel.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 16));
        IDlabel.setForeground(ACCENT_GOLD);

        jTextField1.setPreferredSize(new java.awt.Dimension(260, 34));
        jTextField1.setUI(new javax.swing.plaf.basic.BasicTextFieldUI());   // keeps the dark background when disabled
        jTextField1.setBackground(INPUT_BG);
        jTextField1.setForeground(TEXT_LIGHT);
        jTextField1.setDisabledTextColor(TEXT_MUTED);
        jTextField1.setCaretColor(TEXT_LIGHT);
        jTextField1.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13));
        jTextField1.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(BORDER_COLOR),
                javax.swing.BorderFactory.createEmptyBorder(4, 10, 4, 10)));

        com.mycompany.hotel_booking_system.utils.DarkInputs.styleComboBox(cmbRoom, null);
        com.mycompany.hotel_booking_system.utils.DarkInputs.styleComboBox(cmbStatus, null);
        installRoomPriceRenderer();
        styleDateChooser(dateCheckIn);
        styleDateChooser(dateCheckOut);

        lblTotalPrice.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 24));
        lblTotalPrice.setForeground(ACCENT_GOLD);

        addFormRow(form, 0, jLabel7, IDlabel);
        addFormRow(form, 1, jLabel2, jTextField1);
        addFormRow(form, 2, jLabel4, dateCheckIn);
        addFormRow(form, 3, jLabel5, dateCheckOut);
        addFormRow(form, 4, jLabel3, cmbRoom);
        lblStatusValue.setText(String.valueOf(cmbStatus.getSelectedItem()));
        lblStatusValue.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 13));
        lblStatusValue.setForeground(TEXT_LIGHT);
        addFormRow(form, 5, jLabel6, lblStatusValue);
        addFormRow(form, 6, jLabel8, lblTotalPrice);

        // explains why some fields are greyed out (Checked-In / Completed)
        lblLockNote.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 12));
        lblLockNote.setForeground(TEXT_MUTED);
        java.awt.GridBagConstraints note = new java.awt.GridBagConstraints();
        note.gridx = 0;
        note.gridy = 7;
        note.gridwidth = 2;
        note.anchor = java.awt.GridBagConstraints.WEST;
        note.insets = new java.awt.Insets(4, 0, 0, 0);
        form.add(lblLockNote, note);

        card.add(form, java.awt.BorderLayout.CENTER);

        javax.swing.JPanel actions = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        resetFormButton.setText("Cancel");
        saveButton.setText("Save Changes");
        styleButton(resetFormButton, new java.awt.Color(54, 63, 102), TEXT_LIGHT);
        styleButton(saveButton, ACCENT_GOLD, DARK_TEXT);
        actions.add(resetFormButton);
        actions.add(saveButton);
        card.add(actions, java.awt.BorderLayout.SOUTH);

        java.awt.GridBagConstraints outer = new java.awt.GridBagConstraints();
        outer.insets = new java.awt.Insets(20, 24, 20, 24);
        add(card, outer);

        revalidate();
        repaint();
    }

    private void updateLockNote() {
        if (isCompleted()) {
            lblLockNote.setText(isCancelled()
                    ? "This reservation was cancelled, so it can't be changed."
                    : "This stay is completed, so it can't be changed.");
        } else if (isCheckedIn()) {
            lblLockNote.setText("Guest is checked in: only the name and check-out date can change.");
        } else {
            lblLockNote.setText(" ");
        }
    }

    private void addFormRow(javax.swing.JPanel form, int row, javax.swing.JLabel label, javax.swing.JComponent field) {
        label.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13));
        label.setForeground(TEXT_MUTED);
        label.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 6));

        java.awt.GridBagConstraints left = new java.awt.GridBagConstraints();
        left.gridx = 0;
        left.gridy = row;
        left.anchor = java.awt.GridBagConstraints.WEST;
        left.insets = new java.awt.Insets(8, 0, 8, 18);
        form.add(label, left);

        java.awt.GridBagConstraints right = new java.awt.GridBagConstraints();
        right.gridx = 1;
        right.gridy = row;
        right.weightx = 1.0;
        right.fill = java.awt.GridBagConstraints.HORIZONTAL;
        right.insets = new java.awt.Insets(8, 0, 8, 0);
        form.add(field, right);
    }

    private void styleDateChooser(com.toedter.calendar.JDateChooser chooser) {
        chooser.setPreferredSize(new java.awt.Dimension(260, 34));
        chooser.setBackground(INPUT_BG);
        chooser.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13));
        if (chooser.getDateEditor().getUiComponent() instanceof javax.swing.JTextField editor) {
            editor.setUI(new javax.swing.plaf.basic.BasicTextFieldUI());   // keeps the dark background when disabled
            editor.setBackground(INPUT_BG);
            editor.setForeground(TEXT_LIGHT);
            editor.setDisabledTextColor(TEXT_MUTED);
            editor.setCaretColor(TEXT_LIGHT);
            editor.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13));
            editor.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                    javax.swing.BorderFactory.createLineBorder(BORDER_COLOR),
                    javax.swing.BorderFactory.createEmptyBorder(4, 10, 4, 8)));
        }
        com.mycompany.hotel_booking_system.utils.DarkInputs.fixDateChooser(chooser);
    }

    private void styleButton(javax.swing.JButton btn, java.awt.Color bg, java.awt.Color fg) {
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        btn.setBorder(javax.swing.BorderFactory.createEmptyBorder(9, 18, 9, 18));
    }

    // rooms in the dropdown show their nightly price on the right
    private void installRoomPriceRenderer() {
        cmbRoom.setRenderer(new javax.swing.ListCellRenderer<Room>() {
            private final javax.swing.JPanel row = new javax.swing.JPanel(new java.awt.BorderLayout(12, 0));
            private final javax.swing.JLabel name = new javax.swing.JLabel();
            private final javax.swing.JLabel price = new javax.swing.JLabel();
            private final javax.swing.JLabel empty = new javax.swing.JLabel();

            {
                row.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 10, 6, 10));
                row.add(name, java.awt.BorderLayout.CENTER);
                row.add(price, java.awt.BorderLayout.EAST);
                name.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13));
                price.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 12));
                empty.setOpaque(true);
            }

            @Override
            public java.awt.Component getListCellRendererComponent(javax.swing.JList<? extends Room> list,
                    Room room, int index, boolean isSelected, boolean cellHasFocus) {
                if (room == null) {
                    return empty;
                }
                boolean highlighted = isSelected && index >= 0;
                boolean enabled = cmbRoom.isEnabled() || index >= 0;
                row.setBackground(highlighted ? com.mycompany.hotel_booking_system.utils.DarkInputs.SELECTED_BG
                        : com.mycompany.hotel_booking_system.utils.DarkInputs.INPUT_BG);
                name.setText(room.toString());
                name.setForeground(highlighted ? ACCENT_GOLD : (enabled ? TEXT_LIGHT : TEXT_MUTED));
                price.setText(peso(room.getPrice()) + " / night");
                price.setForeground(highlighted ? ACCENT_GOLD : TEXT_MUTED);
                return row;
            }
        });
    }

    public void onDiscard() {
        if (isCompleted()) {   // read-only: nothing to discard
            parent.showPanel(new reservationManagementPanel(parent));
            return;
        }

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
        lblTotalPrice.setText(peso(price));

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