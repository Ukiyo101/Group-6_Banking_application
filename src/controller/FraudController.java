/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;
import database.Db;
import javax.swing.*;
import model.Session;

public class FraudController {
    public static void load(JLabel label) {
        try {
            var a = Db.query("SELECT CONCAT(id,': ',merchant), amount FROM alerts WHERE user_id=? AND status='Open' LIMIT 1", Session.userId);
            label.setText("No open alerts");
            a.forEach((k, v) -> label.setText(k + " - Rs. " + v));
        } catch (Exception e) { JOptionPane.showMessageDialog(null, e.getMessage()); }
    }
    public static void resolve(boolean block, JLabel label) {
        try {
            if (block) Db.update("UPDATE users SET card_blocked=TRUE WHERE id=?", Session.userId);
            Db.update("UPDATE alerts SET status='Resolved' WHERE user_id=? AND status='Open' LIMIT 1", Session.userId);
            load(label);
        } catch (Exception e) { JOptionPane.showMessageDialog(null, e.getMessage()); }
    }
}
