package data;

import database.DatabaseManager;
import attributes.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {
    public UserDAO() {
        ensureDefaultUsers();
    }

    private void ensureDefaultUsers() {
        String sql = "INSERT INTO users (username, password, full_name, role) VALUES (?, ?, ?, 'Cashier') " +
                "ON CONFLICT (username) DO UPDATE SET full_name = EXCLUDED.full_name, password = EXCLUDED.password";
        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Cashier 1: Supun
            pstmt.setString(1, "cashier1");
            pstmt.setString(2, "cashier123");
            pstmt.setString(3, "Supun");
            pstmt.executeUpdate();

            // Cashier 2: Kasun
            pstmt.setString(1, "cashier2");
            pstmt.setString(2, "cashier123");
            pstmt.setString(3, "Kasun");
            pstmt.executeUpdate();

            // Cashier 3: Tharindu
            pstmt.setString(1, "cashier3");
            pstmt.setString(2, "cashier123");
            pstmt.setString(3, "Tharindu");
            pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Authenticate user and return an Employee object (Manager or Cashier)
    public Employee login(String username, String password) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, password);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    String role = rs.getString("role");
                    String id = String.valueOf(rs.getInt("user_id"));
                    String name = rs.getString("full_name");

                    if ("Manager".equalsIgnoreCase(role)) {
                        return new Manager(id, name);
                    } else {
                        return new Cashier(id, name);
                    }
                }
            }
        }
        return null; // Login failed
    }

    // Manager functionality: Create new Cashier accounts
    public void createCashier(String username, String password, String fullName) {
        String sql = "INSERT INTO users (username, password, full_name, role) VALUES (?, ?, ?, 'Cashier')";
        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.setString(3, fullName);
            pstmt.executeUpdate();
            System.out.println("Cashier account created successfully.");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
