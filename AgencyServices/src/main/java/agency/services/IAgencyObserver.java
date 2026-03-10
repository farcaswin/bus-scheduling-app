package agency.services;

import agency.model.Reservation;
import agency.model.Trip;

public interface IAgencyObserver {
    void reservationAdded(Reservation reservation, Trip updatedTrip) throws AgencyException;
}
