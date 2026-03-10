package agency.server;

import agency.model.OfficePerson;
import agency.model.Reservation;
import agency.model.Trip;
import agency.persistence.IOfficePersonRepository;
import agency.persistence.IReservationRepository;
import agency.persistence.ITripRepository;
import agency.services.AgencyException;
import agency.services.IAgencyObserver;
import agency.services.IAgencyServices;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AgencyServicesImpl implements IAgencyServices {
    private final IOfficePersonRepository officePersonRepository;
    private final IReservationRepository reservationRepository;
    private final ITripRepository tripRepository;
    private static final Logger logger = LogManager.getLogger(AgencyServicesImpl.class);

    private Map<String, IAgencyObserver> loggedClients;

    public AgencyServicesImpl(IOfficePersonRepository officePersonRepo,
                              IReservationRepository reservationRepo,
                              ITripRepository tripRepo) {
        this.officePersonRepository = officePersonRepo;
        this.reservationRepository = reservationRepo;
        this.tripRepository = tripRepo;
        this.loggedClients = new ConcurrentHashMap<>();
    }

    // Authentication
    @Override
    public synchronized void login(OfficePerson officePerson, IAgencyObserver client) throws AgencyException {
        Iterable<OfficePerson> officePersonList = officePersonRepository.findAll();

        for (OfficePerson op : officePersonList) {
            if (op.getUsername().equals(officePerson.getUsername()) &&  op.getPassword().equals(officePerson.getPassword())) {
                loggedClients.put(op.getUsername(), client);
                logger.info(op.getUsername() + " logged in");
            }
        }
    }
    
    private final int defaultThreadsNo = 3;


    @Override
    public synchronized void logout(OfficePerson officePerson, IAgencyObserver client) throws AgencyException {
        loggedClients.remove(officePerson.getUsername());
        logger.info("Office person {} logged out", officePerson.getUsername());;
    }


    // Trip operations
    @Override
    public synchronized List<Trip> getAllTrips() throws AgencyException {
        logger.traceEntry("Getting all trips");
        try {
            List<Trip> trips = new ArrayList<>();
            tripRepository.findAll().forEach(trips::add);
            logger.trace("Found {} trips", trips.size());
            return trips;
        } catch (Exception e) {
            logger.error("Error getting trips", e);
            throw new AgencyException("Error getting trips: " + e.getMessage());
        }
    }


    // Reservation operations
    @Override
    public synchronized void addReservation(String clientName, int tripId, int numSeats) throws AgencyException {
        logger.traceEntry("Adding reservation for trip {}", tripId);
        try {
            Trip trip = tripRepository.findById(tripId);
            if (trip == null) {
                throw new AgencyException("Trip not found");
            }

            if (trip.getAvailableSeats() < numSeats) {
                throw new AgencyException("Not enough seats available");
            }

            Reservation reservation = new Reservation(null, tripId, clientName, numSeats);
            reservationRepository.add(reservation);

            trip.setAvailableSeats(trip.getAvailableSeats() - numSeats);
            tripRepository.update(trip.getId(), trip);

            logger.info("Reservation added successfully for trip {}", tripId);
            notifyReservationAdded(reservation, trip);
        } catch (AgencyException e) {
            logger.error("Error adding reservation", e);
            throw e;
        } catch (Exception e) {
            logger.error("Error adding reservation", e);
            throw new AgencyException("Error adding reservation: " + e.getMessage());
        }
    }

    private void notifyReservationAdded(Reservation reservation, Trip updatedTrip) {
        logger.traceEntry("Notifying clients about reservation");
        ExecutorService executor = Executors.newFixedThreadPool(defaultThreadsNo);

        for (Map.Entry<String, IAgencyObserver> entry : loggedClients.entrySet()) {
            executor.execute(() -> {
                try {
                    entry.getValue().reservationAdded(reservation, updatedTrip);
                } catch (AgencyException e) {
                    logger.error("Error notifying client {}: {}", entry.getKey(), e.getMessage());
                }
            });
        }

        executor.shutdown();
    }

    @Override
    public Trip findByDestinationDateTime(String destination, String date, String time) throws AgencyException {
         logger.traceEntry("Finding trip by destination: {}, date: {} and time:  {}", destination, date, time);
         try
         {
             Trip trip = tripRepository.findByDestinationDateTime(destination, date, time);
             return trip;
         }
         catch (Exception e)
         {
             logger.error("Error finding trip", e);
             throw new AgencyException("Error finding trip: " + e.getMessage());
         }
    }

    @Override
    public List<Reservation> findByTrip(int tripId) throws AgencyException {
        logger.traceEntry("Finding reservations for trip {}", tripId);
        try{
            var reservations =  reservationRepository.findByTrip(tripId);
            return reservations;
        }
        catch (Exception e)
        {
            logger.error("Error finding reservations", e);
            throw new AgencyException("Error finding reservations: " + e.getMessage());
        }
    }
}