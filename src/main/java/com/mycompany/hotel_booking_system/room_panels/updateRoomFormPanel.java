/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package com.mycompany.hotel_booking_system.room_panels;

import com.mycompany.hotel_booking_system.MainFrame;
import com.mycompany.hotel_booking_system.Service.RoomService;
import com.mycompany.hotel_booking_system.models.Room;
import com.mycompany.hotel_booking_system.utils.Toast;

/**
 *
 * @author jeral
 */
public class updateRoomFormPanel extends javax.swing.JPanel {

    private MainFrame parent;
    private final RoomService roomService = new RoomService("data/rooms.json");
    private final Room room;

    /**
     * Creates new form updateRoomFormPanel
     */
    public updateRoomFormPanel(MainFrame parent, Room room) {
        initComponents();
        this.parent = parent;
        this.room = room;

        cmbType.removeAllItems();
        cmbType.addItem("Single");
        cmbType.addItem("Double");
        cmbType.addItem("Deluxe");
        cmbType.addItem("Suite");

        cmbStatus.removeAllItems();
        cmbStatus.addItem("Available");
        cmbStatus.addItem("Maintenance");

        initializeRoom(this.room);
        applyTheme();
    }

    // ---------- theme: same dark card as the Add Room form ----------
    private static final java.awt.Color CONTENT_BG = new java.awt.Color(24, 29, 54);
    private static final java.awt.Color CARD_BG = new java.awt.Color(36, 42, 74);
    private static final java.awt.Color INPUT_BG = new java.awt.Color(26, 31, 58);
    private static final java.awt.Color BORDER_COLOR = new java.awt.Color(58, 67, 110);
    private static final java.awt.Color ACCENT_GOLD = new java.awt.Color(234, 197, 94);
    private static final java.awt.Color DARK_TEXT = new java.awt.Color(19, 23, 44);
    private static final java.awt.Color TEXT_LIGHT = new java.awt.Color(241, 245, 249);
    private static final java.awt.Color TEXT_MUTED = new java.awt.Color(172, 182, 208);

    private void applyTheme() {
        removeAll();
        setBackground(CONTENT_BG);
        setLayout(new java.awt.GridBagLayout());

        javax.swing.JPanel card = new javax.swing.JPanel(new java.awt.BorderLayout(0, 20));
        card.setBackground(CARD_BG);
        card.setPreferredSize(new java.awt.Dimension(480, 360));
        card.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createMatteBorder(2, 0, 0, 0, ACCENT_GOLD),
                javax.swing.BorderFactory.createCompoundBorder(
                        javax.swing.BorderFactory.createLineBorder(BORDER_COLOR),
                        javax.swing.BorderFactory.createEmptyBorder(24, 28, 24, 28))));

        jLabel1.setText("Edit Room");
        jLabel1.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 22));
        jLabel1.setForeground(TEXT_LIGHT);
        jLabel1.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR),
                javax.swing.BorderFactory.createEmptyBorder(0, 0, 12, 0)));
        card.add(jLabel1, java.awt.BorderLayout.NORTH);

        javax.swing.JPanel form = new javax.swing.JPanel(new java.awt.GridBagLayout());
        form.setOpaque(false);

        jLabel7.setText("Room #");
        jLabel2.setText("Type");
        jLabel8.setText("Price");
        jLabel6.setText("Status");

        IDlabel.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 16));
        IDlabel.setForeground(ACCENT_GOLD);

        for (javax.swing.JComboBox<?> box : java.util.List.of(cmbType, cmbStatus)) {
            com.mycompany.hotel_booking_system.utils.DarkInputs.styleComboBox(box, null);
            box.setPreferredSize(new java.awt.Dimension(240, 34));
        }

        priceField.setPreferredSize(new java.awt.Dimension(240, 34));
        priceField.setBackground(INPUT_BG);
        priceField.setForeground(TEXT_LIGHT);
        priceField.setCaretColor(TEXT_LIGHT);
        priceField.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13));
        priceField.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 6, 4, 10));

        // peso sign sits inside the price box, on the left
        jLabel4.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
        jLabel4.setForeground(TEXT_MUTED);
        jLabel4.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 10, 0, 0));
        javax.swing.JPanel priceBox = new javax.swing.JPanel(new java.awt.BorderLayout());
        priceBox.setBackground(INPUT_BG);
        priceBox.setBorder(javax.swing.BorderFactory.createLineBorder(BORDER_COLOR));
        priceBox.add(jLabel4, java.awt.BorderLayout.WEST);
        priceBox.add(priceField, java.awt.BorderLayout.CENTER);

        addFormRow(form, 0, jLabel7, IDlabel);
        addFormRow(form, 1, jLabel2, cmbType);
        addFormRow(form, 2, jLabel8, priceBox);
        addFormRow(form, 3, jLabel6, cmbStatus);

        // push rows to the top of the card
        java.awt.GridBagConstraints filler = new java.awt.GridBagConstraints();
        filler.gridy = 4;
        filler.weighty = 1.0;
        form.add(javax.swing.Box.createVerticalGlue(), filler);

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

    private void styleButton(javax.swing.JButton btn, java.awt.Color bg, java.awt.Color fg) {
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        btn.setBorder(javax.swing.BorderFactory.createEmptyBorder(9, 18, 9, 18));
    }

    private void initializeRoom(Room room) {

        // room ID
        IDlabel.setText(String.valueOf(room.getRoomId()));
        // Type and Status: keep the room's real value even if it isn't in the list,
        // so saving never silently changes it to the first option
        selectOrAdd(cmbType, room.getRoomType());
        selectOrAdd(cmbStatus, room.getStatus());

        // price
        priceField.setText(
                String.format("%.2f", room.getPrice())
        );

    }

    private void selectOrAdd(javax.swing.JComboBox<String> box, String value) {
        if (value == null || value.isBlank()) {
            return;
        }
        for (int i = 0; i < box.getItemCount(); i++) {
            if (box.getItemAt(i).equalsIgnoreCase(value.trim())) {
                box.setSelectedIndex(i);
                return;
            }
        }
        box.addItem(value);
        box.setSelectedItem(value);
    }

    public void onDiscard() {

        int choice = javax.swing.JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to discard your changes?",
                "Discard Changes",
                javax.swing.JOptionPane.YES_NO_OPTION,
                javax.swing.JOptionPane.QUESTION_MESSAGE);

        if (choice == javax.swing.JOptionPane.YES_OPTION) {

            parent.showPanel(new roomManagementPanel(parent));
        }
    }
    
    
    
      private String validateForm() {
        if (priceField.getText().isBlank() ) {
            return "Enter Price.";
        }
        
           double price;
        try {
            price = Double.parseDouble(priceField.getText().trim().replace(",", ""));
        } catch (NumberFormatException e) {
            return "Price must be a number.";
        }
       
        
           if (price < 500) {
            return "Price must not go any lower than 500!";
        }
        
        return null;   // no errors
    }
    
    

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        cmbStatus = new javax.swing.JComboBox<>();
        jLabel1 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        resetFormButton = new javax.swing.JButton();
        IDlabel = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        saveButton = new javax.swing.JButton();
        jLabel3 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        cmbType = new javax.swing.JComboBox<>();
        priceField = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();

        setBackground(new java.awt.Color(30, 36, 66));

        cmbStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cmbStatus.addActionListener(this::cmbStatusActionPerformed);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("Update Room");

        jLabel7.setForeground(new java.awt.Color(255, 255, 255));
        jLabel7.setText("Id:");

        resetFormButton.setBackground(new java.awt.Color(204, 204, 255));
        resetFormButton.setText("Discard Changes");
        resetFormButton.addActionListener(this::resetFormButtonActionPerformed);

        IDlabel.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        IDlabel.setForeground(new java.awt.Color(255, 255, 255));
        IDlabel.setText("0");

        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("Type:");

        saveButton.setBackground(new java.awt.Color(204, 255, 204));
        saveButton.setText("Save Room");
        saveButton.addActionListener(this::saveButtonActionPerformed);

        jLabel6.setForeground(new java.awt.Color(255, 255, 255));
        jLabel6.setText("Status:");

        jLabel8.setForeground(new java.awt.Color(255, 255, 255));
        jLabel8.setText("Price:");

        cmbType.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        priceField.addActionListener(this::priceFieldActionPerformed);

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(255, 255, 255));
        jLabel4.setText("₱");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(51, 51, 51)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 256, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addComponent(saveButton)
                        .addGroup(layout.createSequentialGroup()
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addGroup(layout.createSequentialGroup()
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(jLabel6)
                                        .addComponent(resetFormButton)
                                        .addComponent(jLabel7)
                                        .addGroup(layout.createSequentialGroup()
                                            .addComponent(jLabel2)
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                            .addComponent(jLabel3)))
                                    .addGap(31, 31, 31))
                                .addGroup(layout.createSequentialGroup()
                                    .addComponent(jLabel8)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jLabel4)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)))
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(IDlabel, javax.swing.GroupLayout.PREFERRED_SIZE, 141, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(cmbStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 153, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(cmbType, 0, 219, Short.MAX_VALUE)
                                .addComponent(priceField))
                            .addGap(24, 24, 24))))
                .addContainerGap(203, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addGap(34, 34, 34)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(IDlabel))
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(27, 27, 27)
                        .addComponent(jLabel3))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel2)
                            .addComponent(cmbType, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(34, 34, 34)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8)
                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 17, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(priceField, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(35, 35, 35)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(cmbStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 126, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(resetFormButton)
                    .addComponent(saveButton))
                .addGap(18, 18, 18))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void resetFormButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_resetFormButtonActionPerformed
        onDiscard();   // TODO add your handling code here:
    }//GEN-LAST:event_resetFormButtonActionPerformed

    private void saveButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_saveButtonActionPerformed

           String error = validateForm();
        if(error != null) {
            Toast.show(this,error, "Red");
            return;
        }
        
        
        // everything is valid, build the Reservation
        int roomID = room.getRoomId();
        String type = cmbType.getSelectedItem().toString();
        String status = cmbStatus.getSelectedItem().toString();
        double price = Double.parseDouble(priceField.getText().trim().replace(",", ""));

        // warn before putting a room with active bookings into Maintenance
        if ("Maintenance".equalsIgnoreCase(status) && !"Maintenance".equalsIgnoreCase(room.getStatus())) {
            int active = new com.mycompany.hotel_booking_system.Service.ReservationService()
                    .getActiveReservationsForRoom(roomID).size();
            if (active > 0) {
                int choice = javax.swing.JOptionPane.showConfirmDialog(this,
                        "Room " + roomID + " still has " + active + " active reservation(s).\n"
                        + "Put it in Maintenance anyway?",
                        "Room has bookings", javax.swing.JOptionPane.YES_NO_OPTION,
                        javax.swing.JOptionPane.WARNING_MESSAGE);
                if (choice != javax.swing.JOptionPane.YES_OPTION) {
                    return;
                }
            }
        }

        Room updated = new Room(roomID, type, price, status);

        if (!roomService.updateRoom(updated)) {
            Toast.show(this, "Couldn't save changes. Check that data/rooms.json isn't open or read-only.", "Red");
            return;
        }

        Toast.show(this, "Room Updated!", "Green");
        parent.showPanel(new roomManagementPanel(parent));

        // TODO add your handling code here:
    }//GEN-LAST:event_saveButtonActionPerformed

    private void priceFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_priceFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_priceFieldActionPerformed

    private void cmbStatusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbStatusActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbStatusActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel IDlabel;
    private javax.swing.JComboBox<String> cmbStatus;
    private javax.swing.JComboBox<String> cmbType;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JTextField priceField;
    private javax.swing.JButton resetFormButton;
    private javax.swing.JButton saveButton;
    // End of variables declaration//GEN-END:variables
}
