
package database;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitializer {

    public static void initializeDatabase() {

        String[] queries = {

            // Users table
            "CREATE TABLE IF NOT EXISTS users ("
            + "user_id INT AUTO_INCREMENT PRIMARY KEY,"
            + "username VARCHAR(100) NOT NULL,"
            + "email VARCHAR(150) NOT NULL UNIQUE,"
            + "password VARCHAR(255) NOT NULL"
            + ") ENGINE=InnoDB",

            // Accounts table
            "CREATE TABLE IF NOT EXISTS accounts ("
            + "account_id INT AUTO_INCREMENT PRIMARY KEY,"
            + "user_id INT NOT NULL,"
            + "account_number VARCHAR(30) NOT NULL UNIQUE,"
            + "account_type VARCHAR(50) NOT NULL,"
            + "balance DECIMAL(15,2) NOT NULL DEFAULT 0.00,"
            + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,"
            + "FOREIGN KEY (user_id) REFERENCES users(user_id)"
            + ") ENGINE=InnoDB",

            // Transactions table
            "CREATE TABLE IF NOT EXISTS transactions ("
            + "transaction_id INT AUTO_INCREMENT PRIMARY KEY,"
            + "account_id INT NOT NULL,"
            + "transaction_type VARCHAR(50) NOT NULL,"
            + "amount DECIMAL(15,2) NOT NULL,"
            + "description VARCHAR(255),"
            + "transaction_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,"
            + "FOREIGN KEY (account_id) REFERENCES accounts(account_id)"
            + ") ENGINE=InnoDB",

            // Bill payments table
            "CREATE TABLE IF NOT EXISTS bill_payments ("
            + "payment_id INT AUTO_INCREMENT PRIMARY KEY,"
            + "account_id INT NOT NULL,"
            + "service_type VARCHAR(50) NOT NULL,"
            + "provider VARCHAR(100) NOT NULL,"
            + "consumer_number VARCHAR(50) NOT NULL,"
            + "amount DECIMAL(15,2) NOT NULL,"
            + "payment_status VARCHAR(30) NOT NULL DEFAULT 'SUCCESS',"
            + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,"
            + "FOREIGN KEY (account_id) REFERENCES accounts(account_id)"
            + ") ENGINE=InnoDB",

            // Deposits table
            "CREATE TABLE IF NOT EXISTS deposits ("
            + "deposit_id INT AUTO_INCREMENT PRIMARY KEY,"
            + "account_id INT NOT NULL,"
            + "deposit_number VARCHAR(40) NOT NULL UNIQUE,"
            + "deposit_type VARCHAR(30) NOT NULL,"
            + "amount DECIMAL(15,2) NOT NULL,"
            + "interest_rate DECIMAL(5,2) NOT NULL,"
            + "tenure_months INT NOT NULL,"
            + "maturity_amount DECIMAL(15,2) NOT NULL,"
            + "status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',"
            + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,"
            + "maturity_date DATE NOT NULL,"
            + "FOREIGN KEY (account_id) REFERENCES accounts(account_id)"
            + ") ENGINE=InnoDB",

            // Password reset codes table
            "CREATE TABLE IF NOT EXISTS password_reset_codes ("
            + "reset_id INT AUTO_INCREMENT PRIMARY KEY,"
            + "email VARCHAR(150) NOT NULL,"
            + "code_hash VARCHAR(255) NOT NULL,"
            + "expires_at DATETIME NOT NULL,"
            + "attempts INT NOT NULL DEFAULT 0,"
            + "is_used BOOLEAN NOT NULL DEFAULT FALSE,"
            + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
            + ") ENGINE=InnoDB"
        };

        MySqlConnection database = new MySqlConnection();

        try (Connection connection = database.openConnection()) {

            if (connection == null) {
                System.err.println("Database initialization failed.");
                return;
            }

            try (Statement statement = connection.createStatement()) {

                for (String query : queries) {
                    statement.executeUpdate(query);
                }

                System.out.println(
                        "All banking database tables initialized successfully."
                );
            }

        } catch (SQLException e) {
            System.err.println(
                    "Database initialization error: " + e.getMessage()
            );
        }
    }
}
