package ps.najah.hotelhub.exception;

/** Guest data (name or phone number) is missing or malformed. */
public class InvalidGuestException extends HotelException {
    public InvalidGuestException(String message) {
        super(message);
    }
}
