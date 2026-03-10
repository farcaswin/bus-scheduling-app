package agency.persistence.jdbc;

import agency.model.Trip;
import agency.persistence.ITripRepository;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class TripRepository implements ITripRepository {
    private JdbcUtils jdbc;
    private static final Logger logger = LogManager.getLogger(TripRepository.class);

    @Autowired
    public TripRepository(Properties properties) {
        logger.info("Initializing TripDBRepository with properties: {} ", properties);
        jdbc = new JdbcUtils(properties);
    }

    @Override
    public Trip findByDestinationDateTime(String destination, String date, String time) {
        logger.traceEntry("Finding trip by destination: {}, date: {}, time: {}", destination, date, time);
        Connection con = jdbc.getConnection();
        try(PreparedStatement ptSt = con.prepareStatement("SELECT * FROM Trip WHERE destination = ? AND startDate = ? AND startTime = ?"))
        {
            ptSt.setString(1, destination);
            ptSt.setString(2, date);
            ptSt.setString(3, time);
            try (ResultSet res = ptSt.executeQuery()) {
                if (res.next()) {
                    int id = res.getInt("id");
                    String dest = res.getString("destination");
                    int availableSeats = res.getInt("availableSeats");
                    String startDate = res.getString("startDate");
                    String startTime = res.getString("startTime");
                    return new Trip(id, dest, availableSeats, startDate, startTime);
                }
            }
        }
        catch (SQLException ex)
        {
            logger.error("Error finding trip by destination, date, and time: {}", ex.getMessage(), ex);
        }
        return null;
    }

    @Override
    public void add(Trip elem) {
        logger.traceEntry("saving trip {}", elem);
        Connection con = jdbc.getConnection();
        try (PreparedStatement prSt = con.prepareStatement("INSERT INTO Trip (destination, availableSeats, startDate, startTime) VALUES (?,?,?,?)")) {
            prSt.setString(1, elem.getDestination());
            prSt.setInt(2, elem.getAvailableSeats());
            prSt.setString(3, elem.getStartDate());
            prSt.setString(4, elem.getStartTime());
            int res = prSt.executeUpdate();
            logger.trace("Saved {} instances", res);
        } catch (SQLException e) {
            logger.error(e);
        }
        logger.traceExit();
    }

    @Override
    public void update(Integer integer, Trip elem) {
        logger.traceEntry("updating Trip with id: {}", integer);
        Connection con = jdbc.getConnection();
        try (PreparedStatement prSt = con.prepareStatement("UPDATE Trip SET destination = ?, availableSeats = ?, startDate = ?, startTime = ? WHERE id = ?")) {
            prSt.setString(1, elem.getDestination());
            prSt.setInt(2, elem.getAvailableSeats());
            prSt.setString(3, elem.getStartDate());
            prSt.setString(4, elem.getStartTime());
            prSt.setInt(5, integer);
            int res = prSt.executeUpdate();
            logger.trace("Updated {} instances", res);
        } catch (SQLException e) {
            logger.error(e);
        }
        logger.traceExit();
    }

    @Override
    public void delete(Integer integer) {
        logger.traceEntry("deleting trip with id {}", integer);
        Connection con = jdbc.getConnection();
        try (PreparedStatement prSt = con.prepareStatement("DELETE FROM Trip WHERE id = ?")) {
            prSt.setInt(1, integer);
            int res = prSt.executeUpdate();
            logger.trace("Deleted {} instances", res);
        } catch (SQLException e) {
            logger.error(e);
        }
        logger.traceExit();
    }

    @Override
    public Trip findById(Integer integer) {
        logger.traceEntry("finding Trip with id {}", integer);
        Connection con = jdbc.getConnection();
        try (PreparedStatement prSt = con.prepareStatement("SELECT * FROM Trip WHERE id = ?")) {
            prSt.setInt(1, integer);
            try (ResultSet res = prSt.executeQuery()) {
                if (res.next()) {
                    try {
                        int id = res.getInt("id");
                        String destination = res.getString("destination");
                        Integer availableSeats = res.getInt("availableSeats");
                        String startDate = res.getString("startDate");
                        String startTime = res.getString("startTime");

                        Trip elem = new Trip(id, destination, availableSeats, startDate, startTime);
                        logger.info("Found trip with ID {}: {}", integer, elem);
                        logger.traceExit();
                        return elem;
                    } catch (Exception e) {
                        logger.error("Error creating Trip object: {}", e.getMessage(), e);
                    }
                } else {
                    logger.warn("No trip found with ID: {}", integer);
                }
            }
        } catch (SQLException e) {
            logger.error("Database error in findById: {}", e.getMessage(), e);
        }
        logger.traceExit("No trip returned for ID: {}", integer);
        return null;
    }

    @Override
    public Iterable<Trip> findAll() {
        logger.traceEntry("finding all Trips");
        Connection con = jdbc.getConnection();
        List<Trip> elems = new ArrayList<>();
        try (PreparedStatement prSt = con.prepareStatement("SELECT * FROM Trip")) {
            try (ResultSet res = prSt.executeQuery()) {
                while (res.next()) {
                    try {
                        int id = res.getInt("id");
                        String destination = res.getString("destination");
                        Integer availableSeats = res.getInt("availableSeats");
                        String startTime = res.getString("startTime");
                        String startDate = res.getString("startDate");
                        Trip elem = new Trip(id, destination, availableSeats, startDate, startTime);
                        elems.add(elem);
                    } catch (Exception e) {
                        logger.error("Error creating Trip object: {}", e.getMessage());
                    }
                }
            }
        } catch (SQLException e) {
            logger.error(e);
        }
        logger.traceExit();
        return elems;
    }
}
