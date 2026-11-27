/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.hotel_booking_system.utils;

import java.awt.*;
import javax.swing.*;

public class Toast {

    public static void show(Component parent, String message, String color) {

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
                switch (color){
                    case "Green" :  g2.setColor(new Color(204, 255, 204)); break;
                    case "Red" :  g2.setColor(new Color(255, 204, 204)); break;
                    case "neutral" :  g2.setColor(new Color(204, 204, 255)); break;
                }
               

                g2.fillRoundRect(
                    0, 0, getWidth(), getHeight(),
                    10, 10
                );

                g2.dispose();
            }
        };

        panel.setLayout(new FlowLayout(FlowLayout.CENTER, 40, 10));
        panel.setOpaque(false);

        panel.setBorder(new javax.swing.border.LineBorder(new Color(100, 100, 200), 1, true));
        JLabel label = new JLabel(message);
        label.setForeground(Color.BLACK);

        panel.add(label);

        toast.add(panel);

        toast.pack();

        // Position at bottom center
        int x = owner.getX()
                + (owner.getWidth() - toast.getWidth()-30);

        int y = owner.getY()
                + owner.getHeight()
                - toast.getHeight()
                - 45;

        toast.setLocation(x, y);

   
        Timer start = new Timer(250, e -> toast.setVisible(true) );

        start.setRepeats(false);
        start.start();

        // Hide after 2.5 seconds
        Timer timer = new Timer(10500, e -> toast.dispose());

        timer.setRepeats(false);
        timer.start();
    }
}