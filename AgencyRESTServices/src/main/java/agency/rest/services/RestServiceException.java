package agency.rest.services;

public class RestServiceException extends RuntimeException {
    public RestServiceException(String message) {
        super(message);
    }
}
