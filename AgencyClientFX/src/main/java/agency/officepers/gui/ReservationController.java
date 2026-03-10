package agency.officepers.gui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import agency.model.Trip;
import agency.services.AgencyException;
import agency.services.IAgencyServices;

public class ReservationController {
    @FXML
    private Label tripDetailsLabel;
    @FXML
    private TextField clientNameField;
    @FXML
    private Spinner<Integer> seatsSpinner;
    @FXML
    private Button saveButton;
    @FXML
    private Button cancelButton;

    private IAgencyServices server;
    private Trip trip;

    public void setServer(IAgencyServices server) {
        this.server = server;
    }

    public void setTrip(Trip trip) {
        this.trip = trip;
        updateTripDetails();

        int maxSeats = Math.min(10, trip.getAvailableSeats());
        if (maxSeats < 1) {
            maxSeats = 1;
        }
        SpinnerValueFactory<Integer> valueFactory =
                new SpinnerValueFactory.IntegerSpinnerValueFactory(1, maxSeats, 1);
        seatsSpinner.setValueFactory(valueFactory);
    }

    private boolean validateInputs() {
        StringBuilder errors = new StringBuilder();

        if (trip == null) {
            errors.append("No trip selected.\n");
        } else if (trip.getAvailableSeats() < 1) {
            errors.append("No seats available for this trip.\n");
        } else if (seatsSpinner.getValue() > trip.getAvailableSeats()) {
            errors.append("Not enough seats available.\n");
        }

        if (clientNameField.getText().trim().isEmpty()) {
            errors.append("Client name is required.\n");
        }

        if (errors.length() > 0) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", errors.toString());
            return false;
        }

        return true;
    }

    private void updateTripDetails() {
        if (trip != null) {
            tripDetailsLabel.setText("Trip to " + trip.getDestination() +
                    " on " + trip.getStartDate() +
                    " at " + trip.getStartTime() +
                    " - Available seats: " + trip.getAvailableSeats());
        }
    }

    @FXML
    public void handleSave(ActionEvent event) {
        if (!validateInputs()) {
            return;
        }

        try {
            String clientName = clientNameField.getText().trim();
            int numSeats = seatsSpinner.getValue();

            server.addReservation(clientName, trip.getId(), numSeats);

            showAlert(Alert.AlertType.INFORMATION, "Success",
                    "Reservation added successfully!");
            closeWindow();

        } catch (AgencyException e) {
            showAlert(Alert.AlertType.ERROR, "Error",
                    "Failed to add reservation: " + e.getMessage());
        }
    }

    @FXML
    public void handleCancel(ActionEvent event) {
        closeWindow();
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void closeWindow() {
        Stage stage = (Stage) cancelButton.getScene().getWindow();
        stage.close();
    }
}