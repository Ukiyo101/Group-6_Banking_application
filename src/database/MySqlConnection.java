/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package database;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 *
 * @author Sneha
 */
public class MySqlConnection implements DatabaseConnection {

    @Override
    public Connection openConnection() {

        try {
            String database = "banking_application";
            String username = "root";
            String password = "Sneyash3000$";

            Connection connection = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/" + database,
                username,
                password
            );

            System.out.println("Connection successful");

            return connection;

        } catch (SQLException e) {
            System.out.println("Database connection failed: " + e.getMessage());
            return null;
        }
    }
}
