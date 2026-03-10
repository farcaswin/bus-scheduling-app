package agency.networking.dto;

import java.io.Serializable;

public class TripDTO implements Serializable {
    private Integer id;
    private String destination;
    private Integer availableSeats;
    private String startDate;
    private String startTime;

    public TripDTO(Integer id, String destination, Integer availableSeats, String startDate, String startTime) {
        this.id = id;
        this.destination = destination;
        this.availableSeats = availableSeats;
        this.startDate = startDate;
        this.startTime = startTime;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public Integer getAvailableSeats() {
        return availableSeats;
    }

    public void setAvailableSeats(Integer availableSeats) {
        this.availableSeats = availableSeats;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    @Override
    public String toString() {
        return "TripDTO{" + "id=" + id + ", destination=" + destination + ", availableSeats=" + availableSeats + ", startDate=" + startDate + ", startTime=" + startTime + '}';
    }
}
