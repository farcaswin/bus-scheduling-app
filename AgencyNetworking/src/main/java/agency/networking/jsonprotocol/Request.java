package agency.networking.jsonprotocol;

import agency.networking.dto.*;

public class Request {
    private RequestType type;
    private OfficePersonDTO officePersonDTO;
    private TripDTO tripDTO;
    private ReservationDTO reservationDTO;

    private String destination;
    private String date;
    private String time;
    private int tripId;

    public Request(){}

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public int getTripId() {
        return tripId;
    }

    public void setTripId(int tripId) {
        this.tripId = tripId;
    }

    public RequestType getType() {return  type;}

    public void setType(RequestType type) {
        this.type = type;
    }

    public OfficePersonDTO getOfficePersonDTO() {
        return officePersonDTO;
    }

    public void setOfficePersonDTO(OfficePersonDTO officePersonDTO) {
        this.officePersonDTO = officePersonDTO;
    }

    public TripDTO getTripDTO() {
        return tripDTO;
    }

    public void setTripDTO(TripDTO tripDTO) {
        this.tripDTO = tripDTO;
    }

    public ReservationDTO getReservationDTO() {
        return reservationDTO;
    }

    public void setReservationDTO(ReservationDTO reservationDTO) {
        this.reservationDTO = reservationDTO;
    }
}

