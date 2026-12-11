/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package database;

import java.sql.Connection;
import java.sql.*;

/**
 *
<<<<<<< HEAD
 */
public class MySqlConnection extends DatabaseConnection {
    
=======
 * @author DELL
 */
public class MySqlConnection implements DatabaseConnection {
    
    @Override
>>>>>>> 279c773a25c5ee0584a655202337802cf45e8c0a
    public Connection openConnection(){
        try{
            String database = "banking application";
            String username = "root";
<<<<<<< HEAD
            String password = "1535";
=======
            String password = "hello123";
>>>>>>> 279c773a25c5ee0584a655202337802cf45e8c0a
            Connection connection;
            connection = DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/"+database, username, password);
            if (connection == null){
                System.out.println("not connection");
            }else{
                System.out.println("connection successful");
                
            }
            return connection;
        }catch(Exception e){
            System.out.print(e);
        }
        return null;
    }
    
<<<<<<< HEAD
}
=======
}
>>>>>>> 279c773a25c5ee0584a655202337802cf45e8c0a
