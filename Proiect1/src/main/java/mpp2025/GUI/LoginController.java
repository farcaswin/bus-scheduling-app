package mpp2025.GUI;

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
import mpp2025.Service.Service;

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

    private Service service;

    public void setService(Service service) {
        this.service = service;
    }

    @FXML
    public void initialize() {
        addedText.setText("");
    }

    @FXML
    public void handleLogin(ActionEvent event) {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            addedText.setText("Please enter both username and password");
            return;
        }

        if (service.checkOPCredentials(username, password)) {
            try {
                openMainView();
            } catch (IOException e) {
                addedText.setText("Error loading main view: " + e.getMessage());
            }
        }
        else {
            addedText.setText("Invalid username or password");
            passwordField.clear();
        }
    }

    private void openMainView() throws IOException {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/mpp2025/main-view.fxml"));
            Parent root = loader.load();

            MainController mainController = loader.getController();
            mainController.setService(service);

            Stage stage = (Stage) loginButton.getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("Trip Management System");
            stage.show();
        } catch (Exception e) {
            System.out.println("Error opening main view: " + e.getMessage());
            e.printStackTrace();
            throw new IOException("Failed to load main view", e);
        }
    }
}
