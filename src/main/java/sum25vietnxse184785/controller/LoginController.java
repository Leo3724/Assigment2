package sum25vietnxse184785.controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import sum25vietnxse184785.pojo.SonyAccount;
import sum25vietnxse184785.service.SonyAccountService;

@Component
public class LoginController {

    @Autowired
    private SonyAccountService accountService;

    @Autowired
    private ApplicationContext applicationContext;

    @FXML
    private TextField txtPhone;

    @FXML
    private PasswordField txtPassword;

    @FXML
    private Label lblError;

    @FXML
    private Button btnLogin, btnCancel;

    @FXML
    public void initialize() {
        lblError.setText("");

        btnLogin.setOnAction(e -> handleLogin());
        btnCancel.setOnAction(e -> handleCancel());
        txtPassword.setOnAction(e -> handleLogin());
    }

    private void handleLogin() {
        String phone = txtPhone.getText();
        String password = txtPassword.getText();

        if (phone.isEmpty() || password.isEmpty()) {
            lblError.setText("Please enter your phone number and password!");
            return;
        }

        SonyAccount account = accountService.login(phone, password);

        if (account == null) {
            lblError.setText("Incorrect phone number or password!");
            return;
        }

        if (account.getRoleID() != 1 && account.getRoleID() != 2) {
            lblError.setText("You do not have permission to access this feature!");
            return;
        }

        lblError.setText("Login successful!");
        lblError.setStyle("-fx-text-fill: green;");
        openProductPage(account);
    }

    private void handleCancel() {
        Platform.exit();
    }

    private void openProductPage(SonyAccount account) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/javafx/sonyproduct.fxml"));
            loader.setControllerFactory(applicationContext::getBean);

            Stage stage = (Stage) txtPhone.getScene().getWindow();
            stage.getScene().setRoot(loader.load());
            stage.setTitle("Sony Product Management");

            SonyProductController controller = loader.getController();
            controller.setLoggedUser(account);

        } catch (Exception e) {
            lblError.setText("Unable to open the product page!");
            lblError.setStyle("-fx-text-fill: red;");
            e.printStackTrace();
        }
    }
}
