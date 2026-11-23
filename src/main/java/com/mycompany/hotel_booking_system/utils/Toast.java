/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.hotel_booking_system.utils;

import java.awt.*;
import javax.swing.*;

public class Toast {

    public static void show(Component parent, String message) {

        Window owner = SwingUtilities.getWindowAncestor(parent);

        if (owner == null) {
            return;
        }

        JWindow toast = new JWindow(owner);

        JPanel panel = new JPanel() {

            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(new Color(45, 45, 45));

                g2.fillRoundRect(
                    0, 0, getWidth(), getHeight(),
                    20, 20
                );

                g2.dispose();
            }
        };

        panel.setLayout(new FlowLayout(FlowLayout.CENTER, 200, 120));
        panel.setOpaque(false);

        JLabel label = new JLabel(message);
        label.setForeground(Color.WHITE);

        panel.add(label);

        toast.add(panel);

        toast.pack();

        // Position at bottom center
        int x = owner.getX()
                + (owner.getWidth() - toast.getWidth()) / 2;

        int y = owner.getY()
                + owner.getHeight()
                - toast.getHeight()
                - 60;

        toast.setLocation(x, y);

        toast.setVisible(true);

        // Hide after 2.5 seconds
        Timer timer = new Timer(2500, e -> toast.dispose());

        timer.setRepeats(false);
        timer.start();
    }
}