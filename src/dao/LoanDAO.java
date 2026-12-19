package dao;

import database.DatabaseConnection;
import database.MySqlConnection;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import model.Loan;

/** All SQL for the loans table. */
public class LoanDAO {

    private final DatabaseConnection db = new MySqlConnection();

    private Connection connect() throws SQLException {
        Connection con = db.openConnection();
        if (con == null) {
            throw new SQLException("Could not connect to the database. Check MySqlConnection.java and that MySQL is running.");
        }
        return con;
    }

    /** Saves a new application. The status is PENDING; it is never approved here. */
    public void save(Loan loan) throws SQLException {
        String sql = "INSERT INTO loans (user_id, loan_type, purpose, amount, tenure_months, "
                + "interest_rate, emi, total_payable, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'PENDING')";
        try (Connection con = connect();
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, loan.getUserId());
            ps.setString(2, loan.getLoanType());
            ps.setString(3, loan.getPurpose());
            ps.setBigDecimal(4, loan.getAmount());
            ps.setInt(5, loan.getTenureMonths());
            ps.setBigDecimal(6, loan.getInterestRate());
            ps.setBigDecimal(7, loan.getEmi());
            ps.setBigDecimal(8, loan.getTotalPayable());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    loan.setLoanId(keys.getInt(1));
                }
            }
        }
    }

    /** Loans of this user that are approved and being repaid (not pending applications). */
    public List<Loan> findActiveByUser(int userId) throws SQLException {
        String sql = "SELECT * FROM loans WHERE user_id = ? AND status = 'ACTIVE' "
                + "ORDER BY approved_date, loan_id";
        List<Loan> loans = new ArrayList<>();
        try (Connection con = connect();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    loans.add(readLoan(rs));
                }
            }
        }
        return loans;
    }

    /** Total of this user's PENDING and ACTIVE loans. This is what counts against the loan limit. */
    public BigDecimal sumLimitUsed(int userId) throws SQLException {
        String sql = "SELECT COALESCE(SUM(amount), 0) FROM loans WHERE user_id = ? "
                + "AND status IN ('PENDING', 'ACTIVE')";
        try (Connection con = connect();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getBigDecimal(1);
            }
        }
    }

    private Loan readLoan(ResultSet rs) throws SQLException {
        Loan loan = new Loan();
        loan.setLoanId(rs.getInt("loan_id"));
        loan.setUserId(rs.getInt("user_id"));
        loan.setLoanType(rs.getString("loan_type"));
        loan.setPurpose(rs.getString("purpose"));
        loan.setAmount(rs.getBigDecimal("amount"));
        loan.setTenureMonths(rs.getInt("tenure_months"));
        loan.setInterestRate(rs.getBigDecimal("interest_rate"));
        loan.setEmi(rs.getBigDecimal("emi"));
        loan.setTotalPayable(rs.getBigDecimal("total_payable"));
        loan.setStatus(rs.getString("status"));
        loan.setInstallmentsPaid(rs.getInt("installments_paid"));
        Timestamp applied = rs.getTimestamp("applied_date");
        if (applied != null) {
            loan.setAppliedDate(applied.toLocalDateTime());
        }
        Date approved = rs.getDate("approved_date");
        if (approved != null) {
            loan.setApprovedDate(approved.toLocalDate());
        }
        return loan;
    }
}
