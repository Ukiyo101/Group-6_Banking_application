
package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class MySqlConnection implements DatabaseConnection {

    private final String database = "banking application";
    private final String username = "root";
    private final String password = "1535";

    @Override
    public Connection openConnection() {

        String url = "jdbc:mysql://localhost:3306/" + database;

        try {
            Connection connection = DriverManager.getConnection(
                    url, username, password
            );

            System.out.println("Database connection successful");

            return connection;

        } catch (SQLException e) {
            System.out.println("Database connection failed: "
                    + e.getMessage());
            return null;
        }
    }
}
