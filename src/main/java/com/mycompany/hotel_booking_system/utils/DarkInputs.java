package com.mycompany.hotel_booking_system.utils;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;

/**
 * Dark-theme styling for inputs that the Nimbus look-and-feel (or JCalendar)
 * otherwise paints light/black: combo boxes and JDateChoosers.
 */
public final class DarkInputs {

    public static final Color INPUT_BG = new Color(26, 31, 58);
    public static final Color BORDER_COLOR = new Color(58, 67, 110);
    public static final Color SELECTED_BG = new Color(72, 83, 134);
    public static final Color ACCENT_GOLD = new Color(234, 197, 94);
    public static final Color TEXT_LIGHT = new Color(241, 245, 249);
    public static final Color TEXT_MUTED = new Color(130, 142, 176);
    public static final Color VALID_GREEN = new Color(134, 239, 172);

    private DarkInputs() {
    }

    /** Dark combo box that stays dark even when disabled or empty. */
    public static void styleComboBox(JComboBox<?> box, String emptyText) {
        box.setUI(new DarkComboUI(emptyText));
        box.setPreferredSize(new Dimension(260, 34));
        box.setBackground(INPUT_BG);
        box.setForeground(TEXT_LIGHT);
        box.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        box.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        box.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);
                label.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
                label.setOpaque(true);
                label.setBackground(isSelected ? SELECTED_BG : INPUT_BG);
                label.setForeground(isSelected ? ACCENT_GOLD : TEXT_LIGHT);
                return label;
            }
        });

        Object popup = box.getAccessibleContext().getAccessibleChild(0);
        if (popup instanceof BasicComboPopup p) {
            p.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
            p.getList().setBackground(INPUT_BG);
        }
    }

    /**
     * JCalendar's date editor forces its text to black (and dark green while
     * typing), which is unreadable on a dark background. This keeps it light.
     */
    public static void fixDateChooser(com.toedter.calendar.JDateChooser chooser) {
        JComponent editor = chooser.getDateEditor().getUiComponent();
        editor.setForeground(TEXT_LIGHT);
        editor.addPropertyChangeListener("foreground", e -> {
            if (!(e.getNewValue() instanceof Color c)) {
                return;
            }
            int brightness = c.getRed() + c.getGreen() + c.getBlue();
            if (brightness < 300) {   // black or dark green: too dark to read
                boolean greenish = c.getGreen() > c.getRed() && c.getGreen() > c.getBlue();
                editor.setForeground(greenish ? VALID_GREEN : TEXT_LIGHT);
            }
        });

        JButton btn = chooser.getCalendarButton();
        btn.setContentAreaFilled(false);
        btn.setOpaque(true);
        btn.setBackground(INPUT_BG);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createMatteBorder(1, 0, 1, 1, BORDER_COLOR));
        btn.setPreferredSize(new Dimension(34, 34));
    }

    private static final class DarkComboUI extends BasicComboBoxUI {

        private final String emptyText;

        DarkComboUI(String emptyText) {
            this.emptyText = emptyText;
        }

        @Override
        protected JButton createArrowButton() {
            JButton b = new JButton() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setColor(INPUT_BG);
                    g2.fillRect(0, 0, getWidth(), getHeight());
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(comboBox.isEnabled() ? TEXT_LIGHT : TEXT_MUTED);
                    g2.setStroke(new java.awt.BasicStroke(1.6f));
                    int cx = getWidth() / 2;
                    int cy = getHeight() / 2;
                    g2.drawLine(cx - 4, cy - 2, cx, cy + 2);
                    g2.drawLine(cx, cy + 2, cx + 4, cy - 2);
                    g2.dispose();
                }
            };
            b.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, BORDER_COLOR));
            b.setContentAreaFilled(false);
            b.setFocusPainted(false);
            b.setPreferredSize(new Dimension(30, 30));
            return b;
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
            g.setColor(INPUT_BG);
            g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
        }

        @Override
        @SuppressWarnings("unchecked")
        public void paintCurrentValue(Graphics g, Rectangle bounds, boolean hasFocus) {
            Object value = comboBox.getSelectedItem();
            javax.swing.ListCellRenderer<Object> r = (javax.swing.ListCellRenderer<Object>) comboBox.getRenderer();
            Component c = r.getListCellRendererComponent(listBox, value, -1, false, false);
            c.setFont(comboBox.getFont());
            c.setBackground(INPUT_BG);
            if (value == null && emptyText != null && c instanceof JLabel label) {
                label.setText(emptyText);
                label.setForeground(TEXT_MUTED);
            } else {
                c.setForeground(comboBox.isEnabled() ? TEXT_LIGHT : TEXT_MUTED);
            }
            currentValuePane.paintComponent(g, c, comboBox,
                    bounds.x, bounds.y, bounds.width, bounds.height, c instanceof javax.swing.JPanel);
        }
    }
}
