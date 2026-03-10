package mpp2025.Repository;

import mpp2025.Domain.Trip;

import java.util.List;

public interface TripRepository extends Repository<Integer, Trip> {
    List<Trip> filterByAvailableSeats();
}
