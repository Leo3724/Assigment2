package sum25vietnxse184785;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.stereotype.Component;
import sum25vietnxse184785.pojo.SonyAccount;
import sum25vietnxse184785.pojo.SonyCategorie;
import sum25vietnxse184785.pojo.SonyProduct;
import sum25vietnxse184785.service.SonyAccountService;
import sum25vietnxse184785.service.SonyCategoryService;
import sum25vietnxse184785.service.SonyProductService;

import java.io.IOException;
import java.time.LocalDate;

@Component
public class HelloApplication extends Application implements CommandLineRunner {

    private ConfigurableApplicationContext context;

    @Autowired
    private SonyAccountService accountService;
    @Autowired
    private SonyCategoryService categoryService;
    @Autowired
    private SonyProductService productService;

    @Override
    public void init() {
        // Lấy Spring context
        context = new SpringApplicationBuilder(SpringBootApp.class).run();
        context.getBean(HelloApplication.class).run();
    }

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/javafx/login.fxml"));
        fxmlLoader.setControllerFactory(context::getBean);

        Scene scene = new Scene(fxmlLoader.load(), 800, 600);
        stage.setTitle("Sony Login");
        stage.setScene(scene);
        stage.initStyle(StageStyle.DECORATED);
        stage.show();
    }

    @Override
    public void run(String... args) {

        if (accountService.getAllAccounts().isEmpty()) {
            accountService.createAccount(new SonyAccount("0905111111", "@1", 1));
            accountService.createAccount(new SonyAccount("0905222222", "@1", 2));
            accountService.createAccount(new SonyAccount("0905333333", "@1", 3));
            System.out.println(" Accounts inserted successfully.");
        }

        if (categoryService.getAllCategories().isEmpty()) {
            categoryService.createCategory(new SonyCategorie(1, "HeadPhone", "active"));
            categoryService.createCategory(new SonyCategorie(2, "Cameras", "active"));
            categoryService.createCategory(new SonyCategorie(3, "TVs", "active"));
            System.out.println(" Categories inserted successfully.");
        }

        if (productService.getAllProducts().isEmpty()) {
            SonyCategorie c1 = categoryService.findById(1);
            SonyCategorie c2 = categoryService.findById(2);
            SonyCategorie c3 = categoryService.findById(3);

            productService.createProduct(new SonyProduct(1, "Alpha 1 II", 6000, 3, LocalDate.of(2025, 3, 3), c2));
            productService.createProduct(new SonyProduct(2, "Alpha 7C II", 2000, 5, LocalDate.of(2025, 4, 4), c2));
            productService.createProduct(new SonyProduct(3, "BRAVIA 8 OLED TV", 2500, 10, LocalDate.of(2025, 1, 1), c3));
            productService.createProduct(new SonyProduct(4, "LinkBuds Fit", 180, 15, LocalDate.of(2025, 3, 3), c1));

            System.out.println(" Products inserted successfully.");
        }

        System.out.println(" Initialization complete.");
    }
}
