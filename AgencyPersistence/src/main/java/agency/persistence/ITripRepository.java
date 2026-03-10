package agency.persistence;

import agency.model.Trip;
import agency.persistence.IRepository;

public interface ITripRepository extends IRepository<Integer, Trip> {
    Trip findByDestinationDateTime(String destination, String date, String time);
}