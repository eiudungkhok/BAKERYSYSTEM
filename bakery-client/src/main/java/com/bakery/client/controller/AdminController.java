package com.bakery.client.controller;

import com.bakery.database.AdminDAO;
import com.bakery.shared.model.Order;
import com.bakery.shared.model.Product;
import com.bakery.shared.model.CartItem;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.net.URL;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;

public class AdminController implements Initializable {

    @FXML private Label lblAdminClock;
    @FXML private Button btnDashboard, btnProductManager, btnOrderHistory;

    // --- DASHBOARD ---
    @FXML private VBox viewDashboard;
    @FXML private ComboBox<String> cbDashboardFilter;
    @FXML private Label lblRevenueTitle;
    @FXML private Label lblTotalRevenue;
    @FXML private PieChart pieChartTopProducts;
    @FXML private BarChart<String, Number> barChartRevenue;

    // --- QUẢN LÝ SẢN PHẨM ---
    @FXML private VBox viewProduct;
    @FXML private TableView<Product> tableProduct;
    @FXML private TableColumn<Product, String> colId, colName;
    @FXML private TableColumn<Product, Integer> colCategory, colStock;
    @FXML private TableColumn<Product, Double> colPrice;
    @FXML private TextField txtId, txtName, txtCategory, txtPrice, txtStock;

    // --- LỊCH SỬ ĐƠN HÀNG ---
    @FXML private VBox viewOrderHistory;
    @FXML private ComboBox<String> cbOrderFilter;
    @FXML private TableView<Order> tableOrderHistory;
    @FXML private TableColumn<Order, String> colOrderId, colOrderDate, colOrderCustomer;
    @FXML private TableColumn<Order, Double> colOrderTotal;

    @FXML private Label lblOrderDetailTitle;
    @FXML private TableView<CartItem> tableOrderDetail;
    @FXML private TableColumn<CartItem, String> colDetailName;
    @FXML private TableColumn<CartItem, Integer> colDetailQty;
    @FXML private TableColumn<CartItem, Double> colDetailPrice;

    private AdminDAO adminDAO = new AdminDAO();
    private NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));

    private ObservableList<Product> productList = FXCollections.observableArrayList();
    private ObservableList<Order> orderList = FXCollections.observableArrayList();
    private ObservableList<CartItem> orderDetailList = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        initClock();

        // Khởi tạo ComboBox Bộ Lọc Dashboard
        cbDashboardFilter.getItems().addAll("Hôm nay", "Tuần này", "Tháng này", "Năm nay");
        cbDashboardFilter.setValue("Hôm nay");
        cbDashboardFilter.setOnAction(e -> loadDashboardData()); // Lắng nghe sự kiện đổi giá trị

        // Khởi tạo ComboBox Bộ Lọc Lịch sử đơn hàng
        cbOrderFilter.getItems().addAll("Hôm nay", "Tuần này", "Tháng này", "Năm nay", "Tất cả");
        cbOrderFilter.setValue("Hôm nay");
        cbOrderFilter.setOnAction(e -> loadOrderHistoryData());

        loadDashboardData();

        // Setup bảng Sản Phẩm
        colId.setCellValueFactory(new PropertyValueFactory<>("productId"));
        colName.setCellValueFactory(new PropertyValueFactory<>("productName"));
        colCategory.setCellValueFactory(new PropertyValueFactory<>("categoryId"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("stockQuantity"));
        tableProduct.setItems(productList);

        tableProduct.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                txtId.setText(newSel.getProductId());
                txtId.setDisable(true);
                txtName.setText(newSel.getProductName());
                txtCategory.setText(String.valueOf(newSel.getCategoryId()));
                txtPrice.setText(String.format(Locale.US, "%.0f", newSel.getPrice()));
                txtStock.setText(String.valueOf(newSel.getStockQuantity()));
            }
        });

        // Setup bảng Lịch Sử Đơn Hàng
        colOrderId.setCellValueFactory(new PropertyValueFactory<>("orderId"));
        colOrderDate.setCellValueFactory(new PropertyValueFactory<>("orderDate"));
        colOrderCustomer.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        colOrderTotal.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));
        tableOrderHistory.setItems(orderList);

        // Setup bảng Chi Tiết Đơn Hàng
        colDetailName.setCellValueFactory(new PropertyValueFactory<>("productName"));
        colDetailQty.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colDetailPrice.setCellValueFactory(new PropertyValueFactory<>("unitPrice"));
        tableOrderDetail.setItems(orderDetailList);

        tableOrderHistory.getSelectionModel().selectedItemProperty().addListener((obs, oldOrder, newOrder) -> {
            if (newOrder != null) {
                lblOrderDetailTitle.setText("Chi Tiết Đơn: " + newOrder.getOrderId());
                orderDetailList.clear();
                orderDetailList.addAll(adminDAO.getOrderDetails(newOrder.getOrderId()));
            }
        });
    }

    private void initClock() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEEE, dd/MM/yyyy HH:mm:ss", new Locale("vi", "VN"));
        Timeline clock = new Timeline(new KeyFrame(Duration.ZERO, e -> {
            lblAdminClock.setText(LocalDateTime.now().format(formatter));
        }), new KeyFrame(Duration.seconds(1)));
        clock.setCycleCount(Timeline.INDEFINITE);
        clock.play();
    }

    private void switchTabStyle(Button activeBtn) {
        String inactiveStyle = "-fx-background-color: transparent; -fx-text-fill: #BDC3C7; -fx-alignment: BASELINE_LEFT; -fx-padding: 10 15; -fx-cursor: hand;";
        btnDashboard.setStyle(inactiveStyle);
        btnProductManager.setStyle(inactiveStyle);
        btnOrderHistory.setStyle(inactiveStyle);
        String activeStyle = "-fx-background-color: #34495E; -fx-text-fill: white; -fx-alignment: BASELINE_LEFT; -fx-padding: 10 15; -fx-cursor: hand;";
        activeBtn.setStyle(activeStyle);
    }

    @FXML
    private void showDashboard() {
        viewProduct.setVisible(false);
        viewOrderHistory.setVisible(false);
        viewDashboard.setVisible(true);
        viewDashboard.toFront();
        loadDashboardData();
        switchTabStyle(btnDashboard);
    }

    @FXML
    private void showProductManager() {
        viewDashboard.setVisible(false);
        viewOrderHistory.setVisible(false);
        viewProduct.setVisible(true);
        viewProduct.toFront();
        loadProductData();
        switchTabStyle(btnProductManager);
    }

    @FXML
    private void showOrderHistory() {
        viewDashboard.setVisible(false);
        viewProduct.setVisible(false);
        viewOrderHistory.setVisible(true);
        viewOrderHistory.toFront();
        loadOrderHistoryData();

        lblOrderDetailTitle.setText("Chi Tiết Đơn Hàng: (Chưa chọn)");
        orderDetailList.clear();

        switchTabStyle(btnOrderHistory);
    }

    @FXML
    private void handleRefresh(ActionEvent event) {
        loadDashboardData();
    }

    // --- HÀM LOAD DỮ LIỆU ĐÃ ĐƯỢC NÂNG CẤP BỘ LỌC ---
    private void loadDashboardData() {
        String filter = cbDashboardFilter.getValue();
        lblRevenueTitle.setText("DOANH THU (" + filter.toUpperCase() + ")");

        pieChartTopProducts.getData().clear();
        barChartRevenue.getData().clear();

        // Cập nhật tổng tiền theo bộ lọc
        double revenue = adminDAO.getRevenue(filter);
        lblTotalRevenue.setText(currencyFormat.format(revenue));

        // Cập nhật biểu đồ tròn theo bộ lọc
        Map<String, Integer> topProducts = adminDAO.getTopSellingProducts(filter);
        ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();
        for (Map.Entry<String, Integer> entry : topProducts.entrySet()) {
            pieChartData.add(new PieChart.Data(entry.getKey() + " (" + entry.getValue() + ")", entry.getValue()));
        }
        pieChartTopProducts.setData(pieChartData);

        // Cập nhật biểu đồ cột theo bộ lọc
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Biểu đồ doanh thu");
        Map<String, Double> chartData = adminDAO.getChartData(filter);
        for (Map.Entry<String, Double> entry : chartData.entrySet()) {
            series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
        }
        barChartRevenue.getData().add(series);
    }

    private void loadProductData() {
        productList.clear();
        productList.addAll(adminDAO.getAllProducts());
    }

    private void loadOrderHistoryData() {
        orderList.clear();
        String filter = cbOrderFilter.getValue();
        orderList.addAll(adminDAO.getAllOrders(filter));

        lblOrderDetailTitle.setText("Chi Tiết Đơn Hàng: (Chưa chọn)");
        orderDetailList.clear();
    }

    // --- CRUD SẢN PHẨM ---
    @FXML
    private void handleAddProduct() {
        try {
            Product p = new Product(txtId.getText(), txtName.getText(), Integer.parseInt(txtCategory.getText()), Double.parseDouble(txtPrice.getText()), Integer.parseInt(txtStock.getText()));
            if (adminDAO.addProduct(p)) { showAlert(Alert.AlertType.INFORMATION, "Thành công", "Đã thêm sản phẩm!"); loadProductData(); clearForm(); }
            else { showAlert(Alert.AlertType.ERROR, "Lỗi", "Không thể thêm sản phẩm!"); }
        } catch (NumberFormatException e) { showAlert(Alert.AlertType.WARNING, "Lỗi", "Định dạng số không hợp lệ!"); }
    }

    @FXML
    private void handleUpdateProduct() {
        try {
            Product p = new Product(txtId.getText(), txtName.getText(), Integer.parseInt(txtCategory.getText()), Double.parseDouble(txtPrice.getText()), Integer.parseInt(txtStock.getText()));
            if (adminDAO.updateProduct(p)) { showAlert(Alert.AlertType.INFORMATION, "Thành công", "Đã cập nhật!"); loadProductData(); clearForm(); }
            else { showAlert(Alert.AlertType.ERROR, "Lỗi", "Không thể cập nhật!"); }
        } catch (NumberFormatException e) { showAlert(Alert.AlertType.WARNING, "Lỗi", "Định dạng số không hợp lệ!"); }
    }

    @FXML
    private void handleDeleteProduct() {
        String id = txtId.getText();
        if (id.isEmpty()) { showAlert(Alert.AlertType.WARNING, "Cảnh báo", "Chọn sản phẩm cần xóa!"); return; }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Xóa bánh mã " + id + "?", ButtonType.OK, ButtonType.CANCEL);
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            if (adminDAO.deleteProduct(id)) { showAlert(Alert.AlertType.INFORMATION, "Thành công", "Đã xóa!"); loadProductData(); clearForm(); }
            else { showAlert(Alert.AlertType.ERROR, "Lỗi", "Không thể xóa do dính khóa ngoại!"); }
        }
    }

    @FXML
    private void clearForm() {
        txtId.clear(); txtId.setDisable(false); txtName.clear(); txtCategory.clear(); txtPrice.clear(); txtStock.clear(); tableProduct.getSelectionModel().clearSelection();
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/com/bakery/view/LoginView.fxml"));
            javafx.stage.Stage stage = (javafx.stage.Stage) lblTotalRevenue.getScene().getWindow();

            // Tắt Full màn hình và KHÓA nút phóng to lại
            stage.setMaximized(false);
            stage.setResizable(false);

            stage.setScene(new javafx.scene.Scene(loader.load(), 800, 500));
            stage.setTitle("Bakery Manager - Đăng Nhập");
            stage.centerOnScreen();
            stage.show();
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void showAlert(Alert.AlertType type, String title, String msg) {
        Alert alert = new Alert(type); alert.setTitle(title); alert.setHeaderText(null); alert.setContentText(msg); alert.showAndWait();
    }
}