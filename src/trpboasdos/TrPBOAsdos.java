/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package trpboasdos;

import javax.swing.JFrame;

/**
 *
 * @author vallen
 */
public class TrPBOAsdos {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> {
            View.FormLogin form = new View.FormLogin();
            form.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            form.setExtendedState(JFrame.MAXIMIZED_BOTH);
            form.setVisible(true);
        });
    }

}
