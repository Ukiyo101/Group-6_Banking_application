/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package database;

import java.sql.Connection;
import java.sql.*;

/**
 *
 * @author DELL
 */
public class MySqlConnection implements DatabaseConnection {
    
    @Override
    public Connection openConnection(){
        try{
            String database = "banking application";
            String username = "root";
            String password = "Orekihyouk@#123";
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
    
}
