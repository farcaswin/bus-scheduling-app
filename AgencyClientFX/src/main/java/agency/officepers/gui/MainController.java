package agency.officepers.gui;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import agency.model.OfficePerson;
import agency.model.Reservation;
import agency.model.Trip;
import agency.officepers.gui.LoginController;
import agency.services.IAgencyServices;

import java.io.IOException;
import java.util.List;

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
    private TableView<Seat> seatsTableView;
    @FXML
    private TableColumn<Seat, Integer> seatNumberColumn;
    @FXML
    private TableColumn<Seat, String> clientNameColumn;

    @FXML
    private TextField destinationField;
    @FXML
    private TextField dateField;
    @FXML
    private TextField timeField;
    @FXML
    private Button searchButton;

    @FXML
    private Button addReservationButton;
    @FXML
    private Button logoutButton;
    @FXML
    private Label statusLabel;

    private IAgencyServices server;
    private ObservableList<Trip> trips = FXCollections.observableArrayList();
    private ObservableList<Seat> seats = FXCollections.observableArrayList();
    private OfficePerson currentUser;
    private MainControllerObserver observer;

    public void setServer(IAgencyServices server) {
        this.server = server;
        loadTrips();
    }

    public void setCurrentUser(OfficePerson user) {
        this.currentUser = user;
    }

    public void setObserver(MainControllerObserver observer) {
        this.observer = observer;
    }

    @FXML
    public void initialize() {
        // Configure Trips table
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        destinationColumn.setCellValueFactory(new PropertyValueFactory<>("destination"));
        availableSeatsColumn.setCellValueFactory(new PropertyValueFactory<>("availableSeats"));
        startDateColumn.setCellValueFactory(new PropertyValueFactory<>("startDate"));
        startTimeColumn.setCellValueFactory(new PropertyValueFactory<>("startTime"));

        // Configure Seats table
        seatNumberColumn.setCellValueFactory(new PropertyValueFactory<>("seatNumber"));
        clientNameColumn.setCellValueFactory(new PropertyValueFactory<>("clientName"));
        seatsTableView.setItems(seats);

        // Listener for trip selection
        tripsTableView.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    addReservationButton.setDisable(newSelection == null);
                    if (newSelection != null) {
                        updateSeatsForSelectedTrip(newSelection);
                    } else {
                        seats.clear();
                    }
                });

        tripsTableView.setItems(trips);

        Platform.runLater(() -> {
            if (tripsTableView.getScene() != null) {
                tripsTableView.getScene().setUserData(this);

                // Window close handler
                Stage stage = (Stage) tripsTableView.getScene().getWindow();
                stage.setOnCloseRequest(event -> {
                    try {
                        server.logout(currentUser, observer);
                    } catch (Exception e) {
                        System.err.println("Error during logout: " + e.getMessage());
                    }
                    event.consume();
                    System.exit(0);
                });
            }
        });
    }

    public void refreshTrips() {
        loadTrips();
    }

    public void showNotification(String message) {
        statusLabel.setText(message);
    }

    private void loadTrips() {
        try {
            trips.setAll(server.getAllTrips());
            statusLabel.setText("Loaded " + trips.size() + " trips");
        } catch (Exception e) {
            statusLabel.setText("Error loading trips: " + e.getMessage());
            Alert alert = new Alert(Alert.AlertType.ERROR, "Failed to load trips: " + e.getMessage());
            alert.showAndWait();
        }
    }

    private void updateSeatsForSelectedTrip(Trip trip) {
        try {
            List<Reservation> reservations = server.findByTrip(trip.getId());
            seats.clear();

            int currentSeat = 1;
            for (Reservation reservation : reservations) {
                for (int i = 0; i < reservation.getNumSeats(); i++) {
                    seats.add(new Seat(currentSeat++, reservation.getNumeClient()));
                }
            }

            // Add empty seats (up to 18)
            for (int i = currentSeat; i <= 18; i++) {
                seats.add(new Seat(i, "-"));
            }

            statusLabel.setText("Seats updated for selected trip.");
        } catch (Exception e) {
            statusLabel.setText("Error updating seats: " + e.getMessage());
            Alert alert = new Alert(Alert.AlertType.ERROR, "Failed to update seats: " + e.getMessage());
            alert.showAndWait();
        }
    }

    @FXML
    public void handleSearch(ActionEvent event) {
        String destination = destinationField.getText().trim();
        String date = dateField.getText().trim();
        String time = timeField.getText().trim();

        if (destination.isEmpty() || date.isEmpty() || time.isEmpty()) {
            statusLabel.setText("Please fill in all search fields.");
            Alert alert = new Alert(Alert.AlertType.WARNING, "Please fill in all search fields.");
            alert.showAndWait();
            return;
        }

        try {
            Trip trip = server.findByDestinationDateTime(destination, date, time);
            if (trip != null) {
//                trips.setAll(trip);
                updateSeatsForSelectedTrip(trip);
                statusLabel.setText("Trip found.");
            } else {
//                trips.clear();
                seats.clear();
                statusLabel.setText("No trip found.");
            }
        } catch (Exception e) {
            statusLabel.setText("Error searching trips: " + e.getMessage());
            Alert alert = new Alert(Alert.AlertType.ERROR, "Error searching trips: " + e.getMessage());
            alert.showAndWait();
        }
    }

    @FXML
    public void handleAddReservation(ActionEvent event) {
        Trip selectedTrip = tripsTableView.getSelectionModel().getSelectedItem();
        if (selectedTrip == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING, "Please select a trip.");
            alert.showAndWait();
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/reservation-view.fxml"));
            Parent root = loader.load();

            ReservationController reservationController = loader.getController();
            reservationController.setServer(server);
            reservationController.setTrip(selectedTrip);

            Stage stage = new Stage();
            stage.setTitle("Add Reservation");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            statusLabel.setText("Error opening reservation window: " + e.getMessage());
            Alert alert = new Alert(Alert.AlertType.ERROR, "Error opening reservation window: " + e.getMessage());
            alert.showAndWait();
        }
    }

    @FXML
    public void handleLogout(ActionEvent event) {
        // Disable the button to prevent multiple clicks
        logoutButton.setDisable(true);
        statusLabel.setText("Logging out...");

        // Create a background thread for the server call
        new Thread(() -> {
            try {
                // Make server call in background thread
                server.logout(currentUser, observer);

                // Update UI in JavaFX application thread
                Platform.runLater(() -> {
                    try {
                        // Close current window
                        Stage stage = (Stage) logoutButton.getScene().getWindow();
                        stage.close();

                        // Open login window
                        FXMLLoader loader = new FXMLLoader(getClass().getResource("/login-view.fxml"));
                        Parent root = loader.load();
                        LoginController loginController = loader.getController();
                        loginController.setServer(server);

                        Stage loginStage = new Stage();
                        loginStage.setTitle("Travel Agency - Login");
                        loginStage.setScene(new Scene(root));
                        loginStage.show();
                    } catch (IOException e) {
                        Platform.runLater(() -> {
                            statusLabel.setText("Error opening login window: " + e.getMessage());
                            Alert alert = new Alert(Alert.AlertType.ERROR,
                                    "Error opening login window: " + e.getMessage());
                            alert.showAndWait();
                            logoutButton.setDisable(false);
                        });
                    }
                });
            } catch (Exception e) {
                // Handle errors in JavaFX application thread
                Platform.runLater(() -> {
                    statusLabel.setText("Error during logout: " + e.getMessage());
                    Alert alert = new Alert(Alert.AlertType.ERROR,
                            "Error during logout: " + e.getMessage());
                    alert.showAndWait();
                    logoutButton.setDisable(false);
                });
            }
        }).start();
    }

    public void logout() {
        if (currentUser != null && server != null) {
            try {
                // Create a daemon thread so it doesn't prevent app from closing
                Thread logoutThread = new Thread(() -> {
                    try {
                        server.logout(currentUser, observer);
                    } catch (Exception e) {
                        System.err.println("Error during logout: " + e.getMessage());
                    }
                });
                logoutThread.setDaemon(true);
                logoutThread.start();

                // Wait a short time for logout to complete
                try {
                    logoutThread.join(500);  // Wait up to 500ms
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            } catch (Exception e) {
                System.err.println("Error creating logout thread: " + e.getMessage());
            }
        }
    }
}