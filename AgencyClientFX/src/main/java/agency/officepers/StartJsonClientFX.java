package agency.officepers;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import agency.networking.jsonprotocol.AgencyServerJsonProxy;
import agency.officepers.gui.LoginController;
import agency.officepers.gui.MainController;
import agency.services.IAgencyServices;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.util.Properties;


public class StartJsonClientFX extends Application {
    private static final Logger logger = LogManager.getLogger(StartJsonClientFX.class);
    private Stage primaryStage;
    private static final int defaultPort = 55556;
    private static final String defaultServer = "localhost";

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        this.primaryStage = primaryStage;
        Properties clientProps = new Properties();
        try {
            clientProps.load(StartJsonClientFX.class.getResourceAsStream("/agencyclient.properties"));
            logger.info("Client properties loaded");
        } catch (IOException e) {
            logger.error("Cannot find agencyclient.properties " + e);
            return;
        }
        String serverIP = clientProps.getProperty("agency.server.host", defaultServer);
        int serverPort = defaultPort;
        try {
            serverPort = Integer.parseInt(clientProps.getProperty("agency.server.port"));
        } catch (NumberFormatException ex) {
            logger.error("Wrong port number " + ex.getMessage());
            serverPort = defaultPort;
        }
        logger.info("Using server IP {}, port {}", serverIP, serverPort);
        IAgencyServices server = new AgencyServerJsonProxy(serverIP, serverPort);

        FXMLLoader loginLoader = new FXMLLoader(getClass().getResource("/login-view.fxml"));
        Parent root = loginLoader.load();

        LoginController loginController = loginLoader.getController();
        loginController.setServer(server);

        primaryStage.setTitle("Travel Agency - Login");
        primaryStage.setScene(new Scene(root));
        primaryStage.show();
    }

    @Override
    public void stop() {
        try {
            // Get the current stage and scene
            Stage stage = (Stage) primaryStage;
            if (stage != null && stage.getScene() != null) {
                // Try to get the controller based on the current scene
                Object controller = stage.getScene().getUserData();
                if (controller instanceof MainController) {
                    ((MainController) controller).logout();
                }
            }
        } catch (Exception e) {
            logger.error("Error during shutdown: " + e.getMessage());
        } finally {
            logger.info("Application stopping...");
            System.exit(0);  // Force exit to terminate all threads
        }
    }
}