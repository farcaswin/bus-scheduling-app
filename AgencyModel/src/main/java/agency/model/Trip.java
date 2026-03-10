package agency.model;


public class Trip extends Entity<Integer> {
    private String destination;
    private Integer availableSeats;
    private String  startDate;
    private String startTime;

    public Trip(){
        super(0);
    }

    public Trip(Integer integer, String destination, Integer availableSeats, String startDate, String startTime) {
        super(integer);
        this.destination = destination;
        this.availableSeats = availableSeats;
        this.startDate = startDate;
        this.startTime = startTime;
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
        return "Trip{" +
                "destination='" + destination + '\'' +
                ", availableSeats=" + availableSeats +
                ", startDate=" + startDate +
                ", startTime=" + startTime +
                '}';
    }
}