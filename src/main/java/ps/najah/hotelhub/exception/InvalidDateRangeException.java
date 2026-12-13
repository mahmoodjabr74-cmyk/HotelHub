package ps.najah.hotelhub.exception;

/** Check-out is not after check-in. */
public class InvalidDateRangeException extends HotelException {
    public InvalidDateRangeException(String message) {
        super(message);
    }
}
