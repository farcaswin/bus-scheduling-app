package agency.officepers.gui;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import agency.model.OfficePerson;
import agency.services.AgencyException;
import agency.services.IAgencyServices;

import java.io.IOException;

public class LoginController {
    @FXML
    public TextField usernameField;
    @FXML
    public PasswordField passwordField;
    @FXML
    public Button loginButton;
    @FXML
    public Label addedText;

    private IAgencyServices server;
    private MainControllerObserver mainController;

    public void setServer(IAgencyServices server) {
        this.server = server;
    }

    @FXML
    public void initialize() {
        addedText.setText("");
        Platform.runLater(() -> {
            if (loginButton.getScene() != null) {
                Stage stage = (Stage) loginButton.getScene().getWindow();
                stage.setOnCloseRequest(event -> {
                    event.consume();
                    System.exit(0);
                });
            }
        });
    }

    @FXML
    public void handleLogin(ActionEvent event) {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            addedText.setText("Please enter both username and password");
            return;
        }

        try {
            OfficePerson officePerson = new OfficePerson(null, username, password);
            mainController = new MainControllerObserver();
            server.login(officePerson, mainController);
            openMainView(mainController);
        } catch (AgencyException e) {
            addedText.setText("Login error: " + e.getMessage());
            passwordField.clear();
        } catch (IOException e) {
            addedText.setText("Error loading main view: " + e.getMessage());
        }
    }

    private void openMainView(MainControllerObserver observer) throws IOException {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/main-view.fxml"));
            Parent root = loader.load();

            MainController mainController = loader.getController();
            mainController.setServer(server);
            observer.setController(mainController);

            Stage stage = (Stage) loginButton.getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("Travel Agency System");
            stage.show();
        } catch (Exception e) {
            System.out.println("Error opening main view: " + e.getMessage());
            e.printStackTrace();
            throw new IOException("Failed to load main view", e);
        }
    }
}