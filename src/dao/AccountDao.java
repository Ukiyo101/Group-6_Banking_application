
package dao;

import database.MySqlConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.math.BigDecimal;
import java.security.SecureRandom;
import model.AccountData;

public class AccountDao {

    private final MySqlConnection database = new MySqlConnection();
    private final SecureRandom random = new SecureRandom();

    private String generateAccountNumber() {
        StringBuilder number = new StringBuilder("10");

        for (int i = 0; i < 10; i++) {
            number.append(random.nextInt(10));
        }

        return number.toString();
    }

    public boolean createAccount(int userId, String accountType) {

        String sql = "INSERT INTO accounts "
                + "(user_id, account_number, account_type, balance) "
                + "VALUES (?, ?, ?, ?)";

        for (int attempt = 0; attempt < 3; attempt++) {

            String accountNumber = generateAccountNumber();

            try (Connection connection = database.openConnection()) {

                if (connection == null) {
                    return false;
                }

                try (PreparedStatement statement =
                        connection.prepareStatement(sql)) {

                    statement.setInt(1, userId);
                    statement.setString(2, accountNumber);
                    statement.setString(3, accountType);
                    statement.setBigDecimal(4, BigDecimal.ZERO);

                    return statement.executeUpdate() > 0;
                }

            } catch (SQLException e) {

                if (e.getErrorCode() == 1062) {
                    continue;
                }

                System.out.println("Account creation error: "
                        + e.getMessage());
                return false;
            }
        }

        return false;
    }
}
