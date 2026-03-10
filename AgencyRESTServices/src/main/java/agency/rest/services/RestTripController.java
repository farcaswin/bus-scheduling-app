package agency.rest.services;

import agency.model.Trip;
import agency.persistence.ITripRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/agency/trips")
@CrossOrigin(origins = "*")
public class RestTripController {
    private final ITripRepository tripRepository;

    @Autowired
    public RestTripController(ITripRepository tripRepository) {
        this.tripRepository = tripRepository;
    }

    // Get all trips
    @GetMapping
    public ResponseEntity<?> getAllTrips() {
        try {
            List<Map<String, Object>> trips = new ArrayList<>();
            tripRepository.findAll().forEach(trip -> {
                Map<String, Object> tripMap = new HashMap<>();
                tripMap.put("id", trip.getId());
                tripMap.put("destination", trip.getDestination());
                tripMap.put("availableSeats", trip.getAvailableSeats());
                tripMap.put("startDate", trip.getStartDate());
                tripMap.put("startTime", trip.getStartTime());
                trips.add(tripMap);
            });
            return new ResponseEntity<>(trips, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Error retrieving trips: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Get a trip by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getTripById(@PathVariable Integer id) {
        try {
            Trip trip = tripRepository.findById(id);
            if (trip == null) {
                return new ResponseEntity<>("Trip not found", HttpStatus.NOT_FOUND);
            }
            Map<String, Object> response = new HashMap<>();
            response.put("id", trip.getId());
            response.put("destination", trip.getDestination());
            response.put("availableSeats", trip.getAvailableSeats());
            response.put("startDate", trip.getStartDate());
            response.put("startTime", trip.getStartTime());
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Error retrieving trip: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Get a trip by destination, date, and time
    @GetMapping("/search")
    public ResponseEntity<?> getTripByDestinationDateTime(
            @RequestParam String destination,
            @RequestParam String date,
            @RequestParam String time) {
        try {
            if (destination == null || date == null || time == null) {
                return new ResponseEntity<>("Invalid search parameters", HttpStatus.BAD_REQUEST);
            }
            Trip trip = tripRepository.findByDestinationDateTime(destination, date, time);
            if (trip == null) {
                return new ResponseEntity<>("Trip not found", HttpStatus.NOT_FOUND);
            }
            Map<String, Object> response = new HashMap<>();
            response.put("id", trip.getId());
            response.put("destination", trip.getDestination());
            response.put("availableSeats", trip.getAvailableSeats());
            response.put("startDate", trip.getStartDate());
            response.put("startTime", trip.getStartTime());
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Error searching trip: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Create a new trip
    @PostMapping
    public ResponseEntity<?> createTrip(@RequestBody Trip trip) {
        try {
            if (trip.getDestination() == null || trip.getAvailableSeats() == null ||
                    trip.getStartDate() == null || trip.getStartTime() == null) {
                return new ResponseEntity<>("Invalid trip data", HttpStatus.BAD_REQUEST);
            }
            tripRepository.add(trip);
            Map<String, Object> response = new HashMap<>();
            response.put("id", trip.getId());
            response.put("destination", trip.getDestination());
            response.put("availableSeats", trip.getAvailableSeats());
            response.put("startDate", trip.getStartDate());
            response.put("startTime", trip.getStartTime());
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>("Error creating trip: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Update a trip
    @PutMapping("/{id}")
    public ResponseEntity<?> updateTrip(@PathVariable Integer id, @RequestBody Trip trip) {
        try {
            Trip existingTrip = tripRepository.findById(id);
            if (existingTrip == null) {
                return new ResponseEntity<>("Trip not found", HttpStatus.NOT_FOUND);
            }
            if (trip.getDestination() == null || trip.getAvailableSeats() == null ||
                    trip.getStartDate() == null || trip.getStartTime() == null) {
                return new ResponseEntity<>("Invalid trip data", HttpStatus.BAD_REQUEST);
            }
            trip.setId(id);
            tripRepository.update(id, trip);
            Map<String, Object> response = new HashMap<>();
            response.put("id", trip.getId());
            response.put("destination", trip.getDestination());
            response.put("availableSeats", trip.getAvailableSeats());
            response.put("startDate", trip.getStartDate());
            response.put("startTime", trip.getStartTime());
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Error updating trip: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Delete a trip
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTrip(@PathVariable Integer id) {
        try {
            Trip trip = tripRepository.findById(id);
            if (trip == null) {
                return new ResponseEntity<>("Trip not found", HttpStatus.NOT_FOUND);
            }
            tripRepository.delete(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (Exception e) {
            return new ResponseEntity<>("Error deleting trip: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}