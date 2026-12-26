/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view;

import java.awt.*;
import javax.swing.*;

public class MainFrame extends JFrame {
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final JPanel sidebar = new JPanel(new GridLayout(0, 1, 0, 5));
    private final JPanel left = new JPanel(new BorderLayout());

    public MainFrame() {
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1280, 800);
        left.add(sidebar, BorderLayout.NORTH);
        add(left, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);
    }

    public void addScreen(String name, JPanel panel) {
        content.add(panel, name);
    }

    public void addMenu(String name, JPanel panel) {
        addScreen(name, panel);
        JButton b = new JButton(name);
        b.addActionListener(e -> showScreen(name));
        sidebar.add(b);
    }

    public void showScreen(String name) {
        left.setVisible(!name.equals("Register"));
        cards.show(content, name);
    }
}