package agency.persistence;

import agency.model.Reservation;

import java.util.List;

public interface IReservationRepository extends IRepository<Integer, Reservation> {
    List<Reservation> findByTrip(int tripId);
}
