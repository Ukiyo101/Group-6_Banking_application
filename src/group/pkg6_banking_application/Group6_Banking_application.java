z/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package group.pkg6_banking_application;

import database.MySqlConnection;

/**
 *
 * @author DELL
 */
public class Group6_Banking_application {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        // TODO code application logic here
        MySqlConnection mysql = new MySqlConnection();
        mysql.openConnection();
    }
    
}
