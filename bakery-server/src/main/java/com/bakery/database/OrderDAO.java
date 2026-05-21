package com.bakery.database;

import com.bakery.shared.model.CartItem;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class OrderDAO {

    private String generateOrderId() {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");
        return "ORD-" + dtf.format(LocalDateTime.now());
    }

    public boolean createOrder(List<CartItem> cartList, double totalAmount, int userId, String customerName, String customerPhone) {
        String orderId = generateOrderId();
        Connection conn = null;

        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            String sqlOrder = "INSERT INTO orders (order_id, user_id, total_amount, payment_method, customer_name, customer_phone) VALUES (?, ?, ?, 'CASH', ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(sqlOrder)) {
                pstmt.setString(1, orderId);
                pstmt.setInt(2, userId);
                pstmt.setDouble(3, totalAmount);
                pstmt.setString(4, customerName);
                pstmt.setString(5, customerPhone);
                pstmt.executeUpdate();
            }

            String sqlDetail = "INSERT INTO order_details (order_id, product_id, quantity, unit_price) VALUES (?, ?, ?, ?)";
            String sqlUpdateStock = "UPDATE products SET stock_quantity = stock_quantity - ? WHERE product_id = ?";

            try (PreparedStatement pstmtDetail = conn.prepareStatement(sqlDetail);
                 PreparedStatement pstmtStock = conn.prepareStatement(sqlUpdateStock)) {

                for (CartItem item : cartList) {
                    pstmtDetail.setString(1, orderId);
                    pstmtDetail.setString(2, item.getProductId());
                    pstmtDetail.setInt(3, item.getQuantity());
                    pstmtDetail.setDouble(4, item.getUnitPrice());
                    pstmtDetail.addBatch();

                    pstmtStock.setInt(1, item.getQuantity());
                    pstmtStock.setString(2, item.getProductId());
                    pstmtStock.addBatch();
                }

                pstmtDetail.executeBatch();
                pstmtStock.executeBatch();
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            try { if (conn != null) conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            return false;
        } finally {
            // ---> ĐÂY CHÍNH LÀ NƠI VÁ LỖI <---
            try {
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close(); // Đóng kết nối để giải phóng tài nguyên cho hệ thống!
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}