package agency.networking.jsonprotocol;

import com.google.gson.Gson;
import agency.model.OfficePerson;
import agency.model.Reservation;
import agency.model.Trip;
import agency.networking.dto.OfficePersonDTO;
import agency.networking.dto.ReservationDTO;
import agency.networking.dto.UtilsDTO;
import agency.services.AgencyException;
import agency.services.IAgencyObserver;
import agency.services.IAgencyServices;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.List;

public class AgencyClientJsonWorker implements Runnable, IAgencyObserver {
    private final IAgencyServices server;
    private final Socket connection;

    private BufferedReader input;
    private PrintWriter output;
    private final Gson gsonFormatter;
    private volatile boolean connected;

    private static final Logger logger = LogManager.getLogger(AgencyClientJsonWorker.class);

    public AgencyClientJsonWorker(IAgencyServices server, Socket connection) {
        this.server = server;
        this.connection = connection;
        gsonFormatter = new Gson();
        try {
            output = new PrintWriter(connection.getOutputStream());
            input = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            connected = true;
        } catch (IOException e) {
            logger.error("Error creating worker: " + e.getMessage());
        }
    }

    @Override
    public void run() {
        while (connected) {
            try {
                String requestLine = input.readLine();
                Request request = gsonFormatter.fromJson(requestLine, Request.class);
                Response response = handleRequest(request);
                if (response != null) {
                    sendResponse(response);
                }
            } catch (IOException e) {
                logger.error(e);
                logger.error(e.getStackTrace());
            }
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                logger.error(e);
                logger.error(e.getStackTrace());
            }
        }
        try {
            input.close();
            output.close();
            connection.close();
        } catch (IOException e) {
            logger.error("Error closing connection: " + e.getMessage());
        }
    }

    private void sendResponse(Response response) throws IOException {
        String responseLine = gsonFormatter.toJson(response);
        logger.debug("sending response " + responseLine);
        synchronized (output) {
            output.println(responseLine);
            output.flush();
        }
    }

//    @Override
//    public void officePersonLoggedIn(OfficePerson officePerson) throws AgencyException {
//        Response resp = JsonProtocolUtils.createOfficePersonLoggedInResponse(officePerson);
//        try {
//            sendResponse(resp);
//        } catch (Exception e) {
//            throw new AgencyException("Error sending office person logged in: " + e.getMessage());
//        }
//    }

//    @Override
//    public void officePersonLoggedOut(OfficePerson officePerson) throws AgencyException {
//        Response resp = JsonProtocolUtils.createOfficePersonLoggedOutResponse(officePerson);
//        try {
//            sendResponse(resp);
//        } catch (Exception e) {
//            throw new AgencyException("Error sending office person logged out: " + e.getMessage());
//        }
//    }

    @Override
    public void reservationAdded(Reservation reservation, Trip updatedTrip) throws AgencyException {
        Response resp = JsonProtocolUtils.createReservationAddedResponse(reservation, updatedTrip);
        try {
            sendResponse(resp);
        } catch (Exception e) {
            throw new AgencyException("Error sending reservation added: " + e.getMessage());
        }
    }

    private Response handleRequest(Request request) {
        if (request.getType() == RequestType.LOGIN) {
            logger.debug("Login request ...{}", request.getOfficePersonDTO());
            OfficePersonDTO officePersonDTO = request.getOfficePersonDTO();
            OfficePerson officePerson = UtilsDTO.getOfficePerson(officePersonDTO);
            try {
                server.login(officePerson, this);
                return JsonProtocolUtils.createOkResponse();
            } catch (AgencyException e) {
                connected = false;
                return JsonProtocolUtils.createErrorResponse(e.getMessage());
            }
        }

        if (request.getType() == RequestType.LOGOUT) {
            logger.debug("Logout request ...{}", request.getOfficePersonDTO());
            OfficePersonDTO officePersonDTO = request.getOfficePersonDTO();
            OfficePerson officePerson = UtilsDTO.getOfficePerson(officePersonDTO);
            try {
                server.logout(officePerson, this);
                connected = false;
                return JsonProtocolUtils.createOkResponse();
            } catch (AgencyException e) {
                connected = false;
                return JsonProtocolUtils.createErrorResponse(e.getMessage());
            }
        }

        if (request.getType() == RequestType.ADD_RESERVATION) {
            logger.debug("Add reservation request ...{}", request.getOfficePersonDTO());
            ReservationDTO reservationDTO = request.getReservationDTO();
            Reservation reservation = UtilsDTO.getReservation(reservationDTO);
            try {
                server.addReservation(reservation.getNumeClient(), reservation.getTripId(), reservation.getNumSeats());
                return JsonProtocolUtils.createOkResponse();
            } catch (AgencyException e) {
                return JsonProtocolUtils.createErrorResponse(e.getMessage());
            }
        }
        if (request.getType() == RequestType.GET_ALL_TRIPS) {
            try {
                List<Trip> trips = server.getAllTrips();
                return JsonProtocolUtils.createTripsResponse(trips);
            } catch (AgencyException e) {
                return JsonProtocolUtils.createErrorResponse(e.getMessage());
            }
        }
        if (request.getType() == RequestType.FIND_BY_DESTINATION_DATE_TIME)
        {
            try{
                Trip trip = server.findByDestinationDateTime(request.getDestination(), request.getDate(), request.getTime());
                return JsonProtocolUtils.createTripResponse(trip);
            }
            catch (AgencyException e){
                return JsonProtocolUtils.createErrorResponse(e.getMessage());
            }
        }
        if (request.getType() == RequestType.GET_RESERVATIONS_BY_TRIP)
        {
            try{
                List<Reservation> reservations = server.findByTrip(request.getTripId());
                return JsonProtocolUtils.createReservationsByTripResponse(reservations);
            }
            catch (AgencyException e)
            {
                return JsonProtocolUtils.createErrorResponse(e.getMessage());
            }
        }

        return JsonProtocolUtils.createErrorResponse("Unsupported request type");
    }
}