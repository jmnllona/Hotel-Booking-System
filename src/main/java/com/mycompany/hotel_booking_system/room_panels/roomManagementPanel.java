/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package com.mycompany.hotel_booking_system.room_panels;

import com.mycompany.hotel_booking_system.MainFrame;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.BorderFactory;
import javax.swing.JPanel;

/**
 *
 * @author jeral
 */
public class roomManagementPanel extends javax.swing.JPanel {

    private static final Color CONTENT_BG = new Color(24, 29, 54);
    private static final Color INPUT_BG = new Color(36, 42, 74);
    private static final Color BORDER_COLOR = new Color(58, 67, 110);
    private static final Color ACCENT_GOLD = new Color(234, 197, 94);
    private static final Color DARK_TEXT = new Color(19, 23, 44);
    private static final Color TEXT_LIGHT = new Color(241, 245, 249);
    private static final Color TEXT_MUTED = new Color(150, 162, 192);
    private static final String PLACEHOLDER = "Search room ID, type, status...";

    public MainFrame parent;
    private final roomsTablePanel tablePanel;
    private javax.swing.Timer searchTimer;

    /**
     * Creates new form roomManagement
     */
    public roomManagementPanel(MainFrame parent) {
        initComponents();
        this.parent = parent;

        tablePanel = new roomsTablePanel(parent);
        applyTheme();
        showPanel(tablePanel);
        initSearch();
    }

    // same header style as reservationManagementPanel
    private void applyTheme() {
        removeAll();
        setBackground(CONTENT_BG);
        setLayout(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setBackground(CONTENT_BG);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR),
                BorderFactory.createEmptyBorder(16, 20, 16, 20)));

        jLabel1.setFont(new Font("Segoe UI", Font.BOLD, 22));
        jLabel1.setForeground(TEXT_LIGHT);
        header.add(jLabel1, BorderLayout.WEST);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        controls.setOpaque(false);

        searchField.setPreferredSize(new Dimension(220, 34));
        searchField.setBackground(INPUT_BG);
        searchField.setForeground(TEXT_MUTED);
        searchField.setCaretColor(TEXT_LIGHT);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)));
        searchField.setText(PLACEHOLDER);

        searchField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (PLACEHOLDER.equals(searchField.getText())) {
                    searchField.setText("");
                    searchField.setForeground(TEXT_LIGHT);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (searchField.getText().trim().isEmpty()) {
                    searchField.setText(PLACEHOLDER);
                    searchField.setForeground(TEXT_MUTED);
                }
            }
        });
        controls.add(searchField);

        createRoomButton.setBackground(ACCENT_GOLD);
        createRoomButton.setForeground(DARK_TEXT);
        createRoomButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        createRoomButton.setFocusPainted(false);
        createRoomButton.setOpaque(true);
        createRoomButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        createRoomButton.setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));
        controls.add(createRoomButton);

        header.add(controls, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        contentPanel.setBackground(CONTENT_BG);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(12, 20, 20, 20));
        contentPanel.setLayout(new BorderLayout());
        add(contentPanel, BorderLayout.CENTER);

        revalidate();
        repaint();
    }

    public void showPanel(javax.swing.JPanel panel) {
        contentPanel.removeAll();
        contentPanel.setLayout(new BorderLayout());
        contentPanel.add(panel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void initSearch() {
        // fires 300 ms after the user stops typing
        searchTimer = new javax.swing.Timer(300, e -> {
            String text = searchField.getText();
            tablePanel.search(PLACEHOLDER.equals(text) ? "" : text);
        });
        searchTimer.setRepeats(false);

        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                searchTimer.restart();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                searchTimer.restart();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                searchTimer.restart();
            }
        });
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        createRoomButton = new javax.swing.JButton();
        contentPanel = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        searchField = new javax.swing.JTextField();
        searchIcon = new javax.swing.JLabel();

        setBackground(new java.awt.Color(30, 36, 66));

        createRoomButton.setBackground(new java.awt.Color(204, 204, 255));
        createRoomButton.setText("+ New Room");
        createRoomButton.addActionListener(this::createRoomButtonActionPerformed);

        contentPanel.setBackground(new java.awt.Color(30, 36, 66));

        javax.swing.GroupLayout contentPanelLayout = new javax.swing.GroupLayout(contentPanel);
        contentPanel.setLayout(contentPanelLayout);
        contentPanelLayout.setHorizontalGroup(
            contentPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        contentPanelLayout.setVerticalGroup(
            contentPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 384, Short.MAX_VALUE)
        );

        jLabel1.setBackground(new java.awt.Color(255, 255, 255));
        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("Room Management");

        searchIcon.setBackground(new java.awt.Color(255, 255, 255));
        searchIcon.setForeground(new java.awt.Color(255, 255, 255));
        searchIcon.setText("0");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jLabel1)
                .addGap(183, 183, 183)
                .addComponent(searchIcon)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(searchField, javax.swing.GroupLayout.PREFERRED_SIZE, 172, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 43, Short.MAX_VALUE)
                .addComponent(createRoomButton, javax.swing.GroupLayout.PREFERRED_SIZE, 143, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addComponent(contentPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(createRoomButton)
                    .addComponent(searchField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(searchIcon))
                .addGap(18, 18, 18)
                .addComponent(contentPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void createRoomButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_createRoomButtonActionPerformed
        parent.showPanel(new addRoomFormPanel(parent));
    }//GEN-LAST:event_createRoomButtonActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel contentPanel;
    private javax.swing.JButton createRoomButton;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JTextField searchField;
    private javax.swing.JLabel searchIcon;
    // End of variables declaration//GEN-END:variables
}
