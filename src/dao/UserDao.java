
package dao;

import database.MySqlConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import model.UserData;
import util.PasswordUtil;

public class UserDao {

    private final MySqlConnection database = new MySqlConnection();

    public boolean registerUser(UserData user) {

        String sql = "INSERT INTO users (username, email, password) "
                   + "VALUES (?, ?, ?)";

        String hashedPassword =
                PasswordUtil.hashPassword(user.getPassword());

        try (Connection connection = database.openConnection()) {

            if (connection == null) {
                return false;
            }

            try (PreparedStatement statement =
                    connection.prepareStatement(sql)) {

                statement.setString(1, user.getUsername());
                statement.setString(2, user.getEmail());
                statement.setString(3, hashedPassword);

                return statement.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Registration error: " + e.getMessage());
            return false;
        }
    }

    public UserData loginUser(String email, String password) {

        String sql = "SELECT user_id, username, email, password "
                   + "FROM users WHERE email = ?";

        try (Connection connection = database.openConnection()) {

            if (connection == null) {
                return null;
            }

            try (PreparedStatement statement =
                    connection.prepareStatement(sql)) {

                statement.setString(1, email);

                try (ResultSet result = statement.executeQuery()) {

                    if (result.next()) {

                        String storedPassword =
                                result.getString("password");

                        if (PasswordUtil.verifyPassword(
                                password, storedPassword)) {

                            return new UserData(
                                    result.getInt("user_id"),
                                    result.getString("username"),
                                    result.getString("email")
                            );
                        }
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Login error: " + e.getMessage());
        }

        return null;
    }
}
