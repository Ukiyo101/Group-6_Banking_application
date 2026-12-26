/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import javax.swing.*;
import view.*;

public class Main {
    static JPanel panelOf(JFrame f) {
        return (JPanel) f.getContentPane();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.addScreen("Register", panelOf(new KYC_Verification1()));
            frame.addMenu("QR Pay", panelOf(new QR_payment()));
            frame.addMenu("Spending", panelOf(new Transaction_categorization()));
            frame.addMenu("Fraud Alerts", panelOf(new Fraud_Alert()));
            frame.showScreen("Register");
            frame.setVisible(true);
        });
    }
}
