package com.mycompany.hotel_booking_system;
import javax.swing.JFrame;

public class Hotel_Booking_System {

    public static void main(String[] args) {
        System.out.println("Hello World!");

        MainFrame frame = new MainFrame();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
         frame.setLocationRelativeTo(null);
      frame.setVisible(true);

      frame.showPanel(new DashboardPanel(frame));

    }
}
