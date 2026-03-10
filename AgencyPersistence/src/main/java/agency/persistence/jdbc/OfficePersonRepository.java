package agency.persistence.jdbc;

import agency.model.OfficePerson;
import agency.persistence.IOfficePersonRepository;
import org.apache.logging.log4j.LogManager;
import org.springframework.stereotype.Repository;
import org.springframework.beans.factory.annotation.Autowired;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class OfficePersonRepository implements IOfficePersonRepository {
    private JdbcUtils jdbc;
    private static final Logger logger = LogManager.getLogger(OfficePerson.class);

    @Autowired
    public OfficePersonRepository(Properties props) {
        logger.info("Initializing OfficePersonDBRepository with properties: {} ", props);
        jdbc = new JdbcUtils(props);
    }

    @Override
    public boolean existsOfficePerson(String username, String password) {
        logger.traceEntry("checking office person existence for username {} and password {}", username, password);
        Connection con = jdbc.getConnection();
        try(PreparedStatement prSt = con.prepareStatement("SELECT * FROM OfficePerson WHERE username = ? AND password = ?")){
            prSt.setString(1, username);
            prSt.setString(2, password);

            ResultSet rs = prSt.executeQuery();

            if(rs.next()) {
                return true;
            }
        }
        catch (SQLException e)
        {
            logger.error(e);
        }
        logger.traceExit();
        return false;
    }

    @Override
    public void add(OfficePerson op) {
        logger.traceEntry("saving office person {}", op);
        Connection con = jdbc.getConnection();
        try(PreparedStatement prSt = con.prepareStatement("INSERT INTO OfficePerson(username, password) VALUES (?,?)")){
            prSt.setString(1, op.getUsername());
            prSt.setString(2, op.getPassword());
            int res = prSt.executeUpdate();
            logger.trace("Saved {} instances", res);
        }
        catch(SQLException e){
            logger.error(e);
        }
        logger.traceExit();
    }

    @Override
    public void update(Integer integer, OfficePerson op) {
        logger.traceEntry("updating office person {}", op);
        Connection con = jdbc.getConnection();
        try(PreparedStatement prSt = con.prepareStatement("UPDATE OfficePerson SET username = ?, password = ? WHERE id = ?")){
            prSt.setString(1, op.getUsername());
            prSt.setString(2, op.getPassword());
            prSt.setInt(3, integer);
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
        logger.traceEntry("deleting office person with id {}", integer);
        Connection con = jdbc.getConnection();
        try(PreparedStatement prSt = con.prepareStatement("DELETE FROM OfficePerson WHERE id = ?")){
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
    public OfficePerson findById(Integer integer) {
        logger.traceEntry("finding office person with id {}", integer);
        Connection con = jdbc.getConnection();
        try(PreparedStatement prSt = con.prepareStatement("SELECT * FROM OfficePerson WHERE id = ?")){
            prSt.setInt(1, integer);
            try(ResultSet resSet = prSt.executeQuery()){
                while(resSet.next()){
                    int id = resSet.getInt("id");
                    String username = resSet.getString("username");
                    String password = resSet.getString("password");
                    OfficePerson op = new OfficePerson(id, username, password);
                    op.setId(id);
                    logger.traceExit();
                    return op;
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
    public Iterable<OfficePerson> findAll() {
        logger.traceEntry("finding all office persons");
        Connection con = jdbc.getConnection();
        List<OfficePerson> elems = new ArrayList<>();
        try(PreparedStatement prSt = con.prepareStatement("SELECT * FROM OfficePerson")){
            try(ResultSet resSet = prSt.executeQuery()){
                while(resSet.next()){
                    int id = resSet.getInt("id");
                    String username = resSet.getString("username");
                    String password = resSet.getString("password");
                    OfficePerson op = new OfficePerson(id, username, password);
                    op.setId(id);
                    elems.add(op);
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
    public List<OfficePerson> findByUsername(String username) {
        logger.traceEntry("finding office person by username {}", username);
        Connection con = jdbc.getConnection();
        List<OfficePerson> elems = new ArrayList<>();
        try(PreparedStatement prSt = con.prepareStatement("SELECT * FROM OfficePerson WHERE username = ?")){
            prSt.setString(1, username);
            try(ResultSet res = prSt.executeQuery()){
                while(res.next()){
                    int id = res.getInt("id");
                    String password = res.getString("password");
                    OfficePerson op = new OfficePerson(id, username, password);
                    op.setId(id);
                    elems.add(op);
                }
            }
        }
        catch (SQLException e)
        {
            logger.error(e);
            System.out.println("Error DB " + e);
        }
        return elems;
    }
}
