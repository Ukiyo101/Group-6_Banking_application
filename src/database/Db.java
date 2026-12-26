package database;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author DELL
 */
import java.sql.*;
import java.util.*;

public class Db {
    static PreparedStatement prepare(Connection c, String sql, Object... args) throws SQLException {
        PreparedStatement p = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        for (int i = 0; i < args.length; i++) p.setObject(i + 1, args[i]);
        return p;
    }
    public static int update(String sql, Object... args) throws SQLException {
        try (Connection c = DriverManager.getConnection("jdbc:mysql://localhost:3306/unity", "root", "newpassword123");
             PreparedStatement p = prepare(c, sql, args)) {
            p.executeUpdate();
            ResultSet r = p.getGeneratedKeys();
            return r.next() ? r.getInt(1) : 0;
        }
    }
    // for queries returning two columns: label, number
    public static Map<String, Double> query(String sql, Object... args) throws SQLException {
        try (Connection c = DriverManager.getConnection("jdbc:mysql://localhost:3306/unity", "root", "newpassword123");
             PreparedStatement p = prepare(c, sql, args); ResultSet r = p.executeQuery()) {
            Map<String, Double> m = new LinkedHashMap<>();
            while (r.next()) m.put(r.getString(1), r.getDouble(2));
            return m;
        }
    }
}