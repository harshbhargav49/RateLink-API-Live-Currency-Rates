/** An error that is sent to the client as JSON with a status code (400, 404, ...). */
public class ApiException extends RuntimeException {
    final int status;

    ApiException(int status, String message) {
        super(message);
        this.status = status;
    }
}
