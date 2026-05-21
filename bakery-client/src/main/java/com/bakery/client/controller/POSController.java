package com.bakery.client.controller;

import com.bakery.database.AdminDAO;
import com.bakery.database.OrderDAO;
import com.bakery.shared.model.CartItem;
import com.bakery.shared.model.Product;
import com.bakery.client.utils.PDFExportUtil;
import com.bakery.client.utils.QRCodeUtil;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.net.URL;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class POSController implements Initializable {

    @FXML private FlowPane productContainer;
    @FXML private TableView<CartItem> tableCart;
    @FXML private TableColumn<CartItem, String> colName;
    @FXML private TableColumn<CartItem, Integer> colQty;
    @FXML private TableColumn<CartItem, Double> colTotal;
    @FXML private Label lblTotalAmount;
    @FXML private Label lblClock;
    @FXML private TextField txtCustomerName;
    @FXML private TextField txtCustomerPhone;

    private ObservableList<CartItem> cartList = FXCollections.observableArrayList();
    private Locale vnLocale = new Locale("vi", "VN");
    private NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(vnLocale);

    private AdminDAO adminDAO = new AdminDAO();
    private Map<String, Product> productMap = new HashMap<>();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        colName.setCellValueFactory(new PropertyValueFactory<>("productName"));
        colQty.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("total"));
        tableCart.setItems(cartList);

        initClock();
        loadProductsFromDatabase();
    }

    private void initClock() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        Timeline clock = new Timeline(new KeyFrame(Duration.ZERO, e -> {
            lblClock.setText(LocalDateTime.now().format(formatter));
        }), new KeyFrame(Duration.seconds(1)));
        clock.setCycleCount(Timeline.INDEFINITE);
        clock.play();
    }

    @FXML
    private void handleRefresh() {
        loadProductsFromDatabase();
        showAlert(Alert.AlertType.INFORMATION, "Đã cập nhật", "Dữ liệu kho và giá bánh đã được đồng bộ mới nhất từ hệ thống!");
    }

    private void loadProductsFromDatabase() {
        productContainer.getChildren().clear();
        productMap.clear();

        // Tăng khoảng cách giữa các thẻ sản phẩm cho đẹp
        productContainer.setHgap(15);
        productContainer.setVgap(15);

        List<Product> products = adminDAO.getAllProducts();
        for (Product p : products) {
            productMap.put(p.getProductId(), p);
            createProductCard(p); // Gọi hàm tạo giao diện Thẻ sản phẩm mới
        }
    }

    // --- HÀM TẠO THẺ SẢN PHẨM CÓ HÌNH ẢNH CỰC ĐẸP ---
    private void createProductCard(Product p) {
        // 1. Khung chứa Hình Ảnh
        ImageView imageView = new ImageView();
        imageView.setFitWidth(120); // Chiều rộng ảnh
        imageView.setFitHeight(100); // Chiều cao ảnh
        imageView.setPreserveRatio(true);

        try {
            // Tự động tìm ảnh theo mã bánh (VD: P01.png)
            URL imageUrl = getClass().getResource("/images/" + p.getProductId() + ".png");
            // Mình cũng kiểm tra luôn file .jpg phòng trường hợp bạn tải đuôi jpg
            if (imageUrl == null) {
                imageUrl = getClass().getResource("/images/" + p.getProductId() + ".jpg");
            }

            if (imageUrl != null) {
                imageView.setImage(new Image(imageUrl.toExternalForm()));
            } else {
                // Nếu tìm không thấy, xài ảnh mặc định
                URL defaultUrl = getClass().getResource("/images/default.png");
                if (defaultUrl != null) imageView.setImage(new Image(defaultUrl.toExternalForm()));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // 2. Khung chứa Tên và Giá
        Label lblName = new Label(p.getProductName());
        lblName.setStyle("-fx-font-weight: bold; -fx-text-fill: #2C3E50; -fx-font-size: 13px;");

        Label lblPrice = new Label(currencyFormat.format(p.getPrice()));
        lblPrice.setStyle("-fx-text-fill: #E74C3C; -fx-font-weight: bold; -fx-font-size: 14px;");

        Label lblStock = new Label("(Kho: " + p.getStockQuantity() + ")");
        lblStock.setStyle("-fx-font-size: 11px; -fx-text-fill: #7F8C8D;");

        // 3. Gom Ảnh và Chữ vào một cột dọc (VBox)
        VBox vbox = new VBox(5, imageView, lblName, lblPrice, lblStock);
        vbox.setAlignment(Pos.CENTER);
        vbox.setPadding(new javafx.geometry.Insets(10));

        // 4. Bọc tất cả vào một nút bấm (Button)
        Button btn = new Button();
        btn.setGraphic(vbox);
        btn.setPrefSize(160, 180); // Nút cao và to hơn
        btn.setContentDisplay(ContentDisplay.GRAPHIC_ONLY); // Chỉ hiển thị VBox, giấu chữ gốc của nút đi

        // Đổ hiệu ứng viền bo tròn và Hover chuột
        if (p.getStockQuantity() <= 0) {
            btn.setDisable(true);
            btn.setStyle("-fx-background-color: #F8F9FA; -fx-background-radius: 10; -fx-border-color: #BDC3C7; -fx-border-radius: 10; -fx-opacity: 0.6;");
            lblStock.setText("(Hết hàng)");
            lblStock.setStyle("-fx-font-size: 11px; -fx-text-fill: #E74C3C; -fx-font-weight: bold;");
        } else {
            // Nền trắng, viền bo tròn xám mờ
            btn.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-border-color: #E0E0E0; -fx-border-radius: 10; -fx-cursor: hand;");
            // Khi lia chuột vào: Đổi viền sang xanh, thêm hiệu ứng bóng đổ (Drop Shadow)
            btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-color: #F0F8FF; -fx-background-radius: 10; -fx-border-color: #3498DB; -fx-border-radius: 10; -fx-cursor: hand; -fx-effect: dropshadow(three-pass-box, rgba(52,152,219,0.3), 10, 0, 0, 0);"));
            // Khi rút chuột ra: Trở về như cũ
            btn.setOnMouseExited(e -> btn.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-border-color: #E0E0E0; -fx-border-radius: 10; -fx-cursor: hand;"));
            btn.setOnAction(event -> addToCart(p.getProductId(), p.getProductName(), p.getPrice()));
        }

        productContainer.getChildren().add(btn);
    }
    // --------------------------------------------------------

    private void addToCart(String id, String name, double price) {
        Product p = productMap.get(id);
        int currentQtyInCart = 0;
        CartItem existingItem = null;

        for (CartItem item : cartList) {
            if (item.getProductId().equals(id)) {
                currentQtyInCart = item.getQuantity();
                existingItem = item;
                break;
            }
        }

        if (currentQtyInCart + 1 > p.getStockQuantity()) {
            showAlert(Alert.AlertType.WARNING, "Hết hàng", "Sản phẩm \"" + name + "\" trong kho không đủ để thêm vào giỏ hàng!");
            return;
        }

        if (existingItem != null) {
            existingItem.addQuantity(1);
        } else {
            cartList.add(new CartItem(id, name, 1, price));
        }
        tableCart.refresh();
        updateTotalAmount();
    }

    @FXML
    private void handleIncreaseQty() {
        CartItem selected = tableCart.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Product p = productMap.get(selected.getProductId());
            if (selected.getQuantity() + 1 > p.getStockQuantity()) {
                showAlert(Alert.AlertType.WARNING, "Hết hàng", "Không thể tăng thêm, số lượng trong kho đã đạt giới hạn tối đa!");
                return;
            }
            selected.addQuantity(1);
            tableCart.refresh();
            updateTotalAmount();
        } else {
            showAlert(Alert.AlertType.WARNING, "Lưu ý", "Vui lòng chọn một món trong bảng để tăng số lượng!");
        }
    }

    @FXML
    private void handleDecreaseQty() {
        CartItem selected = tableCart.getSelectionModel().getSelectedItem();
        if (selected != null) {
            if (selected.getQuantity() > 1) {
                selected.addQuantity(-1);
            } else {
                cartList.remove(selected);
            }
            tableCart.refresh();
            updateTotalAmount();
        } else {
            showAlert(Alert.AlertType.WARNING, "Lưu ý", "Vui lòng chọn một món trong bảng để giảm số lượng!");
        }
    }

    @FXML
    private void handleRemoveItem() {
        CartItem selected = tableCart.getSelectionModel().getSelectedItem();
        if (selected != null) {
            cartList.remove(selected);
            tableCart.refresh();
            updateTotalAmount();
        } else {
            showAlert(Alert.AlertType.WARNING, "Lưu ý", "Vui lòng chọn một món trong bảng để xóa!");
        }
    }

    private void updateTotalAmount() {
        double total = 0;
        for (CartItem item : cartList) {
            total += item.getTotal();
        }
        lblTotalAmount.setText(currencyFormat.format(total));
    }

    @FXML
    private void handleLogout() {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/com/bakery/view/LoginView.fxml"));
            javafx.stage.Stage stage = (javafx.stage.Stage) lblTotalAmount.getScene().getWindow();
            stage.setMaximized(false);
            stage.setResizable(false);
            stage.setScene(new javafx.scene.Scene(loader.load(), 800, 500));
            stage.setTitle("Bakery Manager - Đăng Nhập");
            stage.centerOnScreen();
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handlePayment() {
        if (cartList.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Cảnh báo", "Giỏ hàng đang trống!");
            return;
        }

        String cusName = txtCustomerName.getText() != null && !txtCustomerName.getText().trim().isEmpty()
                ? txtCustomerName.getText().trim() : "Khách lẻ";
        String cusPhone = txtCustomerPhone.getText() != null ? txtCustomerPhone.getText().trim() : "";

        double total = 0;
        for (CartItem item : cartList) { total += item.getTotal(); }

        String bankId = "VCB"; String accountNo = "0123999999"; String accountName = "TRAN CONG DAT"; String description = "Thanh toan don hang";

        Image qrImage = QRCodeUtil.generateVietQR(bankId, accountNo, accountName, total, description);
        Alert qrAlert = new Alert(Alert.AlertType.CONFIRMATION);
        qrAlert.setTitle("Thanh Toán Quét Mã");
        qrAlert.setHeaderText("Tổng tiền: " + currencyFormat.format(total) + "\nKhách hàng dùng App Ngân hàng để quét");
        if (qrImage != null) { qrAlert.setGraphic(new ImageView(qrImage)); }

        ButtonType btnConfirm = new ButtonType("ĐÃ NHẬN TIỀN", ButtonBar.ButtonData.OK_DONE);
        ButtonType btnCancel = new ButtonType("HỦY GIAO DỊCH", ButtonBar.ButtonData.CANCEL_CLOSE);
        qrAlert.getButtonTypes().setAll(btnConfirm, btnCancel);

        Optional<ButtonType> result = qrAlert.showAndWait();
        if (result.isPresent() && result.get() == btnCancel) return;

        OrderDAO orderDAO = new OrderDAO();
        boolean isSuccess = orderDAO.createOrder(cartList, total, 2, cusName, cusPhone);

        if (isSuccess) {
            PDFExportUtil.printReceipt(cartList, total, cusName, cusPhone);
            showAlert(Alert.AlertType.INFORMATION, "Hoàn tất", "Đã thanh toán và trừ kho thành công!");
            handleClearCart();
            loadProductsFromDatabase();
        } else {
            showAlert(Alert.AlertType.ERROR, "Lỗi", "Không thể thực hiện đơn hàng!");
        }
    }

    @FXML
    private void handleClearCart() {
        cartList.clear();
        updateTotalAmount();
        if (txtCustomerName != null) txtCustomerName.clear();
        if (txtCustomerPhone != null) txtCustomerPhone.clear();
    }

    private void showAlert(Alert.AlertType type, String title, String msg) {
        Alert alert = new Alert(type); alert.setTitle(title); alert.setHeaderText(null); alert.setContentText(msg); alert.showAndWait();
    }
}