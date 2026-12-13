package ps.najah.hotelhub.exception;

/** Base type of every business-rule violation in HotelHub. The UI shows its message to the user. */
public class HotelException extends RuntimeException {
    public HotelException(String message) {
        super(message);
    }

    public HotelException(String message, Throwable cause) {
        super(message, cause);
    }
}
