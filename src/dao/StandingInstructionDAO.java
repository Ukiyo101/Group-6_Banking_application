package dao;

import database.DatabaseConnection;
import database.MySqlConnection;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import model.StandingInstruction;

/** All SQL for the standing_instructions table. Every query is limited to one user's rows. */
public class StandingInstructionDAO {

    private final DatabaseConnection db = new MySqlConnection();

    private Connection connect() throws SQLException {
        Connection con = db.openConnection();
        if (con == null) {
            throw new SQLException("Could not connect to the database. Check MySqlConnection.java and that MySQL is running.");
        }
        return con;
    }

    /** Saves a new instruction. New instructions are ON. */
    public void save(StandingInstruction instruction) throws SQLException {
        String sql = "INSERT INTO standing_instructions (user_id, payee, amount, frequency, "
                + "start_date, end_date, is_active) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = connect();
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, instruction.getUserId());
            ps.setString(2, instruction.getPayee());
            ps.setBigDecimal(3, instruction.getAmount());
            ps.setString(4, instruction.getFrequency());
            ps.setDate(5, Date.valueOf(instruction.getStartDate()));
            if (instruction.getEndDate() == null) {
                ps.setNull(6, Types.DATE);
            } else {
                ps.setDate(6, Date.valueOf(instruction.getEndDate()));
            }
            ps.setBoolean(7, instruction.isActive());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    instruction.setInstructionId(keys.getInt(1));
                }
            }
        }
    }

    /** This user's instructions (ON and OFF), oldest first. */
    public List<StandingInstruction> findByUser(int userId) throws SQLException {
        String sql = "SELECT * FROM standing_instructions WHERE user_id = ? ORDER BY instruction_id";
        List<StandingInstruction> list = new ArrayList<>();
        try (Connection con = connect();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(read(rs));
                }
            }
        }
        return list;
    }

    /** Turns one instruction ON or OFF. The user id stops anyone changing another user's row. */
    public void setActive(int instructionId, int userId, boolean active) throws SQLException {
        String sql = "UPDATE standing_instructions SET is_active = ? WHERE instruction_id = ? AND user_id = ?";
        try (Connection con = connect();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBoolean(1, active);
            ps.setInt(2, instructionId);
            ps.setInt(3, userId);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("The instruction was not found.");
            }
        }
    }

    private StandingInstruction read(ResultSet rs) throws SQLException {
        StandingInstruction instruction = new StandingInstruction();
        instruction.setInstructionId(rs.getInt("instruction_id"));
        instruction.setUserId(rs.getInt("user_id"));
        instruction.setPayee(rs.getString("payee"));
        instruction.setAmount(rs.getBigDecimal("amount"));
        instruction.setFrequency(rs.getString("frequency"));
        instruction.setStartDate(rs.getDate("start_date").toLocalDate());
        Date end = rs.getDate("end_date");
        if (end != null) {
            instruction.setEndDate(end.toLocalDate());
        }
        instruction.setActive(rs.getBoolean("is_active"));
        instruction.setCreatedDate(rs.getTimestamp("created_date").toLocalDateTime());
        return instruction;
    }
}
