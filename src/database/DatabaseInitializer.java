
package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.SQLException;

public class DatabaseInitializer {

    public static boolean initialize() {

        try {
            // Create database
            try (Connection connection = DriverManager.getConnection(
                    DatabaseConfig.getServerUrl(),
                    DatabaseConfig.getUsername(),
                    DatabaseConfig.getPassword());
                 Statement statement = connection.createStatement()) {

                statement.executeUpdate(
                        "CREATE DATABASE IF NOT EXISTS `"
                        + DatabaseConfig.getDatabase() + "`"
                );
            }

            // Create tables
            try (Connection connection = DriverManager.getConnection(
                    DatabaseConfig.getDatabaseUrl(),
                    DatabaseConfig.getUsername(),
                    DatabaseConfig.getPassword());
                 Statement statement = connection.createStatement()) {

                statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS users ("
                    + "user_id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "username VARCHAR(100) NOT NULL,"
                    + "email VARCHAR(150) NOT NULL UNIQUE,"
                    + "password VARCHAR(255) NOT NULL,"
                    + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)"
                );

                statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS accounts ("
                    + "account_id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "user_id INT NOT NULL,"
                    + "account_number VARCHAR(30) NOT NULL UNIQUE,"
                    + "account_type VARCHAR(50) NOT NULL,"
                    + "balance DECIMAL(15,2) DEFAULT 0.00,"
                    + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,"
                    + "FOREIGN KEY (user_id) REFERENCES users(user_id))"
                );

                statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS transactions ("
                    + "transaction_id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "account_id INT NOT NULL,"
                    + "transaction_type VARCHAR(50) NOT NULL,"
                    + "amount DECIMAL(15,2) NOT NULL,"
                    + "description VARCHAR(255),"
                    + "transaction_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,"
                    + "FOREIGN KEY (account_id) REFERENCES accounts(account_id))"
                );
            }

            System.out.println("Database initialized successfully.");
            return true;

        } catch (SQLException | ExceptionInInitializerError e) {
            System.out.println("Database initialization failed: "
                    + e.getMessage());
            return false;
        }
    }
}
