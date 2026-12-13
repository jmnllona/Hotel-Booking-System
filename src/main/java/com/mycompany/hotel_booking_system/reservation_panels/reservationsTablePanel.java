/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package com.mycompany.hotel_booking_system.reservation_panels;

import com.mycompany.hotel_booking_system.MainFrame;
import com.mycompany.hotel_booking_system.utils.Toast;
import com.mycompany.hotel_booking_system.Service.ReservationService;
import com.mycompany.hotel_booking_system.models.Reservation;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

/**
 *
 * @author jeral
 */
public class reservationsTablePanel extends javax.swing.JPanel {

    private static final Color CONTENT_BG = new Color(24, 29, 54);
    private static final Color ROW_EVEN = new Color(36, 42, 74);
    private static final Color ROW_ODD = new Color(43, 50, 86);
    private static final Color ROW_SELECTED = new Color(72, 83, 134);
    private static final Color HEADER_BG = new Color(19, 23, 44);
    private static final Color BORDER_COLOR = new Color(58, 67, 110);
    private static final Color ACCENT_YELLOW = new Color(250, 204, 21);
    private static final Color TEXT_LIGHT = new Color(241, 245, 249);
    private static final Color TEXT_MUTED = new Color(180, 190, 215);
    private static final String DEFAULT_SELECTION_TEXT = "Select a row to edit/delete";

    private static final Color PENDING_COLOR = new Color(250, 204, 21);
    private static final Color CONFIRMED_COLOR = new Color(74, 222, 128);
    private static final Color CANCELLED_COLOR = new Color(248, 113, 113);
    private static final Color CHECKED_IN_COLOR = new Color(74, 222, 128);
    private static final Color COMPLETED_COLOR = new Color(56, 189, 248);

    private final ReservationService reservationService = new ReservationService("data/reservations.json");
    private final MainFrame parent;
    private Reservation selectedReservation;
    private String currentQuery = "";

    /**
     * Creates new form reservationTablePanel
     */
    public reservationsTablePanel(MainFrame parent) {
        initComponents();
        reservationTable.setDefaultEditor(Object.class, null);

        this.parent = parent;

        applyTheme();
        centerAlignAllColumns();
        initStatusRenderer();
        initSelectionBar();
        initRowListener();
        refreshTable();
    }

    private void applyTheme() {
        setBackground(CONTENT_BG);
        jPanel1.setBackground(CONTENT_BG);
        jPanel2.setBackground(CONTENT_BG);
        selectionBar.setBackground(CONTENT_BG);

        lblSelected.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSelected.setForeground(TEXT_MUTED);
        lblTotalReservations.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTotalReservations.setForeground(ACCENT_YELLOW);

        checkOutBtn.setText("Check-Out");
        styleActionButton(checkInBtn, new Color(22, 163, 74), Color.WHITE);
        styleActionButton(checkOutBtn, new Color(2, 132, 199), Color.WHITE);
        styleActionButton(btnEdit, new Color(72, 83, 134), TEXT_LIGHT);
        styleActionButton(btnDelete, new Color(185, 28, 28), Color.WHITE);
        styleActionButton(btnDeleteAll, new Color(127, 29, 29), Color.WHITE);

        jScrollPane1.setBackground(CONTENT_BG);
        jScrollPane1.getViewport().setBackground(CONTENT_BG);
        jScrollPane1.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));

        // stretch to fill the window (the designer layout had a fixed 748x444 size,
        // which left the table floating in the middle when maximized)
        removeAll();
        setLayout(new java.awt.BorderLayout(0, 8));
        add(jPanel2, java.awt.BorderLayout.NORTH);
        add(jScrollPane1, java.awt.BorderLayout.CENTER);

        reservationTable.getColumnModel().getColumn(4).setHeaderValue("Check-Out");
        reservationTable.setBackground(ROW_EVEN);
        reservationTable.setForeground(TEXT_LIGHT);
        reservationTable.setSelectionBackground(ROW_SELECTED);
        reservationTable.setSelectionForeground(ACCENT_YELLOW);
        reservationTable.setGridColor(BORDER_COLOR);
        reservationTable.setRowHeight(32);
        reservationTable.setIntercellSpacing(new Dimension(0, 1));
        reservationTable.setShowHorizontalLines(true);
        reservationTable.setShowVerticalLines(false);
        reservationTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JTableHeader header = reservationTable.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(header.getWidth(), 36));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                label.setBackground(HEADER_BG);
                label.setForeground(TEXT_MUTED);
                label.setFont(new Font("Segoe UI", Font.BOLD, 12));
                label.setOpaque(true);
                if (column == 5) {
                    label.setHorizontalAlignment(SwingConstants.RIGHT);
                    label.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR),
                            BorderFactory.createEmptyBorder(0, 0, 0, 24)));
                } else {
                    label.setHorizontalAlignment(SwingConstants.CENTER);
                    label.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR));
                }
                return label;
            }
        });
    }

    private void styleActionButton(JButton btn, Color bg, Color fg) {
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
    }

    // ---------- center align ALL columns ----------
    private void centerAlignAllColumns() {
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                if (column == 5) {
                    // Total Price: right-aligned so the digits line up
                    label.setHorizontalAlignment(SwingConstants.RIGHT);
                    label.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 24));
                } else {
                    label.setHorizontalAlignment(SwingConstants.CENTER);
                    label.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                }
                if (isSelected) {
                    label.setBackground(ROW_SELECTED);
                    label.setForeground(ACCENT_YELLOW);
                } else {
                    label.setBackground(row % 2 == 0 ? ROW_EVEN : ROW_ODD);
                    label.setForeground(TEXT_LIGHT);
                }
                return label;
            }
        };
        for (int i = 0; i < reservationTable.getColumnCount(); i++) {
            reservationTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
    }

    // ---------- status circle renderer ----------
    private void initStatusRenderer() {
        int statusColIndex = reservationTable.getColumnCount() - 1;
        reservationTable.getColumnModel().getColumn(statusColIndex).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(SwingConstants.CENTER);
                if (isSelected) {
                    setBackground(ROW_SELECTED);
                    setForeground(ACCENT_YELLOW);
                } else {
                    setBackground(row % 2 == 0 ? ROW_EVEN : ROW_ODD);
                    setForeground(TEXT_LIGHT);
                }

                String status = Objects.toString(value, "");
                Color dotColor = getStatusColor(status);
                setIcon(dotColor != null ? new StatusCircleIcon(dotColor, 10) : null);
                setIconTextGap(6);
                return this;
            }
        });
    }

    private Color getStatusColor(String status) {
        if ("Pending".equalsIgnoreCase(status)) {
            return PENDING_COLOR;
        }
        if ("Confirmed".equalsIgnoreCase(status)) {
            return CONFIRMED_COLOR;
        }
        if ("Cancelled".equalsIgnoreCase(status) || "Canceled".equalsIgnoreCase(status)) {
            return CANCELLED_COLOR;
        }
        if ("Checked-In".equalsIgnoreCase(status) || "Checked In".equalsIgnoreCase(status)) {
            return CHECKED_IN_COLOR;
        }
        if ("Completed".equalsIgnoreCase(status)) {
            return COMPLETED_COLOR;
        }
        return null;
    }

    private static class StatusCircleIcon implements Icon {

        private final Color color;
        private final int size;

        StatusCircleIcon(Color color, int size) {
            this.color = color;
            this.size = size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.fillOval(x, y + 1, size, size);
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size + 2;
        }
    }

    // ---------- selection bar ----------
    private void initSelectionBar() {
        selectionBar.setVisible(false);
        checkInBtn.setVisible(false);
        checkOutBtn.setVisible(false);

        btnEdit.addActionListener(e -> onEdit());
        btnDelete.addActionListener(e -> onDelete());
        btnDeleteAll.addActionListener(e -> onDeleteAll());
        checkInBtn.addActionListener(e -> onCheckIn());
        checkOutBtn.addActionListener(e -> onCheckOut());
    }

    // ---------- row listener ----------
    private void initRowListener() {

        reservationTable.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);

        reservationTable.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }

            int viewRow = reservationTable.getSelectedRow();
            if (viewRow == -1) {
                clearSelection();
                return;
            }

            int modelRow = reservationTable.convertRowIndexToModel(viewRow);
            int id = Integer.parseInt(reservationTable.getModel().getValueAt(modelRow, 0).toString());

            Optional<Reservation> sr = reservationService.getReservationById(id);
            if (sr.isEmpty()) {
                return;
            }
            selectedReservation = sr.get();

            lblSelected.setForeground(TEXT_LIGHT);
            lblSelected.setText("Selected: Reservation #" + String.format("%03d", selectedReservation.getReservationId())
                    + " - " + selectedReservation.getCustomerName());
            selectionBar.setVisible(true);
            updateCheckButtons();
        });
    }

    private void clearSelection() {
        selectedReservation = null;
        lblSelected.setForeground(TEXT_MUTED);
        lblSelected.setText(DEFAULT_SELECTION_TEXT);
        selectionBar.setVisible(false);
        updateCheckButtons();
    }

    // ---------- confirm dialog ----------
    private void confirmAction(String title, String message, Runnable onYes) {
        int choice = javax.swing.JOptionPane.showConfirmDialog(
                this,
                message,
                title,
                javax.swing.JOptionPane.YES_NO_OPTION,
                javax.swing.JOptionPane.WARNING_MESSAGE);

        if (choice == javax.swing.JOptionPane.YES_OPTION) {
            onYes.run();
        }
    }

    private String selectedLabel() {
        return "reservation #" + String.format("%03d", selectedReservation.getReservationId())
                + " for " + selectedReservation.getCustomerName();
    }

    // ---------- delete ----------
    private void onDelete() {
        if (selectedReservation == null) {
            return;
        }
        confirmAction("Confirm Delete",
                "Delete " + selectedLabel() + "?\nThis cannot be undone.",
                () -> {
                    if (!reservationService.deleteReservation(selectedReservation.getReservationId())) {
                        Toast.show(this, "Couldn't delete: saving to reservations.json failed.", "Red");
                    }
                    clearSelection();
                    refreshTable();
                });
    }

    // ---------- delete all ----------
    private void onDeleteAll() {
        List<Reservation> all = new ArrayList<>(reservationService.getAllReservations());
        if (all.isEmpty()) {
            return;
        }
        confirmAction("Confirm Delete All",
                "Delete ALL " + all.size() + " reservations?\nThis cannot be undone.",
                () -> {
                    int failed = 0;
                    for (Reservation r : all) {
                        if (!reservationService.deleteReservation(r.getReservationId())) {
                            failed++;
                        }
                    }
                    if (failed > 0) {
                        Toast.show(this, failed + " reservation(s) couldn't be deleted: saving failed.", "Red");
                    }
                    clearSelection();
                    refreshTable();
                });
    }

    // ---------- edit ----------
    private void onEdit() {
        if (selectedReservation == null) {
            return;
        }
        parent.showPanel(new updateReservationPanel(parent, selectedReservation));
    }

    // ---------- check in / check out ----------
    private void onCheckIn() {
        if (selectedReservation == null) {
            return;
        }
        confirmAction("Confirm Check-In",
                "Check in " + selectedLabel() + "?",
                () -> changeReservationStatus("Checked-In"));
    }

    private void onCheckOut() {
        if (selectedReservation == null) {
            return;
        }
        confirmAction("Confirm Check-Out",
                "Check out " + selectedLabel() + "?",
                () -> changeReservationStatus("Completed"));
    }

    // the room is never touched: only the reservation status changes
    private void changeReservationStatus(String newStatus) {
        if (selectedReservation == null) {
            return;
        }
        selectedReservation.setStatus(newStatus);
        if (!reservationService.updateReservation(selectedReservation)) {
            Toast.show(this, "Couldn't update status: saving to reservations.json failed.", "Red");
        }
        clearSelection();
        refreshTable();
    }

    // Check-In: Confirmed and the check-in date has arrived
    // Check-Out: guest is Checked-In
    private void updateCheckButtons() {
        boolean showIn = false;
        boolean showOut = false;

        if (selectedReservation != null) {
            String status = selectedReservation.getStatus();
            LocalDate checkIn = LocalDate.parse(selectedReservation.getCheckIn());

            showIn = "Confirmed".equalsIgnoreCase(status) && !checkIn.isAfter(LocalDate.now());
            showOut = "Checked-In".equalsIgnoreCase(status);
        }

        checkInBtn.setVisible(showIn);
        checkOutBtn.setVisible(showOut);
    }

    // ---------- search + table ----------
    // called by the search bar
    public void search(String query) {
        currentQuery = (query == null) ? "" : query.trim().toLowerCase();
        clearSelection();
        refreshTable();
    }

    private List<Reservation> filter(List<Reservation> list, String q) {
        if (q.isEmpty()) {
            return list;
        }
        return list.stream()
                .filter(r -> matches(r, q))
                .collect(Collectors.toList());
    }

    // matches reservation ID or customer name
    private boolean matches(Reservation r, String q) {
        return has(String.valueOf(r.getReservationId()), q)
                || has(String.format("%03d", r.getReservationId()), q)
                || has(r.getCustomerName(), q);
    }

    private boolean has(String value, String q) {
        return Objects.toString(value, "").toLowerCase().contains(q);
    }

    // reload from the service, keeping the current search applied
    public void refreshTable() {

        List<Reservation> reservations
                = filter(reservationService.getAllReservations(),
                        currentQuery);

        lblTotalReservations.setText(
                "Total Reservations: " + reservations.size()
        );

        loadTable(reservations);
    }

    // fills the table with whatever list you pass in
    private void loadTable(List<Reservation> reservations) {
        DefaultTableModel model = (DefaultTableModel) reservationTable.getModel();
        model.setRowCount(0);
        for (Reservation r : reservations) {
            model.addRow(new Object[]{
                String.format("%03d", r.getReservationId()),
                r.getCustomerName(),
                r.getRoomId(),
                r.getCheckIn(),
                r.getCheckOut(),
                String.format("\u20B1%,.2f", r.getTotalPrice()),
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

        jPanel1 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        reservationTable = new javax.swing.JTable();
        jPanel2 = new javax.swing.JPanel();
        selectionBar = new javax.swing.JPanel();
        btnEdit = new javax.swing.JButton();
        btnDelete = new javax.swing.JButton();
        btnDeleteAll = new javax.swing.JButton();
        checkInBtn = new javax.swing.JButton();
        checkOutBtn = new javax.swing.JButton();
        lblSelected = new javax.swing.JLabel();
        lblTotalReservations = new javax.swing.JLabel();

        setBackground(new java.awt.Color(30, 36, 66));

        jPanel1.setBackground(new java.awt.Color(30, 36, 66));
        jPanel1.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                jPanel1handleFocus(evt);
            }
        });
        jPanel1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                jPanel1handleKeypress(evt);
            }
        });

        jScrollPane1.setBackground(new java.awt.Color(30, 36, 66));

        reservationTable.setBackground(new java.awt.Color(58, 69, 91));
        reservationTable.setForeground(new java.awt.Color(255, 255, 255));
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

        jPanel2.setBackground(new java.awt.Color(30, 36, 66));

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
                .addComponent(btnEdit, javax.swing.GroupLayout.PREFERRED_SIZE, 78, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnDelete)
                .addGap(18, 18, 18)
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
                .addContainerGap(10, Short.MAX_VALUE))
        );

        checkInBtn.setBackground(new java.awt.Color(204, 204, 255));
        checkInBtn.setText("Check-In");
        checkInBtn.addActionListener(this::checkInBtnActionPerformed);

        checkOutBtn.setBackground(new java.awt.Color(204, 204, 255));
        checkOutBtn.setText("Check-out");

        lblSelected.setForeground(new java.awt.Color(255, 255, 255));
        lblSelected.setText("Select a row to edit/delete");

        lblTotalReservations.setForeground(new java.awt.Color(255, 255, 255));
        lblTotalReservations.setText("Total Reservations: 0");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(checkInBtn)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(checkOutBtn)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblSelected)
                .addGap(35, 35, 35)
                .addComponent(lblTotalReservations)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 44, Short.MAX_VALUE)
                .addComponent(selectionBar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(selectionBar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(checkOutBtn)
                        .addComponent(checkInBtn)
                        .addComponent(lblSelected, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(lblTotalReservations)))
                .addContainerGap())
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 748, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 444, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 760, Short.MAX_VALUE)
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                    .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 748, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 495, Short.MAX_VALUE)
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnEditActionPerformed

    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnDeleteActionPerformed

    private void checkInBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_checkInBtnActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_checkInBtnActionPerformed

    private void jPanel1handleFocus(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_jPanel1handleFocus
        // TODO add your handling code here:
    }//GEN-LAST:event_jPanel1handleFocus

    private void jPanel1handleKeypress(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_jPanel1handleKeypress
        // TODO add your handling code here:
    }//GEN-LAST:event_jPanel1handleKeypress

    private void btnDeleteAllActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteAllActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnDeleteAllActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnDelete;
    private javax.swing.JButton btnDeleteAll;
    private javax.swing.JButton btnEdit;
    private javax.swing.JButton checkInBtn;
    private javax.swing.JButton checkOutBtn;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblSelected;
    private javax.swing.JLabel lblTotalReservations;
    private javax.swing.JTable reservationTable;
    private javax.swing.JPanel selectionBar;
    // End of variables declaration//GEN-END:variables
}