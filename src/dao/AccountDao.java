
package dao;

import database.MySqlConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.math.BigDecimal;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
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

    public AccountData getAccount(int userId) {

        String sql = "SELECT account_id, user_id, account_number, "
                + "account_type, balance FROM accounts "
                + "WHERE user_id = ? LIMIT 1";

        try (Connection connection = database.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    AccountData account = new AccountData(
                            result.getInt("user_id"),
                            result.getString("account_number"),
                            result.getString("account_type"),
                            result.getBigDecimal("balance")
                    );

                    return account;
                }
            }

        } catch (SQLException e) {
            System.out.println("Get account error: " + e.getMessage());
        }

        return null;
    }

    public List<Object[]> getTransactionHistory(int userId) {

        List<Object[]> transactions = new ArrayList<>();

        String sql = "SELECT t.transaction_type, t.amount, "
                + "t.description, t.transaction_date "
                + "FROM transactions t "
                + "INNER JOIN accounts a "
                + "ON t.account_id = a.account_id "
                + "WHERE a.user_id = ? "
                + "ORDER BY t.transaction_date DESC";

        try (Connection connection = database.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    transactions.add(new Object[]{
                        result.getString("transaction_type"),
                        result.getBigDecimal("amount"),
                        result.getString("description"),
                        result.getTimestamp("transaction_date")
                    });
                }
            }

        } catch (SQLException e) {
            System.out.println("Transaction history error: "
                    + e.getMessage());
        }

        return transactions;
    }
}
