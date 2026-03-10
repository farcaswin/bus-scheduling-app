package agency.networking.jsonprotocol;

import com.google.gson.Gson;
import agency.model.OfficePerson;
import agency.model.Reservation;
import agency.model.Trip;
import agency.networking.dto.TripDTO;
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
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class AgencyServerJsonProxy implements IAgencyServices {
    private String host;
    private int port;

    private IAgencyObserver client;

    private BufferedReader input;
    private PrintWriter output;
    private Socket connection;

    private BlockingQueue<Response> responses;
    private volatile boolean finished;
    private final Gson gson;

    private static final Logger logger = LogManager.getLogger(AgencyServerJsonProxy.class);

    public AgencyServerJsonProxy(String host, int port) {
        this.host = host;
        this.port = port;
        responses = new LinkedBlockingQueue<>();
        gson = new Gson();
    }

    private void initializeConnection() throws AgencyException {
        try {
            connection = new Socket(host, port);
            output = new PrintWriter(connection.getOutputStream(), true);
            input = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            finished = false;
            startReader();
        } catch (IOException e) {
            logger.error("Error connecting to server: " + e.getMessage());
            throw new AgencyException("Error connecting to server: " + e.getMessage());
        }
    }

    private void closeConnection() {
        finished = true;
        try {
            if (input != null) input.close();
            if (output != null) output.close();
            if (connection != null) connection.close();
        } catch (IOException e) {
            logger.error("Error closing connection: " + e.getMessage());
        }
    }

    private void startReader() {
        Thread tw = new Thread(new ReaderThread());
        tw.setDaemon(true);
        tw.start();
    }

    private void sendRequest(Request request) throws AgencyException {
        try {
            String requestStr = gson.toJson(request);
            logger.debug("Sending request: {}", requestStr);
            output.println(requestStr);
            output.flush();
        } catch (Exception e) {
            logger.error("Error sending request: " + e.getMessage());
            throw new AgencyException("Error sending request: " + e.getMessage());
        }
    }

    private Response readResponse() throws AgencyException {
        try {
            Response response = responses.take();
            logger.debug("Response received: {}", response);
            if (response.getType() == ResponseType.ERROR) {
                String errorMsg = response.getErrorMsg();
                logger.error("Error received from server: {}", errorMsg);
                throw new AgencyException(errorMsg);
            }
            return response;
        } catch (InterruptedException e) {
            logger.error("Error reading response: " + e.getMessage());
            throw new AgencyException("Error reading response: " + e.getMessage());
        }
    }

    private boolean isUpdate(Response response) {
        return response.getType() == ResponseType.RESERVATION_ADDED;
    }

    private void handleUpdate(Response response) {
        if (client == null) return;
        try {
            switch (response.getType()) {
//                case OFFICE_PERSON_LOGGED_IN:
//                    OfficePerson officePersonLoggedIn = UtilsDTO.getOfficePerson(response.getOfficePersonDTO());
//                    client.officePersonLoggedIn(officePersonLoggedIn);
//                    break;
//                case OFFICE_PERSON_LOGGED_OUT:
//                    OfficePerson officePersonLoggedOut = UtilsDTO.getOfficePerson(response.getOfficePersonDTO());
//                    client.officePersonLoggedOut(officePersonLoggedOut);
//                    break;
                case RESERVATION_ADDED:
                    Reservation reservationAdded = UtilsDTO.getReservation(response.getReservationDTO());
                    Trip updatedTrip = UtilsDTO.getTrip(response.getTripDTO());
                    client.reservationAdded(reservationAdded, updatedTrip);
                    break;
            }
        } catch (AgencyException e) {
            logger.error("Error handling update: " + e.getMessage());
        }
    }

    private class ReaderThread implements Runnable {
        @Override
        public void run() {
            while (!finished) {
                try {
                    String responseLine = input.readLine();
                    if (responseLine == null) {
                        logger.error("Server closed connection");
                        finished = true;
                        break;
                    }
                    logger.debug("Response received: {}", responseLine);
                    Response response = gson.fromJson(responseLine, Response.class);
                    if (isUpdate(response)) {
                        handleUpdate(response);
                    } else {
                        responses.add(response);
                    }
                } catch (IOException e) {
                    logger.error("Error reading response: " + e.getMessage());
                    finished = true;
                }
            }
        }
    }

    // IAgencyServices implementation methods - now using JsonProtocolUtils
    @Override
    public void login(OfficePerson officePerson, IAgencyObserver observer) throws AgencyException {
        initializeConnection();
        Request request = JsonProtocolUtils.createLoginRequest(officePerson);
        sendRequest(request);
        Response response = readResponse();
        this.client = observer;
        logger.info("Logged in successfully");
    }

    @Override
    public void logout(OfficePerson officePerson, IAgencyObserver observer) throws AgencyException {
        Request request = JsonProtocolUtils.createLogoutRequest(officePerson);
        sendRequest(request);
        Response response = readResponse();
        closeConnection();
        client = null;
        logger.info("Logged out successfully");
    }

    @Override
    public List<Trip> getAllTrips() throws AgencyException {
        Request request = JsonProtocolUtils.createGetAllTripsRequest();
        sendRequest(request);
        Response response = readResponse();
        List<TripDTO> tripDTOs = response.getTripsDTO();
        List<Trip> trips = UtilsDTO.getTripList(tripDTOs);
        return trips;
    }

    @Override
    public void addReservation(String clientName, int tripId, int numSeats) throws AgencyException {
        Request request = JsonProtocolUtils.createAddReservationRequest(clientName, tripId, numSeats);
        sendRequest(request);
        Response response = readResponse();
        logger.info("Reservation added successfully");
    }

    @Override
    public Trip findByDestinationDateTime(String destination, String date, String time) throws AgencyException {
        Request request = JsonProtocolUtils.createFindByDestinationDateTimeRequest(destination, date, time);
        sendRequest(request);
        Response response = readResponse();
        if (response.getType() == ResponseType.ERROR) {
            throw new AgencyException(response.getErrorMsg());
        }
        return UtilsDTO.getTrip(response.getTripDTO());
    }

    @Override
    public List<Reservation> findByTrip(int tripId) throws AgencyException {
        Request request = JsonProtocolUtils.createFindByTripRequest(tripId);
        sendRequest(request);
        Response response = readResponse();
        if (response.getType() == ResponseType.ERROR) {
            throw new AgencyException(response.getErrorMsg());
        }
        List<Reservation> reservations = UtilsDTO.getReservationList(response.getReservationsDTO());
        return reservations;
    }
}