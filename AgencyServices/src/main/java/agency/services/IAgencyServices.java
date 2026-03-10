package agency.services;

import agency.model.OfficePerson;
import agency.model.Reservation;
import agency.model.Trip;
import agency.services.IAgencyObserver;

import java.util.List;

public interface IAgencyServices {
    // Authentification
    void login(OfficePerson officePerson, IAgencyObserver agencyObserver) throws AgencyException;

    void logout(OfficePerson officePerson, IAgencyObserver agencyObserver) throws AgencyException;

    // Trip Service
    List<Trip> getAllTrips() throws AgencyException;

    Trip findByDestinationDateTime(String destination, String date, String time) throws AgencyException;

    // Reservation operations
    void addReservation(String clientName, int tripId, int numSeats) throws AgencyException;

    List<Reservation> findByTrip(int tripId) throws AgencyException;
}
