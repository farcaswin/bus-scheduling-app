package agency.officepers.gui;

import javafx.application.Platform;
import agency.model.Reservation;
import agency.model.Trip;
import agency.officepers.gui.MainController;
import agency.services.AgencyException;
import agency.services.IAgencyObserver;

public class MainControllerObserver implements IAgencyObserver {
    private MainController controller;

    public void setController(MainController controller) {
        this.controller = controller;
    }

    @Override
    public void reservationAdded(Reservation reservation, Trip updatedTrip) throws AgencyException {
        Platform.runLater(() -> {
            if (controller != null) {
                controller.showNotification("New reservation added by: " + reservation.getNumeClient());
                controller.refreshTrips();
            }
        });
    }
}