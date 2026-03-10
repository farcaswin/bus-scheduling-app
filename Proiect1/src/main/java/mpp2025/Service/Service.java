package mpp2025.Service;

import mpp2025.Domain.Reservation;
import mpp2025.Domain.Trip;
import mpp2025.Repository.OfficePersonRepository;
import mpp2025.Repository.ReservationRepository;
import mpp2025.Repository.TripRepository;

import java.util.List;

public class Service {
    private OfficePersonRepository officePersonRepository;
    private TripRepository tripRepository;
    private ReservationRepository reservationRepository;

    public Service(OfficePersonRepository officePersonRepository, TripRepository tripRepository, ReservationRepository reservationRepository) {
        this.officePersonRepository = officePersonRepository;
        this.tripRepository = tripRepository;
        this.reservationRepository = reservationRepository;
    }

    public boolean checkOPCredentials(String username, String password){
        return officePersonRepository.existsOfficePerson(username, password);
    }

    public void addReservation(Reservation reservation) {
        try
        {
            Trip trip = tripRepository.findById(reservation.getTripId());
            if (trip == null) {
                throw new IllegalArgumentException("Trip not found");
            }

            if (trip.getAvailableSeats() < reservation.getNumSeats()) {
                throw new IllegalArgumentException("Not enough seats available");
            }

            int newAvailableSeats = trip.getAvailableSeats() - reservation.getNumSeats();
            trip.setAvailableSeats(newAvailableSeats);
            tripRepository.update(trip.getId(), trip);

            reservationRepository.add(reservation);
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
    }

    public List<Trip> getAllTrips() {
        return (List<Trip>) tripRepository.findAll();
    }
}
