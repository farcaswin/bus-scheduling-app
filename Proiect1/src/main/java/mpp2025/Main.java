package mpp2025;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import mpp2025.GUI.LoginController;
import mpp2025.Service.Service;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

public class Main extends Application {
    private static final Logger logger = LogManager.getLogger(Main.class);
    private Service service;

    @Override
    public void init() throws Exception {
        try {
            logger.info("Loading Spring application context");
            // Make sure the filename exactly matches your XML file
            ApplicationContext context = new ClassPathXmlApplicationContext("appContext.xml");
            service = context.getBean("service", Service.class);
            logger.info("Spring context loaded successfully");
        } catch (Exception e) {
            logger.error("Failed to load Spring context", e);
            throw e; // Re-throw to abort application startup
        }
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        try {
            // Load FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/mpp2025/login-view.fxml"));
            Parent root = loader.load();

            // Set service in controller
            LoginController controller = loader.getController();
            controller.setService(service);

            // Set up scene
            Scene scene = new Scene(root);
            primaryStage.setScene(scene);
            primaryStage.setTitle("Travel Agency");
            primaryStage.show();
        } catch (Exception e) {
            logger.error("Error starting application", e);
            throw e;
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}