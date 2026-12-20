package dao;

import database.DatabaseConnection;
import database.MySqlConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.Transaction;

/** All SQL for the transactions table. Every query is limited to one user's rows. */
public class TransactionDAO {

    /** Most rows one date-range query returns, so a huge history cannot freeze the page. */
    public static final int MAX_ROWS = 500;

    private static final String NEWEST_FIRST = " ORDER BY transaction_date DESC, transaction_id DESC";

    private final DatabaseConnection db = new MySqlConnection();

    private Connection connect() throws SQLException {
        Connection con = db.openConnection();
        if (con == null) {
            throw new SQLException("Could not connect to the database. Check MySqlConnection.java and that MySQL is running.");
        }
        return con;
    }

    /** The newest transactions of this user, newest first. */
    public List<Transaction> findLatest(int userId, int limit) throws SQLException {
        String sql = "SELECT * FROM transactions WHERE user_id = ?" + NEWEST_FIRST + " LIMIT ?";
        try (Connection con = connect();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, limit);
            return readAll(ps);
        }
    }

    /** Transactions of this user from the start of {@code from} to the end of {@code to}, newest first. */
    public List<Transaction> findBetween(int userId, LocalDate from, LocalDate to) throws SQLException {
        String sql = "SELECT * FROM transactions WHERE user_id = ? AND transaction_date >= ? "
                + "AND transaction_date < ?" + NEWEST_FIRST + " LIMIT ?";
        try (Connection con = connect();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setTimestamp(2, Timestamp.valueOf(from.atStartOfDay()));
            ps.setTimestamp(3, Timestamp.valueOf(to.plusDays(1).atStartOfDay()));   // end date is included
            ps.setInt(4, MAX_ROWS);
            return readAll(ps);
        }
    }

    private List<Transaction> readAll(PreparedStatement ps) throws SQLException {
        List<Transaction> list = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Transaction t = new Transaction();
                t.setTransactionId(rs.getLong("transaction_id"));
                t.setUserId(rs.getInt("user_id"));
                t.setTransactionDate(rs.getTimestamp("transaction_date").toLocalDateTime());
                t.setDescription(rs.getString("description"));
                t.setReferenceNo(rs.getString("reference_no"));
                t.setTransactionType(rs.getString("transaction_type"));
                t.setAmount(rs.getBigDecimal("amount"));
                t.setFee(rs.getBigDecimal("fee"));
                t.setStatus(rs.getString("status"));
                t.setBalanceAfter(rs.getBigDecimal("balance_after"));
                list.add(t);
            }
        }
        return list;
    }
}
