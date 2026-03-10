package agency.rest.services;

import agency.model.OfficePerson;
import agency.persistence.IOfficePersonRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/agency/officepers")
@CrossOrigin(origins = "*")
public class RestOfficePersonController {
    private final IOfficePersonRepository officePersonRepository;

    @Autowired
    public RestOfficePersonController(IOfficePersonRepository officePersonRepository) {
        this.officePersonRepository = officePersonRepository;
    }

    // Login endpoint
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credentials) {
        try {
            String username = credentials.get("username");
            String password = credentials.get("password");

            if (username == null || password == null) {
                return new ResponseEntity<>("Username and password are required", HttpStatus.BAD_REQUEST);
            }

            if (!officePersonRepository.existsOfficePerson(username, password)) {
                return new ResponseEntity<>("Invalid credentials", HttpStatus.BAD_REQUEST);
            }
            List<OfficePerson> officePersons = officePersonRepository.findByUsername(username);

            Map<String, Object> response = new HashMap<>();
            response.put("id", officePersons.get(0).getId());
            response.put("username", officePersons.get(0).getUsername());
            response.put("password", officePersons.get(0).getPassword());
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Error during login: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Create a new office person
    @PostMapping
    public ResponseEntity<?> createOfficePerson(@RequestBody OfficePerson officePerson) {
        try {
            if (officePerson.getUsername() == null || officePerson.getPassword() == null) {
                return new ResponseEntity<>("Invalid office person data", HttpStatus.BAD_REQUEST);
            }
            officePersonRepository.add(officePerson);
            Map<String, Object> response = new HashMap<>();
            response.put("id", officePerson.getId());
            response.put("username", officePerson.getUsername());
            response.put("password", officePerson.getPassword());
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>("Error creating office person: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Get all office persons
    @GetMapping
    public ResponseEntity<?> getAllOfficePersons() {
        try {
            List<Map<String, Object>> officePersons = new ArrayList<>();
            officePersonRepository.findAll().forEach(op -> {
                Map<String, Object> opMap = new HashMap<>();
                opMap.put("id", op.getId());
                opMap.put("username", op.getUsername());
                opMap.put("password", op.getPassword());
                officePersons.add(opMap);
            });
            return new ResponseEntity<>(officePersons, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Error retrieving office persons: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Get an office person by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getOfficePersonById(@PathVariable Integer id) {
        try {
            OfficePerson officePerson = officePersonRepository.findById(id);
            if (officePerson == null) {
                return new ResponseEntity<>("Office person not found", HttpStatus.NOT_FOUND);
            }
            Map<String, Object> response = new HashMap<>();
            response.put("id", officePerson.getId());
            response.put("username", officePerson.getUsername());
            response.put("password", officePerson.getPassword());
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Error retrieving office person: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Get office persons by username
    @GetMapping("/username/{username}")
    public ResponseEntity<?> getOfficePersonByUsername(@PathVariable String username) {
        try {
            List<Map<String, Object>> officePersons = new ArrayList<>();
            officePersonRepository.findByUsername(username).forEach(op -> {
                Map<String, Object> opMap = new HashMap<>();
                opMap.put("id", op.getId());
                opMap.put("username", op.getUsername());
                opMap.put("password", op.getPassword());
                officePersons.add(opMap);
            });
            if (officePersons.isEmpty()) {
                return new ResponseEntity<>("No office persons found for username", HttpStatus.NOT_FOUND);
            }
            return new ResponseEntity<>(officePersons, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Error retrieving office persons: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Update an office person
    @PutMapping("/{id}")
    public ResponseEntity<?> updateOfficePerson(@PathVariable Integer id, @RequestBody OfficePerson officePerson) {
        try {
            OfficePerson existingOfficePerson = officePersonRepository.findById(id);
            if (existingOfficePerson == null) {
                return new ResponseEntity<>("Office person not found", HttpStatus.NOT_FOUND);
            }
            if (officePerson.getUsername() == null || officePerson.getPassword() == null) {
                return new ResponseEntity<>("Invalid office person data", HttpStatus.BAD_REQUEST);
            }
            officePerson.setId(id);
            officePersonRepository.update(id, officePerson);
            Map<String, Object> response = new HashMap<>();
            response.put("id", officePerson.getId());
            response.put("username", officePerson.getUsername());
            response.put("password", officePerson.getPassword());
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Error updating office person: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Delete an office person
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteOfficePerson(@PathVariable Integer id) {
        try {
            OfficePerson officePerson = officePersonRepository.findById(id);
            if (officePerson == null) {
                return new ResponseEntity<>("Office person not found", HttpStatus.NOT_FOUND);
            }
            officePersonRepository.delete(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (Exception e) {
            return new ResponseEntity<>("Error deleting office person: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}