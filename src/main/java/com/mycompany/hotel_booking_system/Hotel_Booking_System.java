/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

import com.mycompany.hotel_booking_system.MainFrame;
import com.mycompany.hotel_booking_system.dashboardPanel;
import javax.swing.JFrame;

       

/**
 *
 * @author jeral
 */
public class Hotel_Booking_System {

    public static void main(String[] args) {
        System.out.println("Hello World!");
        
        
        MainFrame frame = new MainFrame();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
         frame.setLocationRelativeTo(null);
      frame.setVisible(true);
      
      frame.showPanel(new dashboardPanel(frame));
        
        
    }
}
