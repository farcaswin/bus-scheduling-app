package agency.persistence.jdbc;

import agency.model.Reservation;
import agency.persistence.IReservationRepository;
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

public class ReservationRepository implements IReservationRepository {
    private JdbcUtils jdbc;
    private static final Logger logger = LogManager.getLogger(ReservationRepository.class);

    @Autowired
    public ReservationRepository(Properties properties) {
        logger.info("Initializing ReservationDBRepository with properties: {} ", properties);
        jdbc = new JdbcUtils(properties);
    }

    @Override
    public void add(Reservation elem) {
        logger.traceEntry("saving reservation {}", elem);
        Connection con = jdbc.getConnection();
        try(PreparedStatement prSt = con.prepareStatement("INSERT INTO Reservation (tripId, numeClient, numSeats) VALUES (?,?,?)")){
            prSt.setInt(1, elem.getTripId());
            prSt.setString(2, elem.getNumeClient());
            prSt.setInt(3, elem.getNumSeats());
            int res = prSt.executeUpdate();
            logger.trace("Saved {} instances", res);
        }
        catch(SQLException e){
            logger.error(e);
            System.out.println("Error DB " + e);
        }
        logger.traceExit();
    }

    @Override
    public void update(Integer integer, Reservation elem) {
        logger.traceEntry("updating reservation {}", elem);
        Connection con = jdbc.getConnection();
        try(PreparedStatement prSt = con.prepareStatement("UPDATE Reservation SET tripId = ?, numeClient = ?, numSeats = ? WHERE id = ?")){
            prSt.setInt(1, elem.getTripId());
            prSt.setString(2, elem.getNumeClient());
            prSt.setInt(3, elem.getNumSeats());
            prSt.setInt(4, integer);
            int res = prSt.executeUpdate();
            logger.trace("Saved {} instances", res);
        }
        catch(SQLException e){
            logger.error(e);
            System.out.println("Error DB " + e);
        }
        logger.traceExit();
    }

    @Override
    public void delete(Integer integer) {
        logger.traceEntry("deleting reservation with id {}", integer);
        Connection con = jdbc.getConnection();
        try(PreparedStatement prSt = con.prepareStatement("DELETE FROM Reservation WHERE id = ?")){
            prSt.setInt(1, integer);
            int res = prSt.executeUpdate();
            logger.trace("Deleted {} instances", res);
        }
        catch(SQLException e){
            logger.error(e);
            System.out.println("Error DB " + e);
        }
        logger.traceExit();
    }

    @Override
    public Reservation findById(Integer integer) {
        logger.traceEntry("finding reservation with id {}", integer);
        Connection con = jdbc.getConnection();
        try(PreparedStatement prSt = con.prepareStatement("SELECT * FROM Reservation WHERE id = ?")){
            prSt.setInt(1, integer);
            try(ResultSet resSet = prSt.executeQuery()){
                while(resSet.next()){
                    int id = resSet.getInt("id");
                    int tripId = resSet.getInt("tripId");
                    String numeClient = resSet.getString("numeClient");
                    Integer numSeats = resSet.getInt("numSeats");
                    Reservation elem = new Reservation(id, tripId, numeClient, numSeats);
                    return elem;
                }
            }
        }
        catch (SQLException e){
            logger.error(e);
            System.out.println("Error DB " + e);
        }
        return null;
    }

    @Override
    public Iterable<Reservation> findAll() {
        logger.traceEntry("finding all reservations");
        Connection con = jdbc.getConnection();
        List<Reservation> elems = new ArrayList<>();
        try(PreparedStatement prSt = con.prepareStatement("SELECT * FROM Reservation")){
            try(ResultSet resSet = prSt.executeQuery()){
                while(resSet.next()){
                    int id = resSet.getInt("id");
                    int tripId = resSet.getInt("tripId");
                    String numeClient = resSet.getString("numeClient");
                    Integer numSeats = resSet.getInt("numSeats");
                    Reservation elem = new Reservation(id, tripId, numeClient, numSeats);
                    elems.add(elem);
                }
            }
        }
        catch (SQLException e){
            logger.error(e);
            System.out.println("Error DB " + e);
        }
        logger.traceExit();
        return elems;
    }

    @Override
    public List<Reservation> findByTrip(int tripId) {
        logger.traceEntry("finding reservations by trip ID {}", tripId);
        Connection con = jdbc.getConnection();
        List<Reservation> elems = new ArrayList<>();
        try(PreparedStatement prSt = con.prepareStatement("SELECT * FROM Reservation WHERE tripId = ?")){
            prSt.setInt(1, tripId);
            try(ResultSet resSet = prSt.executeQuery()){
                while(resSet.next()){
                    int id = resSet.getInt("id");
                    String numeClient = resSet.getString("numeClient");
                    Integer numSeats = resSet.getInt("numSeats");
                    Reservation elem = new Reservation(id, tripId, numeClient, numSeats);
                    elems.add(elem);
                }
            }
        }
        catch (SQLException e){
            logger.error(e);
            System.out.println("Error DB " + e);
        }
        logger.traceExit();
        return elems;
    }
}
