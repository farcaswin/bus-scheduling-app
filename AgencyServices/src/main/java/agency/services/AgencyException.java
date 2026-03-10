package agency.services;

public class AgencyException extends Exception {
    public AgencyException() {}

    public AgencyException(String message) {
        super(message);
    }
    public AgencyException(String message, Throwable cause) {
        super(message, cause);
    }
}
