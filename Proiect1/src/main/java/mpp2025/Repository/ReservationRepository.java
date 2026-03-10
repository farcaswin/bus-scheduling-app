package mpp2025.Repository;

import mpp2025.Domain.Reservation;
import mpp2025.Domain.Trip;

import java.util.List;

public interface ReservationRepository extends Repository<Integer, Reservation>{
    List<Reservation> findByTrip(Trip trip);
}
