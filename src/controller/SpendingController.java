/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;
import database.Db;
import java.time.LocalDate;
import java.util.Map;
import javax.swing.*;
import model.Session;

public class SpendingController {
    public static void load(LocalDate from, JLabel income, JLabel spent, JLabel saved, JTextArea list) {
        try {
            var in = Db.query("SELECT 'x', SUM(amount) FROM transactions WHERE user_id=? AND category='Income' AND created_at>=?",
                Session.userId, from.toString());
            var out = Db.query("SELECT category, SUM(amount) FROM transactions WHERE user_id=? AND category<>'Income' AND created_at>=? GROUP BY category",
                Session.userId, from.toString());
            double i = in.getOrDefault("x", 0.0);
            double s = out.values().stream().mapToDouble(Double::doubleValue).sum();
            income.setText("NPR " + i);
            spent.setText("NPR " + s);
            saved.setText("NPR " + (i - s));
            list.setText("");
            for (Map.Entry<String, Double> e : out.entrySet())
                list.append(String.format("%s: NPR %.0f (%.0f%%)%n",
                    e.getKey(), e.getValue(), e.getValue() * 100 / s));
        } catch (Exception e) { JOptionPane.showMessageDialog(null, e.getMessage()); }
    }
}