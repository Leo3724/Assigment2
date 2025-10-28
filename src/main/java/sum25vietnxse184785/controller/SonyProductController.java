package sum25vietnxse184785.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import sum25vietnxse184785.pojo.SonyAccount;
import sum25vietnxse184785.pojo.SonyCategorie;
import sum25vietnxse184785.pojo.SonyProduct;
import sum25vietnxse184785.service.SonyCategoryService;
import sum25vietnxse184785.service.SonyProductService;

import java.net.URL;
import java.time.LocalDate;

@Component
public class SonyProductController {

    @Autowired
    private SonyProductService productService;

    @Autowired
    private SonyCategoryService categoryService;

    @Autowired
    private org.springframework.context.ApplicationContext applicationContext;

    private SonyAccount loggedUser;

    @FXML
    private TableView<SonyProduct> tblProducts;
    @FXML
    private TableColumn<SonyProduct, Integer> colId;
    @FXML
    private TableColumn<SonyProduct, String> colName;
    @FXML
    private TableColumn<SonyProduct, Integer> colPrice;
    @FXML
    private TableColumn<SonyProduct, Integer> colStock;
    @FXML
    private TableColumn<SonyProduct, String> colCategory;

    @FXML
    private TextField txtName, txtPrice, txtStock;
    @FXML
    private ComboBox<SonyCategorie> cboCategory;
    @FXML
    private Label lblError, lblWelcome;

    @FXML
    private Button btnAdd, btnUpdate, btnDelete, btnLogout;

    private SonyProduct selectedProduct;

    @FXML
    public void initialize() {
        loadCSS();

        colId.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getProductID()).asObject());
        colName.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getProductName()));
        colPrice.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getPrice()).asObject());
        colStock.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getStock()).asObject());
        colCategory.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(
                        cellData.getValue().getCategory() != null ? cellData.getValue().getCategory().getCateName() : ""
                )
        );

        tblProducts.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                selectedProduct = newSelection;
                txtName.setText(newSelection.getProductName());
                txtPrice.setText(String.valueOf(newSelection.getPrice()));
                txtStock.setText(String.valueOf(newSelection.getStock()));
                cboCategory.setValue(newSelection.getCategory());
                lblError.setText("");
            }
        });
    }

    private void loadCSS() {
        try {
            URL cssUrl = getClass().getResource("/javafx/style/product.css");

            if (cssUrl == null) {
                System.err.println("CSS file not found at: /javafx/style/product.css");
                return;
            }

            String css = cssUrl.toExternalForm();
            System.out.println("CSS file found: " + css);

            tblProducts.sceneProperty().addListener((obs, oldScene, newScene) -> {
                if (newScene != null && !newScene.getStylesheets().contains(css)) {
                    newScene.getStylesheets().add(css);
                    System.out.println("CSS applied to scene successfully!");
                }
            });

            if (tblProducts.getScene() != null && !tblProducts.getScene().getStylesheets().contains(css)) {
                tblProducts.getScene().getStylesheets().add(css);
                System.out.println("CSS applied immediately!");
            }

        } catch (Exception e) {
            System.err.println("Error loading CSS: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void setLoggedUser(SonyAccount user) {
        this.loggedUser = user;
        lblWelcome.setText("Welcome, " + user.getPhone() + " (Role: " + (user.getRoleID() == 1 ? "Admin" : "Staff") + ")");
        loadInitialData();
        configureButtonsByRole();
    }

    private void loadInitialData() {
        loadProducts();
        loadCategories();
    }

    private void configureButtonsByRole() {
        if (loggedUser.getRoleID() == 2) {
            btnAdd.setDisable(true);
            btnUpdate.setDisable(true);
            btnDelete.setDisable(true);
            txtName.setEditable(false);
            txtPrice.setEditable(false);
            txtStock.setEditable(false);
            cboCategory.setDisable(true);
        } else {
            btnAdd.setDisable(false);
            btnUpdate.setDisable(false);
            btnDelete.setDisable(false);
            txtName.setEditable(true);
            txtPrice.setEditable(true);
            txtStock.setEditable(true);
            cboCategory.setDisable(false);
        }
    }

    private void loadProducts() {
        tblProducts.setItems(FXCollections.observableArrayList(productService.getAllProducts()));
    }

    private void loadCategories() {
        var categories = categoryService.getAllCategories();
        cboCategory.setItems(FXCollections.observableArrayList(categories));

        cboCategory.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(SonyCategorie item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getCateName());
            }
        });

        cboCategory.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(SonyCategorie item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getCateName());
            }
        });
    }

    @FXML
    private void onAddProduct() {
        if (loggedUser.getRoleID() != 1) {
            showError("You do not have permission to add products.");
            return;
        }

        SonyProduct product = new SonyProduct();
        if (!isValidProduct(product)) return;

        Integer newId = getNextProductId();
        product.setProductID(newId);
        product.setProductName(txtName.getText());
        product.setPrice(Integer.parseInt(txtPrice.getText()));
        product.setStock(Integer.parseInt(txtStock.getText()));
        product.setCategory(cboCategory.getValue());
        product.setCreatedAt(LocalDate.now());

        productService.saveProduct(product);
        loadProducts();
        clearForm();
        showSuccess("Product added successfully!");
    }

    @FXML
    private void onUpdateProduct() {
        if (loggedUser.getRoleID() != 1) {
            showError("You do not have permission to update products.");
            return;
        }

        if (selectedProduct == null) {
            showError("Please select a product to edit.");
            return;
        }

        if (!isValidProduct(selectedProduct)) return;

        selectedProduct.setProductName(txtName.getText());
        selectedProduct.setPrice(Integer.parseInt(txtPrice.getText()));
        selectedProduct.setStock(Integer.parseInt(txtStock.getText()));
        selectedProduct.setCategory(cboCategory.getValue());
        selectedProduct.setCreatedAt(LocalDate.now());

        productService.saveProduct(selectedProduct);
        loadProducts();
        clearForm();
        showSuccess("Product updated successfully!");
    }

    @FXML
    private void onDeleteProduct() {
        if (loggedUser.getRoleID() != 1) {
            showError("You do not have permission to delete products.");
            return;
        }

        SonyProduct product = tblProducts.getSelectionModel().getSelectedItem();
        if (product == null) {
            showError("Please select a product to delete.");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Delete");
        alert.setHeaderText("Delete Product");
        alert.setContentText("Are you sure you want to delete: " + product.getProductName() + "?");

        if (alert.showAndWait().get() == ButtonType.OK) {
            productService.deleteProduct(product.getProductID());
            loadProducts();
            clearForm();
            showSuccess("Product deleted successfully!");
        }
    }

    private Integer getNextProductId() {
        var products = productService.getAllProducts();
        if (products.isEmpty()) {
            return 1;
        }
        return products.stream()
                .map(SonyProduct::getProductID)
                .max(Integer::compareTo)
                .orElse(0) + 1;
    }

    @FXML
    private void clearForm() {
        txtName.clear();
        txtPrice.clear();
        txtStock.clear();
        cboCategory.getSelectionModel().clearSelection();
        tblProducts.getSelectionModel().clearSelection();
        selectedProduct = null;
        lblError.setText("");
    }

    private boolean isValidProduct(SonyProduct product) {
        String name = txtName.getText();
        String priceStr = txtPrice.getText();
        String stockStr = txtStock.getText();

        if (name == null || name.trim().isEmpty()) {
            showError("Product name is required.");
            return false;
        }

        if (name.length() < 5 || name.length() > 50) {
            showError("Product Name must be between 5 and 50 characters.");
            return false;
        }

        try {
            int price = Integer.parseInt(priceStr);
            if (price <= 100) {
                showError("Price should be greater than 100.");
                return false;
            }
        } catch (NumberFormatException e) {
            showError("Invalid price.");
            return false;
        }

        try {
            int stock = Integer.parseInt(stockStr);
            if (stock <= 0 || stock >= 1000) {
                showError("Stock should be between 0 and 1000.");
                return false;
            }
        } catch (NumberFormatException e) {
            showError("Invalid stock number.");
            return false;
        }

        if (cboCategory.getValue() == null) {
            showError("Please select a category.");
            return false;
        }

        return true;
    }

    private void showError(String message) {
        lblError.setText(message);
        lblError.setTextFill(javafx.scene.paint.Color.RED);
    }

    private void showSuccess(String message) {
        lblError.setText(message);
        lblError.setTextFill(javafx.scene.paint.Color.GREEN);
    }

    @FXML
    public void handleLogout() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Logout");
        alert.setHeaderText("Logout");
        alert.setContentText("Are you sure you want to logout?");

        if (alert.showAndWait().get() == ButtonType.OK) {
            try {
                javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                        getClass().getResource("/javafx/login.fxml")
                );
                loader.setControllerFactory(applicationContext::getBean);

                javafx.stage.Stage stage = (javafx.stage.Stage) btnLogout.getScene().getWindow();
                stage.getScene().setRoot(loader.load());
                stage.setTitle("Sony Login");

            } catch (Exception e) {
                showError("Failed to logout!");
                e.printStackTrace();
            }
        }
    }
}
