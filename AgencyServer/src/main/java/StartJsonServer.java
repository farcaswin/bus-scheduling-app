import agency.networking.utils.AbstractServer;
import agency.networking.utils.AgencyJsonConcurrentServer;
import agency.networking.utils.ServerException;
import agency.persistence.IOfficePersonRepository;
import agency.persistence.IReservationRepository;
import agency.persistence.ITripRepository;
import agency.persistence.jdbc.OfficePersonRepository;
import agency.persistence.jdbc.ReservationRepository;
import agency.persistence.jdbc.TripRepository;
import agency.server.AgencyServicesImpl;
import agency.services.IAgencyServices;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.util.Properties;

public class StartJsonServer {
    private static final int DEFAULT_PORT = 55556;
    private static final Logger logger = LogManager.getLogger(StartJsonServer.class);

    public static void main(String[] args) {
        Properties serverProps = new Properties();
        try {
            serverProps.load(StartJsonServer.class.getResourceAsStream("/agencyserver.properties"));
            logger.info("Server properties loaded: {}", serverProps);
        } catch (IOException e) {
            logger.error("Cannot find agencyserver.properties: {}", e.getMessage());
            return;
        }

        IOfficePersonRepository officePersonRepository = new OfficePersonRepository(serverProps);
        IReservationRepository reservationRepository = new ReservationRepository(serverProps);
        ITripRepository tripRepository = new TripRepository(serverProps);

        IAgencyServices agencyServices = new AgencyServicesImpl(officePersonRepository, reservationRepository, tripRepository);

        int serverPort = DEFAULT_PORT;
        try {
            serverPort = Integer.parseInt(serverProps.getProperty("agency.server.port"));
        } catch (NumberFormatException e) {
            logger.error("Invalid port number: {}", e.getMessage());
            logger.info("Using default port: {}", DEFAULT_PORT);
        }

        logger.info("Starting JSON server on port: {}", serverPort);
        AbstractServer server = new AgencyJsonConcurrentServer(serverPort, agencyServices);
        try {
            server.start();
        } catch (ServerException e) {
            logger.error("Error starting the server: {}", e.getMessage());
        }
    }
}
