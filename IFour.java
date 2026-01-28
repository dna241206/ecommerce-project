/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.ifour;
import com.mycompany.ifour.view.GuestDashboardPage;
import com.mycompany.ifour.view.LoginForm;
/**
 *
 * @author Admin
 */
public class IFour {

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new GuestDashboardPage().setVisible(true);
            }
        });
    }
}
