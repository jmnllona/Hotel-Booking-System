/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.hotel_booking_system.utils;

import java.awt.AWTEvent;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Toolkit;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JOptionPane;

public class OptionPaneStyler {

    private static final Color NORMAL = new Color(204, 204, 255);
    private static final Color HOVER  = new Color(180, 180, 240);
    private static final Color BORDER = new Color(100, 100, 200);

    // Call this ONCE at program start
    public static void install() {
        Toolkit.getDefaultToolkit().addAWTEventListener(event -> {
            if (event.getID() == WindowEvent.WINDOW_OPENED
                    && event.getSource() instanceof JDialog) {

                JDialog dialog = (JDialog) event.getSource();
                JOptionPane pane = findOptionPane(dialog.getContentPane());

                if (pane != null) {
                    styleButtons(pane);
                }
            }
        }, AWTEvent.WINDOW_EVENT_MASK);
    }

    // Looks inside a container for a JOptionPane
    private static JOptionPane findOptionPane(Container container) {
        for (Component c : container.getComponents()) {
            if (c instanceof JOptionPane) {
                return (JOptionPane) c;
            }
            if (c instanceof Container) {
                JOptionPane found = findOptionPane((Container) c);
                if (found != null) return found;
            }
        }
        return null;
    }

    // Styles every button inside the container
    private static void styleButtons(Container container) {
        for (Component c : container.getComponents()) {
            if (c instanceof JButton) {
                JButton b = (JButton) c;

                b.setBackground(NORMAL);
                b.setForeground(Color.BLACK);
                b.setOpaque(true);
                b.setContentAreaFilled(true);
                b.setFocusPainted(false);
                b.setCursor(new Cursor(Cursor.HAND_CURSOR));
                b.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER, 1),
                        BorderFactory.createEmptyBorder(6, 20, 6, 20)));

                b.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        b.setBackground(HOVER);
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        b.setBackground(NORMAL);
                    }
                });

            } else if (c instanceof Container) {
                styleButtons((Container) c);
            }
        }
    }
}