/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package com.mycompany.hotel_booking_system.reservation_panels;

import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.swing.Icon;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import com.mycompany.hotel_booking_system.MainFrame;
import com.mycompany.hotel_booking_system.Service.ReservationService;
import com.mycompany.hotel_booking_system.models.Reservation;

/**
 *
 * @author jeral
 */
public class reservationsTablePanel extends javax.swing.JPanel {

    private static final Color PENDING_COLOR = new Color(230, 175, 0);
    private static final Color CONFIRMED_COLOR = new Color(0, 153, 51);
    private static final Color CANCELLED_COLOR = new Color(204, 0, 0);
    private static final Color CHECKED_IN_COLOR = new Color(0, 153, 51);
    private static final Color COMPLETED_COLOR = new Color(0, 102, 204);

    private final ReservationService reservationService = new ReservationService("data/reservations.json");
    private final MainFrame parent;
    private Reservation selectedReservation;
    private String currentQuery = "";

    /**
     * Creates new form reservationsTablePanel
     */
    public reservationsTablePanel(MainFrame parent) {
        initComponents();
        reservationTable.setDefaultEditor(Object.class, null);

        this.parent = parent;

        centerAlignAllColumns();
        initStatusRenderer();
        initSelectionBar();
        initRowListener();
        refreshTable();
    }

    // ---------- center align ALL columns ----------
    private void centerAlignAllColumns() {
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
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

            lblSelected.setText("Selected: Reservation #" + String.format("%03d", selectedReservation.getReservationId())
                    + " - " + selectedReservation.getCustomerName());
            selectionBar.setVisible(true);
            updateCheckButtons();
        });
    }

    private void clearSelection() {
        selectedReservation = null;
        lblSelected.setText("No reservation selected");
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
                    reservationService.deleteReservation(selectedReservation.getReservationId());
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
                    for (Reservation r : all) {
                        reservationService.deleteReservation(r.getReservationId());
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
        reservationService.updateReservation(selectedReservation);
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
        loadTable(filter(reservationService.getAllReservations(), currentQuery));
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
    // <editor-fold defaultstate="collapsed" desc="Generated Code">                          
    private void initComponents() {

        jScrollPane1 = new javax.swing.JScrollPane();
        reservationTable = new javax.swing.JTable();
        jPanel1 = new javax.swing.JPanel();
        selectionBar = new javax.swing.JPanel();
        btnEdit = new javax.swing.JButton();
        btnDelete = new javax.swing.JButton();
        btnDeleteAll = new javax.swing.JButton();
        checkInBtn = new javax.swing.JButton();
        checkOutBtn = new javax.swing.JButton();
        lblSelected = new javax.swing.JLabel();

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

        btnEdit.setBackground(new java.awt.Color(204, 204, 255));
        btnEdit.setText("Edit");
        btnEdit.addActionListener(this::btnEditActionPerformed);

        btnDelete.setBackground(new java.awt.Color(255, 204, 204));
        btnDelete.setText("Delete");
        btnDelete.addActionListener(this::btnDeleteActionPerformed);

        btnDeleteAll.setBackground(new java.awt.Color(255, 153, 153));
        btnDeleteAll.setText("Delete All");
        btnDeleteAll.addActionListener(this::btnDeleteAllActionPerformed);

        javax.swing.GroupLayout selectionBarLayout = new javax.swing.GroupLayout(selectionBar);
        selectionBar.setLayout(selectionBarLayout);
        selectionBarLayout.setHorizontalGroup(
            selectionBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(selectionBarLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(btnEdit)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnDelete)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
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
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        checkInBtn.setBackground(new java.awt.Color(204, 204, 255));
        checkInBtn.setText("Check-In");
        checkInBtn.addActionListener(this::checkInBtnActionPerformed);

        checkOutBtn.setBackground(new java.awt.Color(204, 204, 255));
        checkOutBtn.setText("Check-out");

        lblSelected.setText("Select a row to edit/delete");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(checkInBtn)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(checkOutBtn)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblSelected, javax.swing.GroupLayout.PREFERRED_SIZE, 297, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(selectionBar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(selectionBar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(checkOutBtn)
                        .addComponent(checkInBtn)
                        .addComponent(lblSelected, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 744, Short.MAX_VALUE)
            .addComponent(jPanel1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 391, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
    }// </editor-fold>                        

    private void handleFocus(java.awt.event.FocusEvent evt) {                             
        // TODO add your handling code here:

    }                            

    private void handleKeypress(java.awt.event.KeyEvent evt) {                                
        // TODO add your handling code here:


    }                               

    private void btnEditActionPerformed(java.awt.event.ActionEvent evt) {                                        
        // TODO add your handling code here:
    }                                       

    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {                                          
        // TODO add your handling code here:
    }                                         

    private void btnDeleteAllActionPerformed(java.awt.event.ActionEvent evt) {                                             
        // TODO add your handling code here:
    }                                            

    private void checkInBtnActionPerformed(java.awt.event.ActionEvent evt) {                                           
        // TODO add your handling code here:
    }                                          


    // Variables declaration - do not modify                     
    private javax.swing.JButton btnDelete;
    private javax.swing.JButton btnDeleteAll;
    private javax.swing.JButton btnEdit;
    private javax.swing.JButton checkInBtn;
    private javax.swing.JButton checkOutBtn;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblSelected;
    private javax.swing.JTable reservationTable;
    private javax.swing.JPanel selectionBar;
    // End of variables declaration                   
}