package agency.networking.jsonprotocol;

import java.io.Serializable;
import java.util.List;
import agency.networking.dto.*;

public class Response implements Serializable {
    private ResponseType type;
    private String errorMsg;

    private OfficePersonDTO  officePersonDTO;
    private ReservationDTO reservationDTO;
    private TripDTO tripDTO;
    private List<TripDTO> tripsDTO;
    private List<ReservationDTO> reservationsDTO;

    public Response(){}

    public List<ReservationDTO> getReservationsDTO() {
        return reservationsDTO;
    }

    public void setReservationsDTO(List<ReservationDTO> reservationsDTO) {
        this.reservationsDTO = reservationsDTO;
    }

    public ResponseType getType() {
        return type;
    }

    public void setType(ResponseType type) {
        this.type = type;
    }

    public String getErrorMsg() {
        return errorMsg;
    }

    public void setErrorMsg(String errorMsg) {
        this.errorMsg = errorMsg;
    }

    public OfficePersonDTO getOfficePersonDTO() {
        return officePersonDTO;
    }

    public void setOfficePersonDTO(OfficePersonDTO officePersonDTO) {
        this.officePersonDTO = officePersonDTO;
    }

    public ReservationDTO getReservationDTO() {
        return reservationDTO;
    }

    public void setReservationDTO(ReservationDTO reservationDTO) {
        this.reservationDTO = reservationDTO;
    }

    public TripDTO getTripDTO() {
        return tripDTO;
    }

    public void setTripDTO(TripDTO tripDTO) {
        this.tripDTO = tripDTO;
    }

    public List<TripDTO> getTripsDTO() {
        return tripsDTO;
    }

    public void setTripsDTO(List<TripDTO> tripsDTO) {
        this.tripsDTO = tripsDTO;
    }
}
