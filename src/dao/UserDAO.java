package dao;

import database.DatabaseConnection;
import database.MySqlConnection;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import model.PasswordUtil;
import model.UserData;

/** All SQL for the users table. */
public class UserDAO {

    private final DatabaseConnection db = new MySqlConnection();

    /** Opens a connection using your MySqlConnection class. */
    private Connection connect() throws SQLException {
        Connection con = db.openConnection();
        if (con == null) {
            throw new SQLException("Could not connect to the database. Check MySqlConnection.java and that MySQL is running.");
        }
        return con;
    }

    public void registerUser(UserData user) throws SQLException {
        String sql = "INSERT INTO users (full_name, email, password_hash, phone_number, address, "
                + "date_of_birth, id_type, id_number) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = connect();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, user.getFullName());

            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPasswordHash());
            ps.setString(4, user.getPhoneNumber());
            ps.setString(5, user.getAddress());
            ps.setDate(6, Date.valueOf(user.getDateOfBirth()));
            ps.setString(7, user.getIdType());
            ps.setString(8, user.getIdNumber());
            ps.executeUpdate();
        }
    }

    public boolean emailExists(String email) throws SQLException {
        return findByEmail(email) != null;
    }

    /** Returns the user with this email, or null if there is none. */
    public UserData findByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM users WHERE email = ?";
        try (Connection con = connect();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                UserData user = new UserData(rs.getString("full_name"), rs.getString("email"),
                        rs.getString("phone_number"), rs.getString("address"),
                        rs.getString("id_type"), rs.getString("id_number"));
                user.setUserId(rs.getInt("user_id"));
                user.setPasswordHash(rs.getString("password_hash"));
                Date dob = rs.getDate("date_of_birth");
                if (dob != null) {
                    user.setDateOfBirth(dob.toLocalDate());
                }
                java.sql.Timestamp registered = rs.getTimestamp("registration_date");
                user.setRegistrationDate(registered != null ? registered.toLocalDateTime()
                        : java.time.LocalDateTime.now());

                return user;
            }
        }
    }

    /** Returns the user if the email and password are correct, otherwise null. */
    public UserData authenticate(String email, char[] password) throws SQLException {
        UserData user = findByEmail(email);
        if (user != null && PasswordUtil.matches(password, user.getPasswordHash())) {
            return user;
        }
        return null;
    }

    public void updatePassword(String email, String newPasswordHash) throws SQLException {
        String sql = "UPDATE users SET password_hash = ? WHERE email = ?";
        try (Connection con = connect();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, newPasswordHash);
            ps.setString(2, email);
            ps.executeUpdate();
        }
    }
}