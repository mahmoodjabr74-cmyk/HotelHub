package ps.najah.hotelhub.exception;

/** A booking request is missing required data or breaks a date rule. */
public class InvalidBookingException extends HotelException {
    public InvalidBookingException(String message) {
        super(message);
    }
}
