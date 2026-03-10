package agency.model;

public class Reservation extends Entity<Integer>{
    private Integer tripId;
    private String numeClient;
    private Integer numSeats;

    public Reservation(Integer integer, Integer tripId, String numeClient, Integer numSeats) {
        super(integer);
        this.tripId = tripId;
        this.numeClient = numeClient;
        this.numSeats = numSeats;
    }

    public  Reservation() {
        super(0);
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

    public void setNumeClient(String numeClient) {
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
        return "Reservation{" +
                "tripId=" + tripId +
                ", numeClient='" + numeClient + '\'' +
                ", numSeats=" + numSeats +
                '}';
    }
}