/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;
import database.Db;
import model.Session;

public class TransactionDao {
    public void pay(String merchant, String category, double amount) throws java.sql.SQLException {
        Db.update("INSERT INTO transactions(user_id,merchant,category,amount) VALUES(?,?,?,?)",
            Session.userId, merchant, category, amount);
        if (amount >= 50000)   // simple fraud rule
            Db.update("INSERT INTO alerts(user_id,merchant,amount) VALUES(?,?,?)",
                Session.userId, merchant, amount);
    }
}