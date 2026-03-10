package agency.networking.dto;

import java.io.Serializable;

public class ReservationDTO implements Serializable {
    private Integer id;
    private Integer tripId;
    private String numeClient;
    private Integer numSeats;

    public ReservationDTO(Integer id, Integer tripId, String numeClient, Integer numSeats) {
        this.id = id;
        this.tripId = tripId;
        this.numeClient = numeClient;
        this.numSeats = numSeats;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getTripId() {
        return tripId;
    }

    public void setTripId(Integer tripId) {
        this.tripId = tripId;
    }

    public String getNumeClient() {
        return numeClient;
    }

    public void setNumeClient(String  numeClient) {
        this.numeClient = numeClient;
    }

    public Integer getNumSeats() {
        return numSeats;
    }

    public void setNumSeats(Integer numSeats) {
        this.numSeats = numSeats;
    }

    @Override
    public String toString() {
        return "ReservationDTO{" +
                "id=" + id +
                ", nume client=" + numeClient +
                ", trip id=" + tripId +
                ", numar locuri=" + numSeats + "}";
    }
}
