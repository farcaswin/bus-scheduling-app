package agency.networking.jsonprotocol;

import agency.model.OfficePerson;
import agency.model.Reservation;
import agency.model.Trip;
import agency.networking.dto.ReservationDTO;
import agency.networking.dto.UtilsDTO;
import agency.networking.jsonprotocol.Response;

import java.util.List;

public class JsonProtocolUtils {
    // Response creation methods
    public static Response createOkResponse() {
        Response resp = new Response();
        resp.setType(ResponseType.OK);
        return resp;
    }

    public static Response createErrorResponse(String errorMessage) {
        Response resp = new Response();
        resp.setType(ResponseType.ERROR);
        resp.setErrorMsg(errorMessage);
        return resp;
    }

    public static Response createReservationAddedResponse(Reservation reservation, Trip updatedTrip) {
        Response resp = new Response();
        resp.setType(ResponseType.RESERVATION_ADDED);
        resp.setReservationDTO(UtilsDTO.getReservationDTO(reservation));
        resp.setTripDTO(UtilsDTO.getTripDTO(updatedTrip));
        return resp;
    }

    public static Response createTripsResponse(List<Trip> trips) {
        Response resp = new Response();
        resp.setType(ResponseType.GET_ALL_TRIPS);
        resp.setTripsDTO(UtilsDTO.getTripDTOList(trips));
        return resp;
    }

    public static Response createTripResponse(Trip trip) {
        Response resp = createOkResponse();
        resp.setTripDTO(UtilsDTO.getTripDTO(trip));
        return resp;
    }

    public static Response createReservationsByTripResponse(List<Reservation> reservations) {
        Response resp = new Response();
        resp.setType(ResponseType.GET_RESERVATIONS_BY_TRIP);
        resp.setReservationsDTO(UtilsDTO.getReservationDTOList(reservations));
        return resp;
    }

    // Request creation methods
    public static Request createLoginRequest(OfficePerson officePerson) {
        Request req = new Request();
        req.setType(RequestType.LOGIN);
        req.setOfficePersonDTO(UtilsDTO.getOfficePersonDTO(officePerson));
        return req;
    }

    public static Request createLogoutRequest(OfficePerson officePerson) {
        Request req = new Request();
        req.setType(RequestType.LOGOUT);
        req.setOfficePersonDTO(UtilsDTO.getOfficePersonDTO(officePerson));
        return req;
    }

    public static Request createAddReservationRequest(String clientName, int tripId, int numSeats) {
        Request req = new Request();
        req.setType(RequestType.ADD_RESERVATION);

        // Using the proper constructor instead of a default constructor
        ReservationDTO dto = new ReservationDTO(null, tripId, clientName, numSeats);
        req.setReservationDTO(dto);
        return req;
    }

    public static Request createGetAllTripsRequest() {
        Request req = new Request();
        req.setType(RequestType.GET_ALL_TRIPS);
        return req;
    }

    public static Request createFindByDestinationDateTimeRequest(String destination, String date, String time) {
        Request req = new Request();
        req.setType(RequestType.FIND_BY_DESTINATION_DATE_TIME);
        req.setDestination(destination);
        req.setDate(date);
        req.setTime(time);
        return req;
    }

    public static Request createFindByTripRequest(int tripId) {
        Request req = new Request();
        req.setType(RequestType.GET_RESERVATIONS_BY_TRIP);
        req.setTripId(tripId);
        return req;
    }
}