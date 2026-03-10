package mpp2025.GUI;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import mpp2025.Domain.Trip;
import mpp2025.Service.Service;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class MainController {
    @FXML
    private TableView<Trip> tripsTableView;
    @FXML
    private TableColumn<Trip, Integer> idColumn;
    @FXML
    private TableColumn<Trip, String> destinationColumn;
    @FXML
    private TableColumn<Trip, Integer> availableSeatsColumn;
    @FXML
    private TableColumn<Trip, String> startDateColumn;
    @FXML
    private TableColumn<Trip, String> startTimeColumn;

    @FXML
    private Button addReservationButton;
    @FXML
    private Button logoutButton;
    @FXML
    private Label statusLabel;

    private Service service;
    private ObservableList<Trip> trips = FXCollections.observableArrayList();

    public void setService(Service service) {
        this.service = service;
        loadTrips();
    }

    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        destinationColumn.setCellValueFactory(new PropertyValueFactory<>("destination"));
        availableSeatsColumn.setCellValueFactory(new PropertyValueFactory<>("availableSeats"));
        startDateColumn.setCellValueFactory(new PropertyValueFactory<>("startDate"));
        startTimeColumn.setCellValueFactory(new PropertyValueFactory<>("startTime"));

        tripsTableView.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    addReservationButton.setDisable(newSelection == null);
                });

        tripsTableView.setItems(trips);
    }

    private void loadTrips() {
        try {
            trips.setAll(service.getAllTrips());
            statusLabel.setText("Loaded " + trips.size() + " trips");
        } catch (Exception e) {
            statusLabel.setText("Error loading trips: " + e.getMessage());
            Alert alert = new Alert(Alert.AlertType.ERROR, "Failed to load trips: " + e.getMessage());
            alert.showAndWait();
        }
    }

    @FXML
    public void handleAddReservation(ActionEvent event) {
        Trip selectedTrip = tripsTableView.getSelectionModel().getSelectedItem();
        if (selectedTrip == null) {
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/mpp2025/reservation-view.fxml"));
            Parent root = loader.load();

            ReservationController controller = loader.getController();
            controller.setService(service);
            controller.setTrip(selectedTrip);

            Stage stage = new Stage();
            stage.initModality(Modality.WINDOW_MODAL);
            stage.initOwner(addReservationButton.getScene().getWindow());
            stage.setTitle("Add Reservation");
            stage.setScene(new Scene(root));
            stage.showAndWait();

            loadTrips();

        } catch (IOException e) {
            statusLabel.setText("Error opening reservation form: " + e.getMessage());
            Alert alert = new Alert(Alert.AlertType.ERROR, "Failed to open reservation form: " + e.getMessage());
            alert.showAndWait();
        }
    }

    @FXML
    public void handleLogout(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/mpp2025/login-view.fxml"));
            Parent root = loader.load();

            LoginController controller = loader.getController();
            controller.setService(service);

            Stage stage = (Stage) logoutButton.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Login");

        } catch (IOException e) {
            statusLabel.setText("Error during logout: " + e.getMessage());
            Alert alert = new Alert(Alert.AlertType.ERROR, "Failed to logout: " + e.getMessage());
            alert.showAndWait();
        }
    }
}