/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package com.mycompany.hotel_booking_system;

import com.mycompany.hotel_booking_system.Service.ReservationService;
import com.mycompany.hotel_booking_system.Service.RoomService;
import com.mycompany.hotel_booking_system.models.Reservation;
import com.mycompany.hotel_booking_system.models.Room;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.text.DecimalFormat;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 *
 * @author jeral
 */
public class DashboardPanel extends javax.swing.JPanel {

    private static final Color CONTENT_BG = new Color(24, 29, 54);
    private static final Color CARD_BG = new Color(36, 42, 74);
    private static final Color CARD_BORDER = new Color(58, 67, 110);
    private static final Color SUBTLE_LINE = new Color(76, 87, 136);
    private static final Color SOFT_TEAL = new Color(134, 206, 196);
    private static final Color WARM_GOLD = new Color(234, 197, 94);
    private static final Color TEXT_LIGHT = new Color(241, 245, 249);
    private static final Color TEXT_MUTED = new Color(172, 182, 208);
    private static final DecimalFormat PESO = new DecimalFormat("#,##0.00");

    private MainFrame parent;
    private RoomService roomService;
    private ReservationService reservationService;

    /**
     * Creates new form DashboardPanell
     */
    public DashboardPanel(MainFrame parent) {
        initComponents();
        this.parent = parent;
        jLabel3.setText("Total Checked-In");
        jLabel4.setText("Total Check-Outs");
        applyTheme();
        refreshDashboard();
    }

    private void applyTheme() {
        setBackground(CONTENT_BG);
        removeAll();
        setLayout(new GridBagLayout());

        JPanel wrapper = new JPanel();
        wrapper.setOpaque(false);
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));

        JLabel heading = new JLabel("Dashboard Overview");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 22));
        heading.setForeground(TEXT_LIGHT);
        heading.setAlignmentX(LEFT_ALIGNMENT);
        wrapper.add(heading);
        wrapper.add(Box.createVerticalStrut(20));

        styleCenteredStatCard(jPanel1, jLabel1, lblRoomCount, SUBTLE_LINE, TEXT_LIGHT, 28);
        styleCenteredStatCard(jPanel6, jLabel5, lblReservationsCount, SUBTLE_LINE, TEXT_LIGHT, 28);
        styleCenteredStatCard(jPanel7, jLabel7, lblAvailableRooms, SOFT_TEAL, SOFT_TEAL, 28);

        JPanel topRow = new JPanel(new GridLayout(1, 3, 14, 0));
        topRow.setOpaque(false);
        topRow.setAlignmentX(LEFT_ALIGNMENT);
        topRow.setPreferredSize(new Dimension(0, 120));
        topRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        topRow.add(jPanel1);
        topRow.add(jPanel6);
        topRow.add(jPanel7);
        wrapper.add(topRow);
        wrapper.add(Box.createVerticalStrut(14));

        styleCenteredStatCard(jPanel9, jLabel8, lblTotalRevenue, WARM_GOLD, WARM_GOLD, 32);
        jPanel9.setAlignmentX(LEFT_ALIGNMENT);
        jPanel9.setPreferredSize(new Dimension(0, 130));
        jPanel9.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));
        wrapper.add(jPanel9);
        wrapper.add(Box.createVerticalStrut(14));

        styleRowCard(jPanel5, jLabel3, lblTotalCheckInsToday, TEXT_LIGHT);
        styleRowCard(jPanel10, jLabel4, lblTotalCheckOutsToday, TEXT_LIGHT);
        jPanel5.setAlignmentX(LEFT_ALIGNMENT);
        jPanel10.setAlignmentX(LEFT_ALIGNMENT);
        for (JPanel rowCard : new JPanel[]{jPanel5, jPanel10}) {
            rowCard.setPreferredSize(new Dimension(0, 60));
            rowCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        }
        wrapper.add(jPanel5);
        wrapper.add(Box.createVerticalStrut(10));
        wrapper.add(jPanel10);

        // fill the width and sit at the top, like the other pages
        // (it used to be a fixed 620x410 box floating in the middle)
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(18, 20, 20, 20);
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTH;
        add(wrapper, gbc);

        revalidate();
        repaint();
    }

    private void styleCenteredStatCard(JPanel card, JLabel title, JLabel value,
            Color topLine, Color valueColor, int valueSize) {
        card.removeAll();
        card.setBackground(CARD_BG);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(2, 0, 0, 0, topLine),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(CARD_BORDER),
                        BorderFactory.createEmptyBorder(16, 20, 16, 20))));

        title.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        title.setForeground(TEXT_MUTED);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        title.setAlignmentX(CENTER_ALIGNMENT);

        value.setFont(new Font("Segoe UI", Font.BOLD, valueSize));
        value.setForeground(valueColor);
        value.setHorizontalAlignment(SwingConstants.CENTER);
        value.setAlignmentX(CENTER_ALIGNMENT);

        card.add(Box.createVerticalGlue());
        card.add(title);
        card.add(Box.createVerticalStrut(6));
        card.add(value);
        card.add(Box.createVerticalGlue());
    }

    private void styleRowCard(JPanel card, JLabel title, JLabel value, Color valueColor) {
        card.removeAll();
        card.setBackground(CARD_BG);
        card.setLayout(new BorderLayout());
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CARD_BORDER),
                BorderFactory.createEmptyBorder(12, 20, 12, 20)));

        title.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        title.setForeground(TEXT_LIGHT);

        value.setFont(new Font("Segoe UI", Font.BOLD, 18));
        value.setForeground(valueColor);

        card.add(title, BorderLayout.WEST);
        card.add(value, BorderLayout.EAST);
    }

    public final void refreshDashboard() {
        this.roomService = new RoomService("data/rooms.json");
        this.reservationService = new ReservationService("data/reservations.json");

        List<Room> rooms = roomService.getAllRooms();
        long totalRooms = rooms.size();

        long maintenanceRooms = rooms.stream()
                .filter(room -> room.getStatus() != null
                        && room.getStatus().trim().equalsIgnoreCase("Maintenance"))
                .count();

        List<Reservation> reservations = reservationService.getAllReservations();

        long unavailableFromReservations = reservations.stream()
                .filter(r -> {
                    String s = r.getStatus() == null ? "" : r.getStatus().trim().toLowerCase();
                    return s.equals("checked-in") || s.equals("checked in") || s.equals("confirmed");
                })
                .count();

        long available = Math.max(0, totalRooms - maintenanceRooms - unavailableFromReservations);

        double revenue = reservations.stream()
                .mapToDouble(Reservation::getTotalPrice).sum();

        long checkInsToday = reservations.stream()
                .filter(r -> {
                    String s = r.getStatus() == null ? "" : r.getStatus().trim().toLowerCase();
                    return s.equals("checked-in") || s.equals("checked in");
                })
                .count();

        long totalCheckOuts = reservations.stream()
                .filter(r -> {
                    String s = r.getStatus() == null ? "" : r.getStatus().trim().toLowerCase();
                    return s.equals("completed") || s.equals("checked-out") || s.equals("checked out");
                })
                .count();

        lblRoomCount.setText(String.valueOf(totalRooms));
        lblReservationsCount.setText(String.valueOf(reservations.size()));
        lblAvailableRooms.setText(String.valueOf(available));
        lblTotalCheckInsToday.setText(String.valueOf(checkInsToday));
        lblTotalCheckOutsToday.setText(String.valueOf(totalCheckOuts));
        lblTotalRevenue.setText("\u20B1" + PESO.format(revenue));
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel5 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        lblTotalCheckInsToday = new javax.swing.JLabel();
        jPanel9 = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        lblTotalRevenue = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        lblReservationsCount = new javax.swing.JLabel();
        jPanel10 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        lblTotalCheckOutsToday = new javax.swing.JLabel();
        jPanel7 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        lblAvailableRooms = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        lblRoomCount = new javax.swing.JLabel();

        setBackground(new java.awt.Color(30, 36, 66));

        jPanel5.setBackground(new java.awt.Color(30, 36, 66));
        jPanel5.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(153, 153, 153)));

        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setText("Total Check-Ins Today");

        lblTotalCheckInsToday.setBackground(new java.awt.Color(255, 204, 204));
        lblTotalCheckInsToday.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblTotalCheckInsToday.setForeground(new java.awt.Color(255, 255, 255));
        lblTotalCheckInsToday.setText("0");

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblTotalCheckInsToday)
                .addGap(25, 25, 25))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel3)
                    .addComponent(lblTotalCheckInsToday, javax.swing.GroupLayout.PREFERRED_SIZE, 19, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel9.setBackground(new java.awt.Color(255, 255, 255));
        jPanel9.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(153, 153, 153)));
        jPanel9.setForeground(new java.awt.Color(255, 255, 255));

        jLabel8.setForeground(new java.awt.Color(51, 102, 0));
        jLabel8.setText("Total Revenue");

        lblTotalRevenue.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblTotalRevenue.setForeground(new java.awt.Color(0, 102, 0));
        lblTotalRevenue.setText("0");

        javax.swing.GroupLayout jPanel9Layout = new javax.swing.GroupLayout(jPanel9);
        jPanel9.setLayout(jPanel9Layout);
        jPanel9Layout.setHorizontalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel9Layout.createSequentialGroup()
                        .addGap(24, 24, 24)
                        .addComponent(jLabel8))
                    .addGroup(jPanel9Layout.createSequentialGroup()
                        .addGap(46, 46, 46)
                        .addComponent(lblTotalRevenue)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel9Layout.setVerticalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel8)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblTotalRevenue)
                .addContainerGap(21, Short.MAX_VALUE))
        );

        jPanel6.setBackground(new java.awt.Color(255, 255, 255));
        jPanel6.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(153, 153, 153)));
        jPanel6.setForeground(new java.awt.Color(255, 255, 255));

        jLabel5.setForeground(new java.awt.Color(0, 102, 0));
        jLabel5.setText("Total Reservations");

        lblReservationsCount.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblReservationsCount.setForeground(new java.awt.Color(0, 102, 51));
        lblReservationsCount.setText("0");

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel6Layout.createSequentialGroup()
                .addContainerGap(21, Short.MAX_VALUE)
                .addComponent(jLabel5)
                .addGap(16, 16, 16))
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(64, 64, 64)
                .addComponent(lblReservationsCount)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblReservationsCount)
                .addContainerGap(21, Short.MAX_VALUE))
        );

        jPanel10.setBackground(new java.awt.Color(30, 36, 66));
        jPanel10.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(153, 153, 153)));

        jLabel4.setForeground(new java.awt.Color(255, 255, 255));
        jLabel4.setText("Total Check-Out Today");

        lblTotalCheckOutsToday.setBackground(new java.awt.Color(255, 204, 204));
        lblTotalCheckOutsToday.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblTotalCheckOutsToday.setForeground(new java.awt.Color(255, 255, 255));
        lblTotalCheckOutsToday.setText("0");

        javax.swing.GroupLayout jPanel10Layout = new javax.swing.GroupLayout(jPanel10);
        jPanel10.setLayout(jPanel10Layout);
        jPanel10Layout.setHorizontalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblTotalCheckOutsToday)
                .addGap(25, 25, 25))
        );
        jPanel10Layout.setVerticalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel4)
                    .addComponent(lblTotalCheckOutsToday, javax.swing.GroupLayout.PREFERRED_SIZE, 19, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel7.setBackground(new java.awt.Color(255, 255, 255));
        jPanel7.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(153, 153, 153)));
        jPanel7.setForeground(new java.awt.Color(255, 255, 255));

        jLabel7.setText("Available Rooms");

        lblAvailableRooms.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblAvailableRooms.setForeground(new java.awt.Color(0, 102, 102));
        lblAvailableRooms.setText("0");

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap(16, Short.MAX_VALUE)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel7Layout.createSequentialGroup()
                        .addComponent(jLabel7)
                        .addGap(23, 23, 23))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel7Layout.createSequentialGroup()
                        .addComponent(lblAvailableRooms)
                        .addGap(63, 63, 63))))
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel7)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblAvailableRooms)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(153, 153, 153)));
        jPanel1.setForeground(new java.awt.Color(255, 255, 255));

        jLabel1.setForeground(new java.awt.Color(0, 51, 102));
        jLabel1.setText("Total Rooms");

        lblRoomCount.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblRoomCount.setForeground(new java.awt.Color(0, 51, 102));
        lblRoomCount.setText("0");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(36, 36, 36)
                        .addComponent(jLabel1))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(61, 61, 61)
                        .addComponent(lblRoomCount)))
                .addContainerGap(39, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblRoomCount)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(148, 148, 148)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(31, 31, 31)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(48, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JLabel lblAvailableRooms;
    private javax.swing.JLabel lblReservationsCount;
    private javax.swing.JLabel lblRoomCount;
    private javax.swing.JLabel lblTotalCheckInsToday;
    private javax.swing.JLabel lblTotalCheckOutsToday;
    private javax.swing.JLabel lblTotalRevenue;
    // End of variables declaration//GEN-END:variables
}