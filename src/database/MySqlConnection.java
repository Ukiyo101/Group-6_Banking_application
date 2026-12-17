
package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class MySqlConnection implements DatabaseConnection {

    @Override
    public Connection openConnection() {

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            Connection connection = DriverManager.getConnection(
                    DatabaseConfig.getDatabaseUrl(),
                    DatabaseConfig.getUsername(),
                    DatabaseConfig.getPassword()
            );

            System.out.println("Database connected successfully.");

            return connection;

        } catch (ClassNotFoundException | SQLException e) {
            System.err.println("Database connection failed: "
                    + e.getMessage());
            return null;
        }
    }
}
