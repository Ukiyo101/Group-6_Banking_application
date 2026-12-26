/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

/**
 *
 * @author DELL
 */
import dao.UserDao;
import java.io.File;
import javax.swing.*;
import model.*;

public class RegisterController {
    public static String chooseFile() {
        JFileChooser f = new JFileChooser();
        if (f.showOpenDialog(null) != JFileChooser.APPROVE_OPTION) return null;
        File file = f.getSelectedFile();
        if (file.length() > 5_000_000 || !file.getName().toLowerCase().matches(".*\\.(png|jpg|jpeg|pdf)")) {
            JOptionPane.showMessageDialog(null, "Use PNG, JPG or PDF, max 5 MB");
            return null;
        }
        return file.getAbsolutePath();
    }
    public static boolean register(User u) {
        String error = null;
        if (u.name().isBlank()) error = "Enter your name";
        else if (!u.email().matches("\\S+@\\S+\\.\\S+")) error = "Invalid email";
        else if (!u.phone().matches("9[78]\\d{8}")) error = "Invalid phone number";
        else if (u.idPath() == null || u.selfiePath() == null) error = "Upload both files";
        if (error == null) {
            try { Session.userId = new UserDao().save(u); return true; }
            catch (Exception e) { error = e.getMessage(); }
        }
        JOptionPane.showMessageDialog(null, error);
        return false;
    }
}
