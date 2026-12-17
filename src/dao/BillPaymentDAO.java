
package dao;

import database.MySqlConnection;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import model.BillPaymentData;

public class BillPaymentDao {

    private final MySqlConnection database = new MySqlConnection();

    public boolean makePayment(BillPaymentData payment) {

        if (payment == null
                || payment.getAccountId() <= 0
                || payment.getAmount() == null
                || payment.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }

        String checkBalance =
                "SELECT balance FROM accounts "
                + "WHERE account_id = ? FOR UPDATE";

        String updateBalance =
                "UPDATE accounts SET balance = balance - ? "
                + "WHERE account_id = ? AND balance >= ?";

        String insertPayment =
                "INSERT INTO bill_payments "
                + "(account_id, service_type, provider, consumer_number, "
                + "amount, payment_status) VALUES (?, ?, ?, ?, ?, ?)";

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

                    ps.setInt(1, payment.getAccountId());

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            connection.rollback();
                            return false;
                        }

                        balance = rs.getBigDecimal("balance");
                    }
                }

                if (balance == null
                        || balance.compareTo(payment.getAmount()) < 0) {
                    connection.rollback();
                    return false;
                }

                try (PreparedStatement ps =
                        connection.prepareStatement(updateBalance)) {

                    ps.setBigDecimal(1, payment.getAmount());
                    ps.setInt(2, payment.getAccountId());
                    ps.setBigDecimal(3, payment.getAmount());

                    if (ps.executeUpdate() != 1) {
                        connection.rollback();
                        return false;
                    }
                }

                try (PreparedStatement ps =
                        connection.prepareStatement(insertPayment)) {

                    ps.setInt(1, payment.getAccountId());
                    ps.setString(2, payment.getServiceType());
                    ps.setString(3, payment.getProvider());
                    ps.setString(4, payment.getConsumerNumber());
                    ps.setBigDecimal(5, payment.getAmount());
                    ps.setString(6, "SUCCESS");

                    ps.executeUpdate();
                }

                try (PreparedStatement ps =
                        connection.prepareStatement(insertTransaction)) {

                    ps.setInt(1, payment.getAccountId());
                    ps.setString(2, "BILL_PAYMENT");
                    ps.setBigDecimal(3, payment.getAmount());
                    ps.setString(4,
                            payment.getServiceType() + " payment - "
                            + payment.getProvider());

                    ps.executeUpdate();
                }

                connection.commit();
                payment.setPaymentStatus("SUCCESS");
                return true;

            } catch (SQLException e) {
                connection.rollback();
                System.err.println("Payment error: " + e.getMessage());
                return false;

            } finally {
                connection.setAutoCommit(true);
            }

        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            return false;
        }
    }

    public BigDecimal getAccountBalance(int accountId) {

        String sql = "SELECT balance FROM accounts WHERE account_id = ?";

        try (Connection connection = database.openConnection()) {

            if (connection == null) {
                return null;
            }

            try (PreparedStatement ps = connection.prepareStatement(sql)) {

                ps.setInt(1, accountId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {
                        return rs.getBigDecimal("balance");
                    }
                }
            }

        } catch (SQLException e) {
            System.err.println("Balance error: " + e.getMessage());
        }

        return null;
    }
}
