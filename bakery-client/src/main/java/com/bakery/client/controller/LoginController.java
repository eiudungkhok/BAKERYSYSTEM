package com.bakery.controller;

import com.bakery.database.UserDAO;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {

    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private Label lblError;
    @FXML private Button btnLogin;

    private UserDAO userDAO = new UserDAO();

    @FXML
    public void handleLogin(ActionEvent event) {
        String username = txtUsername.getText().trim();
        String password = txtPassword.getText();

        // Validate dữ liệu trống
        if (username.isEmpty() || password.isEmpty()) {
            lblError.setText("Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu!");
            return;
        }

        // Gọi Database kiểm tra
        int roleId = userDAO.authenticateUser(username, password);

        if (roleId != -1) {
            lblError.setText("");
            showAlert(Alert.AlertType.INFORMATION, "Thành công", "Đăng nhập thành công!");

            // Xử lý phân quyền cơ bản
            if (roleId == 1) {
                // Chuyển sang màn hình ADMIN
                try {
                    javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/com/bakery/view/AdminDashboard.fxml"));
                    javafx.scene.Parent root = loader.load();
                    javafx.stage.Stage stage = (javafx.stage.Stage) btnLogin.getScene().getWindow();
                    stage.setScene(new javafx.scene.Scene(root, 1024, 768));
                    stage.setTitle("Bakery Manager - Admin Dashboard");
                    stage.setResizable(true);

                    stage.centerOnScreen();
                    stage.show();
                } catch (java.io.IOException e) {
                    e.printStackTrace();
                    showAlert(Alert.AlertType.ERROR, "Lỗi", "Không thể tải giao diện Admin!");
                }
            } else if (roleId == 2) {
                // Code chuyển sang màn hình POS của bạn vẫn giữ nguyên ở đây...
                System.out.println("Chuyển hướng sang giao diện Bán Hàng (POS)...");
                // Chuyển hướng sang giao diện Bán Hàng (POS)
                try {
                    // Tải FXML của màn hình POS
                    javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/com/bakery/view/POSView.fxml"));
                    javafx.scene.Parent posRoot = loader.load();

                    // Lấy cửa sổ hiện tại (Stage) và thay đổi Scene
                    javafx.stage.Stage stage = (javafx.stage.Stage) btnLogin.getScene().getWindow();
                    stage.setScene(new javafx.scene.Scene(posRoot, 1024, 768));
                    stage.setTitle("Bakery Manager - Bán Hàng");
                    stage.setResizable(true);

                    stage.centerOnScreen();
                    stage.show();
                } catch (java.io.IOException e) {
                    e.printStackTrace();
                    showAlert(Alert.AlertType.ERROR, "Lỗi", "Không thể tải giao diện POS!");
                }
            }

            // TODO: Đóng cửa sổ login hiện tại
        } else {
            lblError.setText("Tên đăng nhập hoặc mật khẩu không đúng!");
        }
    }

    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}