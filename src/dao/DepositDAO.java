
package dao;

import database.MySqlConnection;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import model.DepositData;

public class DepositDao {

    private final MySqlConnection database = new MySqlConnection();

    public boolean createDeposit(DepositData deposit) {

        if (deposit == null
                || deposit.getAccountId() <= 0
                || deposit.getAmount() == null
                || deposit.getAmount().compareTo(BigDecimal.ZERO) <= 0
                || deposit.getInterestRate() == null
                || deposit.getInterestRate().compareTo(BigDecimal.ZERO) < 0
                || deposit.getTenureMonths() <= 0
                || deposit.getMaturityAmount() == null
                || deposit.getMaturityAmount().compareTo(BigDecimal.ZERO) <= 0
                || deposit.getMaturityDate() == null
                || deposit.getDepositNumber() == null
                || deposit.getDepositNumber().trim().isEmpty()
                || deposit.getDepositType() == null) {
            return false;
        }

        String checkBalance =
                "SELECT balance FROM accounts "
                + "WHERE account_id = ? FOR UPDATE";

        String updateBalance =
                "UPDATE accounts SET balance = balance - ? "
                + "WHERE account_id = ? AND balance >= ?";

        String insertDeposit =
                "INSERT INTO deposits "
                + "(account_id, deposit_number, deposit_type, amount, "
                + "interest_rate, tenure_months, maturity_amount, "
                + "status, maturity_date) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        String insertTransaction =
                "INSERT INTO transactions "
                + "(account_id, transaction_type, amount, description) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection connection = database.openConnection()) {

            if (connection == null) {
                return false;
            }

            connection.setAutoCommit(false);

            try {

                BigDecimal balance;

                try (PreparedStatement ps =
                        connection.prepareStatement(checkBalance)) {

                    ps.setInt(1, deposit.getAccountId());

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            connection.rollback();
                            return false;
                        }

                        balance = rs.getBigDecimal("balance");
                    }
                }

                if (balance == null
                        || balance.compareTo(deposit.getAmount()) < 0) {

                    connection.rollback();
                    return false;
                }

                try (PreparedStatement ps =
                        connection.prepareStatement(updateBalance)) {

                    ps.setBigDecimal(1, deposit.getAmount());
                    ps.setInt(2, deposit.getAccountId());
                    ps.setBigDecimal(3, deposit.getAmount());

                    if (ps.executeUpdate() != 1) {
                        connection.rollback();
                        return false;
                    }
                }

                try (PreparedStatement ps =
                        connection.prepareStatement(insertDeposit)) {

                    ps.setInt(1, deposit.getAccountId());
                    ps.setString(2, deposit.getDepositNumber());
                    ps.setString(3, deposit.getDepositType());
                    ps.setBigDecimal(4, deposit.getAmount());
                    ps.setBigDecimal(5, deposit.getInterestRate());
                    ps.setInt(6, deposit.getTenureMonths());
                    ps.setBigDecimal(7, deposit.getMaturityAmount());
                    ps.setString(8, "ACTIVE");

                    ps.setDate(
                            9,
                            java.sql.Date.valueOf(deposit.getMaturityDate())
                    );

                    ps.executeUpdate();
                }

                try (PreparedStatement ps =
                        connection.prepareStatement(insertTransaction)) {

                    ps.setInt(1, deposit.getAccountId());
                    ps.setString(2, "DEPOSIT");
                    ps.setBigDecimal(3, deposit.getAmount());
                    ps.setString(
                            4,
                            deposit.getDepositType() + " deposit created"
                    );

                    ps.executeUpdate();
                }

                connection.commit();
                return true;

            } catch (SQLException e) {

                connection.rollback();

                System.err.println(
                        "Deposit transaction error: " + e.getMessage()
                );

                return false;
            }

        } catch (SQLException e) {

            System.err.println(
                    "Deposit database error: " + e.getMessage()
            );

            return false;
        }
    }

    public BigDecimal getAccountBalance(int accountId) {

        if (accountId <= 0) {
            return null;
        }

        String sql =
                "SELECT balance FROM accounts WHERE account_id = ?";

        try (Connection connection = database.openConnection()) {

            if (connection == null) {
                return null;
            }

            try (PreparedStatement ps =
                    connection.prepareStatement(sql)) {

                ps.setInt(1, accountId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {
                        return rs.getBigDecimal("balance");
                    }
                }
            }

        } catch (SQLException e) {

            System.err.println(
                    "Balance retrieval error: " + e.getMessage()
            );
        }

        return null;
    }
}
