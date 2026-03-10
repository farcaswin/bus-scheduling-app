package agency.rest.services;

import agency.model.Reservation;
import agency.model.Trip;
import agency.persistence.IOfficePersonRepository;
import agency.persistence.IReservationRepository;
import agency.persistence.ITripRepository;
import agency.persistence.jdbc.TripRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/agency/reservations")
@CrossOrigin(origins = "*")
public class RestReservationController {
    private final ITripRepository tripRepository;
    private final IReservationRepository reservationRepository;

    @Autowired
    public RestReservationController(IReservationRepository reservationRepository,  ITripRepository tripRepository, IOfficePersonRepository officePersonRepository) {
        this.reservationRepository = reservationRepository;
        this.tripRepository = tripRepository;
    }

    // Create a new reservation
    @PostMapping
    public ResponseEntity<?> createReservation(@RequestBody Reservation reservation) {
        try {
            if (reservation.getTripId() == null || reservation.getNumeClient() == null || reservation.getNumSeats() == null) {
                return new ResponseEntity<>("Invalid reservation data", HttpStatus.BAD_REQUEST);
            }

            // Get the trip
            Trip trip = tripRepository.findById(reservation.getTripId());
            if (trip == null) {
                return new ResponseEntity<>("Trip not found", HttpStatus.NOT_FOUND);
            }

            // Check if enough seats are available
            if (trip.getAvailableSeats() < reservation.getNumSeats()) {
                return new ResponseEntity<>("Not enough seats available", HttpStatus.BAD_REQUEST);
            }

            // Add the reservation
            reservationRepository.add(reservation);

            // Update trip's available seats
            trip.setAvailableSeats(trip.getAvailableSeats() - reservation.getNumSeats());
            tripRepository.update(trip.getId(), trip);

            Map<String, Object> response = new HashMap<>();
            response.put("id", reservation.getId());
            response.put("tripId", reservation.getTripId());
            response.put("numeClient", reservation.getNumeClient());
            response.put("numSeats", reservation.getNumSeats());
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>("Error creating reservation: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Get all reservations
    @GetMapping
    public ResponseEntity<?> getAllReservations() {
        try {
            List<Map<String, Object>> reservations = new ArrayList<>();
            reservationRepository.findAll().forEach(reservation -> {
                Map<String, Object> reservationMap = new HashMap<>();
                reservationMap.put("id", reservation.getId());
                reservationMap.put("tripId", reservation.getTripId());
                reservationMap.put("numeClient", reservation.getNumeClient());
                reservationMap.put("numSeats", reservation.getNumSeats());
                reservations.add(reservationMap);
            });
            return new ResponseEntity<>(reservations, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Error retrieving reservations: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Get a reservation by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getReservationById(@PathVariable Integer id) {
        try {
            Reservation reservation = reservationRepository.findById(id);
            if (reservation == null) {
                return new ResponseEntity<>("Reservation not found", HttpStatus.NOT_FOUND);
            }
            Map<String, Object> response = new HashMap<>();
            response.put("id", reservation.getId());
            response.put("tripId", reservation.getTripId());
            response.put("numeClient", reservation.getNumeClient());
            response.put("numSeats", reservation.getNumSeats());
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Error retrieving reservation: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Get reservations by trip ID
    @GetMapping("/trip/{tripId}")
    public ResponseEntity<?> getReservationsByTrip(@PathVariable Integer tripId) {
        try {
            List<Map<String, Object>> reservations = new ArrayList<>();
            reservationRepository.findByTrip(tripId).forEach(reservation -> {
                Map<String, Object> reservationMap = new HashMap<>();
                reservationMap.put("id", reservation.getId());
                reservationMap.put("tripId", reservation.getTripId());
                reservationMap.put("numeClient", reservation.getNumeClient());
                reservationMap.put("numSeats", reservation.getNumSeats());
                reservations.add(reservationMap);
            });
            return new ResponseEntity<>(reservations, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Error retrieving reservations for trip: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Update a reservation
    @PutMapping("/{id}")
    public ResponseEntity<?> updateReservation(@PathVariable Integer id, @RequestBody Reservation reservation) {
        try {
            Reservation existingReservation = reservationRepository.findById(id);
            if (existingReservation == null) {
                return new ResponseEntity<>("Reservation not found", HttpStatus.NOT_FOUND);
            }
            if (reservation.getTripId() == null || reservation.getNumeClient() == null || reservation.getNumSeats() == null) {
                return new ResponseEntity<>("Invalid reservation data", HttpStatus.BAD_REQUEST);
            }
            reservation.setId(id);
            reservationRepository.update(id, reservation);
            Map<String, Object> response = new HashMap<>();
            response.put("id", reservation.getId());
            response.put("tripId", reservation.getTripId());
            response.put("numeClient", reservation.getNumeClient());
            response.put("numSeats", reservation.getNumSeats());
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Error updating reservation: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Delete a reservation
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteReservation(@PathVariable Integer id) {
        try {
            Reservation reservation = reservationRepository.findById(id);
            if (reservation == null) {
                return new ResponseEntity<>("Reservation not found", HttpStatus.NOT_FOUND);
            }
            reservationRepository.delete(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (Exception e) {
            return new ResponseEntity<>("Error deleting reservation: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}