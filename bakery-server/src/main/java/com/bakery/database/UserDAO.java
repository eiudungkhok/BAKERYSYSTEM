package com.bakery.database;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {

    // Hàm kiểm tra đăng nhập và trả về role_id (phân quyền)
    public int authenticateUser(String username, String password) {
        // Query kiểm tra cả username, password và trạng thái hoạt động
        String sql = "SELECT role_id FROM users WHERE username = ? AND password_hash = ? AND is_active = TRUE";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            // Trong dự án thực tế, chỗ này sẽ dùng thư viện BCrypt để so sánh hash
            // Hiện tại ta dùng text thường để dễ test trước
            pstmt.setString(2, password);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("role_id"); // Trả về quyền: 1 (Admin), 2 (Sales),...
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1; // Đăng nhập thất bại
    }
}