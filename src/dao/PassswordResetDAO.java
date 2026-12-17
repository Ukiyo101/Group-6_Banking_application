
package dao;

import controller.PasswordUtil;
import database.MySqlConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;

public class PasswordResetDao {

    private final MySqlConnection database = new MySqlConnection();

    // Save a hashed verification code. Valid for 5 minutes.
    public boolean saveVerificationCode(String email, String code) {

        if (email == null || code == null
                || email.trim().isEmpty() || code.trim().isEmpty()) {
            return false;
        }

        String expireOldCodes =
                "UPDATE password_reset_codes SET is_used = TRUE "
                + "WHERE email = ? AND is_used = FALSE";

        String insertCode =
                "INSERT INTO password_reset_codes "
                + "(email, code_hash, expires_at, attempts, is_used) "
                + "VALUES (?, ?, ?, 0, FALSE)";

        try (Connection connection = database.openConnection()) {

            if (connection == null) {
                return false;
            }

            connection.setAutoCommit(false);

            try {
                try (PreparedStatement ps =
                        connection.prepareStatement(expireOldCodes)) {

                    ps.setString(1, email);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps =
                        connection.prepareStatement(insertCode)) {

                    ps.setString(1, email);
                    ps.setString(2, PasswordUtil.hashPassword(code));
                    ps.setTimestamp(3, Timestamp.valueOf(
                            LocalDateTime.now().plusMinutes(5)));

                    ps.executeUpdate();
                }

                connection.commit();
                return true;

            } catch (SQLException e) {
                connection.rollback();
                System.err.println("Save code error: " + e.getMessage());
                return false;

            } finally {
                connection.setAutoCommit(true);
            }

        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            return false;
        }
    }

    // Verify the most recent unused code.
    public boolean verifyCode(String email, String code) {

        if (email == null || code == null) {
            return false;
        }

        String selectCode =
                "SELECT reset_id, code_hash FROM password_reset_codes "
                + "WHERE email = ? AND is_used = FALSE "
                + "AND expires_at > CURRENT_TIMESTAMP "
                + "AND attempts < 5 "
                + "ORDER BY reset_id DESC LIMIT 1";

        String increaseAttempts =
                "UPDATE password_reset_codes "
                + "SET attempts = attempts + 1 WHERE reset_id = ?";

        try (Connection connection = database.openConnection()) {

            if (connection == null) {
                return false;
            }

            int resetId;
            String savedHash;

            try (PreparedStatement ps =
                    connection.prepareStatement(selectCode)) {

                ps.setString(1, email);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        return false;
                    }

                    resetId = rs.getInt("reset_id");
                    savedHash = rs.getString("code_hash");
                }
            }

            boolean valid = PasswordUtil.verifyPassword(code, savedHash);

            try (PreparedStatement ps =
                    connection.prepareStatement(increaseAttempts)) {

                ps.setInt(1, resetId);
                ps.executeUpdate();
            }

            return valid;

        } catch (SQLException e) {
            System.err.println("Code verification error: "
                    + e.getMessage());
            return false;
        }
    }

    // Reset password and consume the verification code.
    public boolean resetPassword(String email, String code,
            String newPassword) {

        if (email == null || code == null || newPassword == null
                || newPassword.length() < 8) {
            return false;
        }

        String selectCode =
                "SELECT reset_id, code_hash FROM password_reset_codes "
                + "WHERE email = ? AND is_used = FALSE "
                + "AND expires_at > CURRENT_TIMESTAMP "
                + "AND attempts < 5 "
                + "ORDER BY reset_id DESC LIMIT 1 FOR UPDATE";

        String updatePassword =
                "UPDATE users SET password = ? WHERE email = ?";

        String consumeCode =
                "UPDATE password_reset_codes SET is_used = TRUE "
                + "WHERE reset_id = ?";

        try (Connection connection = database.openConnection()) {

            if (connection == null) {
                return false;
            }

            connection.setAutoCommit(false);

            try {
                int resetId;
                String savedHash;

                try (PreparedStatement ps =
                        connection.prepareStatement(selectCode)) {

                    ps.setString(1, email);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            connection.rollback();
                            return false;
                        }

                        resetId = rs.getInt("reset_id");
                        savedHash = rs.getString("code_hash");
                    }
                }

                boolean valid = PasswordUtil.verifyPassword(
                        code, savedHash);

                if (!valid) {
                    try (PreparedStatement ps =
                            connection.prepareStatement(
                                    "UPDATE password_reset_codes "
                                    + "SET attempts = attempts + 1 "
                                    + "WHERE reset_id = ?")) {

                        ps.setInt(1, resetId);
                        ps.executeUpdate();
                    }

                    connection.commit();
                    return false;
                }

                try (PreparedStatement ps =
                        connection.prepareStatement(updatePassword)) {

                    ps.setString(1,
                            PasswordUtil.hashPassword(newPassword));
                    ps.setString(2, email);

                    if (ps.executeUpdate() != 1) {
                        connection.rollback();
                        return false;
                    }
                }

                try (PreparedStatement ps =
                        connection.prepareStatement(consumeCode)) {

                    ps.setInt(1, resetId);
                    ps.executeUpdate();
                }

                connection.commit();
                return true;

            } catch (SQLException e) {
                connection.rollback();
                System.err.println("Password reset error: "
                        + e.getMessage());
                return false;

            } finally {
                connection.setAutoCommit(true);
            }

        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            return false;
        }
    }
}
