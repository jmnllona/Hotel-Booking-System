/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package com.mycompany.hotel_booking_system.room_panels;
import com.mycompany.hotel_booking_system.MainFrame;
import com.mycompany.hotel_booking_system.models.Room;
import com.mycompany.hotel_booking_system.Service.RoomService;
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
public class addRoomFormPanel extends javax.swing.JPanel {

    private static final Color CONTENT_BG = new Color(24, 29, 54);
    private static final Color CARD_BG = new Color(36, 42, 74);
    private static final Color INPUT_BG = new Color(26, 31, 58);
    private static final Color BORDER_COLOR = new Color(58, 67, 110);
    private static final Color ACCENT_GOLD = new Color(234, 197, 94);
    private static final Color DARK_TEXT = new Color(19, 23, 44);
    private static final Color TEXT_LIGHT = new Color(241, 245, 249);
    private static final Color TEXT_MUTED = new Color(172, 182, 208);

    public final MainFrame parent;
    public final RoomService roomService = new RoomService("data/rooms.json");

    /**
     * Creates new form addRoomFormPanel
     */
    public addRoomFormPanel(MainFrame parent) {
        initComponents();
        this.parent = parent;

        // show the real ID the room will be saved with
        IDlabel.setText(String.valueOf(roomService.generateNextId()));

        cmbType.removeAllItems();
        cmbType.addItem("Single");
        cmbType.addItem("Double");
        cmbType.addItem("Deluxe");
        cmbType.addItem("Suite");

        cmbStatus.removeAllItems();
        cmbStatus.addItem("Available");
        cmbStatus.addItem("Maintenance");

        applyTheme();
    }

    // same card style as reservationFormPanel
    private void applyTheme() {
        removeAll();
        setBackground(CONTENT_BG);
        setLayout(new GridBagLayout());

        JPanel card = new JPanel(new BorderLayout(0, 20));
        card.setBackground(CARD_BG);
        card.setPreferredSize(new Dimension(480, 360));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(2, 0, 0, 0, ACCENT_GOLD),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER_COLOR),
                        BorderFactory.createEmptyBorder(24, 28, 24, 28))));

        jLabel1.setFont(new Font("Segoe UI", Font.BOLD, 22));
        jLabel1.setForeground(TEXT_LIGHT);
        jLabel1.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR),
                BorderFactory.createEmptyBorder(0, 0, 12, 0)));
        card.add(jLabel1, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);

        jLabel7.setText("Room #");
        jLabel2.setText("Type");
        jLabel8.setText("Price");
        jLabel6.setText("Status");

        IDlabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        IDlabel.setForeground(ACCENT_GOLD);

        styleComboBox(cmbType);
        styleComboBox(cmbStatus);
        styleTextField(priceField);

        // peso sign sits inside the price box, on the left
        jLabel4.setFont(new Font("Segoe UI", Font.BOLD, 14));
        jLabel4.setForeground(TEXT_MUTED);
        jLabel4.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
        priceField.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 10));
        JPanel priceBox = new JPanel(new BorderLayout());
        priceBox.setBackground(INPUT_BG);
        priceBox.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        priceBox.add(jLabel4, BorderLayout.WEST);
        priceBox.add(priceField, BorderLayout.CENTER);

        addFormRow(form, 0, jLabel7, IDlabel);
        addFormRow(form, 1, jLabel2, cmbType);
        addFormRow(form, 2, jLabel8, priceBox);
        addFormRow(form, 3, jLabel6, cmbStatus);

        // push rows to the top of the card
        GridBagConstraints filler = new GridBagConstraints();
        filler.gridy = 4;
        filler.weighty = 1.0;
        form.add(javax.swing.Box.createVerticalGlue(), filler);

        card.add(form, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        resetFormButton.setText("Discard");
        styleButton(resetFormButton, new Color(54, 63, 102), TEXT_LIGHT);
        styleButton(saveButton, ACCENT_GOLD, DARK_TEXT);
        actions.add(resetFormButton);
        actions.add(saveButton);
        card.add(actions, BorderLayout.SOUTH);

        GridBagConstraints outer = new GridBagConstraints();
        outer.insets = new Insets(20, 24, 20, 24);
        add(card, outer);

        revalidate();
        repaint();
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
        field.setPreferredSize(new Dimension(240, 34));
        field.setBackground(INPUT_BG);
        field.setForeground(TEXT_LIGHT);
        field.setCaretColor(TEXT_LIGHT);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    }

    private void styleComboBox(JComboBox<?> box) {
        com.mycompany.hotel_booking_system.utils.DarkInputs.styleComboBox(box, null);
        box.setPreferredSize(new Dimension(240, 34));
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

        if (priceField.getText().isBlank()) {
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

        priceField = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        cmbStatus = new javax.swing.JComboBox<>();
        jLabel6 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        resetFormButton = new javax.swing.JButton();
        jLabel8 = new javax.swing.JLabel();
        IDlabel = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        cmbType = new javax.swing.JComboBox<>();
        saveButton = new javax.swing.JButton();

        setBackground(new java.awt.Color(30, 36, 66));

        priceField.addActionListener(this::priceFieldActionPerformed);

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(255, 255, 255));
        jLabel4.setText("₱");

        cmbStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jLabel6.setForeground(new java.awt.Color(255, 255, 255));
        jLabel6.setText("Status:");

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("Add Room");

        jLabel7.setForeground(new java.awt.Color(255, 255, 255));
        jLabel7.setText("Id:");

        resetFormButton.setBackground(new java.awt.Color(204, 204, 255));
        resetFormButton.setText("Discard Changes");
        resetFormButton.addActionListener(this::resetFormButtonActionPerformed);

        jLabel8.setForeground(new java.awt.Color(255, 255, 255));
        jLabel8.setText("Price:");

        IDlabel.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        IDlabel.setForeground(new java.awt.Color(255, 255, 255));
        IDlabel.setText("0");

        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("Type:");

        cmbType.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        saveButton.setBackground(new java.awt.Color(204, 255, 204));
        saveButton.setText("Save Room");
        saveButton.addActionListener(this::saveButtonActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 689, Short.MAX_VALUE)
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addGap(148, 148, 148)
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
                                            .addComponent(jLabel2))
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
                    .addContainerGap(149, Short.MAX_VALUE)))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 453, Short.MAX_VALUE)
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addGap(16, 16, 16)
                    .addComponent(jLabel1)
                    .addGap(34, 34, 34)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel7)
                        .addComponent(IDlabel))
                    .addGap(18, 18, 18)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel2)
                        .addComponent(cmbType, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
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
                    .addGap(16, 16, 16)))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void priceFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_priceFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_priceFieldActionPerformed

    private void resetFormButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_resetFormButtonActionPerformed
        onDiscard();   // TODO add your handling code here:
    }//GEN-LAST:event_resetFormButtonActionPerformed

    private void saveButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_saveButtonActionPerformed
        // everything is valid, build the Room
        String error = validateForm();
        if (error != null) {
            Toast.show(this, error, "Red");
            return;
        }

        int roomID = roomService.generateNextId();
        String type = cmbType.getSelectedItem().toString();
        String status = cmbStatus.getSelectedItem().toString();
        double price = Double.parseDouble(priceField.getText().trim().replace(",", ""));

        Room room = new Room(roomID, type, price, status);

        if (!roomService.addRoom(room)) {
            Toast.show(this, "Couldn't save the room. Check that data/rooms.json isn't open or read-only.", "Red");
            return;
        }

        Toast.show(this, "Room Created!", "Green");
        parent.showPanel(new roomManagementPanel(parent));

        // TODO add your handling code here:
    }//GEN-LAST:event_saveButtonActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel IDlabel;
    private javax.swing.JComboBox<String> cmbStatus;
    private javax.swing.JComboBox<String> cmbType;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JTextField priceField;
    private javax.swing.JButton resetFormButton;
    private javax.swing.JButton saveButton;
    // End of variables declaration//GEN-END:variables
}