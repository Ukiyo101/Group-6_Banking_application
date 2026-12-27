
package dao;

import database.MySqlConnection;
import model.TransactionPinData;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.security.SecureRandom;
import java.security.MessageDigest;
import java.security.spec.KeySpec;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import java.util.Base64;

public class TransactionPinDao {

    private final MySqlConnection database;

    private static final int ITERATIONS = 210000;
    private static final int KEY_LENGTH = 256;

    public TransactionPinDao() {
        database = new MySqlConnection();
    }

    public boolean createTable() {

        String sql = "CREATE TABLE IF NOT EXISTS transaction_pin_settings ("
                + "account_id INT PRIMARY KEY, "
                + "pin_hash VARCHAR(255) NOT NULL, "
                + "pin_salt VARCHAR(100) NOT NULL, "
                + "pin_limit INT NOT NULL DEFAULT 10000, "
                + "qr_pin_required BOOLEAN NOT NULL DEFAULT TRUE, "
                + "biometric_enabled BOOLEAN NOT NULL DEFAULT FALSE, "
                + "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP "
                + "ON UPDATE CURRENT_TIMESTAMP"
                + ")";

        try (Connection con = database.openConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.executeUpdate();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private String generateSalt() {

        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);

        return Base64.getEncoder().encodeToString(salt);
    }

    private String hashPin(String pin, String salt) throws Exception {

        byte[] saltBytes = Base64.getDecoder().decode(salt);

        PBEKeySpec spec = new PBEKeySpec(
                pin.toCharArray(),
                saltBytes,
                ITERATIONS,
                KEY_LENGTH
        );

        try {
            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(
                            "PBKDF2WithHmacSHA256"
                    );

            byte[] hash = factory.generateSecret(spec).getEncoded();

            return Base64.getEncoder().encodeToString(hash);

        } finally {
            spec.clearPassword();
        }
    }

    public boolean savePin(TransactionPinData data) {

        if (data == null || !data.isValid()) {
            return false;
        }

        String sql = "INSERT INTO transaction_pin_settings "
                + "(account_id, pin_hash, pin_salt, pin_limit, "
                + "qr_pin_required, biometric_enabled) "
                + "VALUES (?, ?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE "
                + "pin_hash = VALUES(pin_hash), "
                + "pin_salt = VALUES(pin_salt), "
                + "pin_limit = VALUES(pin_limit), "
                + "qr_pin_required = VALUES(qr_pin_required), "
                + "biometric_enabled = VALUES(biometric_enabled)";

        try {

            String salt = generateSalt();
            String hash = hashPin(data.getNewPin(), salt);

            try (Connection con = database.openConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, data.getAccountId());
                ps.setString(2, hash);
                ps.setString(3, salt);
                ps.setInt(4, data.getPinLimit());
                ps.setBoolean(5, data.isQrPinRequired());
                ps.setBoolean(6, data.isBiometricEnabled());

                return ps.executeUpdate() > 0;
            }

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean hasPin(int accountId) {

        String sql = "SELECT account_id "
                + "FROM transaction_pin_settings "
                + "WHERE account_id = ?";

        try (Connection con = database.openConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, accountId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean verifyPin(int accountId, String enteredPin) {

        if (accountId <= 0 || enteredPin == null
                || !enteredPin.matches("\\d{4}")) {
            return false;
        }

        String sql = "SELECT pin_hash, pin_salt "
                + "FROM transaction_pin_settings "
                + "WHERE account_id = ?";

        try (Connection con = database.openConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, accountId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    String storedHash = rs.getString("pin_hash");
                    String salt = rs.getString("pin_salt");

                    String enteredHash = hashPin(enteredPin, salt);

                    byte[] storedBytes =
                            Base64.getDecoder().decode(storedHash);

                    byte[] enteredBytes =
                            Base64.getDecoder().decode(enteredHash);

                    return MessageDigest.isEqual(
                            storedBytes,
                            enteredBytes
                    );
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean updateSettings(
            int accountId,
            int pinLimit,
            boolean qrPinRequired,
            boolean biometricEnabled) {

        if (accountId <= 0
                || pinLimit < 1000
                || pinLimit > 100000) {
            return false;
        }

        String sql = "UPDATE transaction_pin_settings "
                + "SET pin_limit = ?, "
                + "qr_pin_required = ?, "
                + "biometric_enabled = ? "
                + "WHERE account_id = ?";

        try (Connection con = database.openConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, pinLimit);
            ps.setBoolean(2, qrPinRequired);
            ps.setBoolean(3, biometricEnabled);
            ps.setInt(4, accountId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public int getPinLimit(int accountId) {

        String sql = "SELECT pin_limit "
                + "FROM transaction_pin_settings "
                + "WHERE account_id = ?";

        try (Connection con = database.openConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, accountId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt("pin_limit");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 10000;
    }

    public boolean isQrPinRequired(int accountId) {

        return getBooleanSetting(accountId, "qr_pin_required");
    }

    public boolean isBiometricEnabled(int accountId) {

        return getBooleanSetting(accountId, "biometric_enabled");
    }

    private boolean getBooleanSetting(int accountId, String column) {

        if (accountId <= 0) {
            return false;
        }

        if (!column.equals("qr_pin_required")
                && !column.equals("biometric_enabled")) {
            return false;
        }

        String sql = "SELECT " + column
                + " FROM transaction_pin_settings "
                + "WHERE account_id = ?";

        try (Connection con = database.openConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, accountId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getBoolean(column);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }
}
