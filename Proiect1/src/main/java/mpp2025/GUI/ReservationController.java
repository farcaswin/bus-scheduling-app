package mpp2025.GUI;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import mpp2025.Domain.Reservation;
import mpp2025.Domain.Trip;
import mpp2025.Service.Service;

import java.time.format.DateTimeFormatter;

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

    private Service service;
    private Trip trip;

    public void setService(Service service) {
        this.service = service;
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

//    @FXML
//    public void initialize() {
//        SpinnerValueFactory<Integer> valueFactory =
//                new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 10, 1);
//        seatsSpinner.setValueFactory(valueFactory);
//    }

    private void updateTripDetails() {
        if (trip != null) {
            String details = trip.toString();
            tripDetailsLabel.setText(details);
        }
    }

    @FXML
    public void handleSave(ActionEvent event) {
        if (!validateInputs()) {
            return;
        }

        try {
            Reservation reservation = new Reservation(
                    null, // ID will be set by repository
                    trip.getId(), // Use trip ID instead of Trip object
                    clientNameField.getText(),
                    seatsSpinner.getValue()
            );

            service.addReservation(reservation);

            showAlert(Alert.AlertType.INFORMATION, "Success",
                    "Reservation added successfully!");
            closeWindow();

        } catch (Exception e) {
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